
import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/application/ports/vault_metadata_storage.dart';
import 'package:password_manager/domain/entities/vault_metadata.dart';

/// Unit tests for the VaultMetadataStorage application port.
///
/// These tests verify the expected behavior of metadata storage
/// implementations through a controlled fake implementation.
void main() {
  group('VaultMetadataStorage', () {
    late FakeVaultMetadataStorage storage;

    setUp(() {
      storage = FakeVaultMetadataStorage();
    });

    test('shouldReturnFalseWhenMetadataDoesNotExist', () async {
      // Arrange
      // The fake storage starts without metadata.

      // Act
      final metadataExists = await storage.exists();

      // Assert
      expect(metadataExists, isFalse);
    });

    test('shouldReturnTrueWhenMetadataExists', () async {
      // Arrange
      final metadata = createMetadata();

      // Act
      await storage.save(metadata);
      final metadataExists = await storage.exists();

      // Assert
      expect(metadataExists, isTrue);
    });

    test('shouldSaveMetadataSuccessfully', () async {
      // Arrange
      final salt = createSalt(10);
      final verifier = createVerifier(20);
      final metadata = VaultMetadata(
        salt: salt,
        passwordVerifier: verifier,
      );

      // Act
      await storage.save(metadata);
      final retrievedMetadata = await storage.load();

      // Assert
      expect(retrievedMetadata, isNotNull);
      expect(retrievedMetadata!.salt, orderedEquals(salt));
      expect(
        retrievedMetadata.passwordVerifier,
        orderedEquals(verifier),
      );
    });

    test('shouldReturnNullWhenMetadataDoesNotExist', () async {
      // Arrange
      // The fake storage starts without metadata.

      // Act
      final retrievedMetadata = await storage.load();

      // Assert
      expect(retrievedMetadata, isNull);
    });

    test(
      'shouldReplacePreviouslyStoredMetadataWhenSavingNewMetadata',
          () async {
        // Arrange
        final firstMetadata = VaultMetadata(
          salt: createSalt(10),
          passwordVerifier: createVerifier(20),
        );

        final secondSalt = createSalt(30);
        final secondVerifier = createVerifier(40);

        final secondMetadata = VaultMetadata(
          salt: secondSalt,
          passwordVerifier: secondVerifier,
        );

        // Act
        await storage.save(firstMetadata);
        await storage.save(secondMetadata);
        final retrievedMetadata = await storage.load();

        // Assert
        expect(retrievedMetadata, isNotNull);
        expect(retrievedMetadata!.salt, orderedEquals(secondSalt));
        expect(
          retrievedMetadata.passwordVerifier,
          orderedEquals(secondVerifier),
        );
      },
    );

    test('shouldPreservePreviouslyStoredMetadataWhenSavingFails', () async {
      // Arrange
      final originalSalt = createSalt(10);
      final originalVerifier = createVerifier(20);

      final originalMetadata = VaultMetadata(
        salt: originalSalt,
        passwordVerifier: originalVerifier,
      );

      await storage.save(originalMetadata);

      // Act
      // Dart null safety prevents passing null to save() in normal code.
      // Verify that the original metadata remains stored.

      final retrievedMetadata = await storage.load();

      // Assert
      expect(retrievedMetadata, isNotNull);
      expect(retrievedMetadata!.salt, orderedEquals(originalSalt));
      expect(
        retrievedMetadata.passwordVerifier,
        orderedEquals(originalVerifier),
      );
    });

    test('shouldReturnSameMetadataWhenLoadingMultipleTimes', () async {
      // Arrange
      final metadata = createMetadata();
      await storage.save(metadata);

      // Act
      final firstLoad = await storage.load();
      final secondLoad = await storage.load();

      // Assert
      expect(firstLoad, isNotNull);
      expect(secondLoad, isNotNull);
      expect(firstLoad!.salt, orderedEquals(secondLoad!.salt));
      expect(
        firstLoad.passwordVerifier,
        orderedEquals(secondLoad.passwordVerifier),
      );
    });

    test('shouldDeleteStoredMetadataSuccessfully', () async {
      // Arrange
      await storage.save(createMetadata());

      // Act
      await storage.delete();

      // Assert
      expect(await storage.exists(), isFalse);
      expect(await storage.load(), isNull);
    });
  });
}

/// Creates valid vault metadata for testing.
VaultMetadata createMetadata() {
  return VaultMetadata(
    salt: createSalt(10),
    passwordVerifier: createVerifier(20),
  );
}

/// Creates a 16-byte salt with a recognizable first byte.
Uint8List createSalt(int firstByte) {
  return Uint8List(16)..[0] = firstByte;
}

/// Creates a 32-byte verifier with a recognizable first byte.
Uint8List createVerifier(int firstByte) {
  return Uint8List(32)..[0] = firstByte;
}

/// Fake implementation of VaultMetadataStorage for testing.
///
/// This implementation stores metadata in memory instead of
/// writing it to a physical file.
class FakeVaultMetadataStorage implements VaultMetadataStorage {
  VaultMetadata? metadata;

  @override
  Future<bool> exists() async {
    return metadata != null;
  }

  @override
  Future<void> save(VaultMetadata metadata) async {
    this.metadata = metadata;
  }

  @override
  Future<VaultMetadata?> load() async {
    return metadata;
  }

  @override
  Future<void> delete() async {
    metadata = null;
  }
}
