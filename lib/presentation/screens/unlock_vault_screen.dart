import 'dart:io';

import 'package:flutter/material.dart';
import 'package:password_manager/config/application_dependencies.dart';
import 'package:password_manager/presentation/localization/language_manager.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';
import 'package:password_manager/presentation/widgets/app_layout.dart';
import 'package:password_manager/presentation/widgets/password_text_field.dart';

/// Screen for unlocking an existing password vault with the master password.
///
/// Mirrors JavaFX's `unlock-vault-view.fxml` and `UnlockVaultController`.
class UnlockVaultScreen extends StatefulWidget {
  /// Creates an [UnlockVaultScreen].
  const UnlockVaultScreen({
    super.key,
    required this.dependencies,
    required this.languageManager,
    required this.messageProvider,
  });

  final ApplicationDependencies dependencies;
  final LanguageManager languageManager;
  final MessageProvider messageProvider;

  @override
  State<UnlockVaultScreen> createState() => _UnlockVaultScreenState();
}

class _UnlockVaultScreenState extends State<UnlockVaultScreen> {
  final TextEditingController _passwordController = TextEditingController();

  bool _isSubmitting = false;
  String? _statusMessage;

  @override
  void dispose() {
    _passwordController.dispose();
    super.dispose();
  }

  Future<void> _handleUnlock() async {
    final MessageProvider messages = widget.messageProvider;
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
      await widget.dependencies.vaultService.unlockVault(masterPassword);

      _passwordController.clear();

      if (!mounted) {
        return;
      }

      Navigator.of(context).pop(true);
    } on StateError catch (error) {
      if (!mounted) {
        return;
      }
      setState(() {
        if (error.message == 'Incorrect master password.') {
          _statusMessage =
              messages.getMessage('unlock_vault.incorrect_password');
        } else {
          _statusMessage = messages.getMessage('unlock_vault.general_error');
        }
      });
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
    Navigator.of(context).pop(false);
  }

  @override
  Widget build(BuildContext context) {
    return AnimatedBuilder(
      animation: widget.languageManager,
      builder: (context, _) {
        final MessageProvider messages = widget.messageProvider;

        return Scaffold(
          body: Center(
            child: SingleChildScrollView(
              padding: const EdgeInsets.all(24),
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 500),
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      messages.getMessage('unlock_vault.title'),
                      textAlign: TextAlign.center,
                      style: const TextStyle(
                        fontSize: 28,
                        fontWeight: FontWeight.bold,
                        color: AppTheme.navyText,
                      ),
                    ),
                    const SizedBox(height: 8),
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
                            labelText: '',
                            hintText: messages
                                .getMessage('unlock_vault.password_prompt'),
                            toggleTooltip: messages
                                .getMessage('unlock_vault.password_tooltip'),
                            enabled: !_isSubmitting,
                            textInputAction: TextInputAction.done,
                            onChanged: (_) {
                              if (_statusMessage != null) {
                                setState(() {
                                  _statusMessage = null;
                                });
                              }
                            },
                            onSubmitted: (_) {
                              if (!_isSubmitting) {
                                _handleUnlock();
                              }
                            },
                          ),
                          if (_statusMessage != null) ...[
                            const SizedBox(height: 14),
                            Text(
                              _statusMessage!,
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
                            onPressed: _isSubmitting ? null : _handleUnlock,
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
