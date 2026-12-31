import 'dart:typed_data';

import 'package:cryptography/cryptography.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/application/ports/master_key_derivation.dart';
import 'package:password_manager/application/services/vault_session.dart';

void main() {
  group('VaultSession', () {
    late FakeMasterKeyDerivation keyDerivation;
    late VaultSession session;
    late SecretKey testKey;

    setUp(() {
      keyDerivation = FakeMasterKeyDerivation();
      session = VaultSession(keyDerivation);
      testKey = SecretKey(List<int>.filled(32, 1));
    });

    test('should start in locked state', () {
      // Arrange
      // The session is created in setUp.

      // Act
      final isUnlocked = session.isUnlocked;

      // Assert
      expect(isUnlocked, isFalse);
    });

    test('should derive master key when unlocking', () async {
      // Arrange
      keyDerivation.keyToReturn = testKey;
      final password = 'TestMasterPassword123!';
      final salt = Uint8List(16);

      // Act
      await session.unlock(password, salt);

      // Assert
      expect(session.isUnlocked, isTrue);
      expect(session.getMasterKey(), same(testKey));
    });

    test('should pass password and salt to key derivation', () async {
      // Arrange
      final password = 'TestMasterPassword123!';
      final salt = Uint8List.fromList(List<int>.generate(16, (i) => i));

      // Act
      await session.unlock(password, salt);

      // Assert
      expect(keyDerivation.receivedPassword, password);
      expect(keyDerivation.receivedSalt, orderedEquals(salt));
    });

    test('should preserve salt without modifying it', () async {
      // Arrange
      final salt = Uint8List.fromList(List<int>.generate(16, (i) => i));
      final originalSalt = Uint8List.fromList(salt);

      // Act
      await session.unlock('TestMasterPassword123!', salt);

      // Assert
      expect(salt, orderedEquals(originalSalt));
    });

    test('should expose master key after unlocking', () async {
      // Arrange
      keyDerivation.keyToReturn = testKey;

      // Act
      await session.unlock('TestMasterPassword123!', Uint8List(16));

      // Assert
      expect(session.getMasterKey(), same(testKey));
    });

    test('should throw StateError when accessing key while locked', () {
      // Arrange
      // The session starts locked.

      // Act
      // Assert
      expect(
            () => session.getMasterKey(),
        throwsA(isA<StateError>()),
      );
    });

    test('should lock an unlocked session', () async {
      // Arrange
      await session.unlock(
        'TestMasterPassword123!',
        Uint8List(16),
      );

      // Act
      session.lock();

      // Assert
      expect(session.isUnlocked, isFalse);
      expect(
            () => session.getMasterKey(),
        throwsA(isA<StateError>()),
      );
    });

    test('should allow locking an already locked session', () {
      // Arrange
      // The session starts locked.

      // Act
      session.lock();

      // Assert
      expect(session.isUnlocked, isFalse);
    });

    test('should preserve existing key when derivation fails', () async {
      // Arrange
      keyDerivation.keyToReturn = testKey;

      await session.unlock(
        'TestMasterPassword123!',
        Uint8List(16),
      );

      final previousKey = session.getMasterKey();
      keyDerivation.shouldThrow = true;

      // Act
      await expectLater(
        session.unlock(
          'AnotherMasterPassword123!',
          Uint8List(16),
        ),
        throwsA(isA<StateError>()),
      );

      // Assert
      expect(session.isUnlocked, isTrue);
      expect(session.getMasterKey(), same(previousKey));
    });

    test('should allow unlocking after locking', () async {
      // Arrange
      await session.unlock(
        'TestMasterPassword123!',
        Uint8List(16),
      );

      session.lock();
      keyDerivation.keyToReturn = testKey;

      // Act
      await session.unlock(
        'AnotherMasterPassword123!',
        Uint8List(16),
      );

      // Assert
      expect(session.isUnlocked, isTrue);
      expect(session.getMasterKey(), same(testKey));
    });

    test('should propagate key derivation errors', () async {
      // Arrange
      keyDerivation.shouldThrow = true;

      // Act
      // Assert
      await expectLater(
        session.unlock(
          'TestMasterPassword123!',
          Uint8List(16),
        ),
        throwsA(isA<StateError>()),
      );

      expect(session.isUnlocked, isFalse);
    });

    test('should derive a new key when unlocking an active session', () async {
      // Arrange
      final firstKey = SecretKey(List<int>.filled(32, 1));
      final secondKey = SecretKey(List<int>.filled(32, 2));

      keyDerivation.keyToReturn = firstKey;

      await session.unlock(
        'TestMasterPassword123!',
        Uint8List(16),
      );

      keyDerivation.keyToReturn = secondKey;

      // Act
      await session.unlock(
        'AnotherMasterPassword123!',
        Uint8List(16),
      );

      // Assert
      expect(session.getMasterKey(), same(secondKey));
    });

    test('should remain locked after derivation failure', () async {
      // Arrange
      keyDerivation.shouldThrow = true;

      // Act
      await expectLater(
        session.unlock(
          'TestMasterPassword123!',
          Uint8List(16),
        ),
        throwsA(isA<StateError>()),
      );

      // Assert
      expect(session.isUnlocked, isFalse);
    });

    test('should expose a defensive copy of vault salt while unlocked and clear on lock',
        () async {
      final salt = Uint8List.fromList(List<int>.generate(16, (i) => i + 10));

      expect(() => session.getVaultSalt(), throwsA(isA<StateError>()));

      await session.unlock('TestMasterPassword123!', salt);
      final exposed = session.getVaultSalt();
      expect(exposed, orderedEquals(salt));

      // Mutating caller buffer must not affect cached vault salt.
      exposed.fillRange(0, exposed.length, 0);
      expect(session.getVaultSalt(), orderedEquals(salt));

      session.lock();
      expect(() => session.getVaultSalt(), throwsA(isA<StateError>()));
    });
  });
}

class FakeMasterKeyDerivation implements MasterKeyDerivation {
  SecretKey keyToReturn = SecretKey(List<int>.filled(32, 1));

  String? receivedPassword;
  Uint8List? receivedSalt;

  bool shouldThrow = false;

  @override
  Future<SecretKey> deriveKey(
      String masterPassword,
      Uint8List salt,
      ) async {
    receivedPassword = masterPassword;
    receivedSalt = Uint8List.fromList(salt);

    if (shouldThrow) {
      throw StateError('Key derivation failed.');
    }

    return keyToReturn;
  }
}