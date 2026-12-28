
import 'dart:typed_data';

import 'package:cryptography/cryptography.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/application/ports/master_key_derivation.dart';
import 'package:password_manager/application/ports/master_password_validation.dart';
import 'package:password_manager/application/ports/password_verification.dart';
import 'package:password_manager/application/ports/password_verifier_generator.dart';
import 'package:password_manager/application/ports/salt_generator.dart';
import 'package:password_manager/application/ports/vault_metadata_storage.dart';
import 'package:password_manager/application/ports/vault_storage.dart';
import 'package:password_manager/application/services/vault_service.dart';
import 'package:password_manager/application/services/vault_session.dart';
import 'package:password_manager/domain/entities/vault_metadata.dart';

void main() {
  group('VaultService', () {
    group('vaultExists', () {
      test('should return true when vault and metadata exist', () async {
        // Arrange
        final fixture = TestFixture()
          ..vaultStorage.existsValue = true
          ..metadataStorage.existsValue = true;
        final service = fixture.createService();

        // Act
        final result = await service.vaultExists();

        // Assert
        expect(result, isTrue);
      });

      test('should return false when vault does not exist', () async {
        // Arrange
        final fixture = TestFixture()
          ..vaultStorage.existsValue = false
          ..metadataStorage.existsValue = true;
        final service = fixture.createService();

        // Act
        final result = await service.vaultExists();

        // Assert
        expect(result, isFalse);
      });

      test('should return false when metadata does not exist', () async {
        // Arrange
        final fixture = TestFixture()
          ..vaultStorage.existsValue = true
          ..metadataStorage.existsValue = false;
        final service = fixture.createService();

        // Act
        final result = await service.vaultExists();

        // Assert
        expect(result, isFalse);
      });

      test('should return false when neither component exists', () async {
        // Arrange
        final fixture = TestFixture();
        final service = fixture.createService();

        // Act
        final result = await service.vaultExists();

        // Assert
        expect(result, isFalse);
      });
    });

    group('createVault', () {
      test('should create an empty vault with a valid salt', () async {
        // Arrange
        final fixture = TestFixture();
        final service = fixture.createService();

        // Act
        await service.createVault();

        // Assert
        expect(fixture.vaultStorage.createCalls, 1);
        expect(fixture.vaultStorage.receivedSalt, hasLength(16));
        expect(fixture.vaultStorage.existsValue, isTrue);
      });

      test('should throw when a vault already exists', () async {
        // Arrange
        final fixture = TestFixture()
          ..vaultStorage.existsValue = true;
        final service = fixture.createService();

        // Act
        final result = service.createVault();

        // Assert
        await expectLater(result, throwsA(isA<StateError>()));
        expect(fixture.saltGenerator.generateCalls, 0);
      });

      test('should throw when metadata already exists', () async {
        // Arrange
        final fixture = TestFixture()
          ..metadataStorage.existsValue = true;
        final service = fixture.createService();

        // Act
        final result = service.createVault();

        // Assert
        await expectLater(result, throwsA(isA<StateError>()));
        expect(fixture.saltGenerator.generateCalls, 0);
      });

      test('should throw when generated salt has an invalid length', () async {
        // Arrange
        final fixture = TestFixture()
          ..saltGenerator.salt = Uint8List(15);
        final service = fixture.createService();

        // Act
        final result = service.createVault();

        // Assert
        await expectLater(result, throwsA(isA<StateError>()));
        expect(fixture.vaultStorage.createCalls, 0);
      });

      test('should clear generated salt after creation', () async {
        // Arrange
        final fixture = TestFixture();
        final generatedSalt = fixture.saltGenerator.salt;
        final service = fixture.createService();

        // Act
        await service.createVault();

        // Assert
        expect(generatedSalt, everyElement(0));
      });

      test('should clear generated salt when creation fails', () async {
        // Arrange
        final fixture = TestFixture()
          ..vaultStorage.createError = StateError('Storage failure.');
        final generatedSalt = fixture.saltGenerator.salt;
        final service = fixture.createService();

        // Act
        final result = service.createVault();

        // Assert
        await expectLater(result, throwsA(isA<StateError>()));
        expect(generatedSalt, everyElement(0));
      });
    });

    group('createPasswordProtectedVault', () {
      test('should create a password-protected vault', () async {
        // Arrange
        final fixture = TestFixture();
        final service = fixture.createService();

        // Act
        await service.createPasswordProtectedVault('ValidPassword123!');

        // Assert
        expect(fixture.passwordValidation.validateCalls, 1);
        expect(fixture.verifierGenerator.generateCalls, 1);
        expect(fixture.metadataStorage.saveCalls, 1);
        expect(fixture.vaultStorage.createCalls, 1);
        expect(fixture.metadataStorage.metadata, isNotNull);
        expect(fixture.vaultStorage.existsValue, isTrue);
      });

      test('should validate the password before generating a salt', () async {
        // Arrange
        final fixture = TestFixture();
        final service = fixture.createService();

        // Act
        await service.createPasswordProtectedVault('ValidPassword123!');

        // Assert
        expect(fixture.passwordValidation.validateCalls, 1);
        expect(fixture.saltGenerator.generateCalls, 1);
      });

      test('should throw when password validation is not configured', () async {
        // Arrange
        final fixture = TestFixture();
        final service = fixture.createService(
          includePasswordValidation: false,
        );

        // Act
        final result = service.createPasswordProtectedVault(
          'ValidPassword123!',
        );

        // Assert
        await expectLater(result, throwsA(isA<StateError>()));
        expect(fixture.saltGenerator.generateCalls, 0);
      });

      test('should propagate password validation errors', () async {
        // Arrange
        final fixture = TestFixture()
          ..passwordValidation.validationError =
          ArgumentError('Invalid password.');
        final service = fixture.createService();

        // Act
        final result = service.createPasswordProtectedVault(
          'InvalidPassword',
        );

        // Assert
        await expectLater(result, throwsA(isA<ArgumentError>()));
        expect(fixture.saltGenerator.generateCalls, 0);
      });

      test('should throw when a vault already exists', () async {
        // Arrange
        final fixture = TestFixture()
          ..vaultStorage.existsValue = true;
        final service = fixture.createService();

        // Act
        final result = service.createPasswordProtectedVault(
          'ValidPassword123!',
        );

        // Assert
        await expectLater(result, throwsA(isA<StateError>()));
        expect(fixture.verifierGenerator.generateCalls, 0);
      });

      test('should throw when generated salt has an invalid length', () async {
        // Arrange
        final fixture = TestFixture()
          ..saltGenerator.salt = Uint8List(15);
        final service = fixture.createService();

        // Act
        final result = service.createPasswordProtectedVault(
          'ValidPassword123!',
        );

        // Assert
        await expectLater(result, throwsA(isA<StateError>()));
        expect(fixture.verifierGenerator.generateCalls, 0);
      });

      test('should throw when generated verifier has an invalid length',
              () async {
            // Arrange
            final fixture = TestFixture()
              ..verifierGenerator.verifier = Uint8List(31);
            final service = fixture.createService();

            // Act
            final result = service.createPasswordProtectedVault(
              'ValidPassword123!',
            );

            // Assert
            await expectLater(result, throwsA(isA<StateError>()));
            expect(fixture.metadataStorage.saveCalls, 0);
            expect(fixture.vaultStorage.createCalls, 0);
          });

      test('should delete metadata when vault creation fails', () async {
        // Arrange
        final fixture = TestFixture()
          ..vaultStorage.createError = StateError('Creation failed.');
        final service = fixture.createService();

        // Act
        final result = service.createPasswordProtectedVault(
          'ValidPassword123!',
        );

        // Assert
        await expectLater(result, throwsA(isA<StateError>()));
        expect(fixture.metadataStorage.saveCalls, 1);
        expect(fixture.metadataStorage.deleteCalls, 1);
        expect(fixture.metadataStorage.existsValue, isFalse);
      });

      test('should throw VaultCreationException when rollback fails',
              () async {
            // Arrange
            final fixture = TestFixture()
              ..vaultStorage.createError = StateError('Creation failed.')
              ..metadataStorage.deleteError = StateError('Rollback failed.');
            final service = fixture.createService();

            // Act
            final result = service.createPasswordProtectedVault(
              'ValidPassword123!',
            );

            // Assert
            await expectLater(
              result,
              throwsA(
                isA<VaultCreationException>()
                    .having(
                      (error) => error.creationError,
                  'creationError',
                  isA<StateError>(),
                )
                    .having(
                      (error) => error.rollbackError,
                  'rollbackError',
                  isA<StateError>(),
                ),
              ),
            );
          });

      test('should clear salt and verifier after creation', () async {
        // Arrange
        final fixture = TestFixture();
        final generatedSalt = fixture.saltGenerator.salt;
        final generatedVerifier = fixture.verifierGenerator.verifier;
        final service = fixture.createService();

        // Act
        await service.createPasswordProtectedVault('ValidPassword123!');

        // Assert
        expect(generatedSalt, everyElement(0));
        expect(generatedVerifier, everyElement(0));
      });
    });

    group('getMasterPasswordValidationErrors', () {
      test('should return validation errors', () {
        // Arrange
        final fixture = TestFixture()
          ..passwordValidation.validationErrors = [
            'Password is too short.',
          ];
        final service = fixture.createService();

        // Act
        final result = service.getMasterPasswordValidationErrors('short');

        // Assert
        expect(result, ['Password is too short.']);
      });

      test('should return an empty list for a valid password', () {
        // Arrange
        final fixture = TestFixture();
        final service = fixture.createService();

        // Act
        final result = service.getMasterPasswordValidationErrors(
          'ValidPassword123!',
        );

        // Assert
        expect(result, isEmpty);
      });

      test('should throw when password validation is not configured', () {
        // Arrange
        final fixture = TestFixture();
        final service = fixture.createService(
          includePasswordValidation: false,
        );

        // Act
        List<String> getValidationErrors() {
          return service.getMasterPasswordValidationErrors(
            'ValidPassword123!',
          );
        }

        // Assert
        expect(
          getValidationErrors,
          throwsA(isA<StateError>()),
        );
      });
    });

    group('unlockVault', () {
      test('should reject an empty password', () async {
        // Arrange
        final fixture = TestFixture();
        final service = fixture.createService();

        // Act
        final result = service.unlockVault('');

        // Assert
        await expectLater(result, throwsA(isA<ArgumentError>()));
      });

      test('should reject a whitespace-only password', () async {
        // Arrange
        final fixture = TestFixture();
        final service = fixture.createService();

        // Act
        final result = service.unlockVault('   ');

        // Assert
        await expectLater(result, throwsA(isA<ArgumentError>()));
      });

      test('should throw when master key derivation is not configured',
              () async {
            // Arrange
            final fixture = TestFixture();
            final service = fixture.createService(
              includeMasterKeyDerivation: false,
            );

            // Act
            final result = service.unlockVault('ValidPassword123!');

            // Assert
            await expectLater(result, throwsA(isA<StateError>()));
          });

      test('should throw when password verification is not configured',
              () async {
            // Arrange
            final fixture = TestFixture();
            final service = fixture.createService(
              includePasswordVerification: false,
            );

            // Act
            final result = service.unlockVault('ValidPassword123!');

            // Assert
            await expectLater(result, throwsA(isA<StateError>()));
          });

      test('should throw when vault does not exist', () async {
        // Arrange
        final fixture = TestFixture();
        final service = fixture.createService();

        // Act
        final result = service.unlockVault('ValidPassword123!');

        // Assert
        await expectLater(result, throwsA(isA<StateError>()));
        expect(fixture.metadataStorage.loadCalls, 0);
      });

      test('should throw when metadata does not exist', () async {
        // Arrange
        final fixture = TestFixture()
          ..vaultStorage.existsValue = true;
        final service = fixture.createService();

        // Act
        final result = service.unlockVault('ValidPassword123!');

        // Assert
        await expectLater(result, throwsA(isA<StateError>()));
        expect(fixture.verification.verifyCalls, 0);
      });

      test('should throw when the password is incorrect', () async {
        // Arrange
        final fixture = TestFixture()
          ..verification.passwordMatches = false;
        fixture.configureExistingVault();
        final service = fixture.createService();

        // Act
        final result = service.unlockVault('WrongPassword123!');

        // Assert
        await expectLater(result, throwsA(isA<StateError>()));
        expect(fixture.keyDerivation.deriveCalls, 0);
      });

      test('should verify the password before deriving the master key',
              () async {
            // Arrange
            final fixture = TestFixture();
            fixture.configureExistingVault();
            final service = fixture.createService();

            // Act
            await service.unlockVault('ValidPassword123!');

            // Assert
            expect(fixture.verification.verifyCalls, 1);
            expect(fixture.keyDerivation.deriveCalls, 1);
          });

      test('should return an unlocked vault session', () async {
        // Arrange
        final fixture = TestFixture();
        fixture.configureExistingVault();
        final service = fixture.createService();

        // Act
        final session = await service.unlockVault('ValidPassword123!');

        // Assert
        expect(session, isA<VaultSession>());
        expect(session.isUnlocked, isTrue);
      });

      test('should return the injected vault session when provided',
              () async {
            // Arrange
            final fixture = TestFixture();
            fixture.configureExistingVault();
            final injectedSession = VaultSession(fixture.keyDerivation);
            final service = fixture.createService(
              vaultSession: injectedSession,
            );

            // Act
            final session = await service.unlockVault('ValidPassword123!');

            // Assert
            expect(identical(session, injectedSession), isTrue);
            expect(injectedSession.isUnlocked, isTrue);
          });

      test('should propagate password verification errors', () async {
        // Arrange
        final fixture = TestFixture()
          ..verification.verificationError =
          StateError('Verification failed.');
        fixture.configureExistingVault();
        final service = fixture.createService();

        // Act
        final result = service.unlockVault('ValidPassword123!');

        // Assert
        await expectLater(result, throwsA(isA<StateError>()));
        expect(fixture.keyDerivation.deriveCalls, 0);
      });

      test('should clear metadata copies after successful unlocking',
              () async {
            // Arrange
            final fixture = TestFixture();
            fixture.configureExistingVault();
            final service = fixture.createService();

            // Act
            await service.unlockVault('ValidPassword123!');

            // Assert
            expect(fixture.verification.receivedSalt, everyElement(0));
            expect(
              fixture.verification.receivedVerifier,
              everyElement(0),
            );
          });
    });

    group('deleteVault', () {
      test('should delete the vault and its metadata', () async {
        // Arrange
        final fixture = TestFixture();
        fixture.configureExistingVault();
        final service = fixture.createService();

        // Act
        await service.deleteVault('ValidPassword123!');

        // Assert
        expect(fixture.vaultStorage.deleteCalls, 1);
        expect(fixture.metadataStorage.deleteCalls, 1);
        expect(fixture.vaultStorage.existsValue, isFalse);
        expect(fixture.metadataStorage.existsValue, isFalse);
      });

      test('should lock the session after successful deletion', () async {
        // Arrange
        final fixture = TestFixture();
        fixture.configureExistingVault();
        final session = VaultSession(fixture.keyDerivation);
        final service = fixture.createService(vaultSession: session);

        // Act
        await service.deleteVault('ValidPassword123!');

        // Assert
        expect(session.isUnlocked, isFalse);
      });

      test('should lock the session when vault deletion fails', () async {
        // Arrange
        final fixture = TestFixture()
          ..vaultStorage.deleteError = StateError('Deletion failed.');
        fixture.configureExistingVault();
        final session = VaultSession(fixture.keyDerivation);
        final service = fixture.createService(vaultSession: session);

        // Act
        final result = service.deleteVault('ValidPassword123!');

        // Assert
        await expectLater(result, throwsA(isA<StateError>()));
        expect(session.isUnlocked, isFalse);
        expect(fixture.metadataStorage.deleteCalls, 0);
      });

      test('should lock the session when metadata deletion fails', () async {
        // Arrange
        final fixture = TestFixture()
          ..metadataStorage.deleteError =
          StateError('Metadata deletion failed.');
        fixture.configureExistingVault();
        final session = VaultSession(fixture.keyDerivation);
        final service = fixture.createService(vaultSession: session);

        // Act
        final result = service.deleteVault('ValidPassword123!');

        // Assert
        await expectLater(result, throwsA(isA<StateError>()));
        expect(session.isUnlocked, isFalse);
        expect(fixture.vaultStorage.deleteCalls, 1);
      });
    });
  });
}

