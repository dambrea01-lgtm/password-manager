import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/application/ports/vault_storage.dart';

void main() {
  late FakeVaultStorage vaultStorage;

  setUp(() {
    vaultStorage = FakeVaultStorage();
  });

  group('exists', () {
    test('shouldReturnFalseWhenVaultDoesNotExist', () async {
      // Arrange

      // Act
      final result = await vaultStorage.exists();

      // Assert
      expect(result, isFalse);
    });

    test('shouldReturnTrueWhenVaultExists', () async {
      // Arrange
      await vaultStorage.createEmptyVault(createSalt());

      // Act
      final result = await vaultStorage.exists();

      // Assert
      expect(result, isTrue);
    });
  });

  group('createEmptyVault', () {
    test('shouldCreateVaultWhenSaltIsProvided', () async {
      // Arrange
      final salt = createSalt();

      // Act
      await vaultStorage.createEmptyVault(salt);

      // Assert
      expect(await vaultStorage.exists(), isTrue);
    });

    test('shouldStoreProvidedSalt', () async {
      // Arrange
      final salt = createSalt();

      // Act
      await vaultStorage.createEmptyVault(salt);

      // Assert
      expect(vaultStorage.storedSalt, orderedEquals(salt));
    });

    test('shouldPreserveSaltWhenOriginalSaltIsModified', () async {
      // Arrange
      final salt = createSalt();

      // Act
      await vaultStorage.createEmptyVault(salt);
      salt[0] = 255;

      // Assert
      expect(vaultStorage.storedSalt, orderedEquals(createSalt()));
    });

    test('shouldReplacePreviouslyStoredVault', () async {
      // Arrange
      final firstSalt = createSalt();
      final secondSalt = createSalt(firstByte: 99);

      await vaultStorage.createEmptyVault(firstSalt);

      // Act
      await vaultStorage.createEmptyVault(secondSalt);

      // Assert
      expect(vaultStorage.storedSalt, orderedEquals(secondSalt));
    });
  });

  group('delete', () {
    test('shouldDeleteExistingVault', () async {
      // Arrange
      await vaultStorage.createEmptyVault(createSalt());

      // Act
      await vaultStorage.delete();

      // Assert
      expect(await vaultStorage.exists(), isFalse);
    });

    test('shouldNotThrowWhenDeletingNonExistingVault', () async {
      // Arrange

      // Act
      await vaultStorage.delete();

      // Assert
      expect(await vaultStorage.exists(), isFalse);
    });
  });
}

Uint8List createSalt({int firstByte = 1}) {
  return Uint8List(16)..[0] = firstByte;
}

class FakeVaultStorage implements VaultStorage {
  Uint8List? _salt;

  Uint8List? get storedSalt {
    final salt = _salt;
    return salt == null ? null : Uint8List.fromList(salt);
  }

  @override
  Future<bool> exists() async {
    return _salt != null;
  }

  @override
  Future<void> createEmptyVault(Uint8List salt) async {
    _salt = Uint8List.fromList(salt);
  }

  @override
  Future<void> delete() async {
    _salt = null;
  }
}