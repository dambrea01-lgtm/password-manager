import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/domain/entities/language.dart';
import 'package:password_manager/presentation/localization/language_manager.dart';

void main() {
  group('LanguageManager', () {
    test('should initialize with the supplied language', () {
      final manager = LanguageManager(Language.spanish);

      expect(manager.currentLanguage, Language.spanish);
    });

    test('should default to English when no language is supplied', () {
      final manager = LanguageManager();

      expect(manager.currentLanguage, Language.english);
    });

    test('should update current language and notify listeners', () {
      final manager = LanguageManager(Language.english);
      var notifications = 0;

      manager.addListener(() {
        notifications++;
      });

      manager.setLanguage(Language.spanish);

      expect(manager.currentLanguage, Language.spanish);
      expect(notifications, 1);
    });

    test('should not notify listeners when setting the same language', () {
      final manager = LanguageManager(Language.english);
      var notifications = 0;

      manager.addListener(() {
        notifications++;
      });

      manager.setLanguage(Language.english);

      expect(notifications, 0);
    });

    test('should return native display names for supported languages', () {
      expect(LanguageManager.displayNameFor(Language.english), 'English');
      expect(LanguageManager.displayNameFor(Language.spanish), 'Español');
    });
  });
}
