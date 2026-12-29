import 'dart:io';

import 'package:flutter/foundation.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:password_manager/config/application_dependencies.dart';
import 'package:password_manager/domain/entities/language.dart';
import 'package:password_manager/presentation/localization/language_manager.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/screens/create_vault_screen.dart';
import 'package:password_manager/presentation/screens/delete_vault_screen.dart';
import 'package:password_manager/presentation/screens/unlock_vault_screen.dart';
import 'package:password_manager/presentation/screens/vault_screen.dart';
import 'package:password_manager/presentation/security/inactivity_monitor.dart';
import 'package:password_manager/presentation/security/secure_clipboard_service.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';
import 'package:password_manager/presentation/widgets/app_layout.dart';

/// Main welcome screen of the Password Manager application.
///
/// Mirrors the JavaFX v0.2.0 `main-view.fxml` layout and `MainController`:
/// - Top header bar with live language selector (English / Español).
/// - Centered welcome card featuring the orange accent indicator, title,
///   subtitle, fingerprint logo, vault status, and primary/destructive/exit actions.
/// - Bottom footer displaying the application version.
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
  });

  final ApplicationDependencies dependencies;
  final LanguageManager languageManager;
  final MessageProvider messageProvider;
  final VoidCallback? onExit;
  final Duration inactivityTimeout;
  final SecureClipboardService? clipboardService;

  @override
  State<MainScreen> createState() => _MainScreenState();
}

class _MainScreenState extends State<MainScreen> {
  bool? _vaultExists;

  @override
  void initState() {
    super.initState();
    _refreshVaultStatus();
  }

  Future<void> _refreshVaultStatus() async {
    try {
      final bool exists = await widget.dependencies.vaultService.vaultExists();
      if (!mounted) {
        return;
      }
      setState(() {
        _vaultExists = exists;
      });
    } catch (_) {
      if (!mounted) {
        return;
      }
      setState(() {
        _vaultExists = false;
      });
    }
  }

  Future<void> _openCreateVault() async {
    final bool? created = await Navigator.of(context).push<bool>(
      MaterialPageRoute<bool>(
        builder: (_) => CreateVaultScreen(
          dependencies: widget.dependencies,
          languageManager: widget.languageManager,
          messageProvider: widget.messageProvider,
        ),
      ),
    );

    if (created == true && mounted) {
      await _openVaultScreen();
    } else {
      await _refreshVaultStatus();
    }
  }

  Future<void> _openUnlockVault() async {
    final bool? unlocked = await Navigator.of(context).push<bool>(
      MaterialPageRoute<bool>(
        builder: (_) => UnlockVaultScreen(
          dependencies: widget.dependencies,
          languageManager: widget.languageManager,
          messageProvider: widget.messageProvider,
        ),
      ),
    );

    if (unlocked == true && mounted) {
      await _openVaultScreen();
    } else {
      await _refreshVaultStatus();
    }
  }

  Future<void> _openDeleteVault() async {
    await Navigator.of(context).push<void>(
      MaterialPageRoute<void>(
        builder: (_) => DeleteVaultScreen(
          dependencies: widget.dependencies,
          languageManager: widget.languageManager,
          messageProvider: widget.messageProvider,
        ),
      ),
    );

    await _refreshVaultStatus();
  }

  Future<void> _openVaultScreen() async {
    await Navigator.of(context).push<void>(
      MaterialPageRoute<void>(
        builder: (_) => VaultScreen(
          dependencies: widget.dependencies,
          languageManager: widget.languageManager,
          messageProvider: widget.messageProvider,
          inactivityTimeout: widget.inactivityTimeout,
          clipboardService: widget.clipboardService,
        ),
      ),
    );

    await _refreshVaultStatus();
  }

