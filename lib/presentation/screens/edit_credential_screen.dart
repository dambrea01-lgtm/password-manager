import 'package:flutter/material.dart';
import 'package:password_manager/application/services/vault_scope.dart';
import 'package:password_manager/config/application_dependencies.dart';
import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/presentation/localization/language_manager.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';
import 'package:password_manager/presentation/widgets/app_layout.dart';
import 'package:password_manager/presentation/widgets/password_generator_dialog.dart';
import 'package:password_manager/presentation/widgets/password_strength_indicator.dart';
import 'package:password_manager/presentation/widgets/password_text_field.dart';

/// Screen for editing an existing credential in the unlocked vault.
///
/// Mirrors JavaFX's `edit-credential-view.fxml` and `EditCredentialController`:
/// - Pre-fills service, username, notes, and masked password.
/// - Leaving the password field blank preserves the existing password.
class EditCredentialScreen extends StatefulWidget {
  /// Creates an [EditCredentialScreen].
  const EditCredentialScreen({
    super.key,
    required this.credential,
    required this.vaultScope,
    required this.dependencies,
    required this.languageManager,
    required this.messageProvider,
  });

  final Credential credential;
  final VaultScope vaultScope;
  final ApplicationDependencies dependencies;
  final LanguageManager languageManager;
  final MessageProvider messageProvider;

  @override
  State<EditCredentialScreen> createState() => _EditCredentialScreenState();
}

class _EditCredentialScreenState extends State<EditCredentialScreen> {
  late final TextEditingController _serviceController;
  late final TextEditingController _usernameController;
  late final TextEditingController _passwordController;
  late final TextEditingController _notesController;

  bool _isSaving = false;
  int? _revealGeneratedTrigger;
  String? _statusMessage;

  @override
  void initState() {
    super.initState();
    _serviceController = TextEditingController(text: widget.credential.service);
    _usernameController =
        TextEditingController(text: widget.credential.username);
    _passwordController =
        TextEditingController(text: widget.credential.password);
    _notesController =
        TextEditingController(text: widget.credential.notes ?? '');
  }

