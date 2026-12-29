import 'package:flutter/foundation.dart';
import 'package:password_manager/domain/entities/language.dart';

/// Manages the language currently selected in the application.
///
/// Extends [ChangeNotifier] so presentation widgets can rebuild
/// automatically whenever the selected language changes.
class LanguageManager extends ChangeNotifier {
  /// Creates a language manager initialized with [initialLanguage].
  LanguageManager([Language initialLanguage = Language.english])
      : _currentLanguage = initialLanguage;

  Language _currentLanguage;

  /// Returns the currently selected application language.
  Language get currentLanguage => _currentLanguage;

  /// Changes the currently selected language and notifies listeners
  /// if the value changed.
  void setLanguage(Language language) {
    if (_currentLanguage == language) {
      return;
    }

    _currentLanguage = language;
    notifyListeners();
  }

  /// Returns the human-readable native name for [language].
  static String displayNameFor(Language language) {
    return switch (language) {
      Language.english => 'English',
      Language.spanish => 'Español',
    };
  }
}
