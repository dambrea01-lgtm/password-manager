import 'dart:async';
import 'dart:io';

import 'package:flutter/material.dart';
import 'package:password_manager/application/services/vault_scope.dart';
import 'package:password_manager/config/application_dependencies.dart';
import 'package:password_manager/domain/entities/vault_profile.dart';
import 'package:password_manager/presentation/localization/language_manager.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';
import 'package:password_manager/presentation/widgets/app_layout.dart';
import 'package:password_manager/presentation/widgets/password_text_field.dart';
import 'package:password_manager/presentation/widgets/vault_avatar_widget.dart';

/// Screen for unlocking a selected named vault with its master password.
///
/// Displays the selected vault's custom name, enforces progressive cooldowns
/// on failed attempts, and returns the unlocked [VaultScope] on success.
class UnlockVaultScreen extends StatefulWidget {
  /// Creates an [UnlockVaultScreen].
  const UnlockVaultScreen({
    super.key,
    required this.vaultProfile,
    required this.dependencies,
    required this.languageManager,
    required this.messageProvider,
  });

  final VaultProfile vaultProfile;
  final ApplicationDependencies dependencies;
  final LanguageManager languageManager;
  final MessageProvider messageProvider;

  @override
  State<UnlockVaultScreen> createState() => _UnlockVaultScreenState();
}

class _UnlockVaultScreenState extends State<UnlockVaultScreen> {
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

