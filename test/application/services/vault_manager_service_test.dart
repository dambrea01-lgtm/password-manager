import 'dart:convert';
import 'dart:typed_data';

import 'package:cryptography/cryptography.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/application/ports/master_key_derivation.dart';
import 'package:password_manager/application/ports/password_verification.dart';
import 'package:password_manager/application/ports/password_verifier_generator.dart';
import 'package:password_manager/application/ports/salt_generator.dart';
import 'package:password_manager/application/ports/vault_metadata_storage.dart';
import 'package:password_manager/application/ports/vault_storage.dart';
import 'package:password_manager/application/services/vault_manager_service.dart';
import 'package:password_manager/application/services/vault_scope.dart';
import 'package:password_manager/application/services/vault_service.dart';
import 'package:password_manager/application/services/vault_session.dart';
import 'package:password_manager/application/use_cases/create_credential.dart';
import 'package:password_manager/application/use_cases/delete_credential.dart';
import 'package:password_manager/application/use_cases/find_all_credentials.dart';
import 'package:password_manager/application/use_cases/find_credential_by_id.dart';
import 'package:password_manager/application/use_cases/update_credential.dart';
import 'package:password_manager/domain/entities/vault_metadata.dart';
import 'package:password_manager/infrastructure/repositories/in_memory_credential_repository.dart';
import 'package:password_manager/infrastructure/repositories/in_memory_vault_registry.dart';
import 'package:password_manager/infrastructure/security/master_password_validator.dart';

class _InMemoryVaultStorage implements VaultStorage {
  Uint8List? _salt;

  @override
  Future<bool> exists() async => _salt != null;

  @override
  Future<void> createEmptyVault(Uint8List salt) async {
    _salt = Uint8List.fromList(salt);
  }

  @override
  Future<void> delete() async {
    _salt = null;
  }
}

class _InMemoryMetadataStorage implements VaultMetadataStorage {
  VaultMetadata? _metadata;

  @override
  Future<bool> exists() async => _metadata != null;

  @override
  Future<void> save(VaultMetadata metadata) async {
    _metadata = metadata;
  }

  @override
  Future<VaultMetadata?> load() async => _metadata;

  @override
  Future<void> delete() async {
    _metadata = null;
  }
}

class _FastCrypto
    implements
        SaltGenerator,
        MasterKeyDerivation,
        PasswordVerifierGenerator,
        PasswordVerification {
  int _saltCounter = 1;

  @override
  Uint8List generateSalt() =>
      Uint8List.fromList(List<int>.filled(16, _saltCounter++));

  @override
  Future<SecretKey> deriveKey(String masterPassword, Uint8List salt) async {
    final bytes = List<int>.filled(32, 0);
    final encoded = utf8.encode(masterPassword);
    for (var i = 0; i < encoded.length; i++) {
      bytes[i % 32] ^= encoded[i];
    }
    return SecretKey(bytes);
  }

  @override
  Future<Uint8List> generateVerifier(String password, Uint8List salt) async {
    final bytes = Uint8List(32);
    final encoded = utf8.encode(password);
    for (var i = 0; i < encoded.length; i++) {
      bytes[i % 32] =
          (bytes[i % 32] + encoded[i] + salt[i % salt.length]) & 0xFF;
    }
    return bytes;
  }

  @override
  Future<bool> verifyPassword(
    String password,
    Uint8List salt,
    Uint8List expectedVerifier,
  ) async {
    final actual = await generateVerifier(password, salt);
    for (var i = 0; i < actual.length; i++) {
      if (actual[i] != expectedVerifier[i]) {
        return false;
      }
    }
    return true;
  }
}

