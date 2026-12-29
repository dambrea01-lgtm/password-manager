import 'dart:io';
import 'dart:typed_data';

import 'package:cryptography/cryptography.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/application/ports/master_key_derivation.dart';
import 'package:password_manager/application/services/vault_session.dart';
import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/infrastructure/persistence/vault_file_storage.dart';
import 'package:password_manager/infrastructure/persistence/vault_json_mapper.dart';
import 'package:password_manager/infrastructure/repositories/encrypted_credential_repository.dart';
import 'package:password_manager/infrastructure/security/credential_encryptor.dart';

class FakeMasterKeyDerivation implements MasterKeyDerivation {
  @override
  Future<SecretKey> deriveKey(String masterPassword, Uint8List salt) async {
    return SecretKey(List<int>.filled(32, 1));
  }
}

void main() {
  late Directory temporaryDirectory;
  late VaultJsonMapper vaultJsonMapper;
  late VaultFileStorage vaultFileStorage;
  late CredentialEncryptor credentialEncryptor;
  late VaultSession vaultSession;
  late EncryptedCredentialRepository repository;

  final Uint8List salt = Uint8List.fromList(List<int>.filled(16, 2));

  setUp(() async {
    temporaryDirectory = await Directory.systemTemp.createTemp(
      'encrypted_credential_repository_test_',
    );

    vaultJsonMapper = VaultJsonMapper();

    vaultFileStorage = VaultFileStorage(
      filePath: File('${temporaryDirectory.path}/vault.json'),
      jsonMapper: vaultJsonMapper,
    );

    credentialEncryptor = CredentialEncryptor();

    vaultSession = VaultSession(FakeMasterKeyDerivation());

    await vaultFileStorage.createEmptyVault(salt);
    await vaultSession.unlock('TestMasterPassword123!', salt);

    repository = EncryptedCredentialRepository(
      vaultFileStorage: vaultFileStorage,
      vaultJsonMapper: vaultJsonMapper,
      credentialEncryptor: credentialEncryptor,
      vaultSession: vaultSession,
    );
  });

  tearDown(() async {
    vaultSession.lock();

    if (await temporaryDirectory.exists()) {
      await temporaryDirectory.delete(recursive: true);
    }
  });

  group('EncryptedCredentialRepository', () {
    group('save', () {
      test('should save a credential', () async {
        // Arrange
        final credential = createCredential(id: 'credential-1');

        // Act
        await repository.save(credential);

        // Assert
        final result = await repository.findById('credential-1');

        expect(result, isNotNull);
        expect(result!.id, credential.id);
        expect(result.service, credential.service);
        expect(result.username, credential.username);
        expect(result.password, credential.password);
      });

      test('should replace an existing credential with the same id',
              () async {
            // Arrange
            final original = createCredential(
              id: 'credential-1',
              password: 'OriginalPassword123!',
            );

            final updated = createCredential(
              id: 'credential-1',
              password: 'UpdatedPassword456!',
            );

            await repository.save(original);

            // Act
            await repository.save(updated);

            // Assert
            final result = await repository.findAll();

            expect(result, hasLength(1));
            expect(result.single.password, 'UpdatedPassword456!');
          });

      test('should preserve the order of credentials when replacing one',
              () async {
            // Arrange
            await repository.save(createCredential(id: 'credential-1'));
            await repository.save(createCredential(id: 'credential-2'));
            await repository.save(createCredential(id: 'credential-3'));

            final updatedSecond = createCredential(
              id: 'credential-2',
              password: 'UpdatedPassword456!',
            );

            // Act
            await repository.save(updatedSecond);

            // Assert
            final result = await repository.findAll();

            expect(
              result.map((credential) => credential.id).toList(),
              ['credential-1', 'credential-2', 'credential-3'],
            );
          });

      test('should throw StateError when the vault is locked', () async {
        // Arrange
        vaultSession.lock();
        final credential = createCredential(id: 'credential-1');

        // Act & Assert
        await expectLater(
          repository.save(credential),
          throwsA(isA<StateError>()),
        );
      });
    });

    group('findAll', () {
      test('should return an empty list when there are no credentials',
              () async {
            // Arrange

            // Act
            final result = await repository.findAll();

            // Assert
            expect(result, isEmpty);
          });

      test('should return all saved credentials in their original order',
              () async {
            // Arrange
            await repository.save(createCredential(id: 'credential-1'));
            await repository.save(createCredential(id: 'credential-2'));
            await repository.save(createCredential(id: 'credential-3'));

            // Act
            final result = await repository.findAll();

            // Assert
            expect(result, hasLength(3));
            expect(
              result.map((credential) => credential.id).toList(),
              ['credential-1', 'credential-2', 'credential-3'],
            );
          });

      test('should return an unmodifiable list', () async {
        // Arrange
        await repository.save(createCredential(id: 'credential-1'));

        // Act
        final result = await repository.findAll();

        // Assert
        expect(
              () => result.add(createCredential(id: 'credential-2')),
          throwsUnsupportedError,
        );
      });

      test('should throw StateError when the vault is locked', () async {
        // Arrange
        vaultSession.lock();

        // Act & Assert
        await expectLater(
          repository.findAll(),
          throwsA(isA<StateError>()),
        );
      });
    });

    group('findById', () {
      test('should return the matching credential', () async {
        // Arrange
        final credential = createCredential(id: 'credential-1');
        await repository.save(credential);

        // Act
        final result = await repository.findById('credential-1');

        // Assert
        expect(result, isNotNull);
        expect(result!.id, credential.id);
        expect(result.service, credential.service);
        expect(result.username, credential.username);
        expect(result.password, credential.password);
      });

      test('should return null when the credential does not exist',
              () async {
            // Arrange

            // Act
            final result = await repository.findById('unknown-id');

            // Assert
            expect(result, isNull);
          });

      test('should throw StateError when the vault is locked', () async {
        // Arrange
        vaultSession.lock();

        // Act & Assert
        await expectLater(
          repository.findById('credential-1'),
          throwsA(isA<StateError>()),
        );
      });
    });

    group('deleteById', () {
      test('should delete the credential with the specified id', () async {
        // Arrange
        await repository.save(createCredential(id: 'credential-1'));
        await repository.save(createCredential(id: 'credential-2'));

        // Act
        await repository.deleteById('credential-1');

        // Assert
        final result = await repository.findAll();

        expect(result, hasLength(1));
        expect(result.single.id, 'credential-2');
      });

      test('should preserve the remaining credentials order', () async {
        // Arrange
        await repository.save(createCredential(id: 'credential-1'));
        await repository.save(createCredential(id: 'credential-2'));
        await repository.save(createCredential(id: 'credential-3'));

        // Act
        await repository.deleteById('credential-2');

        // Assert
        final result = await repository.findAll();

        expect(
          result.map((credential) => credential.id).toList(),
          ['credential-1', 'credential-3'],
        );
      });

      test('should not fail when the credential does not exist', () async {
        // Arrange
        await repository.save(createCredential(id: 'credential-1'));

        // Act
        await repository.deleteById('unknown-id');

        // Assert
        final result = await repository.findAll();

        expect(result, hasLength(1));
        expect(result.single.id, 'credential-1');
      });

      test('should throw StateError when the vault is locked', () async {
        // Arrange
        vaultSession.lock();

        // Act & Assert
        await expectLater(
          repository.deleteById('credential-1'),
          throwsA(isA<StateError>()),
        );
      });
    });
  });
}

Credential createCredential({
  required String id,
  String password = 'CredentialPassword123!',
}) {
  return Credential.restore(
    id: id,
    service: 'Example Service',
    username: 'example-user',
    password: password,
    notes: 'Test credential',
    createdAt: DateTime.utc(2026, 1, 1),
  );
}