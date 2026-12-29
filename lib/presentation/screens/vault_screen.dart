import 'dart:async';

import 'package:flutter/gestures.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:password_manager/application/services/vault_scope.dart';
import 'package:password_manager/config/application_dependencies.dart';
import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/domain/entities/vault_profile.dart';
import 'package:password_manager/presentation/localization/language_manager.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/screens/create_credential_screen.dart';
import 'package:password_manager/presentation/screens/edit_credential_screen.dart';
import 'package:password_manager/presentation/security/inactivity_monitor.dart';
import 'package:password_manager/presentation/security/secure_clipboard_service.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';
import 'package:password_manager/presentation/widgets/app_layout.dart';

/// Main workspace displayed after unlocking a specific named vault.
///
/// Displays the user's custom vault name as the screen title, operates strictly
/// against the unlocked [vaultScope], auto-locks after inactivity, and clears
/// copied passwords automatically from the clipboard.
class VaultScreen extends StatefulWidget {
  /// Creates a [VaultScreen].
  const VaultScreen({
    super.key,
    required this.vaultProfile,
    required this.vaultScope,
    required this.dependencies,
    required this.languageManager,
    required this.messageProvider,
    this.inactivityTimeout = InactivityMonitor.defaultTimeout,
    this.clipboardService,
  });

  final VaultProfile vaultProfile;
  final VaultScope vaultScope;
  final ApplicationDependencies dependencies;
  final LanguageManager languageManager;
  final MessageProvider messageProvider;
  final Duration inactivityTimeout;
  final SecureClipboardService? clipboardService;

  @override
  State<VaultScreen> createState() => _VaultScreenState();
}

class _VaultScreenState extends State<VaultScreen> {
  List<Credential> _credentials = const [];
  String? _selectedCredentialId;
  bool _isLoading = true;

  late final InactivityMonitor _inactivityMonitor;
  late final SecureClipboardService _clipboardService;
  late final bool _ownsClipboardService;

  @override
  void initState() {
    super.initState();
    _ownsClipboardService = widget.clipboardService == null;
    _clipboardService = widget.clipboardService ?? SecureClipboardService();
    _inactivityMonitor = InactivityMonitor(
      timeout: widget.inactivityTimeout,
      onTimeout: _handleInactivityTimeout,
    )..start();

    GestureBinding.instance.pointerRouter.addGlobalRoute(_handlePointerEvent);
    HardwareKeyboard.instance.addHandler(_handleKeyEvent);

    _loadCredentials();
  }

  @override
  void dispose() {
    GestureBinding.instance.pointerRouter.removeGlobalRoute(
      _handlePointerEvent,
    );
    HardwareKeyboard.instance.removeHandler(_handleKeyEvent);
    _inactivityMonitor.dispose();
    if (_ownsClipboardService) {
      _clipboardService.dispose();
    }
    super.dispose();
  }

  void _handlePointerEvent(PointerEvent event) {
    _inactivityMonitor.reset();
  }

  bool _handleKeyEvent(KeyEvent event) {
    _inactivityMonitor.reset();
    return false;
  }

  void _handleInactivityTimeout() {
    _inactivityMonitor.stop();
    unawaited(_clipboardService.clearIfUnchanged());
    widget.vaultScope.vaultSession.lock();

    if (!mounted) {
      return;
    }

    final ScaffoldMessengerState? messenger = ScaffoldMessenger.maybeOf(context);
    messenger?.showSnackBar(
      SnackBar(
        content: Text(
          widget.messageProvider.getMessage('security.inactivity_locked'),
        ),
        backgroundColor: AppTheme.navyText,
      ),
    );

    Navigator.of(context).popUntil((Route<dynamic> route) => route.isFirst);
  }

  Credential? get _selectedCredential {
    final String? id = _selectedCredentialId;
    if (id == null) {
      return null;
    }

    for (final Credential credential in _credentials) {
      if (credential.id == id) {
        return credential;
      }
    }

    return null;
  }

