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

/// Screen for creating a new named, password-protected vault.
///
/// Collects a custom vault name, displays live master password requirement
/// indicators, supports generating a compliant master password, and returns
/// the newly created `(profile, scope)` record on success.
class CreateVaultScreen extends StatefulWidget {
  /// Creates a [CreateVaultScreen].
  const CreateVaultScreen({
    super.key,
    required this.dependencies,
    required this.languageManager,
    required this.messageProvider,
  });

  final ApplicationDependencies dependencies;
  final LanguageManager languageManager;
  final MessageProvider messageProvider;

  @override
  State<CreateVaultScreen> createState() => _CreateVaultScreenState();
}

class _CreateVaultScreenState extends State<CreateVaultScreen> {
  final TextEditingController _nameController = TextEditingController();
  final TextEditingController _masterPasswordController =
      TextEditingController();
  final TextEditingController _confirmPasswordController =
      TextEditingController();

  int _failedAttempts = 0;
  bool _isSubmitting = false;
  int? _obscureGeneratedTrigger;
  VaultAvatar _selectedAvatar = VaultAvatar.shield;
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
  void dispose() {
    _nameController.dispose();
    _masterPasswordController.dispose();
    _confirmPasswordController.dispose();
    super.dispose();
  }

  List<String> _currentValidationErrors() {
    return widget.dependencies.vaultManagerService
        .getMasterPasswordValidationErrors(
      _masterPasswordController.text,
    );
  }

  Future<void> _handleGeneratePassword() async {
    final String? generated = await showPasswordGeneratorDialog(
      context: context,
      masterPasswordService: widget.dependencies.masterPasswordService,
      messageProvider: widget.messageProvider,
    );

    if (generated == null || !mounted) {
      return;
    }

    setState(() {
      _masterPasswordController.text = generated;
      _confirmPasswordController.text = generated;
      _obscureGeneratedTrigger = (_obscureGeneratedTrigger ?? 0) + 1;
      _statusMessage = null;
    });
  }

  Future<void> _handleCreateVault() async {
    final MessageProvider messages = widget.messageProvider;

    setState(() {
      _failedAttempts++;
      _statusMessage = null;
    });

    final String vaultName = _nameController.text.trim();
    final String masterPassword = _masterPasswordController.text;
    final String confirmPassword = _confirmPasswordController.text;

    if (vaultName.isEmpty) {
      setState(() {
        _statusMessage = messages.getMessage('create_vault.empty_name');
      });
      return;
    }

    if (masterPassword.isEmpty || confirmPassword.isEmpty) {
      setState(() {
        _statusMessage = messages.getMessage('create_vault.empty_fields');
      });
      return;
    }

    if (masterPassword != confirmPassword) {
      setState(() {
        _statusMessage = messages.getMessage('create_vault.password_mismatch');
      });
      return;
    }

    final List<String> errors = widget.dependencies.vaultManagerService
        .getMasterPasswordValidationErrors(masterPassword);

    if (errors.isNotEmpty) {
      setState(() {
        _statusMessage = errors.join(' ');
      });
      return;
    }

    setState(() {
      _isSubmitting = true;
    });

    try {
      final created = await widget.dependencies.vaultManagerService.createVault(
        name: vaultName,
        masterPassword: masterPassword,
        avatarId: _selectedAvatar.id,
      );

      _clearFields();

      if (!mounted) {
        return;
      }

      Navigator.of(context).pop(created);
    } on FileSystemException {
      if (!mounted) {
        return;
      }
      setState(() {
        _statusMessage = messages.getMessage('create_vault.persistence_error');
      });
    } on ArgumentError catch (error) {
      if (!mounted) {
        return;
      }
      setState(() {
        _statusMessage = error.message?.toString() ?? error.toString();
      });
    } on StateError catch (error) {
      if (!mounted) {
        return;
      }
      setState(() {
        if (error.message == 'A vault with this name already exists.') {
          _statusMessage = messages.getMessage('create_vault.duplicate_name');
        } else {
          _statusMessage = error.message;
        }
      });
    } catch (_) {
      if (!mounted) {
        return;
      }
      setState(() {
        _statusMessage = messages.getMessage('create_vault.persistence_error');
      });
    } finally {
      if (mounted) {
        setState(() {
          _isSubmitting = false;
        });
      }
    }
  }

