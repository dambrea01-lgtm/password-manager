import 'dart:io';

import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:password_manager/application/services/vault_scope.dart';
import 'package:password_manager/config/application_dependencies.dart';
import 'package:password_manager/domain/entities/language.dart';
import 'package:password_manager/domain/entities/vault_profile.dart';
import 'package:password_manager/presentation/localization/language_manager.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/screens/create_vault_screen.dart';
import 'package:password_manager/presentation/screens/delete_vault_screen.dart';
import 'package:password_manager/presentation/screens/edit_vault_screen.dart';
import 'package:password_manager/presentation/screens/unlock_vault_screen.dart';
import 'package:password_manager/presentation/screens/vault_screen.dart';
import 'package:password_manager/presentation/security/inactivity_monitor.dart';
import 'package:password_manager/presentation/security/secure_clipboard_service.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';
import 'package:password_manager/presentation/widgets/app_layout.dart';
import 'package:password_manager/presentation/widgets/backup_dialogs.dart';
import 'package:password_manager/presentation/widgets/backup_file_picker.dart';

/// Main welcome screen supporting multiple named password vaults.
///
/// Allows creating new vaults at any time, selecting any existing vault to
/// open, edit (rename or change master password), or delete, and switching
/// application language live.
class MainScreen extends StatefulWidget {
  /// Creates a [MainScreen].
  const MainScreen({
    super.key,
    required this.dependencies,
    required this.languageManager,
    required this.messageProvider,
    this.onExit,
    this.inactivityTimeout = InactivityMonitor.defaultTimeout,
    this.clipboardService,
    this.backupFilePicker,
  });

  final ApplicationDependencies dependencies;
  final LanguageManager languageManager;
  final MessageProvider messageProvider;
  final VoidCallback? onExit;
  final Duration inactivityTimeout;
  final SecureClipboardService? clipboardService;
  final BackupFilePicker? backupFilePicker;

  @override
  State<MainScreen> createState() => _MainScreenState();
}

class _MainScreenState extends State<MainScreen> {
  List<VaultProfile>? _vaults;
  String? _selectedVaultId;

  @override
  void initState() {
    super.initState();
    _refreshVaults();
  }

  VaultProfile? get _selectedVault {
    final List<VaultProfile>? vaults = _vaults;
    final String? id = _selectedVaultId;
    if (vaults == null || id == null) {
      return null;
    }

    for (final VaultProfile vault in vaults) {
      if (vault.id == id) {
        return vault;
      }
    }

    return null;
  }

  Future<void> _refreshVaults({String? preferredSelectionId}) async {
    try {
      final List<VaultProfile> vaults =
          await widget.dependencies.vaultManagerService.listVaults();
      if (!mounted) {
        return;
      }

      String? nextSelectedId = preferredSelectionId ?? _selectedVaultId;
      final bool selectionExists =
          nextSelectedId != null && vaults.any((v) => v.id == nextSelectedId);

      if (!selectionExists) {
        nextSelectedId = vaults.isNotEmpty ? vaults.first.id : null;
      }

      setState(() {
        _vaults = vaults;
        _selectedVaultId = nextSelectedId;
      });
    } catch (_) {
      if (!mounted) {
        return;
      }
      setState(() {
        _vaults = const [];
        _selectedVaultId = null;
      });
    }
  }

  Future<void> _openCreateVault() async {
    final ({VaultProfile profile, VaultScope scope})? created =
        await Navigator.of(context)
            .push<({VaultProfile profile, VaultScope scope})>(
      MaterialPageRoute(
        builder: (_) => CreateVaultScreen(
          dependencies: widget.dependencies,
          languageManager: widget.languageManager,
          messageProvider: widget.messageProvider,
        ),
      ),
    );

    if (created != null && mounted) {
      await _openVaultScreen(created.profile, created.scope);
      await _refreshVaults(preferredSelectionId: created.profile.id);
    } else {
      await _refreshVaults();
    }
  }

  Future<void> _openUnlockVault([VaultProfile? target]) async {
    final VaultProfile? vault = target ?? _selectedVault;
    if (vault == null) {
      return;
    }

    final VaultScope? unlockedScope =
        await Navigator.of(context).push<VaultScope>(
      MaterialPageRoute<VaultScope>(
        builder: (_) => UnlockVaultScreen(
          vaultProfile: vault,
          dependencies: widget.dependencies,
          languageManager: widget.languageManager,
          messageProvider: widget.messageProvider,
        ),
      ),
    );

    if (unlockedScope != null && mounted) {
      await _openVaultScreen(vault, unlockedScope);
    }

    await _refreshVaults(preferredSelectionId: vault.id);
  }