  Future<void> _loadCredentials() async {
    if (!widget.vaultScope.vaultSession.isUnlocked) {
      if (!mounted) {
        return;
      }
      setState(() {
        _credentials = const [];
        _selectedCredentialId = null;
        _isLoading = false;
      });
      return;
    }

    setState(() {
      _isLoading = true;
    });

    try {
      final List<Credential> credentials =
          await widget.vaultScope.findAllCredentials.execute();

      if (!mounted) {
        return;
      }

      final bool selectionStillExists = _selectedCredentialId != null &&
          credentials.any((item) => item.id == _selectedCredentialId);

      setState(() {
        _credentials = credentials;
        if (!selectionStillExists) {
          _selectedCredentialId = null;
        }
        _isLoading = false;
      });
    } catch (_) {
      if (!mounted) {
        return;
      }
      setState(() {
        _credentials = const [];
        _selectedCredentialId = null;
        _isLoading = false;
      });
    }
  }

  Future<void> _handleAddCredential() async {
    final bool? created = await Navigator.of(context).push<bool>(
      MaterialPageRoute<bool>(
        builder: (_) => CreateCredentialScreen(
          vaultScope: widget.vaultScope,
          dependencies: widget.dependencies,
          languageManager: widget.languageManager,
          messageProvider: widget.messageProvider,
        ),
      ),
    );

    if (created == true && mounted) {
      await _loadCredentials();
    }
  }

  Future<void> _handleEditCredential() async {
    final Credential? selected = _selectedCredential;
    if (selected == null) {
      return;
    }

    final bool? updated = await Navigator.of(context).push<bool>(
      MaterialPageRoute<bool>(
        builder: (_) => EditCredentialScreen(
          credential: selected,
          vaultScope: widget.vaultScope,
          dependencies: widget.dependencies,
          languageManager: widget.languageManager,
          messageProvider: widget.messageProvider,
        ),
      ),
    );

    if (updated == true && mounted) {
      await _loadCredentials();
    }
  }