  Future<void> _handleUnlock() async {
    final MessageProvider messages = widget.messageProvider;

    if (_isLockedOut) {
      _startLockoutCountdown();
      setState(() {});
      return;
    }

    final String masterPassword = _passwordController.text;

    if (masterPassword.isEmpty) {
      setState(() {
        _statusMessage = messages.getMessage('unlock_vault.empty_password');
      });
      return;
    }

    setState(() {
      _isSubmitting = true;
      _statusMessage = null;
    });

    try {
      final VaultScope unlockedScope =
          await widget.dependencies.vaultManagerService.unlockVault(
        vaultId: widget.vaultProfile.id,
        masterPassword: masterPassword,
      );
      widget.dependencies.authenticationThrottler.recordSuccess();

      _passwordController.clear();

      if (!mounted) {
        return;
      }

      Navigator.of(context).pop(unlockedScope);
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
                messages.getMessage('unlock_vault.incorrect_password');
          });
        }
      } else {
        setState(() {
          _statusMessage = messages.getMessage('unlock_vault.general_error');
        });
      }
    } on ArgumentError {
      if (!mounted) {
        return;
      }
      setState(() {
        _statusMessage = messages.getMessage('unlock_vault.empty_password');
      });
    } on FileSystemException {
      if (!mounted) {
        return;
      }
      setState(() {
        _statusMessage = messages.getMessage('unlock_vault.persistence_error');
      });
    } on FormatException {
      if (!mounted) {
        return;
      }
      setState(() {
        _statusMessage = messages.getMessage('unlock_vault.persistence_error');
      });
    } catch (_) {
      if (!mounted) {
        return;
      }
      setState(() {
        _statusMessage = messages.getMessage('unlock_vault.general_error');
      });
    } finally {
      if (mounted) {
        setState(() {
          _isSubmitting = false;
        });
      }
    }
  }

  void _handleCancel() {
    _passwordController.clear();
    Navigator.of(context).pop(null);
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
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 500),
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Container(
                      padding: const EdgeInsets.all(10),
                      decoration: BoxDecoration(
                        shape: BoxShape.circle,
                        gradient: const RadialGradient(
                          colors: [
                            Colors.white,
                            Color(0xFFE0F2FE),
                            Color(0xFFFFEDD5),
                          ],
                        ),
                        border: Border.all(
                          color: AppTheme.secondaryBlueBorder,
                          width: 2,
                        ),
                        boxShadow: [
                          BoxShadow(
                            color: AppTheme.primaryBlue.withValues(alpha: 0.14),
                            blurRadius: 18,
                            offset: const Offset(0, 6),
                          ),
                        ],
                      ),
                      child: VaultAvatarWidget(
                        avatar: widget.vaultProfile.avatar,
                        size: 86,
                      ),
                    ),
                    const SizedBox(height: 8),
                    Text(
                      messages.getMessage('unlock_vault.title'),
                      textAlign: TextAlign.center,
                      style: const TextStyle(
                        fontSize: 28,
                        fontWeight: FontWeight.bold,
                        color: AppTheme.navyText,
                      ),
                    ),
                    const SizedBox(height: 10),
                    Container(
                      padding: const EdgeInsets.symmetric(
                        horizontal: 14,
                        vertical: 6,
                      ),
                      decoration: BoxDecoration(
                        color: AppTheme.secondaryBlueFill,
                        borderRadius: BorderRadius.circular(20),
                        border: Border.all(color: AppTheme.secondaryBlueBorder),
                      ),
                      child: Row(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          const Icon(
                            Icons.lock_outline,
                            size: 16,
                            color: AppTheme.primaryBlue,
                          ),
                          const SizedBox(width: 6),
                          Text(
                            messages.getVaultDisplayName(
                              widget.vaultProfile.name,
                            ),
                            style: const TextStyle(
                              fontSize: 14,
                              fontWeight: FontWeight.w600,
                              color: AppTheme.navyText,
                            ),
                          ),
                        ],
                      ),
                    ),
                    const SizedBox(height: 10),
                    Text(
                      messages.getMessage('unlock_vault.description'),
                      textAlign: TextAlign.center,
                      style: const TextStyle(
                        fontSize: 14,
                        color: AppTheme.secondaryText,
                      ),
                    ),
                    const SizedBox(height: 12),
                    const AccentBar(width: 52, height: 4),
                    const SizedBox(height: 24),
                    AppCard(
                      maxWidth: 500,
                      padding: const EdgeInsets.all(30),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.stretch,
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Text(
                            messages.getMessage('unlock_vault.master_password'),
                            style: const TextStyle(
                              fontSize: 13.5,
                              fontWeight: FontWeight.bold,
                              color: AppTheme.navyText,
                            ),
                          ),
                          const SizedBox(height: 8),
                          PasswordTextField(
                            key: const Key('unlock_vault_password'),
                            controller: _passwordController,
                            hintText: messages
                                .getMessage('unlock_vault.password_prompt'),
                            toggleTooltip: messages
                                .getMessage('unlock_vault.password_tooltip'),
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
                                _handleUnlock();
                              }
                            },
                          ),
                          if (displayedStatus != null) ...[
                            const SizedBox(height: 14),
                            Text(
                              displayedStatus,
                              key: const Key('unlock_vault_status'),
                              style: const TextStyle(
                                fontSize: 13,
                                fontWeight: FontWeight.w500,
                                color: AppTheme.dangerRed,
                              ),
                            ),
                          ],
                          const SizedBox(height: 22),
                          ElevatedButton(
                            key: const Key('unlock_vault_submit'),
                            style: ElevatedButton.styleFrom(
                              minimumSize: const Size(double.infinity, 46),
                            ),
                            onPressed: (_isSubmitting || lockedOut)
                                ? null
                                : _handleUnlock,
                            child: _isSubmitting
                                ? const SizedBox(
                                    height: 20,
                                    width: 20,
                                    child: CircularProgressIndicator(
                                      strokeWidth: 2,
                                      color: Colors.white,
                                    ),
                                  )
                                : Text(
                                    messages.getMessage(
                                      'unlock_vault.unlock_button',
                                    ),
                                  ),
                          ),
                          const SizedBox(height: 10),
                          OutlinedButton(
                            key: const Key('unlock_vault_cancel'),
                            style: OutlinedButton.styleFrom(
                              minimumSize: const Size(double.infinity, 44),
                            ),
                            onPressed: _isSubmitting ? null : _handleCancel,
                            child: Text(
                              messages.getMessage('unlock_vault.cancel_button'),
                            ),
                          ),
                        ],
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
