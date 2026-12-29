import 'package:password_manager/domain/entities/language.dart';
import 'package:password_manager/presentation/localization/language_manager.dart';
import 'package:password_manager/presentation/localization/messages.dart';

/// Provides translated messages for the application.
///
/// Supports either a shared [LanguageManager] (for live runtime language
/// switching) or a fixed [Language] via [MessageProvider.fixed].
class MessageProvider {
  /// Creates a message provider backed by a shared [LanguageManager].
  MessageProvider(LanguageManager languageManager)
      : _languageManager = languageManager,
        _fixedLanguage = null;

  /// Creates a message provider locked to a fixed [Language].
  MessageProvider.fixed(Language language)
      : _languageManager = null,
        _fixedLanguage = language;

  final LanguageManager? _languageManager;
  final Language? _fixedLanguage;

  /// Returns the translated message associated with [key] for the active language.
  ///
  /// Throws [ArgumentError] if [key] is empty, blank, or unknown.
  String getMessage(String key) {
    if (key.trim().isEmpty) {
      throw ArgumentError('Message key must not be empty or blank.');
    }

    final Language language = _currentLanguage;
    final Map<String, String> catalog = switch (language) {
      Language.english => englishMessages,
      Language.spanish => spanishMessages,
    };

    final String? message = catalog[key];

    if (message == null) {
      throw ArgumentError('Unknown message key: $key');
    }

    return message;
  }

  /// Stored name assigned to vaults automatically migrated from legacy v0.2.0.
  static const String legacyDefaultVaultName = 'Default Vault';

  /// Returns a localized display name for [storedName].
  ///
  /// If [storedName] matches [legacyDefaultVaultName], returns the localized
  /// `vault.default_name` translation; otherwise returns [storedName] unchanged.
  String getVaultDisplayName(String storedName) {
    if (storedName == legacyDefaultVaultName) {
      return getMessage('vault.default_name');
    }
    return storedName;
  }

  Language get _currentLanguage {
    if (_languageManager != null) {
      return _languageManager.currentLanguage;
    }

    return _fixedLanguage!;
  }
}
