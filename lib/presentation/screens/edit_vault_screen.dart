import 'dart:async';
import 'dart:io';

import 'package:flutter/material.dart';
import 'package:password_manager/config/application_dependencies.dart';
import 'package:password_manager/domain/entities/vault_avatar.dart';
import 'package:password_manager/domain/entities/vault_profile.dart';
import 'package:password_manager/presentation/localization/language_manager.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';
import 'package:password_manager/presentation/widgets/app_layout.dart';
import 'package:password_manager/presentation/widgets/password_generator_dialog.dart';
import 'package:password_manager/presentation/widgets/password_text_field.dart';
import 'package:password_manager/presentation/widgets/vault_avatar_widget.dart';

/// Screen for editing a vault's name and optionally rotating its master password.
///
/// Requires authentication with the vault's current master password before
/// applying any change. When a new master password is supplied, live security
/// requirement indicators are displayed and all credentials are re-encrypted.
class EditVaultScreen extends StatefulWidget {
  /// Creates an [EditVaultScreen].
  const EditVaultScreen({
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
  State<EditVaultScreen> createState() => _EditVaultScreenState();
}

class _EditVaultScreenState extends State<EditVaultScreen> {
  late final TextEditingController _nameController;
  final TextEditingController _currentPasswordController =
      TextEditingController();
  final TextEditingController _newPasswordController = TextEditingController();
  final TextEditingController _confirmNewPasswordController =
      TextEditingController();

  Timer? _lockoutTimer;
  int _failedNewPasswordAttempts = 0;
  bool _isSubmitting = false;
  int? _obscureGeneratedTrigger;
  late VaultAvatar _selectedAvatar;
  String? _statusMessage;

  static const _requirements = <({String errorMessage, String translationKey})>[
    (
      errorMessage: 'Master password must contain at least 16 characters.',
      translationKey: 'create_vault.requirement_length',
    ),
    (
      errorMessage:
          'Master password must contain at least one uppercase letter (A-Z).',
      translationKey: 'create_vault.requirement_uppercase',
    ),
    (
      errorMessage:
          'Master password must contain at least one lowercase letter (a-z).',
      translationKey: 'create_vault.requirement_lowercase',
    ),
    (
      errorMessage: 'Master password must contain at least one digit (0-9).',
      translationKey: 'create_vault.requirement_digit',
    ),
    (
      errorMessage:
          'Master password must contain at least one symbol (e.g. @, _, !, #, \$, %, &, *).',
      translationKey: 'create_vault.requirement_symbol',
    ),
    (
      errorMessage: 'Master password must not start or end with whitespace.',
      translationKey: 'create_vault.requirement_whitespace',
    ),
  ];

  @override
  void initState() {
    super.initState();
    _selectedAvatar = widget.vaultProfile.avatar;
    _nameController = TextEditingController(
      text: widget.messageProvider.getVaultDisplayName(
        widget.vaultProfile.name,
      ),
    );
    if (widget.dependencies.authenticationThrottler.isLockedOut) {
      _startLockoutCountdown();
    }
  }

  @override
  void dispose() {
    _lockoutTimer?.cancel();
    _nameController.dispose();
    _currentPasswordController.dispose();
    _newPasswordController.dispose();
    _confirmNewPasswordController.dispose();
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

  Future<void> _handleGenerateNewPassword() async {
    final String? generated = await showPasswordGeneratorDialog(
      context: context,
      masterPasswordService: widget.dependencies.masterPasswordService,
      messageProvider: widget.messageProvider,
    );

    if (generated == null || !mounted) {
      return;
    }

    setState(() {
      _newPasswordController.text = generated;
      _confirmNewPasswordController.text = generated;
      _obscureGeneratedTrigger = (_obscureGeneratedTrigger ?? 0) + 1;
      _statusMessage = null;
    });
  }

  Future<void> _handleSaveChanges() async {
    final MessageProvider messages = widget.messageProvider;

    if (_isLockedOut) {
      _startLockoutCountdown();
      setState(() {});
      return;
    }

    final String newName = _nameController.text.trim();
    final String currentPassword = _currentPasswordController.text;
    final String newPassword = _newPasswordController.text;
    final String confirmNewPassword = _confirmNewPasswordController.text;

    if (newName.isEmpty) {
      setState(() {
        _statusMessage = messages.getMessage('create_vault.empty_name');
      });
      return;
    }

    if (currentPassword.isEmpty) {
      setState(() {
        _statusMessage =
            messages.getMessage('edit_vault.empty_current_password');
      });
      return;
    }

    final bool wantsPasswordChange =
        newPassword.isNotEmpty || confirmNewPassword.isNotEmpty;

    if (wantsPasswordChange) {
      setState(() {
        _failedNewPasswordAttempts++;
      });

      if (newPassword != confirmNewPassword) {
        setState(() {
          _statusMessage = messages.getMessage('edit_vault.password_mismatch');
        });
        return;
      }

      final List<String> errors = widget.dependencies.vaultManagerService
          .getMasterPasswordValidationErrors(newPassword);
      if (errors.isNotEmpty) {
        setState(() {
          _statusMessage = errors.join(' ');
        });
        return;
      }
    }

    setState(() {
      _isSubmitting = true;
      _statusMessage = null;
    });

    try {
      await widget.dependencies.vaultManagerService.editVault(
        vaultId: widget.vaultProfile.id,
        currentMasterPassword: currentPassword,
        newName: newName,
        newMasterPassword: wantsPasswordChange ? newPassword : null,
        newAvatarId: _selectedAvatar.id,
      );

      widget.dependencies.authenticationThrottler.recordSuccess();
      _clearSensitiveFields();

      if (!mounted) {
        return;
      }

      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(messages.getMessage('edit_vault.success')),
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
                messages.getMessage('edit_vault.incorrect_password');
          });
        }
      } else if (error.message == 'A vault with this name already exists.') {
        setState(() {
          _statusMessage = messages.getMessage('create_vault.duplicate_name');
        });
      } else {
        setState(() {
          _statusMessage = error.message;
        });
      }
    } on ArgumentError catch (error) {
      if (!mounted) {
        return;
      }
      setState(() {
        _statusMessage = error.message?.toString() ?? error.toString();
      });
    } on FileSystemException {
      if (!mounted) {
        return;
      }
      setState(() {
        _statusMessage = messages.getMessage('edit_vault.persistence_error');
      });
    } catch (_) {
      if (!mounted) {
        return;
      }
      setState(() {
        _statusMessage = messages.getMessage('edit_vault.persistence_error');
      });
    } finally {
      if (mounted) {
        setState(() {
          _isSubmitting = false;
        });
      }
    }
  }

  void _clearSensitiveFields() {
    _currentPasswordController.clear();
    _newPasswordController.clear();
    _confirmNewPasswordController.clear();
  }

  void _handleCancel() {
    _clearSensitiveFields();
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
        final bool showNewPasswordDetails =
            _newPasswordController.text.isNotEmpty ||
                _confirmNewPasswordController.text.isNotEmpty;
        final List<String> newPasswordErrors = widget
            .dependencies.vaultManagerService
            .getMasterPasswordValidationErrors(_newPasswordController.text);

        return Scaffold(
          body: Column(
            children: [
              AppScreenHeader(
                title: messages.getMessage('edit_vault.title'),
                subtitle: messages.getMessage('edit_vault.description'),
                leading: VaultAvatarWidget(
                  avatar: _selectedAvatar,
                  size: 56,
                ),
                showAccentBar: true,
              ),
              Expanded(
                child: Center(
                  child: SingleChildScrollView(
                    padding: const EdgeInsets.all(24),
                    child: AppCard(
                      maxWidth: 520,
                      padding: const EdgeInsets.symmetric(
                        horizontal: 34,
                        vertical: 28,
                      ),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.stretch,
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          Text(
                            messages.getMessage('create_vault.vault_name'),
                            style: const TextStyle(
                              fontSize: 13.5,
                              fontWeight: FontWeight.bold,
                              color: AppTheme.navyText,
                            ),
                          ),
                          const SizedBox(height: 6),
                          TextField(
                            key: const Key('edit_vault_name'),
                            controller: _nameController,
                            enabled: !_isSubmitting && !lockedOut,
                            maxLength: VaultProfile.maxNameLength,
                            textInputAction: TextInputAction.next,
                            decoration: InputDecoration(
                              fillColor: AppTheme.surface,
                              counterText: '',
                              hintText: messages
                                  .getMessage('create_vault.vault_name_prompt'),
                            ),
                          ),
                          const SizedBox(height: 16),
                          VaultAvatarPicker(
                            selectedAvatar: _selectedAvatar,
                            messageProvider: messages,
                            enabled: !_isSubmitting && !lockedOut,
                            onChanged: (VaultAvatar avatar) {
                              setState(() => _selectedAvatar = avatar);
                            },
                          ),
                          const SizedBox(height: 16),
                          Text(
                            messages.getMessage('edit_vault.current_password'),
                            style: const TextStyle(
                              fontSize: 13.5,
                              fontWeight: FontWeight.bold,
                              color: AppTheme.navyText,
                            ),
                          ),
                          const SizedBox(height: 6),
                          PasswordTextField(
                            key: const Key('edit_vault_current_password'),
                            controller: _currentPasswordController,
                            hintText: messages.getMessage(
                              'edit_vault.current_password_prompt',
                            ),
                            toggleTooltip: messages.getMessage(
                              'create_vault.master_password_tooltip',
                            ),
                            enabled: !_isSubmitting && !lockedOut,
                            textInputAction: TextInputAction.next,
                            onChanged: (_) {
                              if (_statusMessage != null) {
                                setState(() {
                                  _statusMessage = null;
                                });
                              }
                            },
                          ),
                          const SizedBox(height: 16),
                          Text(
                            messages.getMessage('edit_vault.new_password'),
                            style: const TextStyle(
                              fontSize: 13.5,
                              fontWeight: FontWeight.bold,
                              color: AppTheme.navyText,
                            ),
                          ),
                          const SizedBox(height: 6),
                          PasswordTextField(
                            key: const Key('edit_vault_new_password'),
                            controller: _newPasswordController,
                            hintText: messages
                                .getMessage('edit_vault.new_password_prompt'),
                            toggleTooltip: messages.getMessage(
                              'create_vault.master_password_tooltip',
                            ),
                            obscureTrigger: _obscureGeneratedTrigger,
                            enabled: !_isSubmitting && !lockedOut,
                            textInputAction: TextInputAction.next,
                            onChanged: (_) => setState(() {}),
                            extraAction: IconButton(
                              key: const Key(
                                'edit_vault_generate_password_button',
                              ),
                              tooltip:
                                  messages.getMessage('common.generate_password'),
                              icon: const Icon(
                                Icons.auto_fix_high_outlined,
                                color: AppTheme.primaryBlue,
                              ),
                              onPressed: (_isSubmitting || lockedOut)
                                  ? null
                                  : _handleGenerateNewPassword,
                            ),
                          ),
                          if (showNewPasswordDetails) ...[
                            const SizedBox(height: 14),
                            Text(
                              messages.getMessage(
                                'edit_vault.confirm_new_password',
                              ),
                              style: const TextStyle(
                                fontSize: 13.5,
                                fontWeight: FontWeight.bold,
                                color: AppTheme.navyText,
                              ),
                            ),
                            const SizedBox(height: 6),
                            PasswordTextField(
                              key: const Key('edit_vault_confirm_new_password'),
                              controller: _confirmNewPasswordController,
                              hintText: messages.getMessage(
                                'edit_vault.confirm_new_password_prompt',
                              ),
                              toggleTooltip: messages.getMessage(
                                'create_vault.confirm_password_tooltip',
                              ),
                              obscureTrigger: _obscureGeneratedTrigger,
                              enabled: !_isSubmitting && !lockedOut,
                              textInputAction: TextInputAction.done,
                            ),
                            const SizedBox(height: 14),
                            Container(
                              padding: const EdgeInsets.all(14),
                              decoration: BoxDecoration(
                                color: AppTheme.background,
                                borderRadius: BorderRadius.circular(10),
                                border: Border.all(color: AppTheme.border),
                              ),
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Text(
                                    messages.getMessage(
                                      'create_vault.requirements_title',
                                    ),
                                    style: const TextStyle(
                                      fontSize: 12,
                                      fontWeight: FontWeight.bold,
                                      color: AppTheme.navyText,
                                      letterSpacing: 0.5,
                                    ),
                                  ),
                                  const SizedBox(height: 8),
                                  for (final req in _requirements)
                                    _buildRequirementRow(
                                      fulfilled: !newPasswordErrors
                                          .contains(req.errorMessage),
                                      description: messages
                                          .getMessage(req.translationKey),
                                    ),
                                ],
                              ),
                            ),
                          ],
                          if (displayedStatus != null) ...[
                            const SizedBox(height: 14),
                            Text(
                              displayedStatus,
                              key: const Key('edit_vault_status'),
                              style: const TextStyle(
                                fontSize: 13,
                                fontWeight: FontWeight.w500,
                                color: AppTheme.dangerRed,
                              ),
                            ),
                          ],
                          const SizedBox(height: 22),
                          ElevatedButton(
                            key: const Key('edit_vault_submit'),
                            style: ElevatedButton.styleFrom(
                              minimumSize: const Size(double.infinity, 46),
                            ),
                            onPressed: (_isSubmitting || lockedOut)
                                ? null
                                : _handleSaveChanges,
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
                                    messages
                                        .getMessage('edit_vault.save_button'),
                                  ),
                          ),
                          const SizedBox(height: 10),
                          OutlinedButton(
                            key: const Key('edit_vault_cancel'),
                            style: OutlinedButton.styleFrom(
                              minimumSize: const Size(double.infinity, 42),
                            ),
                            onPressed: _isSubmitting ? null : _handleCancel,
                            child: Text(
                              messages.getMessage('edit_vault.cancel_button'),
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
              ),
            ],
          ),
        );
      },
    );
  }

  Widget _buildRequirementRow({
    required bool fulfilled,
    required String description,
  }) {
    final String prefix;
    final Color color;

    if (fulfilled) {
      prefix = '✓';
      color = AppTheme.successGreen;
    } else if (_failedNewPasswordAttempts >= 1) {
      prefix = '✗';
      color = AppTheme.dangerRed;
    } else {
      prefix = '○';
      color = AppTheme.secondaryText;
    }

    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 3),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(
            width: 18,
            child: Text(
              prefix,
              style: TextStyle(
                fontSize: 13,
                fontWeight: FontWeight.bold,
                color: color,
              ),
            ),
          ),
          Expanded(
            child: Text(
              description,
              style: TextStyle(
                fontSize: 13,
                color: color,
              ),
            ),
          ),
        ],
      ),
    );
  }
}