void main() {
  const passwordOne = 'MasterPasswordOne123!';
  const passwordTwo = 'MasterPasswordTwo456@';
  const rotatedPassword = 'RotatedPassword789#!';

  late InMemoryVaultRegistry registry;
  late Map<String, VaultScope> scopes;
  late VaultManagerService manager;

  setUp(() {
    registry = InMemoryVaultRegistry();
    scopes = {};
    final crypto = _FastCrypto();
    const validator = MasterPasswordValidator();

    VaultScope buildScope(String vaultId) {
      return scopes.putIfAbsent(vaultId, () {
        final vaultStorage = _InMemoryVaultStorage();
        final metadataStorage = _InMemoryMetadataStorage();
        final session = VaultSession(crypto);
        final repository = InMemoryCredentialRepository();
        final vaultService = VaultService(
          vaultStorage: vaultStorage,
          saltGenerator: crypto,
          vaultMetadataStorage: metadataStorage,
          passwordVerifierGenerator: crypto,
          masterKeyDerivation: crypto,
          passwordVerification: crypto,
          masterPasswordValidation: validator,
          vaultSession: session,
        );

        return VaultScope(
          vaultService: vaultService,
          vaultSession: session,
          createCredential: CreateCredential(repository: repository),
          deleteCredential: DeleteCredential(repository: repository),
          findAllCredentials: FindAllCredentials(repository: repository),
          findCredentialById: FindCredentialById(repository: repository),
          updateCredential: UpdateCredential(repository: repository),
          rotateMasterPassword: (currentPassword, newPassword) async {
            final unlocked = await vaultService.unlockVault(currentPassword);
            final existing = await repository.findAll();
            unlocked.lock();

            final newSalt = crypto.generateSalt();
            final newVerifier =
                await crypto.generateVerifier(newPassword, newSalt);
            await metadataStorage.save(
              VaultMetadata(salt: newSalt, passwordVerifier: newVerifier),
            );
            await vaultStorage.delete();
            await vaultStorage.createEmptyVault(newSalt);

            for (final credential in existing) {
              await repository.save(credential);
            }
          },
          cleanupStorage: () async {
            await vaultStorage.delete();
            await metadataStorage.delete();
            scopes.remove(vaultId);
          },
        );
      });
    }

    manager = VaultManagerService(
      vaultRegistry: registry,
      scopeFactory: buildScope,
      masterPasswordValidation: validator,
    );
  });

  group('VaultManagerService', () {
    test('should create multiple isolated named vaults', () async {
      final first = await manager.createVault(
        name: 'Personal',
        masterPassword: passwordOne,
      );
      await first.scope.createCredential.execute(
        service: 'Gmail',
        username: 'personal@example.com',
        password: 'GmailPassword1!',
      );
      first.scope.vaultSession.lock();

      final second = await manager.createVault(
        name: 'Work',
        masterPassword: passwordTwo,
      );
      await second.scope.createCredential.execute(
        service: 'Jira',
        username: 'work@example.com',
        password: 'JiraPassword2@',
      );
      second.scope.vaultSession.lock();

      final allVaults = await manager.listVaults();
      expect(allVaults.map((v) => v.name).toList(), ['Personal', 'Work']);

      // Verify data isolation between vaults.
      final unlockedFirst = await manager.unlockVault(
        vaultId: first.profile.id,
        masterPassword: passwordOne,
      );
      final firstCredentials = await unlockedFirst.findAllCredentials.execute();
      expect(firstCredentials, hasLength(1));
      expect(firstCredentials.single.service, 'Gmail');

      final unlockedSecond = await manager.unlockVault(
        vaultId: second.profile.id,
        masterPassword: passwordTwo,
      );
      final secondCredentials =
          await unlockedSecond.findAllCredentials.execute();
      expect(secondCredentials, hasLength(1));
      expect(secondCredentials.single.service, 'Jira');
    });

    test('should reject duplicate vault names case-insensitively', () async {
      await manager.createVault(
        name: 'Personal',
        masterPassword: passwordOne,
      );

      await expectLater(
        manager.createVault(
          name: '  personal  ',
          masterPassword: passwordTwo,
        ),
        throwsA(isA<StateError>()),
      );
    });

    test('should rename vault after authenticating current master password',
        () async {
      final created = await manager.createVault(
        name: 'Old Name',
        masterPassword: passwordOne,
      );
      created.scope.vaultSession.lock();

      // Reject wrong master password.
      await expectLater(
        manager.editVault(
          vaultId: created.profile.id,
          currentMasterPassword: passwordTwo,
          newName: 'New Name',
        ),
        throwsA(isA<StateError>()),
      );

      final updated = await manager.editVault(
        vaultId: created.profile.id,
        currentMasterPassword: passwordOne,
        newName: 'New Name',
      );

      expect(updated.id, created.profile.id);
      expect(updated.name, 'New Name');
      expect((await manager.listVaults()).single.name, 'New Name');
    });

    test('should rotate master password while preserving stored credentials',
        () async {
      final created = await manager.createVault(
        name: 'Personal',
        masterPassword: passwordOne,
      );
      await created.scope.createCredential.execute(
        service: 'GitHub',
        username: 'dev',
        password: 'GitHubSecret123!',
      );
      created.scope.vaultSession.lock();

      await manager.editVault(
        vaultId: created.profile.id,
        currentMasterPassword: passwordOne,
        newName: 'Personal Updated',
        newMasterPassword: rotatedPassword,
      );

      // Old password must no longer work.
      await expectLater(
        manager.unlockVault(
          vaultId: created.profile.id,
          masterPassword: passwordOne,
        ),
        throwsA(isA<StateError>()),
      );

      // New password unlocks and preserves credentials.
      final unlocked = await manager.unlockVault(
        vaultId: created.profile.id,
        masterPassword: rotatedPassword,
      );
      final credentials = await unlocked.findAllCredentials.execute();
      expect(credentials, hasLength(1));
      expect(credentials.single.service, 'GitHub');
      expect(credentials.single.password, 'GitHubSecret123!');
    });

    test('should delete selected vault with master password', () async {
      final first = await manager.createVault(
        name: 'Keep',
        masterPassword: passwordOne,
      );
      final second = await manager.createVault(
        name: 'Remove',
        masterPassword: passwordTwo,
      );

      await manager.deleteVault(
        vaultId: second.profile.id,
        masterPassword: passwordTwo,
      );

      final remaining = await manager.listVaults();
      expect(remaining, [first.profile]);
    });

    test('should force-delete vault only when exact confirmation name matches',
        () async {
      final created = await manager.createVault(
        name: 'Forgotten Vault',
        masterPassword: passwordOne,
      );

      await expectLater(
        manager.forceDeleteVault(
          vaultId: created.profile.id,
          confirmationName: 'Wrong Name',
        ),
        throwsArgumentError,
      );

      await manager.forceDeleteVault(
        vaultId: created.profile.id,
        confirmationName: 'Forgotten Vault',
      );

      expect(await manager.listVaults(), isEmpty);
    });
  });
}