  void _handleExit() {
    if (widget.onExit != null) {
      widget.onExit!();
      return;
    }

    if (!kIsWeb && (Platform.isWindows || Platform.isLinux || Platform.isMacOS)) {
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
        final bool? vaultExists = _vaultExists;

        return Scaffold(
          body: Column(
            children: [
              // Top bar with language selector aligned right (matching JavaFX main-view).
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
                      vertical: 24,
                    ),
                    child: AppCard(
                      maxWidth: 520,
                      padding: const EdgeInsets.symmetric(
                        horizontal: 42,
                        vertical: 30,
                      ),
                      child: Column(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          const AccentBar(),
                          const SizedBox(height: 16),
                          Text(
                            messages.getMessage('main.title'),
                            textAlign: TextAlign.center,
                            style: const TextStyle(
                              fontSize: 27,
                              fontWeight: FontWeight.bold,
                              color: AppTheme.navyText,
                            ),
                          ),
                          const SizedBox(height: 6),
                          Text(
                            messages.getMessage('main.subtitle'),
                            textAlign: TextAlign.center,
                            style: const TextStyle(
                              fontSize: 13.5,
                              color: AppTheme.secondaryText,
                            ),
                          ),
                          const SizedBox(height: 18),
                          Image.asset(
                            'assets/images/fingerprint-logo.png',
                            width: 125,
                            height: 125,
                            fit: BoxFit.contain,
                            errorBuilder: (_, _, _) => Container(
                              width: 100,
                              height: 100,
                              decoration: BoxDecoration(
                                color: AppTheme.secondaryBlueFill,
                                borderRadius: BorderRadius.circular(50),
                              ),
                              child: const Icon(
                                Icons.fingerprint,
                                color: AppTheme.primaryBlue,
                                size: 60,
                              ),
                            ),
                          ),
                          const SizedBox(height: 16),
                          Text(
                            messages.getMessage('main.welcome'),
                            textAlign: TextAlign.center,
                            style: const TextStyle(
                              fontSize: 21,
                              fontWeight: FontWeight.bold,
                              color: AppTheme.navyText,
                            ),
                          ),
                          const SizedBox(height: 8),
                          Text(
                            vaultExists == null
                                ? messages.getMessage('common.loading')
                                : vaultExists
                                    ? messages.getMessage('main.vault_found')
                                    : messages.getMessage(
                                        'main.vault_not_found',
                                      ),
                            textAlign: TextAlign.center,
                            style: const TextStyle(
                              fontSize: 13.5,
                              color: AppTheme.secondaryText,
                              height: 1.4,
                            ),
                          ),
                          const SizedBox(height: 20),
                          ConstrainedBox(
                            constraints: const BoxConstraints(maxWidth: 300),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.stretch,
                              children: [
                                if (vaultExists == null)
                                  const Padding(
                                    padding: EdgeInsets.symmetric(vertical: 12),
                                    child: Center(
                                      child: CircularProgressIndicator(),
                                    ),
                                  )
                                else if (!vaultExists)
                                  ElevatedButton(
                                    onPressed: _openCreateVault,
                                    style: ElevatedButton.styleFrom(
                                      minimumSize:
                                          const Size(double.infinity, 46),
                                    ),
                                    child: Text(
                                      messages.getMessage('main.create_button'),
                                    ),
                                  )
                                else ...[
                                  ElevatedButton(
                                    onPressed: _openUnlockVault,
                                    style: ElevatedButton.styleFrom(
                                      minimumSize:
                                          const Size(double.infinity, 46),
                                    ),
                                    child: Text(
                                      messages.getMessage('main.unlock_button'),
                                    ),
                                  ),
                                  const SizedBox(height: 12),
                                  OutlinedButton(
                                    style: AppTheme.dangerButtonStyle().copyWith(
                                      minimumSize: const WidgetStatePropertyAll(
                                        Size(double.infinity, 46),
                                      ),
                                    ),
                                    onPressed: _openDeleteVault,
                                    child: Text(
                                      messages.getMessage('main.delete_button'),
                                    ),
                                  ),
                                ],
                                const SizedBox(height: 12),
                                OutlinedButton(
                                  key: const Key('main_exit_button'),
                                  onPressed: _handleExit,
                                  style: OutlinedButton.styleFrom(
                                    minimumSize:
                                        const Size(double.infinity, 46),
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
