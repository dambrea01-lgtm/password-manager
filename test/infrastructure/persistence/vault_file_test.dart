import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/infrastructure/persistence/encrypted_credential_data.dart';
import 'package:password_manager/infrastructure/persistence/vault_file.dart';

void main() {
  group('VaultFile', () {
    const int formatVersion = 1;

    Uint8List createSalt() {
      return Uint8List.fromList(List<int>.generate(16, (index) => index));
    }

    EncryptedCredentialData createEncryptedCredential(String id) {
      return EncryptedCredentialData(
        id: id,
        encryptedData: Uint8List.fromList([1, 2, 3, 4]),
      );
    }

    test('should preserve the format version', () {
      // Arrange
      final VaultFile vault = VaultFile(
        formatVersion: formatVersion,
        salt: createSalt(),
        credentials: [],
      );

      // Act
      final int result = vault.formatVersion;

      // Assert
      expect(result, formatVersion);
    });

    test('should preserve the salt', () {
      // Arrange
      final Uint8List salt = createSalt();

      final VaultFile vault = VaultFile(
        formatVersion: formatVersion,
        salt: salt,
        credentials: [],
      );

      // Act
      final Uint8List result = vault.salt;

      // Assert
      expect(result, orderedEquals(salt));
    });

    test('should preserve the encrypted credentials', () {
      // Arrange
      final EncryptedCredentialData credential =
      createEncryptedCredential(
        '550e8400-e29b-41d4-a716-446655440000',
      );

      final VaultFile vault = VaultFile(
        formatVersion: formatVersion,
        salt: createSalt(),
        credentials: [credential],
      );

      // Act
      final List<EncryptedCredentialData> result = vault.credentials;

      // Assert
      expect(result, hasLength(1));
      expect(result.first.id, credential.id);
      expect(
        result.first.encryptedData,
        orderedEquals([1, 2, 3, 4]),
      );
    });

    test('should create a defensive copy of the input salt', () {
      // Arrange
      final Uint8List salt = createSalt();

      final VaultFile vault = VaultFile(
        formatVersion: formatVersion,
        salt: salt,
        credentials: [],
      );

      // Act
      salt[0] = 99;

      // Assert
      expect(vault.salt[0], 0);
    });

    test('should return a defensive copy of the salt', () {
      // Arrange
      final VaultFile vault = VaultFile(
        formatVersion: formatVersion,
        salt: createSalt(),
        credentials: [],
      );

      // Act
      final Uint8List returnedSalt = vault.salt;
      returnedSalt[0] = 99;

      // Assert
      expect(vault.salt[0], 0);
    });

    test('should return a different salt array on each access', () {
      // Arrange
      final VaultFile vault = VaultFile(
        formatVersion: formatVersion,
        salt: createSalt(),
        credentials: [],
      );

      // Act
      final Uint8List firstAccess = vault.salt;
      final Uint8List secondAccess = vault.salt;

      // Assert
      expect(identical(firstAccess, secondAccess), isFalse);
    });

    test('should reject a zero format version', () {
      // Arrange
      // Act
      // Assert
      expect(
            () => VaultFile(
          formatVersion: 0,
          salt: createSalt(),
          credentials: [],
        ),
        throwsA(
          isA<ArgumentError>().having(
                (error) => error.message,
            'message',
            'Vault format version must be greater than zero.',
          ),
        ),
      );
    });

    test('should reject a negative format version', () {
      // Arrange
      // Act
      // Assert
      expect(
            () => VaultFile(
          formatVersion: -1,
          salt: createSalt(),
          credentials: [],
        ),
        throwsA(isA<ArgumentError>()),
      );
    });

    test('should reject a salt shorter than 16 bytes', () {
      // Arrange
      final Uint8List salt = Uint8List(15);

      // Act
      // Assert
      expect(
            () => VaultFile(
          formatVersion: formatVersion,
          salt: salt,
          credentials: [],
        ),
        throwsA(isA<ArgumentError>()),
      );
    });

    test('should reject a salt longer than 16 bytes', () {
      // Arrange
      final Uint8List salt = Uint8List(17);

      // Act
      // Assert
      expect(
            () => VaultFile(
          formatVersion: formatVersion,
          salt: salt,
          credentials: [],
        ),
        throwsA(isA<ArgumentError>()),
      );
    });

    test('should allow an empty credentials list', () {
      // Arrange
      final VaultFile vault = VaultFile(
        formatVersion: formatVersion,
        salt: createSalt(),
        credentials: [],
      );

      // Act
      // Assert
      expect(vault.credentials, isEmpty);
    });

    test('should preserve the insertion order of credentials', () {
      // Arrange
      final List<EncryptedCredentialData> credentials = [
        createEncryptedCredential(
          '550e8400-e29b-41d4-a716-446655440001',
        ),
        createEncryptedCredential(
          '550e8400-e29b-41d4-a716-446655440002',
        ),
        createEncryptedCredential(
          '550e8400-e29b-41d4-a716-446655440003',
        ),
      ];

      final VaultFile vault = VaultFile(
        formatVersion: formatVersion,
        salt: createSalt(),
        credentials: credentials,
      );

      // Act
      final List<String> result =
      vault.credentials.map((credential) => credential.id).toList();

      // Assert
      expect(result, [
        '550e8400-e29b-41d4-a716-446655440001',
        '550e8400-e29b-41d4-a716-446655440002',
        '550e8400-e29b-41d4-a716-446655440003',
      ]);
    });

    test('should create an unmodifiable credentials collection', () {
      // Arrange
      final VaultFile vault = VaultFile(
        formatVersion: formatVersion,
        salt: createSalt(),
        credentials: [
          createEncryptedCredential(
            '550e8400-e29b-41d4-a716-446655440000',
          ),
        ],
      );

      // Act
      // Assert
      expect(
            () => vault.credentials.add(
          createEncryptedCredential(
            '550e8400-e29b-41d4-a716-446655440001',
          ),
        ),
        throwsUnsupportedError,
      );
    });

    test('should not be affected by modifications to the original list', () {
      // Arrange
      final List<EncryptedCredentialData> credentials = [
        createEncryptedCredential(
          '550e8400-e29b-41d4-a716-446655440000',
        ),
      ];

      final VaultFile vault = VaultFile(
        formatVersion: formatVersion,
        salt: createSalt(),
        credentials: credentials,
      );

      // Act
      credentials.clear();

      // Assert
      expect(vault.credentials, hasLength(1));
    });
  });
}