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
import 'package:password_manager/presentation/screens/splash_screen.dart';
import 'package:password_manager/presentation/screens/unlock_vault_screen.dart';
import 'package:password_manager/presentation/screens/vault_screen.dart';
import 'package:password_manager/presentation/security/inactivity_monitor.dart';
import 'package:password_manager/presentation/security/secure_clipboard_service.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';
import 'package:password_manager/presentation/widgets/backup_dialogs.dart';
import 'package:password_manager/presentation/widgets/backup_file_picker.dart';
import 'package:password_manager/presentation/widgets/felink_mascot.dart';
import 'package:password_manager/presentation/widgets/felink_page_route.dart';
import 'package:password_manager/presentation/widgets/image_file_picker.dart';
import 'package:password_manager/presentation/widgets/vault_bubble_field.dart';

/// Main welcome screen for Felink supporting multiple named encrypted vaults.
///
/// Adapts gracefully between a two-panel desktop showcase (live Felink mascot
/// + security pillars on the left, vault selector & actions on the right) and
/// a compact overflow-safe mobile column.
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
    this.imageFilePicker,
  });

  final ApplicationDependencies dependencies;
  final LanguageManager languageManager;
  final MessageProvider messageProvider;
  final VoidCallback? onExit;
  final Duration inactivityTimeout;
  final SecureClipboardService? clipboardService;
  final BackupFilePicker? backupFilePicker;
  final ImageFilePicker? imageFilePicker;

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
        _vaults = const <VaultProfile>[];
        _selectedVaultId = null;
      });
    }
  }

  Future<void> _openCreateVault() async {
    final ({VaultProfile profile, VaultScope scope})? created =
        await Navigator.of(context)
            .push<({VaultProfile profile, VaultScope scope})>(
      FelinkPageRoute(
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
      FelinkPageRoute<VaultScope>(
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

  Future<void> _replaySplash() async {
    await Navigator.of(context).push<void>(
      PageRouteBuilder<void>(
        transitionDuration: const Duration(milliseconds: 300),
        reverseTransitionDuration: const Duration(milliseconds: 420),
        pageBuilder: (context, animation, secondaryAnimation) =>
            FelinkSplashScreen(
          messageProvider: widget.messageProvider,
          popOnComplete: true,
        ),
        transitionsBuilder: (context, animation, secondaryAnimation, child) =>
            FadeTransition(opacity: animation, child: child),
      ),
    );
  }

  Future<void> _openDeleteVault() async {
    final VaultProfile? vault = _selectedVault;
    if (vault == null) {
      return;
    }

    await Navigator.of(context).push<bool>(
      FelinkPageRoute<bool>(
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
      FelinkPageRoute<void>(
        builder: (_) => VaultScreen(
          vaultProfile: profile,
          vaultScope: scope,
          dependencies: widget.dependencies,
          languageManager: widget.languageManager,
          messageProvider: widget.messageProvider,
          inactivityTimeout: widget.inactivityTimeout,
          clipboardService: widget.clipboardService,
          backupFilePicker: widget.backupFilePicker,
          imageFilePicker: widget.imageFilePicker,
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
        final bool wide = MediaQuery.of(context).size.width >= 820;

        return Scaffold(
          body: Container(
            decoration: const BoxDecoration(
              gradient: LinearGradient(
                colors: [
                  Color(0xFFEDF4FF),
                  Color(0xFFF7FAFF),
                  Color(0xFFFFF8F0),
                ],
                begin: Alignment.topLeft,
                end: Alignment.bottomRight,
              ),
            ),
            child: Column(
              children: [
                _buildTopBar(messages),
                Expanded(
                  child: Center(
                    child: SingleChildScrollView(
                      padding: EdgeInsets.symmetric(
                        horizontal: wide ? 32 : 16,
                        vertical: wide ? 24 : 16,
                      ),
                      child: ConstrainedBox(
                        constraints: BoxConstraints(
                          maxWidth: wide ? 920 : 520,
                        ),
                        child: Container(
                          decoration: BoxDecoration(
                            color: AppTheme.surface,
                            borderRadius: BorderRadius.circular(24),
                            border: Border.all(color: AppTheme.cardBorder),
                            boxShadow: [
                              BoxShadow(
                                color:
                                    AppTheme.primaryBlue.withValues(alpha: 0.08),
                                blurRadius: 28,
                                offset: const Offset(0, 10),
                              ),
                            ],
                          ),
                          child: ClipRRect(
                            borderRadius: BorderRadius.circular(23),
                            child: wide
                                ? IntrinsicHeight(
                                    child: Row(
                                      crossAxisAlignment:
                                          CrossAxisAlignment.stretch,
                                      children: [
                                        Expanded(
                                          flex: 5,
                                          child: _buildBrandHero(
                                            messages,
                                            compact: false,
                                          ),
                                        ),
                                        Expanded(
                                          flex: 6,
                                          child: _buildVaultsPanel(
                                            messages,
                                            vaults,
                                            compact: false,
                                          ),
                                        ),
                                      ],
                                    ),
                                  )
                                : Column(
                                    mainAxisSize: MainAxisSize.min,
                                    crossAxisAlignment:
                                        CrossAxisAlignment.stretch,
                                    children: [
                                      _buildBrandHero(messages, compact: true),
                                      _buildVaultsPanel(
                                        messages,
                                        vaults,
                                        compact: true,
                                      ),
                                    ],
                                  ),
                          ),
                        ),
                      ),
                    ),
                  ),
                ),
                _buildFooter(messages),
              ],
            ),
          ),
        );
      },
    );
  }

  Widget _buildTopBar(MessageProvider messages) {
    final bool showCompactReplayLabel = MediaQuery.of(context).size.width >= 430;

    return Container(
      width: double.infinity,
      padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 10),
      decoration: BoxDecoration(
        color: AppTheme.surface.withValues(alpha: 0.92),
        border: const Border(
          bottom: BorderSide(color: AppTheme.border),
        ),
      ),
      child: SafeArea(
        bottom: false,
        child: Row(
          children: [
            Expanded(
              child: Row(
                children: [
                  Container(
                    padding: const EdgeInsets.all(6),
                    decoration: BoxDecoration(
                      gradient: const LinearGradient(
                        colors: [AppTheme.primaryBlue, Color(0xFF1D4ED8)],
                      ),
                      borderRadius: BorderRadius.circular(10),
                    ),
                    child: const Icon(
                      Icons.pets,
                      color: Colors.white,
                      size: 17,
                    ),
                  ),
                  const SizedBox(width: 8),
                  const Flexible(
                    child: Text(
                      'Felink',
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: TextStyle(
                        fontSize: 16.5,
                        fontWeight: FontWeight.w800,
                        color: AppTheme.navyText,
                        letterSpacing: 0.3,
                      ),
                    ),
                  ),
                  if (showCompactReplayLabel) ...[
                    const SizedBox(width: 6),
                    Container(
                      padding:
                          const EdgeInsets.symmetric(horizontal: 7, vertical: 2),
                      decoration: BoxDecoration(
                        color: AppTheme.accentOrangeSoft,
                        borderRadius: BorderRadius.circular(8),
                        border: Border.all(color: AppTheme.accentOrangeBorder),
                      ),
                      child: const Text(
                        'v0.4.0',
                        style: TextStyle(
                          fontSize: 10.5,
                          fontWeight: FontWeight.w700,
                          color: AppTheme.selectedOrangeText,
                        ),
                      ),
                    ),
                  ],
                ],
              ),
            ),
            const SizedBox(width: 6),
            // Temporary corner replay button so the user can preview the
            // 5-second animated Felink splash screen on demand.
            Tooltip(
              message: messages.getMessage('main.replay_splash'),
              child: InkWell(
                key: const Key('main_replay_splash_button'),
                borderRadius: BorderRadius.circular(10),
                onTap: _replaySplash,
                child: Container(
                  padding: EdgeInsets.symmetric(
                    horizontal: showCompactReplayLabel ? 9 : 7,
                    vertical: 6,
                  ),
                  decoration: BoxDecoration(
                    color: AppTheme.secondaryBlueFill,
                    borderRadius: BorderRadius.circular(10),
                    border: Border.all(color: AppTheme.secondaryBlueBorder),
                  ),
                  child: Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      const Icon(
                        Icons.play_circle_outline_rounded,
                        size: 16,
                        color: AppTheme.primaryBlue,
                      ),
                      if (showCompactReplayLabel) ...[
                        const SizedBox(width: 4),
                        Text(
                          messages.getMessage('main.replay_splash'),
                          style: const TextStyle(
                            fontSize: 11.5,
                            fontWeight: FontWeight.w700,
                            color: AppTheme.primaryBlue,
                          ),
                        ),
                      ],
                    ],
                  ),
                ),
              ),
            ),
            const SizedBox(width: 6),
            _buildLanguageSelector(messages),
          ],
        ),
      ),
    );
  }

  Widget _buildBrandHero(MessageProvider messages, {required bool compact}) {
    return Container(
      padding: EdgeInsets.symmetric(
        horizontal: compact ? 22 : 30,
        vertical: compact ? 22 : 34,
      ),
      decoration: const BoxDecoration(
        gradient: LinearGradient(
          colors: [
            Color(0xFFEAF2FF),
            Color(0xFFF3F8FF),
            Color(0xFFFFF5E9),
          ],
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
        ),
      ),
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 11, vertical: 4),
            decoration: BoxDecoration(
              color: AppTheme.surface.withValues(alpha: 0.85),
              borderRadius: BorderRadius.circular(20),
              border: Border.all(color: AppTheme.secondaryBlueBorder),
            ),
            child: Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                const Icon(
                  Icons.verified_user_outlined,
                  size: 14,
                  color: AppTheme.primaryBlue,
                ),
                const SizedBox(width: 6),
                Flexible(
                  child: Text(
                    messages.getMessage('main.welcome_badge'),
                    overflow: TextOverflow.ellipsis,
                    style: const TextStyle(
                      fontSize: 10.5,
                      fontWeight: FontWeight.w700,
                      letterSpacing: 0.9,
                      color: AppTheme.primaryBlue,
                    ),
                  ),
                ),
              ],
            ),
          ),
          SizedBox(height: compact ? 12 : 18),
          FelinkMascot(
            key: const Key('main_felink_mascot'),
            pose: FelinkMascotPose.shield,
            size: compact ? 118 : 154,
            tooltip: messages.getMessage('sections.mascot_tooltip'),
          ),
          SizedBox(height: compact ? 10 : 14),
          Text(
            messages.getMessage('main.title'),
            textAlign: TextAlign.center,
            style: TextStyle(
              fontSize: compact ? 26 : 32,
              fontWeight: FontWeight.w900,
              color: AppTheme.navyText,
              letterSpacing: 0.4,
            ),
          ),
          const SizedBox(height: 6),
          Text(
            messages.getMessage('main.subtitle'),
            textAlign: TextAlign.center,
            style: const TextStyle(
              fontSize: 14,
              color: AppTheme.secondaryText,
              fontWeight: FontWeight.w500,
              height: 1.35,
            ),
          ),
          SizedBox(height: compact ? 14 : 22),
          Wrap(
            alignment: WrapAlignment.center,
            spacing: 8,
            runSpacing: 8,
            children: [
              _securityChip(
                Icons.shield_outlined,
                messages.getMessage('main.pillar_encryption'),
              ),
              _securityChip(
                Icons.offline_pin_outlined,
                messages.getMessage('main.pillar_local'),
              ),
              _securityChip(
                Icons.code,
                messages.getMessage('main.pillar_gpl'),
              ),
            ],
          ),
        ],
      ),
    );
  }

  Widget _securityChip(IconData icon, String label) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 5),
      decoration: BoxDecoration(
        color: AppTheme.surface.withValues(alpha: 0.9),
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: AppTheme.border),
      ),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Icon(icon, size: 13.5, color: AppTheme.primaryBlue),
          const SizedBox(width: 5),
          Flexible(
            child: Text(
              label,
              maxLines: 1,
              overflow: TextOverflow.ellipsis,
              style: const TextStyle(
                fontSize: 11.5,
                fontWeight: FontWeight.w600,
                color: AppTheme.navyText,
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildVaultsPanel(
    MessageProvider messages,
    List<VaultProfile>? vaults, {
    required bool compact,
  }) {
    final bool hasVaults = vaults != null && vaults.isNotEmpty;
    final bool hasSelection = _selectedVault != null;

    return Padding(
      padding: EdgeInsets.symmetric(
        horizontal: compact ? 18 : 30,
        vertical: compact ? 20 : 28,
      ),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Row(
            children: [
              Container(
                padding: const EdgeInsets.all(7),
                decoration: BoxDecoration(
                  color: AppTheme.secondaryBlueFill,
                  borderRadius: BorderRadius.circular(10),
                ),
                child: const Icon(
                  Icons.bubble_chart_rounded,
                  size: 18,
                  color: AppTheme.primaryBlue,
                ),
              ),
              const SizedBox(width: 9),
              Expanded(
                child: Text(
                  messages.getMessage('main.vaults_title'),
                  style: const TextStyle(
                    fontSize: 19,
                    fontWeight: FontWeight.w800,
                    color: AppTheme.navyText,
                  ),
                ),
              ),
              if (hasVaults)
                Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 10,
                    vertical: 4,
                  ),
                  decoration: BoxDecoration(
                    gradient: const LinearGradient(
                      colors: [AppTheme.primaryBlue, Color(0xFF1D4ED8)],
                    ),
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Text(
                    '${vaults.length}',
                    style: const TextStyle(
                      fontSize: 12,
                      fontWeight: FontWeight.w800,
                      color: Colors.white,
                    ),
                  ),
                ),
            ],
          ),
          const SizedBox(height: 6),
          Text(
            vaults == null
                ? messages.getMessage('common.loading')
                : hasVaults
                    ? messages.getMessage('main.bubbles_hint')
                    : messages.getMessage('main.vault_not_found'),
            style: const TextStyle(
              fontSize: 12.5,
              color: AppTheme.secondaryText,
              height: 1.35,
            ),
          ),
          const SizedBox(height: 14),
          if (vaults == null)
            const Padding(
              padding: EdgeInsets.symmetric(vertical: 28),
              child: Center(child: CircularProgressIndicator()),
            )
          else if (hasVaults) ...[
            // Floating iridescent soap-bubble vaults with happy kitten avatars!
            VaultBubbleField(
              vaults: vaults,
              selectedVaultId: _selectedVaultId,
              messageProvider: messages,
              onSelect: (VaultProfile vault) {
                setState(() {
                  _selectedVaultId = vault.id;
                });
              },
              onOpen: (VaultProfile vault) {
                setState(() {
                  _selectedVaultId = vault.id;
                });
                _openUnlockVault(vault);
              },
            ),
            const SizedBox(height: 16),

            // Hero Primary Login CTA — prominent feline-cyber gradient button.
            _buildPrimaryCyberButton(
              buttonKey: const Key('main_unlock_vault_button'),
              icon: Icons.vpn_key_rounded,
              label: messages.getMessage('main.unlock_button'),
              enabled: hasSelection,
              onTap: () => _openUnlockVault(),
            ),
            const SizedBox(height: 12),

            // Create new vault tile (prominent warm Felink orange accent).
            _buildCyberActionTile(
              tileKey: const Key('main_create_vault_button'),
              icon: Icons.add_circle_outline_rounded,
              label: messages.getMessage('main.create_button'),
              accentColor: AppTheme.accentOrange,
              softBg: AppTheme.accentOrangeSoft,
              borderColor: AppTheme.accentOrangeBorder,
              enabled: true,
              onTap: _openCreateVault,
            ),
            const SizedBox(height: 10),

            // Backup actions pair (Export & Import encrypted backups).
            Row(
              children: [
                Expanded(
                  child: _buildCyberActionTile(
                    tileKey: const Key('main_export_backup_button'),
                    icon: Icons.shield_outlined,
                    label: messages.getMessage('backup.export_button'),
                    accentColor: const Color(0xFF0D9488),
                    softBg: const Color(0xFFF0FDFA),
                    borderColor: const Color(0xFF99F6E4),
                    enabled: hasSelection,
                    onTap: _handleExportBackup,
                  ),
                ),
                const SizedBox(width: 10),
                Expanded(
                  child: _buildCyberActionTile(
                    tileKey: const Key('main_import_backup_button'),
                    icon: Icons.file_download_outlined,
                    label: messages.getMessage('backup.import_button'),
                    accentColor: const Color(0xFF4F46E5),
                    softBg: const Color(0xFFEEF2FF),
                    borderColor: const Color(0xFFC7D2FE),
                    enabled: true,
                    onTap: _handleImportBackup,
                  ),
                ),
              ],
            ),
            const SizedBox(height: 14),
            const Divider(height: 1, color: AppTheme.border),
            const SizedBox(height: 10),
            // Bottom utility bar cleanly separating Delete and Exit.
            Wrap(
              alignment: WrapAlignment.spaceBetween,
              crossAxisAlignment: WrapCrossAlignment.center,
              spacing: 8,
              runSpacing: 4,
              children: [
                TextButton.icon(
                  key: const Key('main_delete_vault_button'),
                  onPressed: hasSelection ? _openDeleteVault : null,
                  style: TextButton.styleFrom(
                    foregroundColor: AppTheme.dangerRed,
                  ),
                  icon: const Icon(Icons.delete_outline_rounded, size: 18),
                  label: Text(messages.getMessage('main.delete_button')),
                ),
                TextButton.icon(
                  key: const Key('main_exit_button'),
                  onPressed: _handleExit,
                  style: TextButton.styleFrom(
                    foregroundColor: AppTheme.secondaryText,
                  ),
                  icon: const Icon(Icons.power_settings_new_rounded, size: 18),
                  label: Text(messages.getMessage('main.exit_button')),
                ),
              ],
            ),
          ] else ...[
            // Empty-state floating bubble stage inviting first vault creation.
            Container(
              padding: const EdgeInsets.symmetric(horizontal: 18, vertical: 22),
              decoration: BoxDecoration(
                gradient: const LinearGradient(
                  colors: [
                    Color(0xFFEAF3FF),
                    Color(0xFFF6FAFF),
                    Color(0xFFFFF6EC),
                  ],
                  begin: Alignment.topLeft,
                  end: Alignment.bottomRight,
                ),
                borderRadius: BorderRadius.circular(20),
                border: Border.all(color: AppTheme.secondaryBlueBorder),
              ),
              child: Column(
                children: [
                  const FelinkMascot(
                    pose: FelinkMascotPose.vault,
                    size: 86,
                    interactive: false,
                  ),
                  const SizedBox(height: 8),
                  Text(
                    messages.getMessage('main.empty_bubble_title'),
                    textAlign: TextAlign.center,
                    style: const TextStyle(
                      fontSize: 15.5,
                      fontWeight: FontWeight.w800,
                      color: AppTheme.navyText,
                    ),
                  ),
                  const SizedBox(height: 4),
                  Text(
                    messages.getMessage('main.empty_bubble_subtitle'),
                    textAlign: TextAlign.center,
                    style: const TextStyle(
                      fontSize: 12.5,
                      color: AppTheme.secondaryText,
                      height: 1.35,
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 16),
            _buildPrimaryCyberButton(
              buttonKey: const Key('main_create_vault_button'),
              icon: Icons.add_circle_outline_rounded,
              label: messages.getMessage('main.create_button'),
              enabled: true,
              onTap: _openCreateVault,
            ),
            const SizedBox(height: 10),
            _buildCyberActionTile(
              tileKey: const Key('main_import_backup_button'),
              icon: Icons.file_download_outlined,
              label: messages.getMessage('backup.import_button'),
              accentColor: const Color(0xFF4F46E5),
              softBg: const Color(0xFFEEF2FF),
              borderColor: const Color(0xFFC7D2FE),
              enabled: true,
              onTap: _handleImportBackup,
            ),
            const SizedBox(height: 10),
            Align(
              alignment: Alignment.center,
              child: TextButton.icon(
                key: const Key('main_exit_button'),
                onPressed: _handleExit,
                style: TextButton.styleFrom(
                  foregroundColor: AppTheme.secondaryText,
                ),
                icon: const Icon(Icons.power_settings_new_rounded, size: 18),
                label: Text(messages.getMessage('main.exit_button')),
              ),
            ),
          ],
        ],
      ),
    );
  }

  /// Prominent glowing tech-blue gradient button for the main action.
  Widget _buildPrimaryCyberButton({
    required Key buttonKey,
    required IconData icon,
    required String label,
    required bool enabled,
    required VoidCallback onTap,
  }) {
    return Container(
      decoration: BoxDecoration(
        gradient: enabled
            ? const LinearGradient(
                colors: [Color(0xFF2563EB), Color(0xFF1D4ED8)],
                begin: Alignment.centerLeft,
                end: Alignment.centerRight,
              )
            : null,
        color: enabled ? null : AppTheme.primaryBlue.withValues(alpha: 0.4),
        borderRadius: BorderRadius.circular(14),
        boxShadow: enabled
            ? [
                BoxShadow(
                  color: AppTheme.primaryBlue.withValues(alpha: 0.28),
                  blurRadius: 14,
                  offset: const Offset(0, 5),
                ),
              ]
            : null,
      ),
      child: Material(
        color: Colors.transparent,
        borderRadius: BorderRadius.circular(14),
        child: InkWell(
          key: buttonKey,
          borderRadius: BorderRadius.circular(14),
          onTap: enabled ? onTap : null,
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 18, vertical: 14),
            child: Row(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                Container(
                  padding: const EdgeInsets.all(6),
                  decoration: BoxDecoration(
                    color: Colors.white.withValues(alpha: 0.2),
                    borderRadius: BorderRadius.circular(9),
                  ),
                  child: Icon(icon, size: 19, color: Colors.white),
                ),
                const SizedBox(width: 10),
                Flexible(
                  child: Text(
                    label,
                    softWrap: true,
                    textAlign: TextAlign.center,
                    style: const TextStyle(
                      fontSize: 15.5,
                      fontWeight: FontWeight.w800,
                      color: Colors.white,
                      letterSpacing: 0.2,
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }

  /// Creative color-coded feline-cybersecurity action tile with icon badge.
  Widget _buildCyberActionTile({
    required Key tileKey,
    required IconData icon,
    required String label,
    required Color accentColor,
    required Color softBg,
    required Color borderColor,
    required bool enabled,
    required VoidCallback onTap,
  }) {
    return Opacity(
      opacity: enabled ? 1.0 : 0.48,
      child: Material(
        color: softBg,
        borderRadius: BorderRadius.circular(14),
        child: InkWell(
          key: tileKey,
          borderRadius: BorderRadius.circular(14),
          onTap: enabled ? onTap : null,
          child: Container(
            padding: const EdgeInsets.symmetric(horizontal: 11, vertical: 11),
            decoration: BoxDecoration(
              borderRadius: BorderRadius.circular(14),
              border: Border.all(color: borderColor, width: 1.2),
            ),
            child: Row(
              children: [
                Container(
                  padding: const EdgeInsets.all(7),
                  decoration: BoxDecoration(
                    color: accentColor,
                    borderRadius: BorderRadius.circular(10),
                  ),
                  child: Icon(icon, size: 17, color: Colors.white),
                ),
                const SizedBox(width: 9),
                Expanded(
                  child: Text(
                    label,
                    softWrap: true,
                    style: const TextStyle(
                      fontSize: 12.5,
                      height: 1.15,
                      fontWeight: FontWeight.w800,
                      color: AppTheme.navyText,
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildFooter(MessageProvider messages) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 10),
      decoration: BoxDecoration(
        color: AppTheme.surface.withValues(alpha: 0.92),
        border: const Border(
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
    );
  }

  Widget _buildLanguageSelector(MessageProvider messages) {
    return Container(
      width: 116,
      padding: const EdgeInsets.symmetric(horizontal: 8),
      decoration: BoxDecoration(
        color: AppTheme.background,
        borderRadius: BorderRadius.circular(9),
        border: Border.all(color: AppTheme.border),
      ),
      child: DropdownButtonHideUnderline(
        child: DropdownButton<Language>(
          key: const Key('language_selector'),
          isExpanded: true,
          isDense: true,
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
            fontWeight: FontWeight.w600,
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