  void _clearFields() {
    _nameController.clear();
    _masterPasswordController.clear();
    _confirmPasswordController.clear();
  }

  void _handleCancel() {
    _clearFields();
    Navigator.of(context).pop(null);
  }

  @override
  Widget build(BuildContext context) {
    return AnimatedBuilder(
      animation: widget.languageManager,
      builder: (context, _) {
        final MessageProvider messages = widget.messageProvider;
        final List<String> errors = _currentValidationErrors();

        return Scaffold(
          body: Column(
            children: [
              AppScreenHeader(
                title: messages.getMessage('create_vault.title'),
                subtitle: messages.getMessage('create_vault.description'),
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
                      maxWidth: 480,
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
                            key: const Key('create_vault_name'),
                            controller: _nameController,
                            enabled: !_isSubmitting,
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
                            enabled: !_isSubmitting,
                            onChanged: (VaultAvatar avatar) {
                              setState(() => _selectedAvatar = avatar);
                            },
                          ),
                          const SizedBox(height: 16),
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
                                    fulfilled:
                                        !errors.contains(req.errorMessage),
                                    description:
                                        messages.getMessage(req.translationKey),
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
                            key: const Key('create_vault_master_password'),
                            controller: _masterPasswordController,
                            hintText:
                                messages.getMessage('create_vault.master_password'),
                            toggleTooltip: messages.getMessage(
                              'create_vault.master_password_tooltip',
                            ),
                            obscureTrigger: _obscureGeneratedTrigger,
                            enabled: !_isSubmitting,
                            textInputAction: TextInputAction.next,
                            onChanged: (_) => setState(() {}),
                            extraAction: IconButton(
                              key: const Key('generate_master_password_button'),
                              tooltip:
                                  messages.getMessage('common.generate_password'),
                              icon: const Icon(
                                Icons.auto_fix_high_outlined,
                                color: AppTheme.primaryBlue,
                              ),
                              onPressed:
                                  _isSubmitting ? null : _handleGeneratePassword,
                            ),
                          ),
                          const SizedBox(height: 16),
                          Text(
                            messages
                                .getMessage('create_vault.confirm_password'),
                            style: const TextStyle(
                              fontSize: 13.5,
                              fontWeight: FontWeight.bold,
                              color: AppTheme.navyText,
                            ),
                          ),
                          const SizedBox(height: 6),
                          PasswordTextField(
                            key: const Key('create_vault_confirm_password'),
                            controller: _confirmPasswordController,
                            hintText: messages
                                .getMessage('create_vault.confirm_password'),
                            toggleTooltip: messages.getMessage(
                              'create_vault.confirm_password_tooltip',
                            ),
                            obscureTrigger: _obscureGeneratedTrigger,
                            enabled: !_isSubmitting,
                            textInputAction: TextInputAction.done,
                            onSubmitted: (_) {
                              if (!_isSubmitting) {
                                _handleCreateVault();
                              }
                            },
                          ),
                          if (_statusMessage != null) ...[
                            const SizedBox(height: 14),
                            Text(
                              _statusMessage!,
                              key: const Key('create_vault_status'),
                              style: const TextStyle(
                                fontSize: 13,
                                fontWeight: FontWeight.w500,
                                color: AppTheme.dangerRed,
                              ),
                            ),
                          ],
                          const SizedBox(height: 22),
                          ElevatedButton(
                            key: const Key('create_vault_submit'),
                            style: ElevatedButton.styleFrom(
                              minimumSize: const Size(double.infinity, 46),
                            ),
                            onPressed: _isSubmitting ? null : _handleCreateVault,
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
                                      'create_vault.create_button',
                                    ),
                                  ),
                          ),
                          const SizedBox(height: 10),
                          OutlinedButton(
                            key: const Key('create_vault_cancel'),
                            style: OutlinedButton.styleFrom(
                              minimumSize: const Size(double.infinity, 42),
                            ),
                            onPressed: _isSubmitting ? null : _handleCancel,
                            child: Text(
                              messages.getMessage('create_vault.cancel_button'),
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
    } else if (_failedAttempts >= 1) {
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
