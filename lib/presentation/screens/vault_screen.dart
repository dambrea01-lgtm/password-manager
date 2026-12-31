import 'dart:async';

import 'package:flutter/gestures.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:password_manager/application/services/vault_scope.dart';
import 'package:password_manager/config/application_dependencies.dart';
import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/domain/entities/vault_image.dart';
import 'package:password_manager/domain/entities/vault_profile.dart';
import 'package:password_manager/infrastructure/security/password_strength_evaluator.dart';
import 'package:password_manager/presentation/localization/language_manager.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/screens/create_credential_screen.dart';
import 'package:password_manager/presentation/screens/edit_credential_screen.dart';
import 'package:password_manager/presentation/screens/edit_vault_screen.dart';
import 'package:password_manager/presentation/security/inactivity_monitor.dart';
import 'package:password_manager/presentation/security/secure_clipboard_service.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';
import 'package:password_manager/presentation/widgets/backup_dialogs.dart';
import 'package:password_manager/presentation/widgets/backup_file_picker.dart';
import 'package:password_manager/presentation/widgets/felink_mascot.dart';
import 'package:password_manager/presentation/widgets/felink_page_route.dart';
import 'package:password_manager/presentation/widgets/image_file_picker.dart';
import 'package:password_manager/presentation/widgets/vault_sections/private_images_section.dart';
import 'package:password_manager/presentation/widgets/vault_sections/steganography_section.dart';
import 'package:password_manager/presentation/widgets/vault_sections/vault_overview_section.dart';

enum _CredentialSortOrder {
  newestFirst,
  serviceAsc,
  serviceDesc,
}

enum _VaultSection {
  overview,
  credentials,
  images,
  stego,
}

/// Modular workspace displayed after unlocking or creating a named Felink vault.
///
/// Opens directly on the **Overview** hub (2-per-row section cards) and
/// provides a clean, fixed feline-cybersecurity footer menu with 4 core vault
/// controls:
/// 1. **Home** (vault sections overview),
/// 2. **Export Vault** (authenticated encrypted `.pmvault.json` backup),
/// 3. **Edit Vault** (rename or rotate master password),
/// 4. **Main Menu** (lock vault and return).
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
    this.backupFilePicker,
    this.imageFilePicker,
  });

  final VaultProfile vaultProfile;
  final VaultScope vaultScope;
  final ApplicationDependencies dependencies;
  final LanguageManager languageManager;
  final MessageProvider messageProvider;
  final Duration inactivityTimeout;
  final SecureClipboardService? clipboardService;
  final BackupFilePicker? backupFilePicker;
  final ImageFilePicker? imageFilePicker;

  @override
  State<VaultScreen> createState() => _VaultScreenState();
}

class _VaultScreenState extends State<VaultScreen> {
  final TextEditingController _searchController = TextEditingController();

  late VaultProfile _vaultProfile;
  _VaultSection _activeSection = _VaultSection.overview;
  List<Credential> _credentials = const <Credential>[];
  int _imagesCount = 0;
  String? _selectedCredentialId;
  bool _isLoading = true;
  bool _allowPop = false;
  bool _isExitDialogOpen = false;
  String _searchQuery = '';
  _CredentialSortOrder _sortOrder = _CredentialSortOrder.newestFirst;

  Uint8List? _pendingStegoCoverBytes;
  String? _pendingStegoCoverName;

  late final InactivityMonitor _inactivityMonitor;
  late final SecureClipboardService _clipboardService;
  late final bool _ownsClipboardService;
  late final ImageFilePicker _imageFilePicker;

  @override
  void initState() {
    super.initState();
    _vaultProfile = widget.vaultProfile;
    _ownsClipboardService = widget.clipboardService == null;
    _clipboardService = widget.clipboardService ?? SecureClipboardService();
    _imageFilePicker =
        widget.imageFilePicker ?? const FileSelectorImageFilePicker();
    _inactivityMonitor = InactivityMonitor(
      timeout: widget.inactivityTimeout,
      onTimeout: _handleInactivityTimeout,
    )..start();

    GestureBinding.instance.pointerRouter.addGlobalRoute(_handlePointerEvent);
    HardwareKeyboard.instance.addHandler(_handleKeyEvent);

    _loadCredentials();
    _loadImagesCount();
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
    _clearPendingStegoCover();
    _searchController.dispose();
    super.dispose();
  }

  void _clearPendingStegoCover() {
    final Uint8List? bytes = _pendingStegoCoverBytes;
    if (bytes != null) {
      bytes.fillRange(0, bytes.length, 0);
    }
    _pendingStegoCoverBytes = null;
    _pendingStegoCoverName = null;
  }

  void _handlePointerEvent(PointerEvent event) {
    _inactivityMonitor.reset();
  }

  bool _handleKeyEvent(KeyEvent event) {
    _inactivityMonitor.reset();
    return false;
  }