class TestFixture {
  final vaultStorage = FakeVaultStorage();
  final saltGenerator = FakeSaltGenerator();
  final metadataStorage = FakeVaultMetadataStorage();
  final verifierGenerator = FakePasswordVerifierGenerator();
  final keyDerivation = FakeMasterKeyDerivation();
  final verification = FakePasswordVerification();
  final passwordValidation = FakeMasterPasswordValidation();

  void configureExistingVault() {
    vaultStorage.existsValue = true;
    metadataStorage.existsValue = true;
    metadataStorage.metadata = VaultMetadata(
      salt: Uint8List.fromList(List<int>.filled(16, 1)),
      passwordVerifier: Uint8List.fromList(List<int>.filled(32, 2)),
    );
  }

  VaultService createService({
    bool includeMasterKeyDerivation = true,
    bool includePasswordVerification = true,
    bool includePasswordValidation = true,
    VaultSession? vaultSession,
  }) {
    return VaultService(
      vaultStorage: vaultStorage,
      saltGenerator: saltGenerator,
      vaultMetadataStorage: metadataStorage,
      passwordVerifierGenerator: verifierGenerator,
      masterKeyDerivation:
      includeMasterKeyDerivation ? keyDerivation : null,
      passwordVerification:
      includePasswordVerification ? verification : null,
      masterPasswordValidation:
      includePasswordValidation ? passwordValidation : null,
      vaultSession: vaultSession,
    );
  }
}