  Future<void> _handleViewPassword() async {
    final Credential? selected = _selectedCredential;
    if (selected == null) {
      return;
    }

    final MessageProvider messages = widget.messageProvider;

    await showDialog<void>(
      context: context,
      builder: (BuildContext dialogContext) {
        return AlertDialog(
          title: Text(
            messages.getMessage('vault.password_dialog_title'),
            style: const TextStyle(
              fontSize: 18,
              fontWeight: FontWeight.bold,
              color: AppTheme.navyText,
            ),
          ),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                messages.getMessage('vault.password_dialog_header'),
                style: const TextStyle(
                  fontSize: 13,
                  color: AppTheme.secondaryText,
                ),
              ),
              const SizedBox(height: 10),
              Container(
                width: double.infinity,
                padding: const EdgeInsets.all(12),
                decoration: BoxDecoration(
                  color: AppTheme.background,
                  borderRadius: BorderRadius.circular(8),
                  border: Border.all(color: AppTheme.border),
                ),
                child: SelectableText(
                  selected.password,
                  key: const Key('revealed_password_text'),
                  style: const TextStyle(
                    fontSize: 15,
                    fontWeight: FontWeight.w600,
                    color: AppTheme.navyText,
                  ),
                ),
              ),
            ],
          ),
          actions: [
            OutlinedButton.icon(
              key: const Key('vault_copy_password_button'),
              icon: const Icon(Icons.copy, size: 16),
              label: Text(messages.getMessage('common.copy')),
              onPressed: () async {
                await _clipboardService.copySensitiveText(selected.password);
                if (!mounted) {
                  return;
                }
                ScaffoldMessenger.of(context).showSnackBar(
                  SnackBar(
                    content: Text(
                      messages.getMessage('common.copied_auto_clear'),
                    ),
                    duration: const Duration(seconds: 3),
                  ),
                );
              },
            ),
            ElevatedButton(
              onPressed: () => Navigator.of(dialogContext).pop(),
              child: Text(messages.getMessage('common.close')),
            ),
          ],
        );
      },
    );
  }

  Future<void> _handleDeleteCredential() async {
    final Credential? selected = _selectedCredential;
    if (selected == null) {
      return;
    }

    final MessageProvider messages = widget.messageProvider;

    final bool? confirmed = await showDialog<bool>(
      context: context,
      builder: (BuildContext dialogContext) {
        return AlertDialog(
          title: Text(
            messages.getMessage('vault.delete_confirmation_title'),
            style: const TextStyle(
              fontSize: 18,
              fontWeight: FontWeight.bold,
              color: AppTheme.navyText,
            ),
          ),
          content: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                messages.getMessage('vault.delete_confirmation_header'),
                style: const TextStyle(
                  fontWeight: FontWeight.w600,
                  color: AppTheme.navyText,
                ),
              ),
              const SizedBox(height: 8),
              Text(
                messages.getMessage('vault.delete_confirmation_content'),
                style: const TextStyle(color: AppTheme.secondaryText),
              ),
            ],
          ),
          actions: [
            OutlinedButton(
              onPressed: () => Navigator.of(dialogContext).pop(false),
              child: Text(messages.getMessage('common.cancel')),
            ),
            ElevatedButton(
              style: ElevatedButton.styleFrom(
                backgroundColor: AppTheme.dangerRed,
                foregroundColor: Colors.white,
              ),
              onPressed: () => Navigator.of(dialogContext).pop(true),
              child: Text(messages.getMessage('common.ok')),
            ),
          ],
        );
      },
    );

    if (confirmed != true) {
      return;
    }

    try {
      await widget.vaultScope.deleteCredential.execute(selected.id);
      await _loadCredentials();

      if (!mounted) {
        return;
      }

      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(messages.getMessage('vault.delete_success')),
          backgroundColor: AppTheme.successGreen,
        ),
      );
    } catch (_) {
      if (!mounted) {
        return;
      }

      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(messages.getMessage('vault.delete_error')),
          backgroundColor: AppTheme.dangerRed,
        ),
      );
    }
  }

  void _lockSessionAndCleanup() {
    _inactivityMonitor.stop();
    unawaited(_clipboardService.clearIfUnchanged());
    widget.vaultScope.vaultSession.lock();
  }

  void _lockAndReturnToMainMenu() {
    _lockSessionAndCleanup();
    Navigator.of(context).pop();
  }

  @override
  Widget build(BuildContext context) {
    return PopScope(
      onPopInvokedWithResult: (didPop, _) {
        if (didPop) {
          _lockSessionAndCleanup();
        }
      },
      child: AnimatedBuilder(
        animation: widget.languageManager,
        builder: (context, _) {
          final MessageProvider messages = widget.messageProvider;
          final bool hasSelection = _selectedCredential != null;

          return Scaffold(
            body: Column(
              children: [
                AppScreenHeader(
                  title: messages.getVaultDisplayName(widget.vaultProfile.name),
                  showAccentBar: true,
                ),
                Expanded(
                  child: Padding(
                    padding: const EdgeInsets.all(24),
                    child: Center(
                      child: ConstrainedBox(
                        constraints: const BoxConstraints(maxWidth: 880),
                        child: Container(
                          width: double.infinity,
                          padding: const EdgeInsets.all(22),
                          decoration: BoxDecoration(
                            color: AppTheme.surface,
                            borderRadius: BorderRadius.circular(14),
                            border: Border.all(color: AppTheme.border),
                            boxShadow: [
                              BoxShadow(
                                color:
                                    AppTheme.navyText.withValues(alpha: 0.07),
                                blurRadius: 16,
                                offset: const Offset(0, 4),
                              ),
                            ],
                          ),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(
                                messages.getMessage('vault.credentials_title'),
                                style: const TextStyle(
                                  fontSize: 19,
                                  fontWeight: FontWeight.bold,
                                  color: AppTheme.navyText,
                                ),
                              ),
                              const SizedBox(height: 14),
                              Expanded(
                                child: _buildCredentialsBody(messages),
                              ),
                            ],
                          ),
                        ),
                      ),
                    ),
                  ),
                ),
              ],
            ),
            bottomNavigationBar: Container(
              width: double.infinity,
              padding: const EdgeInsets.symmetric(
                horizontal: 24,
                vertical: 16,
              ),
              decoration: const BoxDecoration(
                color: AppTheme.surface,
                border: Border(
                  top: BorderSide(color: AppTheme.border),
                ),
              ),
              child: SafeArea(
                top: false,
                child: Wrap(
                  alignment: WrapAlignment.center,
                  spacing: 10,
                  runSpacing: 10,
                  children: [
                    ElevatedButton.icon(
                      key: const Key('vault_add_button'),
                      onPressed: _handleAddCredential,
                      icon: const Icon(Icons.add, size: 18),
                      label: Text(messages.getMessage('vault.add_button')),
                    ),
                    OutlinedButton.icon(
                      key: const Key('vault_edit_button'),
                      onPressed: hasSelection ? _handleEditCredential : null,
                      icon: const Icon(Icons.edit_outlined, size: 18),
                      label: Text(messages.getMessage('vault.edit_button')),
                    ),
                    OutlinedButton.icon(
                      key: const Key('vault_view_password_button'),
                      onPressed: hasSelection ? _handleViewPassword : null,
                      icon: const Icon(Icons.visibility_outlined, size: 18),
                      label: Text(
                        messages.getMessage('vault.view_password_button'),
                      ),
                    ),
                    OutlinedButton.icon(
                      key: const Key('vault_delete_button'),
                      style: AppTheme.dangerButtonStyle(),
                      onPressed: hasSelection ? _handleDeleteCredential : null,
                      icon: const Icon(Icons.delete_outline, size: 18),
                      label: Text(messages.getMessage('vault.delete_button')),
                    ),
                    OutlinedButton.icon(
                      key: const Key('vault_back_button'),
                      onPressed: _lockAndReturnToMainMenu,
                      icon: const Icon(Icons.lock_outline, size: 18),
                      label: Text(messages.getMessage('vault.back_button')),
                    ),
                  ],
                ),
              ),
            ),
          );
        },
      ),
    );
  }

  Widget _buildCredentialsBody(MessageProvider messages) {
    if (_isLoading) {
      return const Center(child: CircularProgressIndicator());
    }

    if (_credentials.isEmpty) {
      return Center(
        child: Text(
          messages.getMessage('vault.empty_message'),
          key: const Key('vault_empty_message'),
          style: const TextStyle(
            fontSize: 14,
            color: AppTheme.secondaryText,
          ),
        ),
      );
    }

    return DecoratedBox(
      decoration: BoxDecoration(
        color: AppTheme.surface,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: AppTheme.border),
      ),
      child: ListView.separated(
        padding: const EdgeInsets.all(6),
        itemCount: _credentials.length,
        separatorBuilder: (_, _) => const Divider(
          height: 1,
          color: AppTheme.border,
        ),
        itemBuilder: (context, index) {
          final Credential credential = _credentials[index];
          final bool isSelected = credential.id == _selectedCredentialId;
          final bool hasNotes =
              credential.notes != null && credential.notes!.trim().isNotEmpty;

          final Color titleColor = isSelected
              ? AppTheme.selectedOrangeText
              : AppTheme.navyText;
          final Color subtitleColor = isSelected
              ? AppTheme.selectedOrangeText
              : AppTheme.secondaryText;

          return Material(
            color:
                isSelected ? AppTheme.secondaryBlueFill : Colors.transparent,
            borderRadius: BorderRadius.circular(6),
            child: InkWell(
              borderRadius: BorderRadius.circular(6),
              onTap: () {
                setState(() {
                  _selectedCredentialId = credential.id;
                });
              },
              child: Padding(
                padding: const EdgeInsets.symmetric(
                  horizontal: 14,
                  vertical: 12,
                ),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      credential.service,
                      style: TextStyle(
                        fontSize: 16,
                        fontWeight: FontWeight.bold,
                        color: titleColor,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Text(
                      '${messages.getMessage('vault.username')}: ${credential.username}',
                      style: TextStyle(
                        fontSize: 13,
                        color: subtitleColor,
                      ),
                    ),
                    if (hasNotes) ...[
                      const SizedBox(height: 3),
                      Text(
                        '${messages.getMessage('vault.notes')}: ${credential.notes}',
                        style: TextStyle(
                          fontSize: 12.5,
                          color: subtitleColor,
                        ),
                      ),
                    ],
                  ],
                ),
              ),
            ),
          );
        },
      ),
    );
  }
}
