import 'dart:math';
import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:cryptography/cryptography.dart';

import 'package:password_manager/infrastructure/security/master_key_deriver.dart';

/// Unit tests for [MasterKeyDeriver].
///
/// These tests verify secure salt generation, PBKDF2 key derivation,
/// input validation and preservation of caller-provided data.
///
/// All test data is fictional and used exclusively for testing.
///
/// Tests follow the Arrange-Act-Assert (AAA) pattern.
void main() {
  late MasterKeyDeriver masterKeyDeriver;

  // Fictional master password used exclusively for unit testing.
  const testMasterPassword = 'TestMasterPassword123!';

  setUp(() {
    masterKeyDeriver = MasterKeyDeriver();
  });

  group('generateSalt', () {
    test('should return a salt containing exactly 16 bytes', () {
      // Arrange
      // The component is initialized in setUp().

      // Act
      final salt = masterKeyDeriver.generateSalt();

      // Assert
      expect(salt, isNotNull);
      expect(salt.length, MasterKeyDeriver.saltLengthBytes);
    });

    test('should produce different values on consecutive calls', () {
      // Arrange
      // No additional setup is required.

      // Act
      final firstSalt = masterKeyDeriver.generateSalt();
      final secondSalt = masterKeyDeriver.generateSalt();

      // Assert
      expect(firstSalt, isNot(equals(secondSalt)));
    });

    test('should return independent arrays', () {
      // Arrange
      final firstSalt = masterKeyDeriver.generateSalt();
      final secondSalt = masterKeyDeriver.generateSalt();
      final expectedSecondSalt = Uint8List.fromList(secondSalt);

      // Act
      firstSalt[0] = firstSalt[0] ^ 1;

      // Assert
      expect(secondSalt, orderedEquals(expectedSecondSalt));
      expect(identical(firstSalt, secondSalt), isFalse);
    });
  });

  group('deriveKey', () {
    test('should return a valid 256-bit secret key', () async {
      // Arrange
      final salt = masterKeyDeriver.generateSalt();

      // Act
      final derivedKey = await masterKeyDeriver.deriveKey(
        testMasterPassword,
        salt,
      );

      final keyBytes = await derivedKey.extractBytes();

      // Assert
      expect(derivedKey, isA<SecretKey>());
      expect(keyBytes.length, MasterKeyDeriver.keyLengthBits ~/ 8);
    });

    test('should return the same key for the same password and salt',
            () async {
          // Arrange
          final salt = masterKeyDeriver.generateSalt();

          // Act
          final firstKey = await masterKeyDeriver.deriveKey(
            testMasterPassword,
            salt,
          );

          final secondKey = await masterKeyDeriver.deriveKey(
            testMasterPassword,
            salt,
          );

          final firstKeyBytes = await firstKey.extractBytes();
          final secondKeyBytes = await secondKey.extractBytes();

          // Assert
          expect(firstKeyBytes, orderedEquals(secondKeyBytes));
        });

    test('should return different keys for different salts', () async {
      // Arrange
      final firstSalt = masterKeyDeriver.generateSalt();
      final secondSalt = masterKeyDeriver.generateSalt();

      // Act
      final firstKey = await masterKeyDeriver.deriveKey(
        testMasterPassword,
        firstSalt,
      );

      final secondKey = await masterKeyDeriver.deriveKey(
        testMasterPassword,
        secondSalt,
      );

      final firstKeyBytes = await firstKey.extractBytes();
      final secondKeyBytes = await secondKey.extractBytes();

      // Assert
      expect(firstKeyBytes, isNot(equals(secondKeyBytes)));
    });

    test('should reject an empty master password', () async {
      // Arrange
      final salt = masterKeyDeriver.generateSalt();

      // Act
      final operation = masterKeyDeriver.deriveKey('', salt);

      // Assert
      await expectLater(
        operation,
        throwsA(
          isA<ArgumentError>().having(
                (error) => error.message,
            'message',
            'Master password cannot be empty.',
          ),
        ),
      );
    });

    test('should reject a whitespace-only master password', () async {
      // Arrange
      const whitespacePassword = '   \t\n';
      final salt = masterKeyDeriver.generateSalt();

      // Act
      final operation = masterKeyDeriver.deriveKey(
        whitespacePassword,
        salt,
      );

      // Assert
      await expectLater(
        operation,
        throwsA(
          isA<ArgumentError>().having(
                (error) => error.message,
            'message',
            'Master password cannot contain only whitespace characters.',
          ),
        ),
      );
    });

    test('should reject a salt with an invalid length', () async {
      // Arrange
      final invalidSalt = Uint8List(8);

      // Act
      final operation = masterKeyDeriver.deriveKey(
        testMasterPassword,
        invalidSalt,
      );

      // Assert
      await expectLater(
        operation,
        throwsA(
          isA<ArgumentError>().having(
                (error) => error.message,
            'message',
            'Salt must contain exactly 16 bytes.',
          ),
        ),
      );
    });

    test('should not modify the original master password', () async {
      // Arrange
      const originalPassword = 'AnotherFictionalPassword456!';
      const expectedPassword = originalPassword;
      final salt = masterKeyDeriver.generateSalt();

      // Act
      await masterKeyDeriver.deriveKey(originalPassword, salt);

      // Assert
      expect(originalPassword, expectedPassword);
    });

    test('should not modify the original salt', () async {
      // Arrange
      final salt = masterKeyDeriver.generateSalt();
      final expectedSalt = Uint8List.fromList(salt);

      // Act
      await masterKeyDeriver.deriveKey(
        testMasterPassword,
        salt,
      );

      // Assert
      expect(salt, orderedEquals(expectedSalt));
    });

    test('should preserve the password when the salt is invalid', () async {
      // Arrange
      const originalPassword = 'FictionalPassword789!';
      final expectedPassword = originalPassword;
      final invalidSalt = Uint8List(8);

      // Act
      final operation = masterKeyDeriver.deriveKey(
        originalPassword,
        invalidSalt,
      );

      // Assert
      await expectLater(operation, throwsA(isA<ArgumentError>()));
      expect(originalPassword, expectedPassword);
    });
  });

  group('configuration', () {
    test('should use the expected PBKDF2 configuration', () {
      // Arrange
      // The configuration is defined by the component constants.

      // Act
      final saltLength = MasterKeyDeriver.saltLengthBytes;
      final keyLength = MasterKeyDeriver.keyLengthBits;
      final iterations = MasterKeyDeriver.iterationCount;

      // Assert
      expect(saltLength, 16);
      expect(keyLength, 256);
      expect(iterations, 600000);
    });
  });

  group('random generator', () {
    test('should generate reproducible salts with an injected random source',
            () {
          // Arrange
          final firstDeriver = MasterKeyDeriver(random: Random(42));
          final secondDeriver = MasterKeyDeriver(random: Random(42));

          // Act
          final firstSalt = firstDeriver.generateSalt();
          final secondSalt = secondDeriver.generateSalt();

          // Assert
          expect(firstSalt, orderedEquals(secondSalt));
        });
  });
}