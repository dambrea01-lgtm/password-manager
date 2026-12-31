import 'package:flutter/material.dart';
import 'package:password_manager/config/application_dependencies.dart';
import 'package:password_manager/config/application_factory.dart';
import 'package:password_manager/domain/entities/language.dart';
import 'package:password_manager/presentation/localization/language_manager.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/screens/main_screen.dart';
import 'package:password_manager/presentation/screens/splash_screen.dart';
import 'package:password_manager/presentation/security/inactivity_monitor.dart';
import 'package:password_manager/presentation/security/secure_clipboard_service.dart';
import 'package:password_manager/presentation/theme/app_theme.dart';
import 'package:password_manager/presentation/widgets/backup_file_picker.dart';
import 'package:password_manager/presentation/widgets/image_file_picker.dart';

/// Root widget of the Password Manager application.
///
/// Initializes the application's shared dependencies and localization
/// components once and provides them to the presentation layer.
///
/// Optional overrides can be injected for automated testing.
class PasswordManagerApp extends StatefulWidget {
  /// Creates the root application widget.
  const PasswordManagerApp({
    super.key,
    this.dependencies,
    this.languageManager,
    this.messageProvider,
    this.onExit,
    this.inactivityTimeout = InactivityMonitor.defaultTimeout,
    this.clipboardService,
    this.backupFilePicker,
    this.imageFilePicker,
    this.showSplash,
  });

  /// Optional pre-configured dependencies (used in tests or custom setups).
  final ApplicationDependencies? dependencies;

  /// Optional shared language manager.
  final LanguageManager? languageManager;

  /// Optional message provider.
  final MessageProvider? messageProvider;

  /// Optional callback invoked when the user presses the exit button.
  final VoidCallback? onExit;

  /// Inactivity duration after which an unlocked vault session auto-locks.
  final Duration inactivityTimeout;

  /// Optional clipboard service override for automated testing.
  final SecureClipboardService? clipboardService;

  /// Optional file picker override for backup export/import testing.
  final BackupFilePicker? backupFilePicker;

  /// Optional image file picker override for private images / steganography tests.
  final ImageFilePicker? imageFilePicker;

  /// Controls whether the animated [FelinkSplashScreen] is shown on startup.
  ///
  /// Defaults to `true` during normal app execution and `false` under
  /// `TestWidgetsFlutterBinding` unless explicitly overridden in a splash test.
  final bool? showSplash;

  @override
  State<PasswordManagerApp> createState() => _PasswordManagerAppState();
}

class _PasswordManagerAppState extends State<PasswordManagerApp> {
  late final ApplicationDependencies _dependencies;
  late final LanguageManager _languageManager;
  late final MessageProvider _messageProvider;
  late final bool _ownsLanguageManager;

  static bool get _isRunningInWidgetTest {
    final String bindingName = WidgetsBinding.instance.runtimeType.toString();
    return bindingName.contains('TestWidgetsFlutterBinding');
  }

  Widget _buildMainScreen() {
    return MainScreen(
      dependencies: _dependencies,
      languageManager: _languageManager,
      messageProvider: _messageProvider,
      onExit: widget.onExit,
      inactivityTimeout: widget.inactivityTimeout,
      clipboardService: widget.clipboardService,
      backupFilePicker: widget.backupFilePicker,
      imageFilePicker: widget.imageFilePicker,
    );
  }

  @override
  void initState() {
    super.initState();
    _dependencies = widget.dependencies ??
        ApplicationFactory.createApplicationDependencies();
    _ownsLanguageManager = widget.languageManager == null;
    _languageManager =
        widget.languageManager ?? LanguageManager(Language.english);
    _messageProvider =
        widget.messageProvider ?? MessageProvider(_languageManager);
  }

  @override
  void dispose() {
    if (_ownsLanguageManager) {
      _languageManager.dispose();
    }
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final bool shouldShowSplash = widget.showSplash ?? !_isRunningInWidgetTest;

    return AnimatedBuilder(
      animation: _languageManager,
      builder: (context, _) {
        return MaterialApp(
          title: _messageProvider.getMessage('main.title'),
          debugShowCheckedModeBanner: false,
          theme: AppTheme.lightTheme(),
          home: shouldShowSplash
              ? FelinkSplashScreen(
                  messageProvider: _messageProvider,
                  nextScreenBuilder: (_) => _buildMainScreen(),
                )
              : _buildMainScreen(),
        );
      },
    );
  }
}