  @override
  void dispose() {
    _serviceController.dispose();
    _usernameController.dispose();
    _passwordController.dispose();
    _notesController.dispose();
    super.dispose();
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
      _passwordController.text = generated;
      _revealGeneratedTrigger = (_revealGeneratedTrigger ?? 0) + 1;
    });
  }

  Future<void> _handleSaveChanges() async {
    final MessageProvider messages = widget.messageProvider;

    final String service = _serviceController.text;
    final String username = _usernameController.text;
    final String newPassword = _passwordController.text;
    final String notes = _notesController.text;

    if (service.trim().isEmpty || username.trim().isEmpty) {
      setState(() {
        _statusMessage = messages.getMessage('create_credential.empty_fields');
      });
      return;
    }

    final String password = newPassword.trim().isEmpty
        ? widget.credential.password
        : newPassword;

    setState(() {
      _isSaving = true;
      _statusMessage = null;
    });

    try {
      await widget.vaultScope.updateCredential.execute(
        id: widget.credential.id,
        service: service,
        username: username,
        password: password,
        notes: notes.trim().isEmpty ? null : notes,
      );

      _clearFields();

      if (!mounted) {
        return;
      }

      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(messages.getMessage('edit_credential.success')),
          backgroundColor: AppTheme.successGreen,
        ),
      );

      Navigator.of(context).pop(true);
    } on ArgumentError catch (error) {
      if (!mounted) {
        return;
      }
      setState(() {
        _statusMessage = error.message?.toString() ?? error.toString();
      });
    } catch (_) {
      if (!mounted) {
        return;
      }
      setState(() {
        _statusMessage =
            messages.getMessage('edit_credential.persistence_error');
      });
    } finally {
      if (mounted) {
        setState(() {
          _isSaving = false;
        });
      }
    }
  }

  void _clearFields() {
    _serviceController.clear();
    _usernameController.clear();
    _passwordController.clear();
    _notesController.clear();
  }

  void _handleCancel() {
    _clearFields();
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
              child: AppCard(
                maxWidth: 540,
                padding: const EdgeInsets.symmetric(
                  horizontal: 36,
                  vertical: 34,
                ),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      messages.getMessage('edit_credential.title'),
                      style: const TextStyle(
                        fontSize: 28,
                        fontWeight: FontWeight.bold,
                        color: AppTheme.navyText,
                      ),
                    ),
                    const SizedBox(height: 8),
                    Text(
                      messages.getMessage('edit_credential.description'),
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
                    const SizedBox(height: 22),
                    _fieldLabel(
                      messages.getMessage('create_credential.service'),
                    ),
                    TextField(
                      key: const Key('edit_credential_service'),
                      controller: _serviceController,
                      enabled: !_isSaving,
                      textInputAction: TextInputAction.next,
                      decoration: InputDecoration(
                        fillColor: AppTheme.surface,
                        hintText: messages.getMessage(
                          'create_credential.service_prompt',
                        ),
                      ),
                    ),
                    const SizedBox(height: 16),
                    _fieldLabel(
                      messages.getMessage('create_credential.username'),
                    ),
                    TextField(
                      key: const Key('edit_credential_username'),
                      controller: _usernameController,
                      enabled: !_isSaving,
                      textInputAction: TextInputAction.next,
                      decoration: InputDecoration(
                        fillColor: AppTheme.surface,
                        hintText: messages.getMessage(
                          'create_credential.username_prompt',
                        ),
                      ),
                    ),
                    const SizedBox(height: 16),
                    _fieldLabel(
                      messages.getMessage('create_credential.password'),
                    ),
                    PasswordTextField(
                      key: const Key('edit_credential_password'),
                      controller: _passwordController,
                      labelText: '',
                      hintText: messages
                          .getMessage('edit_credential.password_prompt'),
                      toggleTooltip: messages
                          .getMessage('edit_credential.password_tooltip'),
                      revealTrigger: _revealGeneratedTrigger,
                      enabled: !_isSaving,
                      textInputAction: TextInputAction.next,
                      onChanged: (_) => setState(() {}),
                      extraAction: IconButton(
                        key: const Key(
                          'edit_generate_credential_password_button',
                        ),
                        tooltip:
                            messages.getMessage('common.generate_password'),
                        icon: const Icon(
                          Icons.auto_fix_high_outlined,
                          color: AppTheme.primaryBlue,
                        ),
                        onPressed: _isSaving ? null : _handleGeneratePassword,
                      ),
                    ),
                    PasswordStrengthIndicator(
                      password: _passwordController.text,
                      messageProvider: messages,
                    ),
                    const SizedBox(height: 16),
                    _fieldLabel(
                      messages.getMessage('create_credential.notes'),
                    ),
                    TextField(
                      key: const Key('edit_credential_notes'),
                      controller: _notesController,
                      enabled: !_isSaving,
                      maxLines: 3,
                      decoration: InputDecoration(
                        fillColor: AppTheme.surface,
                        hintText: messages
                            .getMessage('create_credential.notes_prompt'),
                      ),
                    ),
                    if (_statusMessage != null) ...[
                      const SizedBox(height: 14),
                      Text(
                        _statusMessage!,
                        key: const Key('edit_credential_status'),
                        style: const TextStyle(
                          fontSize: 13,
                          fontWeight: FontWeight.w500,
                          color: AppTheme.dangerRed,
                        ),
                      ),
                    ],
                    const SizedBox(height: 26),
                    Row(
                      mainAxisAlignment: MainAxisAlignment.end,
                      children: [
                        OutlinedButton(
                          key: const Key('edit_credential_cancel'),
                          style: OutlinedButton.styleFrom(
                            minimumSize: const Size(120, 44),
                          ),
                          onPressed: _isSaving ? null : _handleCancel,
                          child: Text(
                            messages
                                .getMessage('create_credential.cancel_button'),
                          ),
                        ),
                        const SizedBox(width: 12),
                        ElevatedButton(
                          key: const Key('edit_credential_save'),
                          style: ElevatedButton.styleFrom(
                            minimumSize: const Size(165, 44),
                          ),
                          onPressed: _isSaving ? null : _handleSaveChanges,
                          child: _isSaving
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
                                    'edit_credential.save_button',
                                  ),
                                ),
                        ),
                      ],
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

  Widget _fieldLabel(String text) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 6),
      child: Text(
        text,
        style: const TextStyle(
          fontSize: 13.5,
          fontWeight: FontWeight.bold,
          color: AppTheme.navyText,
        ),
      ),
    );
  }
}
