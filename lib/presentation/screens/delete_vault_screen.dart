import 'dart:async';
import 'dart:io';

import 'package:flutter/material.dart';
import 'package:password_manager/config/application_dependencies.dart';
import 'package:password_manager/presentation/localization/language_manager.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';
import 'package:password_manager/presentation/widgets/app_layout.dart';
import 'package:password_manager/presentation/widgets/password_text_field.dart';

/// Screen for authenticating and permanently deleting the password vault.
///
/// Mirrors JavaFX's `delete-vault-view.fxml` and `DeleteVaultController`,
/// enhanced with progressive cooldown throttling after repeated failed attempts.
class DeleteVaultScreen extends StatefulWidget {
  /// Creates a [DeleteVaultScreen].
  const DeleteVaultScreen({
    super.key,
    required this.dependencies,
    required this.languageManager,
    required this.messageProvider,
  });

  final ApplicationDependencies dependencies;
  final LanguageManager languageManager;
  final MessageProvider messageProvider;

  @override
  State<DeleteVaultScreen> createState() => _DeleteVaultScreenState();
}

class _DeleteVaultScreenState extends State<DeleteVaultScreen> {
  final TextEditingController _passwordController = TextEditingController();

  Timer? _lockoutTimer;
  bool _isSubmitting = false;
  String? _statusMessage;

  @override
  void initState() {
    super.initState();
    if (widget.dependencies.authenticationThrottler.isLockedOut) {
      _startLockoutCountdown();
    }
  }

  @override
  void dispose() {
    _lockoutTimer?.cancel();
    _passwordController.dispose();
    super.dispose();
  }

  bool get _isLockedOut =>
      widget.dependencies.authenticationThrottler.isLockedOut;

  int get _remainingLockoutSeconds {
    final Duration remaining =
        widget.dependencies.authenticationThrottler.remainingLockout;
    if (remaining <= Duration.zero) {
      return 0;
    }
    return (remaining.inMilliseconds / 1000).ceil();
  }

  void _startLockoutCountdown() {
    _lockoutTimer?.cancel();
    _lockoutTimer = Timer.periodic(const Duration(seconds: 1), (Timer timer) {
      if (!mounted) {
        timer.cancel();
        return;
      }

      if (!_isLockedOut) {
        timer.cancel();
        _lockoutTimer = null;
        setState(() {
          _statusMessage = null;
        });
      } else {
        setState(() {});
      }
    });
  }

  String _lockoutMessage(MessageProvider messages) {
    final int seconds = _remainingLockoutSeconds;
    return messages
        .getMessage('security.too_many_attempts')
        .replaceAll('{seconds}', '$seconds');
  }

  Future<void> _handleDeleteVault() async {
    final MessageProvider messages = widget.messageProvider;

    if (_isLockedOut) {
      _startLockoutCountdown();
      setState(() {});
      return;
    }

    final String masterPassword = _passwordController.text;

    if (masterPassword.trim().isEmpty) {
      setState(() {
        _statusMessage = messages.getMessage('delete_vault.empty_password');
      });
      return;
    }

    setState(() {
      _isSubmitting = true;
      _statusMessage = null;
    });

    try {
      final session =
          await widget.dependencies.vaultService.unlockVault(masterPassword);
      session.lock();
      widget.dependencies.authenticationThrottler.recordSuccess();

      if (!mounted) {
        return;
      }

      setState(() {
        _isSubmitting = false;
      });

      final bool confirmed = await _showDeletionConfirmation(messages);

      if (!confirmed) {
        _passwordController.clear();
        return;
      }

      if (!mounted) {
        return;
      }

      setState(() {
        _isSubmitting = true;
      });

      await widget.dependencies.vaultService.deleteVault(masterPassword);

      _passwordController.clear();

      if (!mounted) {
        return;
      }

      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(messages.getMessage('delete_vault.success')),
          backgroundColor: AppTheme.successGreen,
        ),
      );