class FakeVaultStorage implements VaultStorage {
  bool existsValue = false;
  int createCalls = 0;
  int deleteCalls = 0;
  Uint8List? receivedSalt;
  Object? createError;
  Object? deleteError;

  @override
  Future<bool> exists() async => existsValue;

  @override
  Future<void> createEmptyVault(Uint8List salt) async {
    createCalls++;

    if (createError != null) {
      throw createError!;
    }

    receivedSalt = Uint8List.fromList(salt);
    existsValue = true;
  }

  @override
  Future<void> delete() async {
    deleteCalls++;

    if (deleteError != null) {
      throw deleteError!;
    }

    existsValue = false;
  }
}

class FakeSaltGenerator implements SaltGenerator {
  Uint8List salt = Uint8List.fromList(
    List<int>.generate(16, (index) => index + 1),
  );

  int generateCalls = 0;

  @override
  Uint8List generateSalt() {
    generateCalls++;
    return salt;
  }
}

class FakeVaultMetadataStorage implements VaultMetadataStorage {
  bool existsValue = false;
  int saveCalls = 0;
  int loadCalls = 0;
  int deleteCalls = 0;
  VaultMetadata? metadata;
  Object? saveError;
  Object? deleteError;

  @override
  Future<bool> exists() async => existsValue;