  Future<void> _openEditVault() async {
    final VaultProfile? vault = _selectedVault;
    if (vault == null) {
      return;
    }

    await Navigator.of(context).push<bool>(
      MaterialPageRoute<bool>(
        builder: (_) => EditVaultScreen(
          vaultProfile: vault,
          dependencies: widget.dependencies,
          languageManager: widget.languageManager,
          messageProvider: widget.messageProvider,
        ),
      ),
    );

    await _refreshVaults(preferredSelectionId: vault.id);
  }

  Future<void> _openDeleteVault() async {
    final VaultProfile? vault = _selectedVault;
    if (vault == null) {
      return;
    }

    await Navigator.of(context).push<bool>(
      MaterialPageRoute<bool>(
        builder: (_) => DeleteVaultScreen(
          vaultProfile: vault,
          dependencies: widget.dependencies,
          languageManager: widget.languageManager,
          messageProvider: widget.messageProvider,
        ),
      ),
    );

    await _refreshVaults();
  }

  Future<void> _handleExportBackup() async {
    final VaultProfile? vault = _selectedVault;
    if (vault == null) {
      return;
    }

    final MessageProvider messages = widget.messageProvider;
    final String? savedPath = await showExportBackupDialog(
      context: context,
      vaultProfile: vault,
      dependencies: widget.dependencies,
      messageProvider: messages,
      filePicker: widget.backupFilePicker,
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

  Future<void> _handleImportBackup() async {
    final MessageProvider messages = widget.messageProvider;

    final VaultProfile? imported = await showImportBackupDialog(
      context: context,
      dependencies: widget.dependencies,
      messageProvider: messages,
      filePicker: widget.backupFilePicker,
    );

    if (imported != null && mounted) {
      await _refreshVaults(preferredSelectionId: imported.id);
      if (!mounted) {
        return;
      }
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            messages.getMessage('backup.import_success').replaceAll(
                  '{name}',
                  messages.getVaultDisplayName(imported.name),
                ),
          ),
          backgroundColor: AppTheme.successGreen,
        ),
      );
    }
  }

  Future<void> _openVaultScreen(
    VaultProfile profile,
    VaultScope scope,
  ) async {
    await Navigator.of(context).push<void>(
      MaterialPageRoute<void>(
        builder: (_) => VaultScreen(
          vaultProfile: profile,
          vaultScope: scope,
          dependencies: widget.dependencies,
          languageManager: widget.languageManager,
          messageProvider: widget.messageProvider,
          inactivityTimeout: widget.inactivityTimeout,
          clipboardService: widget.clipboardService,
          backupFilePicker: widget.backupFilePicker,
        ),
      ),
    );
  }

  void _handleExit() {
    if (widget.onExit != null) {
      widget.onExit!();
      return;
    }

    if (!kIsWeb &&
        (Platform.isWindows || Platform.isLinux || Platform.isMacOS)) {
      exit(0);
    }

    SystemNavigator.pop();
  }

  @override
  Widget build(BuildContext context) {
    return AnimatedBuilder(
      animation: widget.languageManager,
      builder: (context, _) {
        final MessageProvider messages = widget.messageProvider;
        final List<VaultProfile>? vaults = _vaults;
        final bool hasVaults = vaults != null && vaults.isNotEmpty;
        final bool hasSelection = _selectedVault != null;

        return Scaffold(
          body: Column(
            children: [
              Container(
                width: double.infinity,
                padding: const EdgeInsets.symmetric(
                  horizontal: 30,
                  vertical: 14,
                ),
                decoration: const BoxDecoration(
                  color: AppTheme.surface,
                  border: Border(
                    bottom: BorderSide(color: AppTheme.border),
                  ),
                ),
                child: SafeArea(
                  bottom: false,
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.end,
                    children: [
                      _buildLanguageSelector(messages),
                    ],
                  ),
                ),
              ),
              Expanded(
                child: Center(
                  child: SingleChildScrollView(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 24,
                      vertical: 20,
                    ),
                    child: AppCard(
                      maxWidth: 560,
                      padding: const EdgeInsets.symmetric(
                        horizontal: 36,
                        vertical: 28,
                      ),
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          const AccentBar(),
                          const SizedBox(height: 14),
                          Text(
                            messages.getMessage('main.title'),
                            textAlign: TextAlign.center,
                            style: const TextStyle(
                              fontSize: 26,
                              fontWeight: FontWeight.bold,
                              color: AppTheme.navyText,
                            ),
                          ),
                          const SizedBox(height: 4),
                          Text(
                            messages.getMessage('main.subtitle'),
                            textAlign: TextAlign.center,
                            style: const TextStyle(
                              fontSize: 13.5,
                              color: AppTheme.secondaryText,
                            ),
                          ),
                          const SizedBox(height: 14),
                          Image.asset(
                            'assets/images/fingerprint-logo.png',
                            width: 88,
                            height: 88,
                            fit: BoxFit.contain,
                            errorBuilder: (_, _, _) => Container(
                              width: 76,
                              height: 76,
                              decoration: BoxDecoration(
                                color: AppTheme.secondaryBlueFill,
                                borderRadius: BorderRadius.circular(38),
                              ),
                              child: const Icon(
                                Icons.fingerprint,
                                color: AppTheme.primaryBlue,
                                size: 46,
                              ),
                            ),
                          ),
                          const SizedBox(height: 12),
                          Text(
                            vaults == null
                                ? messages.getMessage('common.loading')
                                : hasVaults
                                    ? messages.getMessage('main.vault_found')
                                    : messages.getMessage(
                                        'main.vault_not_found',
                                      ),
                            textAlign: TextAlign.center,
                            style: const TextStyle(
                              fontSize: 13.5,
                              color: AppTheme.secondaryText,
                              height: 1.35,
                            ),
                          ),
                          const SizedBox(height: 18),
                          if (vaults == null)
                            const Padding(
                              padding: EdgeInsets.symmetric(vertical: 16),
                              child: CircularProgressIndicator(),
                            )
                          else if (hasVaults) ...[
                            Align(
                              alignment: Alignment.centerLeft,
                              child: Text(
                                messages.getMessage('main.vaults_title'),
                                style: const TextStyle(
                                  fontSize: 13.5,
                                  fontWeight: FontWeight.bold,
                                  color: AppTheme.navyText,
                                ),
                              ),
                            ),
                            const SizedBox(height: 8),
                            ConstrainedBox(
                              constraints: const BoxConstraints(maxHeight: 200),
                              child: DecoratedBox(
                                decoration: BoxDecoration(
                                  color: AppTheme.background,
                                  borderRadius: BorderRadius.circular(10),
                                  border: Border.all(color: AppTheme.border),
                                ),
                                child: ListView.separated(
                                  shrinkWrap: true,
                                  padding: const EdgeInsets.all(6),
                                  itemCount: vaults.length,
                                  separatorBuilder: (_, _) =>
                                      const SizedBox(height: 4),
                                  itemBuilder: (context, index) {
                                    final VaultProfile vault = vaults[index];
                                    final bool isSelected =
                                        vault.id == _selectedVaultId;

                                    return Material(
                                      color: isSelected
                                          ? AppTheme.secondaryBlueFill
                                          : AppTheme.surface,
                                      borderRadius: BorderRadius.circular(8),
                                      child: InkWell(
                                        key: Key('vault_item_${vault.id}'),
                                        borderRadius: BorderRadius.circular(8),
                                        onTap: () {
                                          setState(() {
                                            _selectedVaultId = vault.id;
                                          });
                                        },
                                        child: Padding(
                                          padding: const EdgeInsets.symmetric(
                                            horizontal: 14,
                                            vertical: 12,
                                          ),
                                          child: Row(
                                            children: [
                                              Icon(
                                                Icons.lock_outline,
                                                size: 19,
                                                color: isSelected
                                                    ? AppTheme
                                                        .selectedOrangeText
                                                    : AppTheme.primaryBlue,
                                              ),
                                              const SizedBox(width: 12),
                                              Expanded(
                                                child: Text(
                                                  messages.getVaultDisplayName(
                                                    vault.name,
                                                  ),
                                                  style: TextStyle(
                                                    fontSize: 15,
                                                    fontWeight: FontWeight.w600,
                                                    color: isSelected
                                                        ? AppTheme
                                                            .selectedOrangeText
                                                        : AppTheme.navyText,
                                                  ),
                                                ),
                                              ),
                                              if (isSelected)
                                                const Icon(
                                                  Icons.check_circle_outline,
                                                  size: 18,
                                                  color: AppTheme
                                                      .selectedOrangeText,
                                                ),
                                            ],
                                          ),
                                        ),
                                      ),
                                    );
                                  },
                                ),
                              ),
                            ),
                            const SizedBox(height: 16),
                            Wrap(
                              alignment: WrapAlignment.center,
                              spacing: 10,
                              runSpacing: 10,
                              children: [
                                ElevatedButton.icon(
                                  key: const Key('main_unlock_vault_button'),
                                  onPressed: hasSelection
                                      ? () => _openUnlockVault()
                                      : null,
                                  icon: const Icon(
                                    Icons.lock_open_outlined,
                                    size: 18,
                                  ),
                                  label: Text(
                                    messages.getMessage('main.unlock_button'),
                                  ),
                                ),
                                OutlinedButton.icon(
                                  key: const Key('main_edit_vault_button'),
                                  onPressed:
                                      hasSelection ? _openEditVault : null,
                                  icon: const Icon(
                                    Icons.edit_outlined,
                                    size: 18,
                                  ),
                                  label: Text(
                                    messages.getMessage('main.edit_button'),
                                  ),
                                ),
                                OutlinedButton.icon(
                                  key: const Key('main_delete_vault_button'),
                                  style: AppTheme.dangerButtonStyle(),
                                  onPressed:
                                      hasSelection ? _openDeleteVault : null,
                                  icon: const Icon(
                                    Icons.delete_outline,
                                    size: 18,
                                  ),
                                  label: Text(
                                    messages.getMessage('main.delete_button'),
                                  ),
                                ),
                              ],
                            ),
                            const SizedBox(height: 14),
                          ],
                          Wrap(
                            alignment: WrapAlignment.center,
                            spacing: 10,
                            runSpacing: 8,
                            children: [
                              if (hasVaults)
                                TextButton.icon(
                                  key: const Key('main_export_backup_button'),
                                  onPressed:
                                      hasSelection ? _handleExportBackup : null,
                                  icon: const Icon(
                                    Icons.file_upload_outlined,
                                    size: 18,
                                  ),
                                  label: Text(
                                    messages.getMessage('backup.export_button'),
                                  ),
                                ),
                              TextButton.icon(
                                key: const Key('main_import_backup_button'),
                                onPressed: _handleImportBackup,
                                icon: const Icon(
                                  Icons.file_download_outlined,
                                  size: 18,
                                ),
                                label: Text(
                                  messages.getMessage('backup.import_button'),
                                ),
                              ),
                            ],
                          ),
                          const SizedBox(height: 10),
                          ConstrainedBox(
                            constraints: const BoxConstraints(maxWidth: 320),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.stretch,
                              children: [
                                if (hasVaults)
                                  OutlinedButton.icon(
                                    key: const Key('main_create_vault_button'),
                                    onPressed: _openCreateVault,
                                    style: OutlinedButton.styleFrom(
                                      minimumSize:
                                          const Size(double.infinity, 44),
                                    ),
                                    icon: const Icon(Icons.add, size: 18),
                                    label: Text(
                                      messages.getMessage('main.create_button'),
                                    ),
                                  )
                                else if (vaults != null)
                                  ElevatedButton.icon(
                                    key: const Key('main_create_vault_button'),
                                    onPressed: _openCreateVault,
                                    style: ElevatedButton.styleFrom(
                                      minimumSize:
                                          const Size(double.infinity, 46),
                                    ),
                                    icon: const Icon(Icons.add, size: 18),
                                    label: Text(
                                      messages.getMessage('main.create_button'),
                                    ),
                                  ),
                                const SizedBox(height: 10),
                                OutlinedButton(
                                  key: const Key('main_exit_button'),
                                  onPressed: _handleExit,
                                  style: OutlinedButton.styleFrom(
                                    minimumSize:
                                        const Size(double.infinity, 42),
                                    backgroundColor: const Color(0xFFEBEFF5),
                                    foregroundColor: AppTheme.navyText,
                                    side: const BorderSide(
                                      color: Color(0xFFD0D9E6),
                                    ),
                                  ),
                                  child: Text(
                                    messages.getMessage('main.exit_button'),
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
              ),
              Container(
                width: double.infinity,
                padding: const EdgeInsets.symmetric(
                  horizontal: 24,
                  vertical: 12,
                ),
                decoration: const BoxDecoration(
                  color: AppTheme.surface,
                  border: Border(
                    top: BorderSide(color: AppTheme.border),
                  ),
                ),
                child: Text(
                  messages.getMessage('main.footer'),
                  textAlign: TextAlign.center,
                  style: const TextStyle(
                    fontSize: 11.5,
                    color: AppTheme.mutedText,
                  ),
                ),
              ),
            ],
          ),
        );
      },
    );
  }

  Widget _buildLanguageSelector(MessageProvider messages) {
    return Container(
      width: 155,
      padding: const EdgeInsets.symmetric(horizontal: 12),
      decoration: BoxDecoration(
        color: AppTheme.background,
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: const Color(0xFFDCE5F2)),
      ),
      child: DropdownButtonHideUnderline(
        child: DropdownButton<Language>(
          key: const Key('language_selector'),
          isExpanded: true,
          value: widget.languageManager.currentLanguage,
          hint: Text(messages.getMessage('main.language_prompt')),
          icon: const Icon(
            Icons.arrow_drop_down,
            size: 20,
            color: AppTheme.navyText,
          ),
          style: const TextStyle(
            fontSize: 13,
            color: AppTheme.navyText,
            fontWeight: FontWeight.w500,
          ),
          items: Language.values.map((Language language) {
            return DropdownMenuItem<Language>(
              value: language,
              child: Text(LanguageManager.displayNameFor(language)),
            );
          }).toList(),
          onChanged: (Language? selected) {
            if (selected != null) {
              widget.languageManager.setLanguage(selected);
            }
          },
        ),
      ),
    );
  }
}