  void _handleInactivityTimeout() {
    _allowPop = true;
    _inactivityMonitor.stop();
    unawaited(_clipboardService.clearIfUnchanged());
    _clearPendingStegoCover();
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

  List<Credential> get _visibleCredentials {
    final String query = _searchQuery.trim().toLowerCase();

    final List<Credential> filtered = query.isEmpty
        ? List<Credential>.from(_credentials)
        : _credentials.where((Credential credential) {
            final bool matchesService =
                credential.service.toLowerCase().contains(query);
            final bool matchesUsername =
                credential.username.toLowerCase().contains(query);
            final bool matchesNotes =
                (credential.notes ?? '').toLowerCase().contains(query);
            return matchesService || matchesUsername || matchesNotes;
          }).toList();

    switch (_sortOrder) {
      case _CredentialSortOrder.newestFirst:
        filtered.sort((a, b) => b.createdAt.compareTo(a.createdAt));
      case _CredentialSortOrder.serviceAsc:
        filtered.sort(
          (a, b) => a.service.toLowerCase().compareTo(b.service.toLowerCase()),
        );
      case _CredentialSortOrder.serviceDesc:
        filtered.sort(
          (a, b) => b.service.toLowerCase().compareTo(a.service.toLowerCase()),
        );
    }

    return filtered;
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

  Future<void> _loadImagesCount() async {
    if (!widget.vaultScope.vaultSession.isUnlocked) return;
    try {
      final List<VaultImage> images =
          await widget.vaultScope.findAllVaultImages.execute();
      if (mounted) {
        setState(() {
          _imagesCount = images.length;
        });
      }
    } catch (_) {
      // Ignore count failure; image gallery handles its own errors.
    }
  }

  Future<void> _loadCredentials() async {
    if (!widget.vaultScope.vaultSession.isUnlocked) {
      if (!mounted) {
        return;
      }
      setState(() {
        _credentials = const <Credential>[];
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
        _credentials = const <Credential>[];
        _selectedCredentialId = null;
        _isLoading = false;
      });
    }
  }

  Future<void> _handleAddCredential() async {
    final bool? created = await Navigator.of(context).push<bool>(
      FelinkPageRoute<bool>(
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

  Future<void> _handleEditCredential([Credential? target]) async {
    final Credential? selected = target ?? _selectedCredential;
    if (selected == null) {
      return;
    }

    final bool? updated = await Navigator.of(context).push<bool>(
      FelinkPageRoute<bool>(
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

  Future<void> _handleQuickCopyUsername(Credential credential) async {
    await Clipboard.setData(ClipboardData(text: credential.username));
    if (!mounted) {
      return;
    }
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(widget.messageProvider.getMessage('vault.username_copied')),
        duration: const Duration(seconds: 2),
      ),
    );
  }

  Future<void> _handleQuickCopyPassword(Credential credential) async {
    await _clipboardService.copySensitiveText(credential.password);
    if (!mounted) {
      return;
    }
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(
          widget.messageProvider.getMessage('common.copied_auto_clear'),
        ),
        duration: const Duration(seconds: 3),
      ),
    );
  }

  Future<void> _handleViewPassword([Credential? target]) async {
    final Credential? selected = target ?? _selectedCredential;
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
              onPressed: () => _handleQuickCopyPassword(selected),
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

  Future<void> _handleDeleteCredential([Credential? target]) async {
    final Credential? selected = target ?? _selectedCredential;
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

  Future<void> _handleEditVault() async {
    final bool? updated = await Navigator.of(context).push<bool>(
      FelinkPageRoute<bool>(
        builder: (_) => EditVaultScreen(
          vaultProfile: _vaultProfile,
          dependencies: widget.dependencies,
          languageManager: widget.languageManager,
          messageProvider: widget.messageProvider,
        ),
      ),
    );

    if (updated == true && mounted) {
      final List<VaultProfile> vaults =
          await widget.dependencies.vaultManagerService.listVaults();
      for (final VaultProfile v in vaults) {
        if (v.id == _vaultProfile.id) {
          if (mounted) {
            setState(() => _vaultProfile = v);
          }
          break;
        }
      }
    }
  }

  void _lockSessionAndCleanup() {
    _inactivityMonitor.stop();
    unawaited(_clipboardService.clearIfUnchanged());
    _clearPendingStegoCover();
    widget.vaultScope.vaultSession.lock();
  }

  Future<void> _handleExportBackup() async {
    final MessageProvider messages = widget.messageProvider;
    final String? savedPath = await showExportBackupDialog(
      context: context,
      vaultProfile: _vaultProfile,
      dependencies: widget.dependencies,
      messageProvider: messages,
      filePicker: widget.backupFilePicker,
      requireMasterPassword: false,
    );

    if (savedPath != null && mounted) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            messages
                .getMessage('backup.export_success')
                .replaceAll('{path}', savedPath),
          ),
          backgroundColor: AppTheme.successGreen,
        ),
      );
    }
  }

  /// Prompts the user to confirm exiting the unlocked vault before locking
  /// the cryptographic session and returning to the main menu.
  Future<void> _confirmAndReturnToMainMenu() async {
    if (_isExitDialogOpen || !mounted) {
      return;
    }
    _isExitDialogOpen = true;
    final MessageProvider messages = widget.messageProvider;

    try {
      final bool? confirmed = await showDialog<bool>(
        context: context,
        builder: (BuildContext dialogContext) {
          return AlertDialog(
            title: Row(
              children: [
                Container(
                  padding: const EdgeInsets.all(8),
                  decoration: BoxDecoration(
                    color: AppTheme.secondaryBlueFill,
                    borderRadius: BorderRadius.circular(10),
                  ),
                  child: const Icon(
                    Icons.lock_outline_rounded,
                    color: AppTheme.primaryBlue,
                    size: 20,
                  ),
                ),
                const SizedBox(width: 10),
                Expanded(
                  child: Text(
                    messages.getMessage('vault.exit_confirm_title'),
                    style: const TextStyle(
                      fontSize: 18,
                      fontWeight: FontWeight.w800,
                      color: AppTheme.navyText,
                    ),
                  ),
                ),
              ],
            ),
            content: Text(
              messages.getMessage('vault.exit_confirm_message'),
              style: const TextStyle(
                fontSize: 14,
                color: AppTheme.secondaryText,
                height: 1.45,
              ),
            ),
            actions: [
              OutlinedButton(
                key: const Key('vault_exit_confirm_no'),
                onPressed: () => Navigator.of(dialogContext).pop(false),
                child: Text(messages.getMessage('vault.exit_confirm_no')),
              ),
              ElevatedButton(
                key: const Key('vault_exit_confirm_yes'),
                onPressed: () => Navigator.of(dialogContext).pop(true),
                child: Text(messages.getMessage('vault.exit_confirm_yes')),
              ),
            ],
          );
        },
      );

      if (confirmed == true && mounted) {
        setState(() {
          _allowPop = true;
        });
        _lockSessionAndCleanup();
        Navigator.of(context).pop();
      }
    } finally {
      _isExitDialogOpen = false;
    }
  }

  String _formatCount(MessageProvider messages, int shown, int total) {
    if (_searchQuery.trim().isNotEmpty) {
      return messages
          .getMessage('vault.count_filtered')
          .replaceAll('{shown}', '$shown')
          .replaceAll('{total}', '$total');
    }
    if (total == 1) {
      return messages.getMessage('vault.count_single');
    }
    return messages
        .getMessage('vault.count_plural')
        .replaceAll('{count}', '$total');
  }

  void _selectSection(_VaultSection section) {
    setState(() {
      _activeSection = section;
    });
  }

  String _sectionTitleKey(_VaultSection section) {
    switch (section) {
      case _VaultSection.overview:
        return 'sections.overview';
      case _VaultSection.credentials:
        return 'sections.credentials';
      case _VaultSection.images:
        return 'sections.images';
      case _VaultSection.stego:
        return 'sections.stego';
    }
  }

  @override
  Widget build(BuildContext context) {
    return PopScope(
      canPop: _allowPop,
      onPopInvokedWithResult: (didPop, _) {
        if (didPop) {
          _lockSessionAndCleanup();
        } else {
          unawaited(_confirmAndReturnToMainMenu());
        }
      },
      child: AnimatedBuilder(
        animation: widget.languageManager,
        builder: (context, _) {
          final MessageProvider messages = widget.messageProvider;
          final String vaultDisplayName =
              messages.getVaultDisplayName(_vaultProfile.name);

          return Scaffold(
            body: Column(
              children: [
                _buildMinimalTopBar(messages, vaultDisplayName),
                Expanded(
                  child: AnimatedSwitcher(
                    duration: const Duration(milliseconds: 220),
                    switchInCurve: Curves.easeOutCubic,
                    switchOutCurve: Curves.easeInCubic,
                    child: KeyedSubtree(
                      key: ValueKey<_VaultSection>(_activeSection),
                      child: _buildActiveSectionBody(messages),
                    ),
                  ),
                ),
              ],
            ),
            bottomNavigationBar: _buildFelinkFooterBar(messages),
          );
        },
      ),
    );
  }

  /// Ultra-clean single-line top bar without hamburger menu or duplicate
  /// vault names/drawings.
  Widget _buildMinimalTopBar(
    MessageProvider messages,
    String vaultDisplayName,
  ) {
    final bool inOverview = _activeSection == _VaultSection.overview;

    return Container(
      width: double.infinity,
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
      decoration: const BoxDecoration(
        color: AppTheme.surface,
        border: Border(
          bottom: BorderSide(color: AppTheme.border),
        ),
      ),
      child: SafeArea(
        bottom: false,
        child: Row(
          children: [
            if (inOverview) ...[
              Container(
                padding: const EdgeInsets.all(7),
                decoration: BoxDecoration(
                  gradient: const LinearGradient(
                    colors: [AppTheme.primaryBlue, Color(0xFF1D4ED8)],
                  ),
                  borderRadius: BorderRadius.circular(10),
                ),
                child: const Icon(
                  Icons.pets_rounded,
                  color: Colors.white,
                  size: 16,
                ),
              ),
              const SizedBox(width: 10),
              Expanded(
                child: Text(
                  vaultDisplayName,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: const TextStyle(
                    fontSize: 18,
                    fontWeight: FontWeight.w800,
                    color: AppTheme.navyText,
                  ),
                ),
              ),
            ] else ...[
              TextButton.icon(
                key: const Key('vault_back_to_overview_button'),
                onPressed: () => _selectSection(_VaultSection.overview),
                style: TextButton.styleFrom(
                  foregroundColor: AppTheme.primaryBlue,
                  padding: const EdgeInsets.symmetric(
                    horizontal: 10,
                    vertical: 6,
                  ),
                ),
                icon: const Icon(Icons.arrow_back_rounded, size: 18),
                label: Text(messages.getMessage('sections.back_to_overview')),
              ),
              const SizedBox(width: 4),
              Expanded(
                child: Text(
                  messages.getMessage(_sectionTitleKey(_activeSection)),
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: const TextStyle(
                    fontSize: 17.5,
                    fontWeight: FontWeight.w800,
                    color: AppTheme.navyText,
                  ),
                ),
              ),
            ],
          ],
        ),
      ),
    );
  }

  /// Fixed feline-cybersecurity bottom footer bar with the 4 core vault
  /// actions: Home (Overview), Export Vault, Edit Vault, and Main Menu (Lock).
  Widget _buildFelinkFooterBar(MessageProvider messages) {
    final bool inOverview = _activeSection == _VaultSection.overview;

    return Container(
      decoration: BoxDecoration(
        color: AppTheme.surface,
        border: const Border(
          top: BorderSide(color: AppTheme.border),
        ),
        boxShadow: [
          BoxShadow(
            color: AppTheme.navyText.withValues(alpha: 0.06),
            blurRadius: 14,
            offset: const Offset(0, -3),
          ),
        ],
      ),
      child: SafeArea(
        top: false,
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 8),
          child: Center(
            heightFactor: 1.0,
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 680),
              child: Row(
                children: [
                  Expanded(
                    child: _footerItem(
                      itemKey: const Key('footer_home_button'),
                      icon: Icons.pets_rounded,
                      label: messages.getMessage('footer.home'),
                      active: inOverview,
                      onTap: () => _selectSection(_VaultSection.overview),
                    ),
                  ),
                  Expanded(
                    child: _footerItem(
                      itemKey: const Key('vault_export_backup_button'),
                      icon: Icons.shield_outlined,
                      secondaryBadge: Icons.arrow_upward_rounded,
                      label: messages.getMessage('footer.export'),
                      active: false,
                      onTap: _handleExportBackup,
                    ),
                  ),
                  Expanded(
                    child: _footerItem(
                      itemKey: const Key('footer_edit_vault_button'),
                      icon: Icons.tune_rounded,
                      label: messages.getMessage('footer.edit'),
                      active: false,
                      onTap: _handleEditVault,
                    ),
                  ),
                  Expanded(
                    child: _footerItem(
                      itemKey: const Key('vault_back_button'),
                      icon: Icons.lock_outline_rounded,
                      label: messages.getMessage('footer.exit'),
                      active: false,
                      accentDanger: false,
                      onTap: _confirmAndReturnToMainMenu,
                    ),
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }

  Widget _footerItem({
    required Key itemKey,
    required IconData icon,
    IconData? secondaryBadge,
    required String label,
    required bool active,
    bool accentDanger = false,
    required VoidCallback onTap,
  }) {
    final Color fg = active
        ? AppTheme.selectedOrangeText
        : accentDanger
            ? AppTheme.dangerRed
            : AppTheme.navyText;
    final Color iconColor = active
        ? AppTheme.accentOrange
        : accentDanger
            ? AppTheme.dangerRed
            : AppTheme.primaryBlue;

    return Material(
      color: active ? AppTheme.accentOrangeSoft : Colors.transparent,
      borderRadius: BorderRadius.circular(12),
      child: InkWell(
        key: itemKey,
        borderRadius: BorderRadius.circular(12),
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 7),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Stack(
                clipBehavior: Clip.none,
                children: [
                  Icon(icon, size: 22, color: iconColor),
                  if (secondaryBadge != null)
                    Positioned(
                      right: -5,
                      bottom: -2,
                      child: Container(
                        padding: const EdgeInsets.all(1.5),
                        decoration: const BoxDecoration(
                          color: AppTheme.accentOrange,
                          shape: BoxShape.circle,
                        ),
                        child: Icon(
                          secondaryBadge,
                          size: 9,
                          color: Colors.white,
                        ),
                      ),
                    ),
                ],
              ),
              const SizedBox(height: 3),
              Text(
                label,
                maxLines: 2,
                softWrap: true,
                textAlign: TextAlign.center,
                style: TextStyle(
                  fontSize: 11,
                  height: 1.15,
                  fontWeight: active ? FontWeight.w800 : FontWeight.w600,
                  color: fg,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildActiveSectionBody(MessageProvider messages) {
    switch (_activeSection) {
      case _VaultSection.overview:
        return VaultOverviewSection(
          credentialsCount: _credentials.length,
          imagesCount: _imagesCount,
          messageProvider: messages,
          onOpenCredentials: () => _selectSection(_VaultSection.credentials),
          onOpenImages: () => _selectSection(_VaultSection.images),
          onOpenSteganography: () => _selectSection(_VaultSection.stego),
        );
      case _VaultSection.credentials:
        return _buildCredentialsSection(messages);
      case _VaultSection.images:
        return PrivateImagesSection(
          vaultScope: widget.vaultScope,
          encryptedFileCodec: widget.dependencies.encryptedFileCodec,
          messageProvider: messages,
          imageFilePicker: _imageFilePicker,
          defaultExportDirectory: widget
              .dependencies.vaultManagerService.defaultBackupDirectoryPath,
          onImagesChanged: (int count) {
            if (mounted) {
              setState(() {
                _imagesCount = count;
              });
            }
          },
          onSendToSteganography: (VaultImage image, Uint8List decryptedBytes) {
            _clearPendingStegoCover();
            setState(() {
              _pendingStegoCoverBytes = decryptedBytes;
              _pendingStegoCoverName = image.originalFileName;
              _activeSection = _VaultSection.stego;
            });
          },
        );
      case _VaultSection.stego:
        return SteganographySection(
          vaultScope: widget.vaultScope,
          steganographyService: widget.dependencies.steganographyService,
          encryptedFileCodec: widget.dependencies.encryptedFileCodec,
          masterPasswordService: widget.dependencies.masterPasswordService,
          messageProvider: messages,
          imageFilePicker: _imageFilePicker,
          clipboardService: _clipboardService,
          defaultExportDirectory: widget
              .dependencies.vaultManagerService.defaultBackupDirectoryPath,
          initialCoverBytes: _pendingStegoCoverBytes,
          initialCoverName: _pendingStegoCoverName,
          onVaultImagesChanged: _loadImagesCount,
        );
    }
  }

  Widget _buildCredentialsSection(MessageProvider messages) {
    final List<Credential> visibleCredentials = _visibleCredentials;
    final bool hasSelection = _selectedCredential != null;

    return Padding(
      padding: const EdgeInsets.all(16),
      child: Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 920),
          child: Container(
            width: double.infinity,
            padding: const EdgeInsets.all(18),
            decoration: BoxDecoration(
              color: AppTheme.surface,
              borderRadius: BorderRadius.circular(18),
              border: Border.all(color: AppTheme.border),
              boxShadow: [
                BoxShadow(
                  color: AppTheme.navyText.withValues(alpha: 0.05),
                  blurRadius: 12,
                  offset: const Offset(0, 4),
                ),
              ],
            ),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                Row(
                  crossAxisAlignment: CrossAxisAlignment.center,
                  children: [
                    FelinkMascot(
                      pose: FelinkMascotPose.credentials,
                      size: 56,
                      showBackdrop: false,
                      tooltip: messages.getMessage('sections.mascot_tooltip'),
                    ),
                    const SizedBox(width: 12),
                    Expanded(
                      child: Wrap(
                        crossAxisAlignment: WrapCrossAlignment.center,
                        spacing: 10,
                        runSpacing: 6,
                        children: [
                          Text(
                            messages.getMessage('vault.credentials_title'),
                            style: const TextStyle(
                              fontSize: 18,
                              fontWeight: FontWeight.w800,
                              color: AppTheme.navyText,
                            ),
                          ),
                          if (!_isLoading && _credentials.isNotEmpty)
                            Container(
                              padding: const EdgeInsets.symmetric(
                                horizontal: 10,
                                vertical: 3,
                              ),
                              decoration: BoxDecoration(
                                color: AppTheme.secondaryBlueFill,
                                borderRadius: BorderRadius.circular(12),
                              ),
                              child: Text(
                                _formatCount(
                                  messages,
                                  visibleCredentials.length,
                                  _credentials.length,
                                ),
                                key: const Key('vault_credentials_count'),
                                style: const TextStyle(
                                  fontSize: 12,
                                  fontWeight: FontWeight.w700,
                                  color: AppTheme.primaryBlue,
                                ),
                              ),
                            ),
                        ],
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 12),
                // Action toolbar for Credentials
                Wrap(
                  spacing: 8,
                  runSpacing: 8,
                  children: [
                    ElevatedButton.icon(
                      key: const Key('vault_add_button'),
                      onPressed: _handleAddCredential,
                      icon: const Icon(Icons.add_rounded, size: 18),
                      label: Text(messages.getMessage('vault.add_button')),
                    ),
                    OutlinedButton.icon(
                      key: const Key('vault_edit_button'),
                      onPressed: hasSelection ? _handleEditCredential : null,
                      icon: const Icon(Icons.edit_outlined, size: 17),
                      label: Text(messages.getMessage('vault.edit_button')),
                    ),
                    OutlinedButton.icon(
                      key: const Key('vault_view_password_button'),
                      onPressed: hasSelection ? _handleViewPassword : null,
                      icon: const Icon(Icons.visibility_outlined, size: 17),
                      label: Text(
                        messages.getMessage('vault.view_password_button'),
                      ),
                    ),
                    OutlinedButton.icon(
                      key: const Key('vault_delete_button'),
                      style: AppTheme.dangerButtonStyle(),
                      onPressed: hasSelection ? _handleDeleteCredential : null,
                      icon: const Icon(Icons.delete_outline, size: 17),
                      label: Text(messages.getMessage('vault.delete_button')),
                    ),
                  ],
                ),
                if (!_isLoading && _credentials.isNotEmpty) ...[
                  const SizedBox(height: 10),
                  _buildPasswordHealthBanner(messages),
                  const SizedBox(height: 10),
                  LayoutBuilder(
                    builder: (context, constraints) {
                      final bool showSort = _credentials.length > 1;
                      final bool sideBySide =
                          showSort && constraints.maxWidth >= 500;

                      final Widget searchField = TextField(
                        key: const Key('vault_search_field'),
                        controller: _searchController,
                        decoration: InputDecoration(
                          hintText: messages.getMessage('vault.search_hint'),
                          prefixIcon: const Icon(
                            Icons.search,
                            color: AppTheme.secondaryText,
                            size: 20,
                          ),
                          suffixIcon: _searchQuery.isEmpty
                              ? null
                              : IconButton(
                                  key: const Key('vault_search_clear_button'),
                                  icon: const Icon(Icons.clear, size: 18),
                                  onPressed: () {
                                    _searchController.clear();
                                    setState(() {
                                      _searchQuery = '';
                                    });
                                  },
                                ),
                          isDense: true,
                        ),
                        onChanged: (String value) {
                          setState(() {
                            _searchQuery = value;
                          });
                        },
                      );

                      if (!showSort) return searchField;
                      if (sideBySide) {
                        return Row(
                          children: [
                            Expanded(child: searchField),
                            const SizedBox(width: 10),
                            _buildSortSelector(messages),
                          ],
                        );
                      }
                      return Column(
                        crossAxisAlignment: CrossAxisAlignment.stretch,
                        children: [
                          searchField,
                          const SizedBox(height: 8),
                          Align(
                            alignment: Alignment.centerRight,
                            child: _buildSortSelector(messages),
                          ),
                        ],
                      );
                    },
                  ),
                ],
                const SizedBox(height: 14),
                Expanded(
                  child: _buildCredentialsBody(
                    messages,
                    visibleCredentials,
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildSortSelector(MessageProvider messages) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10),
      decoration: BoxDecoration(
        color: AppTheme.background,
        borderRadius: BorderRadius.circular(10),
        border: Border.all(color: AppTheme.border),
      ),
      child: DropdownButtonHideUnderline(
        child: DropdownButton<_CredentialSortOrder>(
          key: const Key('vault_sort_dropdown'),
          isDense: true,
          value: _sortOrder,
          style: const TextStyle(
            fontSize: 12.5,
            color: AppTheme.navyText,
            fontWeight: FontWeight.w600,
          ),
          items: [
            DropdownMenuItem(
              value: _CredentialSortOrder.newestFirst,
              child: Text(messages.getMessage('vault.sort_newest')),
            ),
            DropdownMenuItem(
              value: _CredentialSortOrder.serviceAsc,
              child: Text(messages.getMessage('vault.sort_az')),
            ),
            DropdownMenuItem(
              value: _CredentialSortOrder.serviceDesc,
              child: Text(messages.getMessage('vault.sort_za')),
            ),
          ],
          onChanged: (_CredentialSortOrder? selected) {
            if (selected != null) {
              setState(() {
                _sortOrder = selected;
              });
            }
          },
        ),
      ),
    );
  }

  /// Modern, elevated card list for stored credentials with service initial
  /// badge, username pill, masked password preview, and quick-copy actions.
  Widget _buildCredentialsBody(
    MessageProvider messages,
    List<Credential> visibleCredentials,
  ) {
    if (_isLoading) {
      return const Center(child: CircularProgressIndicator());
    }

    if (_credentials.isEmpty) {
      return Center(
        child: SingleChildScrollView(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              const FelinkMascot(
                pose: FelinkMascotPose.sleep,
                size: 98,
              ),
              const SizedBox(height: 10),
              Text(
                messages.getMessage('vault.empty_message'),
                key: const Key('vault_empty_message'),
                textAlign: TextAlign.center,
                style: const TextStyle(
                  fontSize: 14,
                  color: AppTheme.secondaryText,
                ),
              ),
            ],
          ),
        ),
      );
    }

    if (visibleCredentials.isEmpty) {
      return Center(
        child: Text(
          messages.getMessage('vault.no_matches'),
          key: const Key('vault_no_matches_message'),
          style: const TextStyle(
            fontSize: 14,
            color: AppTheme.secondaryText,
          ),
        ),
      );
    }

    // Compute password reuse frequencies in memory without storing any extra
    // plaintext metadata on disk.
    final Map<String, int> passwordCounts = <String, int>{};
    for (final Credential item in _credentials) {
      passwordCounts[item.password] = (passwordCounts[item.password] ?? 0) + 1;
    }

    return ListView.separated(
      padding: const EdgeInsets.symmetric(vertical: 2),
      itemCount: visibleCredentials.length,
      separatorBuilder: (_, _) => const SizedBox(height: 10),
      itemBuilder: (context, index) {
        final Credential credential = visibleCredentials[index];
        final bool isSelected = credential.id == _selectedCredentialId;
        final bool hasNotes =
            credential.notes != null && credential.notes!.trim().isNotEmpty;
        final String initial = credential.service.trim().isNotEmpty
            ? credential.service.trim()[0].toUpperCase()
            : '?';
        final PasswordStrength strength =
            PasswordStrengthEvaluator.evaluate(credential.password);
        final bool isReused = (passwordCounts[credential.password] ?? 0) > 1;

        return AnimatedContainer(
          duration: const Duration(milliseconds: 160),
          decoration: BoxDecoration(
            color: isSelected ? AppTheme.accentOrangeSoft : AppTheme.background,
            borderRadius: BorderRadius.circular(14),
            border: Border.all(
              color: isSelected ? AppTheme.accentOrange : AppTheme.border,
              width: isSelected ? 1.5 : 1.0,
            ),
            boxShadow: [
              BoxShadow(
                color: (isSelected ? AppTheme.accentOrange : AppTheme.navyText)
                    .withValues(alpha: isSelected ? 0.10 : 0.03),
                blurRadius: isSelected ? 12 : 6,
                offset: const Offset(0, 2),
              ),
            ],
          ),
          child: Material(
            color: Colors.transparent,
            borderRadius: BorderRadius.circular(14),
            child: InkWell(
              borderRadius: BorderRadius.circular(14),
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
                child: Row(
                  crossAxisAlignment: CrossAxisAlignment.center,
                  children: [
                    // Service initial emblem
                    Container(
                      width: 44,
                      height: 44,
                      decoration: BoxDecoration(
                        gradient: LinearGradient(
                          colors: isSelected
                              ? const [
                                  AppTheme.accentOrange,
                                  Color(0xFFEA580C),
                                ]
                              : const [
                                  AppTheme.primaryBlue,
                                  Color(0xFF1D4ED8),
                                ],
                          begin: Alignment.topLeft,
                          end: Alignment.bottomRight,
                        ),
                        borderRadius: BorderRadius.circular(12),
                      ),
                      child: Center(
                        child: Text(
                          initial,
                          style: const TextStyle(
                            fontSize: 18,
                            fontWeight: FontWeight.w800,
                            color: Colors.white,
                          ),
                        ),
                      ),
                    ),
                    const SizedBox(width: 14),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            credential.service,
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                            style: TextStyle(
                              fontSize: 15.5,
                              fontWeight: FontWeight.w800,
                              color: isSelected
                                  ? AppTheme.selectedOrangeText
                                  : AppTheme.navyText,
                            ),
                          ),
                          const SizedBox(height: 4),
                          Wrap(
                            crossAxisAlignment: WrapCrossAlignment.center,
                            spacing: 6,
                            runSpacing: 4,
                            children: [
                              Container(
                                padding: const EdgeInsets.symmetric(
                                  horizontal: 8,
                                  vertical: 2.5,
                                ),
                                decoration: BoxDecoration(
                                  color: AppTheme.surface,
                                  borderRadius: BorderRadius.circular(8),
                                  border: Border.all(color: AppTheme.border),
                                ),
                                child: Row(
                                  mainAxisSize: MainAxisSize.min,
                                  children: [
                                    const Icon(
                                      Icons.person_outline,
                                      size: 13,
                                      color: AppTheme.primaryBlue,
                                    ),
                                    const SizedBox(width: 4),
                                    ConstrainedBox(
                                      constraints:
                                          const BoxConstraints(maxWidth: 180),
                                      child: Text(
                                        credential.username,
                                        maxLines: 1,
                                        overflow: TextOverflow.ellipsis,
                                        style: const TextStyle(
                                          fontSize: 12.5,
                                          fontWeight: FontWeight.w600,
                                          color: AppTheme.navyText,
                                        ),
                                      ),
                                    ),
                                  ],
                                ),
                              ),
                              _buildStrengthChip(
                                messages: messages,
                                strength: strength,
                                credentialId: credential.id,
                              ),
                              if (isReused)
                                Container(
                                  key: Key('reused_badge_${credential.id}'),
                                  padding: const EdgeInsets.symmetric(
                                    horizontal: 7,
                                    vertical: 2.5,
                                  ),
                                  decoration: BoxDecoration(
                                    color: AppTheme.dangerLightFill,
                                    borderRadius: BorderRadius.circular(8),
                                    border: Border.all(
                                      color: AppTheme.dangerBorder,
                                    ),
                                  ),
                                  child: Row(
                                    mainAxisSize: MainAxisSize.min,
                                    children: [
                                      const Icon(
                                        Icons.warning_amber_rounded,
                                        size: 12,
                                        color: AppTheme.dangerRed,
                                      ),
                                      const SizedBox(width: 3),
                                      Text(
                                        messages
                                            .getMessage('vault.reused_badge'),
                                        style: const TextStyle(
                                          fontSize: 11,
                                          fontWeight: FontWeight.w700,
                                          color: AppTheme.dangerRed,
                                        ),
                                      ),
                                    ],
                                  ),
                                ),
                            ],
                          ),
                          if (hasNotes) ...[
                            const SizedBox(height: 5),
                            Text(
                              credential.notes!,
                              maxLines: 2,
                              overflow: TextOverflow.ellipsis,
                              style: TextStyle(
                                fontSize: 12,
                                color: isSelected
                                    ? AppTheme.selectedOrangeText
                                        .withValues(alpha: 0.85)
                                    : AppTheme.secondaryText,
                              ),
                            ),
                          ],
                        ],
                      ),
                    ),
                    const SizedBox(width: 6),
                    // Quick-action icon pills (View, Copy Username, Copy Password)
                    _credentialActionPill(
                      buttonKey: Key('quick_view_password_${credential.id}'),
                      tooltip:
                          messages.getMessage('vault.view_password_tooltip'),
                      icon: Icons.visibility_outlined,
                      color: AppTheme.navyText,
                      onPressed: () => _handleViewPassword(credential),
                    ),
                    const SizedBox(width: 5),
                    _credentialActionPill(
                      buttonKey: Key('quick_copy_username_${credential.id}'),
                      tooltip:
                          messages.getMessage('vault.copy_username_tooltip'),
                      icon: Icons.person_outline,
                      color: AppTheme.secondaryText,
                      onPressed: () => _handleQuickCopyUsername(credential),
                    ),
                    const SizedBox(width: 5),
                    _credentialActionPill(
                      buttonKey: Key('quick_copy_password_${credential.id}'),
                      tooltip:
                          messages.getMessage('vault.copy_password_tooltip'),
                      icon: Icons.key_rounded,
                      color: isSelected
                          ? AppTheme.accentOrange
                          : AppTheme.primaryBlue,
                      onPressed: () => _handleQuickCopyPassword(credential),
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

  /// Displays an in-memory password health summary highlighting weak or reused
  /// passwords without persisting or exposing any secret values.
  Widget _buildPasswordHealthBanner(MessageProvider messages) {
    final Map<String, int> counts = <String, int>{};
    int weakCount = 0;

    for (final Credential item in _credentials) {
      counts[item.password] = (counts[item.password] ?? 0) + 1;
      if (PasswordStrengthEvaluator.evaluate(item.password) ==
          PasswordStrength.weak) {
        weakCount++;
      }
    }

    int reusedCount = 0;
    for (final Credential item in _credentials) {
      if ((counts[item.password] ?? 0) > 1) {
        reusedCount++;
      }
    }

    final bool hasIssues = weakCount > 0 || reusedCount > 0;
    final List<String> issueParts = <String>[
      if (reusedCount > 0)
        messages
            .getMessage('vault.health_warning_reused')
            .replaceAll('{count}', '$reusedCount'),
      if (weakCount > 0)
        messages
            .getMessage('vault.health_warning_weak')
            .replaceAll('{count}', '$weakCount'),
    ];

    final Color fg = hasIssues ? AppTheme.selectedOrangeText : AppTheme.successGreen;
    final Color bg =
        hasIssues ? AppTheme.accentOrangeSoft : const Color(0xFFECFDF5);
    final Color border =
        hasIssues ? AppTheme.accentOrangeBorder : const Color(0xFFA7F3D0);

    return Container(
      key: const Key('vault_password_health_banner'),
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
      decoration: BoxDecoration(
        color: bg,
        borderRadius: BorderRadius.circular(11),
        border: Border.all(color: border),
      ),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.center,
        children: [
          Icon(
            hasIssues
                ? Icons.health_and_safety_outlined
                : Icons.verified_user_rounded,
            size: 18,
            color: fg,
          ),
          const SizedBox(width: 8),
          Expanded(
            child: Text(
              hasIssues
                  ? '${messages.getMessage('vault.health_banner_prefix')} ${issueParts.join(' • ')}'
                  : messages.getMessage('vault.health_all_good'),
              softWrap: true,
              style: TextStyle(
                fontSize: 12.5,
                fontWeight: FontWeight.w700,
                color: fg,
              ),
            ),
          ),
        ],
      ),
    );
  }

  /// Compact colored strength badge rendered inside each credential card.
  Widget _buildStrengthChip({
    required MessageProvider messages,
    required PasswordStrength strength,
    required String credentialId,
  }) {
    final Color fg;
    final Color bg;
    final Color border;
    final String labelKey;

    switch (strength) {
      case PasswordStrength.strong:
        fg = AppTheme.successGreen;
        bg = const Color(0xFFECFDF5);
        border = const Color(0xFFA7F3D0);
        labelKey = 'password_strength.strong';
      case PasswordStrength.medium:
        fg = AppTheme.selectedOrangeText;
        bg = AppTheme.accentOrangeSoft;
        border = AppTheme.accentOrangeBorder;
        labelKey = 'password_strength.medium';
      case PasswordStrength.weak:
        fg = AppTheme.dangerRed;
        bg = AppTheme.dangerLightFill;
        border = AppTheme.dangerBorder;
        labelKey = 'password_strength.weak';
    }

    return Container(
      key: Key('strength_badge_$credentialId'),
      padding: const EdgeInsets.symmetric(horizontal: 7, vertical: 2.5),
      decoration: BoxDecoration(
        color: bg,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: border),
      ),
      child: Text(
        messages.getMessage(labelKey),
        style: TextStyle(
          fontSize: 11,
          fontWeight: FontWeight.w700,
          color: fg,
        ),
      ),
    );
  }

  Widget _credentialActionPill({
    required Key buttonKey,
    required String tooltip,
    required IconData icon,
    required Color color,
    required VoidCallback onPressed,
  }) {
    return Tooltip(
      message: tooltip,
      child: Material(
        color: AppTheme.surface,
        borderRadius: BorderRadius.circular(10),
        child: InkWell(
          key: buttonKey,
          borderRadius: BorderRadius.circular(10),
          onTap: onPressed,
          child: Container(
            padding: const EdgeInsets.all(8),
            decoration: BoxDecoration(
              borderRadius: BorderRadius.circular(10),
              border: Border.all(color: AppTheme.border),
            ),
            child: Icon(icon, size: 18, color: color),
          ),
        ),
      ),
    );
  }
}
