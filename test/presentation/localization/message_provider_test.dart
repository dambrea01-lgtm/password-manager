import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/domain/entities/language.dart';
import 'package:password_manager/presentation/localization/language_manager.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/localization/messages.dart';

void main() {
  group('MessageProvider', () {
    test('should return English messages when fixed language is English', () {
      final provider = MessageProvider.fixed(Language.english);

      expect(provider.getMessage('main.title'), 'Felink');
      expect(
        provider.getMessage('main.subtitle'),
        'Your secrets, under its protection.',
      );
      expect(provider.getMessage('vault.title'), 'My Password Space');
    });

    test('should return Spanish messages when fixed language is Spanish', () {
      final provider = MessageProvider.fixed(Language.spanish);

      expect(provider.getMessage('main.title'), 'Felink');
      expect(
        provider.getMessage('main.subtitle'),
        'Tus secretos, bajo su protección.',
      );
      expect(provider.getMessage('vault.title'), 'Mi espacio de contraseñas');
    });

    test('should reflect runtime language changes via LanguageManager', () {
      final manager = LanguageManager(Language.english);
      final provider = MessageProvider(manager);

      expect(provider.getMessage('main.exit_button'), 'Exit');

      manager.setLanguage(Language.spanish);

      expect(provider.getMessage('main.exit_button'), 'Salir');
    });

    test('should throw ArgumentError when key is empty or blank', () {
      final provider = MessageProvider.fixed(Language.english);

      expect(() => provider.getMessage(''), throwsArgumentError);
      expect(() => provider.getMessage('   '), throwsArgumentError);
    });

    test('should throw ArgumentError when key is unknown', () {
      final provider = MessageProvider.fixed(Language.english);

      expect(
        () => provider.getMessage('non.existent.key'),
        throwsArgumentError,
      );
    });

    test('should have identical key sets in English and Spanish catalogs', () {
      expect(
        englishMessages.keys.toSet(),
        equals(spanishMessages.keys.toSet()),
      );
    });

    test('should localize legacy Default Vault name and preserve custom names',
        () {
      final manager = LanguageManager(Language.english);
      final provider = MessageProvider(manager);

      expect(provider.getVaultDisplayName('Default Vault'), 'Default Vault');
      expect(provider.getVaultDisplayName('Personal'), 'Personal');

      manager.setLanguage(Language.spanish);

      expect(
        provider.getVaultDisplayName('Default Vault'),
        'Bóveda predeterminada',
      );
      expect(provider.getVaultDisplayName('Personal'), 'Personal');
    });
  });
}