      Navigator.of(context).pop(true);
    } on StateError catch (error) {
      if (!mounted) {
        return;
      }

      if (error.message == 'Incorrect master password.') {
        final Duration cooldown =
            widget.dependencies.authenticationThrottler.recordFailure();
        if (cooldown > Duration.zero) {
          _startLockoutCountdown();
          setState(() {
            _statusMessage = null;
          });
        } else {
          setState(() {
            _statusMessage =
                messages.getMessage('delete_vault.incorrect_password');
          });
        }
      } else {
        setState(() {
          _statusMessage = messages.getMessage('delete_vault.general_error');
        });
      }
    } on ArgumentError {
      if (!mounted) {
        return;
      }
      setState(() {
        _statusMessage = messages.getMessage('delete_vault.empty_password');
      });
    } on FileSystemException {
      if (!mounted) {
        return;
      }
      setState(() {
        _statusMessage = messages.getMessage('delete_vault.persistence_error');
      });
    } on FormatException {
      if (!mounted) {
        return;
      }
      setState(() {
        _statusMessage = messages.getMessage('delete_vault.persistence_error');
      });
    } catch (_) {
      if (!mounted) {
        return;
      }
      setState(() {
        _statusMessage = messages.getMessage('delete_vault.general_error');
      });
    } finally {
      if (mounted) {
        setState(() {
          _isSubmitting = false;
        });
      }
    }
  }

  Future<bool> _showDeletionConfirmation(MessageProvider messages) async {
    final bool? confirmed = await showDialog<bool>(
      context: context,
      builder: (BuildContext dialogContext) {
        return AlertDialog(
          title: Row(
            children: [
              const Icon(Icons.warning_amber_rounded, color: AppTheme.dangerRed),
              const SizedBox(width: 10),
              Expanded(
                child: Text(
                  messages.getMessage('delete_vault.confirmation_title'),
                  style: const TextStyle(
                    fontSize: 18,
                    fontWeight: FontWeight.bold,
                    color: AppTheme.navyText,
                  ),
                ),
              ),
            ],
          ),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                messages.getMessage('delete_vault.confirmation_header'),
                style: const TextStyle(
                  fontWeight: FontWeight.bold,
                  color: AppTheme.dangerRed,
                ),
              ),
              const SizedBox(height: 8),
              Text(
                messages.getMessage('delete_vault.confirmation_message'),
                style: const TextStyle(color: AppTheme.secondaryText),
              ),
            ],
          ),
          actions: [
            OutlinedButton(
              onPressed: () => Navigator.of(dialogContext).pop(false),
              child: Text(messages.getMessage('delete_vault.confirmation_no')),
            ),
            ElevatedButton(
              style: ElevatedButton.styleFrom(
                backgroundColor: AppTheme.dangerRed,
                foregroundColor: Colors.white,
              ),
              onPressed: () => Navigator.of(dialogContext).pop(true),
              child: Text(messages.getMessage('delete_vault.confirmation_yes')),
            ),
          ],
        );
      },
    );

    return confirmed == true;
  }

  void _handleCancel() {
    _passwordController.clear();
    Navigator.of(context).pop(false);
  }

  @override
  Widget build(BuildContext context) {
    return AnimatedBuilder(
      animation: widget.languageManager,
      builder: (context, _) {
        final MessageProvider messages = widget.messageProvider;
        final bool lockedOut = _isLockedOut;
        final String? displayedStatus =
            lockedOut ? _lockoutMessage(messages) : _statusMessage;

        return Scaffold(
          body: Center(
            child: SingleChildScrollView(
              padding: const EdgeInsets.all(24),
              child: AppCard(
                maxWidth: 500,
                padding: const EdgeInsets.symmetric(
                  horizontal: 35,
                  vertical: 32,
                ),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      messages.getMessage('delete_vault.title'),
                      style: const TextStyle(
                        fontSize: 26,
                        fontWeight: FontWeight.bold,
                        color: AppTheme.navyText,
                      ),
                    ),
                    const SizedBox(height: 8),
                    Text(
                      messages.getMessage('delete_vault.description'),
                      style: const TextStyle(
                        fontSize: 13.5,
                        color: AppTheme.secondaryText,
                      ),
                    ),
                    const SizedBox(height: 10),
                    const Align(
                      alignment: Alignment.centerLeft,
                      child: AccentBar(width: 55, height: 4),
                    ),
                    const SizedBox(height: 18),
                    Container(
                      padding: const EdgeInsets.all(14),
                      decoration: BoxDecoration(
                        color: AppTheme.dangerLightFill,
                        borderRadius: BorderRadius.circular(10),
                        border: Border.all(color: AppTheme.dangerBorder),
                      ),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            messages.getMessage('delete_vault.warning_title'),
                            style: const TextStyle(
                              fontSize: 13.5,
                              fontWeight: FontWeight.bold,
                              color: AppTheme.dangerRed,
                            ),
                          ),
                          const SizedBox(height: 4),
                          Text(
                            messages
                                .getMessage('delete_vault.warning_description'),
                            style: const TextStyle(
                              fontSize: 12.5,
                              color: AppTheme.navyText,
                              height: 1.35,
                            ),
                          ),
                        ],
                      ),
                    ),
                    const SizedBox(height: 18),
                    Text(
                      messages.getMessage('create_vault.master_password'),
                      style: const TextStyle(
                        fontSize: 13.5,
                        fontWeight: FontWeight.bold,
                        color: AppTheme.navyText,
                      ),
                    ),
                    const SizedBox(height: 6),
                    PasswordTextField(
                      key: const Key('delete_vault_password'),
                      controller: _passwordController,
                      hintText:
                          messages.getMessage('delete_vault.password_prompt'),
                      toggleTooltip:
                          messages.getMessage('delete_vault.password_tooltip'),
                      enabled: !_isSubmitting && !lockedOut,
                      textInputAction: TextInputAction.done,
                      onChanged: (_) {
                        if (_statusMessage != null) {
                          setState(() {
                            _statusMessage = null;
                          });
                        }
                      },
                      onSubmitted: (_) {
                        if (!_isSubmitting && !lockedOut) {
                          _handleDeleteVault();
                        }
                      },
                    ),
                    if (displayedStatus != null) ...[
                      const SizedBox(height: 14),
                      Text(
                        displayedStatus,
                        key: const Key('delete_vault_status'),
                        style: const TextStyle(
                          fontSize: 13,
                          fontWeight: FontWeight.w500,
                          color: AppTheme.dangerRed,
                        ),
                      ),
                    ],
                    const SizedBox(height: 22),
                    OutlinedButton(
                      key: const Key('delete_vault_submit'),
                      style: AppTheme.dangerButtonStyle().copyWith(
                        minimumSize: const WidgetStatePropertyAll(
                          Size(double.infinity, 44),
                        ),
                      ),
                      onPressed: (_isSubmitting || lockedOut)
                          ? null
                          : _handleDeleteVault,
                      child: _isSubmitting
                          ? const SizedBox(
                              height: 20,
                              width: 20,
                              child: CircularProgressIndicator(
                                strokeWidth: 2,
                                color: AppTheme.dangerRed,
                              ),
                            )
                          : Text(
                              messages.getMessage('delete_vault.delete_button'),
                            ),
                    ),
                    const SizedBox(height: 10),
                    OutlinedButton(
                      key: const Key('delete_vault_cancel'),
                      style: OutlinedButton.styleFrom(
                        minimumSize: const Size(double.infinity, 42),
                      ),
                      onPressed: _isSubmitting ? null : _handleCancel,
                      child: Text(
                        messages.getMessage('delete_vault.cancel_button'),
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ),
        );
      },
    );
  }
}
