
import 'dart:typed_data';

import 'package:cryptography/cryptography.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/infrastructure/security/credential_encryptor.dart';

void main() {
  late CredentialEncryptor encryptor;
  late SecretKey validKey;

  setUp(() {
    encryptor = CredentialEncryptor();
    validKey = SecretKey(Uint8List.fromList(List.filled(32, 1)));
  });

  group('CredentialEncryptor', () {
    group('encrypt', () {
      test('shouldEncryptPlaintextSuccessfully', () async {
        // Arrange
        final plaintext = Uint8List.fromList([1, 2, 3, 4, 5]);

        // Act
        final encryptedData = await encryptor.encrypt(
          plaintext,
          validKey,
        );

        // Assert
        expect(
          encryptedData.length,
          plaintext.length +
              CredentialEncryptor.minimumEncryptedDataLength,
        );
        expect(
          encryptedData.length,
          plaintext.length + 28,
        );
      });

      test('shouldGenerateDifferentIvForEachEncryption', () async {
        // Arrange
        final plaintext = Uint8List.fromList([1, 2, 3, 4, 5]);

        // Act
        final firstEncryption = await encryptor.encrypt(
          plaintext,
          validKey,
        );
        final secondEncryption = await encryptor.encrypt(
          plaintext,
          validKey,
        );

        // Assert
        final firstIv = firstEncryption.sublist(0, 12);
        final secondIv = secondEncryption.sublist(0, 12);

        expect(firstIv, isNot(orderedEquals(secondIv)));
      });

      test('shouldGenerateDifferentCiphertextForEachEncryption', () async {
        // Arrange
        final plaintext = Uint8List.fromList([1, 2, 3, 4, 5]);

        // Act
        final firstEncryption = await encryptor.encrypt(
          plaintext,
          validKey,
        );
        final secondEncryption = await encryptor.encrypt(
          plaintext,
          validKey,
        );

        // Assert
        expect(
          firstEncryption,
          isNot(orderedEquals(secondEncryption)),
        );
      });

      test('shouldRejectAes128Key', () async {
        // Arrange
        final invalidKey = SecretKey(Uint8List(16));
        final plaintext = Uint8List.fromList([1, 2, 3]);

        // Act
        final operation = encryptor.encrypt(plaintext, invalidKey);

        // Assert
        await expectLater(operation, throwsArgumentError);
      });

      test('shouldRejectAes192Key', () async {
        // Arrange
        final invalidKey = SecretKey(Uint8List(24));
        final plaintext = Uint8List.fromList([1, 2, 3]);

        // Act
        final operation = encryptor.encrypt(plaintext, invalidKey);

        // Assert
        await expectLater(operation, throwsArgumentError);
      });
    });

    group('decrypt', () {
      test('shouldDecryptCiphertextSuccessfully', () async {
        // Arrange
        final plaintext = Uint8List.fromList([10, 20, 30, 40, 50]);
        final encryptedData = await encryptor.encrypt(
          plaintext,
          validKey,
        );

        // Act
        final decryptedData = await encryptor.decrypt(
          encryptedData,
          validKey,
        );

        // Assert
        expect(decryptedData, orderedEquals(plaintext));
      });

      test('shouldDecryptEmptyPlaintextSuccessfully', () async {
        // Arrange
        final plaintext = Uint8List(0);
        final encryptedData = await encryptor.encrypt(
          plaintext,
          validKey,
        );

        // Act
        final decryptedData = await encryptor.decrypt(
          encryptedData,
          validKey,
        );

        // Assert
        expect(decryptedData, isEmpty);
      });

      test('shouldRejectEncryptedDataThatIsTooShort', () async {
        // Arrange
        final encryptedData = Uint8List(27);

        // Act
        final operation = encryptor.decrypt(
          encryptedData,
          validKey,
        );

        // Assert
        await expectLater(operation, throwsArgumentError);
      });

      test('shouldRejectModifiedEncryptedData', () async {
        // Arrange
        final plaintext = Uint8List.fromList([1, 2, 3, 4, 5]);
        final encryptedData = await encryptor.encrypt(
          plaintext,
          validKey,
        );

        // Modify the authentication tag.
        encryptedData[encryptedData.length - 1] ^= 0x01;

        // Act
        final operation = encryptor.decrypt(
          encryptedData,
          validKey,
        );

        // Assert
        await expectLater(operation, throwsA(isA<Exception>()));
      });

      test('shouldRejectDecryptionWithDifferentSecretKey', () async {
        // Arrange
        final plaintext = Uint8List.fromList([1, 2, 3, 4, 5]);
        final encryptedData = await encryptor.encrypt(
          plaintext,
          validKey,
        );
        final differentKey = SecretKey(
          Uint8List.fromList(List.filled(32, 2)),
        );

        // Act
        final operation = encryptor.decrypt(
          encryptedData,
          differentKey,
        );

        // Assert
        await expectLater(operation, throwsA(isA<Exception>()));
      });

      test('shouldRejectAes128KeyDuringDecryption', () async {
        // Arrange
        final invalidKey = SecretKey(Uint8List(16));
        final encryptedData = Uint8List(28);

        // Act
        final operation = encryptor.decrypt(
          encryptedData,
          invalidKey,
        );

        // Assert
        await expectLater(operation, throwsArgumentError);
      });

      test('shouldRejectAes192KeyDuringDecryption', () async {
        // Arrange
        final invalidKey = SecretKey(Uint8List(24));
        final encryptedData = Uint8List(28);

        // Act
        final operation = encryptor.decrypt(
          encryptedData,
          invalidKey,
        );

        // Assert
        await expectLater(operation, throwsArgumentError);
      });
    });

    group('encryption format', () {
      test('shouldStoreIvAtTheBeginningOfEncryptedData', () async {
        // Arrange
        final plaintext = Uint8List.fromList([1, 2, 3]);

        // Act
        final encryptedData = await encryptor.encrypt(
          plaintext,
          validKey,
        );

        // Assert
        expect(
          encryptedData.length,
          greaterThanOrEqualTo(
            CredentialEncryptor.minimumEncryptedDataLength,
          ),
        );

        final iv = encryptedData.sublist(0, 12);
        expect(iv.length, CredentialEncryptor.ivLengthBytes);
      });

      test('shouldStoreAuthenticationTagAtTheEndOfEncryptedData', () async {
        // Arrange
        final plaintext = Uint8List.fromList([1, 2, 3]);

        // Act
        final encryptedData = await encryptor.encrypt(
          plaintext,
          validKey,
        );

        // Assert
        final authenticationTag = encryptedData.sublist(
          encryptedData.length -
              CredentialEncryptor.authenticationTagLengthBytes,
        );

        expect(
          authenticationTag.length,
          CredentialEncryptor.authenticationTagLengthBytes,
        );
      });
    });

    group('constants', () {
      test('shouldDefineCorrectCryptographicLengths', () {
        // Arrange
        // Act
        // Assert
        expect(CredentialEncryptor.ivLengthBytes, 12);
        expect(CredentialEncryptor.authenticationTagLengthBytes, 16);
        expect(CredentialEncryptor.aesKeyLengthBytes, 32);
        expect(CredentialEncryptor.minimumEncryptedDataLength, 28);
      });
    });
  });
}