  @override
  Future<void> save(VaultMetadata metadata) async {
    saveCalls++;

    if (saveError != null) {
      throw saveError!;
    }

    this.metadata = metadata;
    existsValue = true;
  }

  @override
  Future<VaultMetadata?> load() async {
    loadCalls++;
    return metadata;
  }

  @override
  Future<void> delete() async {
    deleteCalls++;

    if (deleteError != null) {
      throw deleteError!;
    }

    metadata = null;
    existsValue = false;
  }
}

class FakePasswordVerifierGenerator
    implements PasswordVerifierGenerator {
  Uint8List verifier = Uint8List.fromList(
    List<int>.generate(32, (index) => index + 1),
  );

  int generateCalls = 0;

  @override
  Future<Uint8List> generateVerifier(
      String password,
      Uint8List salt,
      ) async {
    generateCalls++;
    return verifier;
  }
}

class FakeMasterKeyDerivation implements MasterKeyDerivation {
  int deriveCalls = 0;
  Object? derivationError;

  @override
  Future<SecretKey> deriveKey(
      String masterPassword,
      Uint8List salt,
      ) async {
    deriveCalls++;

    if (derivationError != null) {
      throw derivationError!;
    }

    return SecretKeyData(List<int>.filled(32, 1));
  }
}

class FakePasswordVerification implements PasswordVerification {
  bool passwordMatches = true;
  int verifyCalls = 0;
  Object? verificationError;

  Uint8List? receivedSalt;
  Uint8List? receivedVerifier;

  @override
  Future<bool> verifyPassword(
      String password,
      Uint8List salt,
      Uint8List expectedVerifier,
      ) async {
    verifyCalls++;

    receivedSalt = salt;
    receivedVerifier = expectedVerifier;

    if (verificationError != null) {
      throw verificationError!;
    }

    return passwordMatches;
  }
}

class FakeMasterPasswordValidation
    implements MasterPasswordValidation {
  int validateCalls = 0;
  Object? validationError;
  List<String> validationErrors = [];

  @override
  void validate(String password) {
    validateCalls++;

    if (validationError != null) {
      throw validationError!;
    }
  }

  @override
  List<String> getValidationErrors(String password) {
    return validationErrors;
  }
}
