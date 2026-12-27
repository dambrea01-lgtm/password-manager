
import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/infrastructure/security/master_key_deriver.dart';
import 'package:password_manager/infrastructure/security/password_verifier.dart';

void main() {
  late PasswordVerifier passwordVerifier;
  late Uint8List validSalt;

  const validPassword = 'SecureMasterPassword123!';

  setUp(() {
    passwordVerifier = PasswordVerifier();
    validSalt = Uint8List.fromList(List.filled(16, 1));
  });

  group('PasswordVerifier', () {
    group('generateVerifier', () {
      test('shouldGenerateVerifierSuccessfully', () async {
        // Arrange
        // Act
        final verifier = await passwordVerifier.generateVerifier(
          validPassword,
          validSalt,
        );

        // Assert
        expect(
          verifier.length,
          PasswordVerifier.verifierLengthBytes,
        );
      });

      test('shouldGenerateDeterministicVerifierForSameInputs', () async {
        // Arrange
        final firstVerifier = await passwordVerifier.generateVerifier(
          validPassword,
          validSalt,
        );

        // Act
        final secondVerifier = await passwordVerifier.generateVerifier(
          validPassword,
          validSalt,
        );

        // Assert
        expect(
          secondVerifier,
          orderedEquals(firstVerifier),
        );
      });

      test('shouldGenerateDifferentVerifiersForDifferentPasswords', () async {
        // Arrange
        const differentPassword = 'AnotherMasterPassword456!';

        final firstVerifier = await passwordVerifier.generateVerifier(
          validPassword,
          validSalt,
        );

        // Act
        final secondVerifier = await passwordVerifier.generateVerifier(
          differentPassword,
          validSalt,
        );

        // Assert
        expect(
          secondVerifier,
          isNot(orderedEquals(firstVerifier)),
        );
      });

      test('shouldGenerateDifferentVerifiersForDifferentSalts', () async {
        // Arrange
        final firstSalt = Uint8List.fromList(List.filled(16, 1));
        final secondSalt = Uint8List.fromList(List.filled(16, 2));

        final firstVerifier = await passwordVerifier.generateVerifier(
          validPassword,
          firstSalt,
        );

        // Act
        final secondVerifier = await passwordVerifier.generateVerifier(
          validPassword,
          secondSalt,
        );

        // Assert
        expect(
          secondVerifier,
          isNot(orderedEquals(firstVerifier)),
        );
      });

      test('shouldRejectEmptyPassword', () async {
        // Arrange
        const password = '';

        // Act
        final operation = passwordVerifier.generateVerifier(
          password,
          validSalt,
        );

        // Assert
        await expectLater(operation, throwsArgumentError);
      });

      test('shouldRejectInvalidSaltLength', () async {
        // Arrange
        final invalidSalt = Uint8List(15);

        // Act
        final operation = passwordVerifier.generateVerifier(
          validPassword,
          invalidSalt,
        );

        // Assert
        await expectLater(operation, throwsArgumentError);
      });

      test('shouldRejectSaltLongerThanExpected', () async {
        // Arrange
        final invalidSalt = Uint8List(17);

        // Act
        final operation = passwordVerifier.generateVerifier(
          validPassword,
          invalidSalt,
        );

        // Assert
        await expectLater(operation, throwsArgumentError);
      });

      test('shouldNotModifyOriginalSalt', () async {
        // Arrange
        final originalSalt = Uint8List.fromList(
          List.generate(16, (index) => index),
        );
        final saltCopy = Uint8List.fromList(originalSalt);

        // Act
        await passwordVerifier.generateVerifier(
          validPassword,
          originalSalt,
        );

        // Assert
        expect(originalSalt, orderedEquals(saltCopy));
      });

      test('shouldUseExpectedCryptographicConfiguration', () {
        // Arrange
        // Act
        // Assert
        expect(PasswordVerifier.iterationCount, 600000);
        expect(PasswordVerifier.verifierLengthBits, 256);
        expect(PasswordVerifier.verifierLengthBytes, 32);
        expect(PasswordVerifier.saltLengthBytes, 16);
        expect(
          PasswordVerifier.verifierDomain,
          'PASSWORD_MANAGER_AUTH_VERIFIER_V1',
        );
      });
    });

    group('verifyPassword', () {
      test('shouldVerifyCorrectPasswordSuccessfully', () async {
        // Arrange
        final expectedVerifier =
        await passwordVerifier.generateVerifier(
          validPassword,
          validSalt,
        );

        // Act
        final result = await passwordVerifier.verifyPassword(
          validPassword,
          validSalt,
          expectedVerifier,
        );

        // Assert
        expect(result, isTrue);
      });

      test('shouldRejectIncorrectPassword', () async {
        // Arrange
        final expectedVerifier =
        await passwordVerifier.generateVerifier(
          validPassword,
          validSalt,
        );

        // Act
        final result = await passwordVerifier.verifyPassword(
          'IncorrectMasterPassword456!',
          validSalt,
          expectedVerifier,
        );

        // Assert
        expect(result, isFalse);
      });

      test('shouldRejectPasswordWithDifferentSalt', () async {
        // Arrange
        final expectedVerifier =
        await passwordVerifier.generateVerifier(
          validPassword,
          validSalt,
        );

        final differentSalt = Uint8List.fromList(
          List.filled(16, 2),
        );

        // Act
        final result = await passwordVerifier.verifyPassword(
          validPassword,
          differentSalt,
          expectedVerifier,
        );

        // Assert
        expect(result, isFalse);
      });

      test('shouldRejectExpectedVerifierWithInvalidLength', () async {
        // Arrange
        final invalidVerifier = Uint8List(31);

        // Act
        final operation = passwordVerifier.verifyPassword(
          validPassword,
          validSalt,
          invalidVerifier,
        );

        // Assert
        await expectLater(operation, throwsArgumentError);
      });

      test('shouldRejectExpectedVerifierLongerThanExpected', () async {
        // Arrange
        final invalidVerifier = Uint8List(33);

        // Act
        final operation = passwordVerifier.verifyPassword(
          validPassword,
          validSalt,
          invalidVerifier,
        );

        // Assert
        await expectLater(operation, throwsArgumentError);
      });

      test('shouldRejectEmptyPasswordDuringVerification', () async {
        // Arrange
        final expectedVerifier =
        await passwordVerifier.generateVerifier(
          validPassword,
          validSalt,
        );

        // Act
        final operation = passwordVerifier.verifyPassword(
          '',
          validSalt,
          expectedVerifier,
        );

        // Assert
        await expectLater(operation, throwsArgumentError);
      });

      test('shouldRejectInvalidSaltDuringVerification', () async {
        // Arrange
        final invalidSalt = Uint8List(15);
        final expectedVerifier = Uint8List(32);

        // Act
        final operation = passwordVerifier.verifyPassword(
          validPassword,
          invalidSalt,
          expectedVerifier,
        );

        // Assert
        await expectLater(operation, throwsArgumentError);
      });

      test('shouldNotModifyOriginalSaltDuringVerification', () async {
        // Arrange
        final originalSalt = Uint8List.fromList(
          List.generate(16, (index) => index),
        );
        final saltCopy = Uint8List.fromList(originalSalt);

        final expectedVerifier =
        await passwordVerifier.generateVerifier(
          validPassword,
          originalSalt,
        );

        // Act
        await passwordVerifier.verifyPassword(
          validPassword,
          originalSalt,
          expectedVerifier,
        );

        // Assert
        expect(originalSalt, orderedEquals(saltCopy));
      });

      test('shouldNotModifyExpectedVerifier', () async {
        // Arrange
        final expectedVerifier =
        await passwordVerifier.generateVerifier(
          validPassword,
          validSalt,
        );
        final verifierCopy = Uint8List.fromList(expectedVerifier);

        // Act
        await passwordVerifier.verifyPassword(
          validPassword,
          validSalt,
          expectedVerifier,
        );

        // Assert
        expect(
          expectedVerifier,
          orderedEquals(verifierCopy),
        );
      });
    });

    group('domain separation', () {
      test('shouldGenerateDifferentVerifierFromMasterEncryptionKey', () async {
        // Arrange
        final masterKeyDeriver = MasterKeyDeriver();

        final masterKey = await masterKeyDeriver.deriveKey(
          validPassword,
          validSalt,
        );
        final masterKeyBytes = await masterKey.extractBytes();

        // Act
        final verifier = await passwordVerifier.generateVerifier(
          validPassword,
          validSalt,
        );

        // Assert
        expect(
          verifier,
          isNot(orderedEquals(masterKeyBytes)),
        );
      });
    });
  });
}
