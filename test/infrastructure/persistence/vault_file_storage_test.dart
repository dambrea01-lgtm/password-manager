import 'dart:io';
import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/infrastructure/persistence/encrypted_credential_data.dart';
import 'package:password_manager/infrastructure/persistence/vault_file.dart';
import 'package:password_manager/infrastructure/persistence/vault_file_storage.dart';
import 'package:password_manager/infrastructure/persistence/vault_json_mapper.dart';

void main() {
  late Directory temporaryDirectory;
  late File vaultFile;
  late VaultJsonMapper jsonMapper;
  late VaultFileStorage storage;

  final Uint8List testSalt = Uint8List.fromList(
    List<int>.generate(16, (index) => index),
  );

  setUp(() async {
    // Arrange: create an isolated directory for each test.
    temporaryDirectory = await Directory.systemTemp.createTemp(
      'password_manager_test_',
    );

    vaultFile = File(
      '${temporaryDirectory.path}${Platform.pathSeparator}vault.json',
    );

    jsonMapper = VaultJsonMapper();

    storage = VaultFileStorage(
      filePath: vaultFile,
      jsonMapper: jsonMapper,
    );
  });

  tearDown(() async {
    // Clean up all temporary files created during the test.
    if (await temporaryDirectory.exists()) {
      await temporaryDirectory.delete(recursive: true);
    }
  });

  group('exists', () {
    test('shouldReturnFalseWhenVaultFileDoesNotExist', () async {
      // Arrange
      // The vault file has not been created.

      // Act
      final bool result = await storage.exists();

      // Assert
      expect(result, isFalse);
    });

    test('shouldReturnTrueWhenVaultFileExists', () async {
      // Arrange
      await vaultFile.writeAsString('{}');

      // Act
      final bool result = await storage.exists();

      // Assert
      expect(result, isTrue);
    });
  });

  group('save', () {
    test('shouldSaveVaultFileAsJson', () async {
      // Arrange
      final VaultFile expectedVault = VaultFile(
        formatVersion: 1,
        salt: testSalt,
        credentials: [],
      );

      // Act
      await storage.save(expectedVault);

      // Assert
      expect(await vaultFile.exists(), isTrue);

      final String json = await vaultFile.readAsString();

      expect(json, contains('"formatVersion":1'));
      expect(json, contains('"salt"'));
      expect(json, contains('"credentials":[]'));
    });

    test('shouldCreateParentDirectoriesWhenSavingVault', () async {
      // Arrange
      final File nestedVaultFile = File(
        '${temporaryDirectory.path}'
            '${Platform.pathSeparator}nested'
            '${Platform.pathSeparator}vault.json',
      );

      final VaultFileStorage nestedStorage = VaultFileStorage(
        filePath: nestedVaultFile,
        jsonMapper: jsonMapper,
      );

      final VaultFile vault = VaultFile(
        formatVersion: 1,
        salt: testSalt,
        credentials: [],
      );

      // Act
      await nestedStorage.save(vault);

      // Assert
      expect(await nestedVaultFile.exists(), isTrue);
    });

    test('shouldReplaceExistingVaultWhenSaving', () async {
      // Arrange
      final VaultFile originalVault = VaultFile(
        formatVersion: 1,
        salt: testSalt,
        credentials: [],
      );

      await storage.save(originalVault);

      final Uint8List updatedSalt = Uint8List.fromList(
        List<int>.generate(16, (index) => 15 - index),
      );

      final VaultFile updatedVault = VaultFile(
        formatVersion: 2,
        salt: updatedSalt,
        credentials: [],
      );

      // Act
      await storage.save(updatedVault);

      // Assert
      final VaultFile loadedVault = await storage.load();

      expect(loadedVault.formatVersion, 2);
      expect(loadedVault.salt, orderedEquals(updatedSalt));
    });

    test('shouldPreserveEncryptedCredentialsWhenSaving', () async {
      // Arrange
      final EncryptedCredentialData credential =
      EncryptedCredentialData(
        id: '00000000-0000-4000-8000-000000000001',
        encryptedData: Uint8List.fromList([1, 2, 3, 4]),
      );

      final VaultFile expectedVault = VaultFile(
        formatVersion: 1,
        salt: testSalt,
        credentials: [credential],
      );

      // Act
      await storage.save(expectedVault);
      final VaultFile loadedVault = await storage.load();

      // Assert
      expect(loadedVault.credentials, hasLength(1));
      expect(
        loadedVault.credentials.first.id,
        credential.id,
      );
      expect(
        loadedVault.credentials.first.encryptedData,
        orderedEquals([1, 2, 3, 4]),
      );
    });
  });

  group('load', () {
    test('shouldLoadPreviouslySavedVault', () async {
      // Arrange
      final VaultFile expectedVault = VaultFile(
        formatVersion: 1,
        salt: testSalt,
        credentials: [],
      );

      await storage.save(expectedVault);

      // Act
      final VaultFile result = await storage.load();

      // Assert
      expect(result.formatVersion, expectedVault.formatVersion);
      expect(result.salt, orderedEquals(expectedVault.salt));
      expect(result.credentials, isEmpty);
    });

    test('shouldThrowWhenVaultFileDoesNotExist', () async {
      // Arrange
      // The vault file has not been created.

      // Act
      // Assert
      expect(
            () => storage.load(),
        throwsA(isA<FileSystemException>()),
      );
    });

    test('shouldThrowWhenVaultFileContainsInvalidJson', () async {
      // Arrange
      await vaultFile.writeAsString('{invalid json');

      // Act
      // Assert
      expect(
            () => storage.load(),
        throwsA(isA<FormatException>()),
      );
    });
  });

  group('createEmptyVault', () {
    test('shouldCreateVaultWithInitialFormatVersion', () async {
      // Arrange
      // The vault file does not exist.

      // Act
      await storage.createEmptyVault(testSalt);

      // Assert
      final VaultFile result = await storage.load();

      expect(result.formatVersion, 1);
      expect(result.salt, orderedEquals(testSalt));
      expect(result.credentials, isEmpty);
    });

    test('shouldThrowWhenVaultAlreadyExists', () async {
      // Arrange
      await storage.createEmptyVault(testSalt);

      // Act
      // Assert
      expect(
            () => storage.createEmptyVault(testSalt),
        throwsA(isA<FileSystemException>()),
      );
    });

    test('shouldCreateParentDirectoriesWhenCreatingVault', () async {
      // Arrange
      final File nestedVaultFile = File(
        '${temporaryDirectory.path}'
            '${Platform.pathSeparator}nested'
            '${Platform.pathSeparator}vault.json',
      );

      final VaultFileStorage nestedStorage = VaultFileStorage(
        filePath: nestedVaultFile,
        jsonMapper: jsonMapper,
      );

      // Act
      await nestedStorage.createEmptyVault(testSalt);

      // Assert
      expect(await nestedVaultFile.exists(), isTrue);
    });
  });

  group('delete', () {
    test('shouldDeleteExistingVaultFile', () async {
      // Arrange
      await storage.createEmptyVault(testSalt);

      // Act
      await storage.delete();

      // Assert
      expect(await vaultFile.exists(), isFalse);
    });

    test('shouldNotThrowWhenVaultFileDoesNotExist', () async {
      // Arrange
      // The vault file does not exist.

      // Act
      await storage.delete();

      // Assert
      expect(await vaultFile.exists(), isFalse);
    });
  });
}