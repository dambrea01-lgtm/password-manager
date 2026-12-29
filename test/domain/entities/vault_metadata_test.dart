import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/domain/entities/vault_metadata.dart';

/// Unit tests for the [VaultMetadata] entity.
///
/// These tests verify:
/// - Valid metadata construction.
/// - Validation of required binary data lengths.
/// - Defensive copying during construction.
/// - Defensive copying when accessing stored binary data.
///
/// The tests use artificial binary data and do not contain
/// real cryptographic credentials.
void main() {
  /// Verifies that metadata can be created with valid binary data.
  ///
  /// The salt must contain exactly 16 bytes, while the password
  /// verifier must contain exactly 32 bytes.
  test('should create metadata with valid binary data', () {
    // Arrange: Create binary data with the required lengths.
    final salt = Uint8List(16);
    final passwordVerifier = Uint8List(32);

    // Act: Create a VaultMetadata instance.
    final metadata = VaultMetadata(
      salt: salt,
      passwordVerifier: passwordVerifier,
    );

    // Assert: Verify that both values preserve their expected lengths.
    expect(metadata.salt.length, 16);
    expect(metadata.passwordVerifier.length, 32);
  });

  /// Verifies that the original salt cannot modify stored metadata.
  ///
  /// The constructor must create an independent copy of the
  /// supplied salt instead of retaining the original reference.
  test('should protect salt from external modifications', () {
    // Arrange: Create a salt and initialize the metadata entity.
    final salt = Uint8List.fromList(List.filled(16, 1));
    final passwordVerifier = Uint8List(32);

    final metadata = VaultMetadata(
      salt: salt,
      passwordVerifier: passwordVerifier,
    );

    // Act: Modify the original salt after construction.
    salt[0] = 99;

    // Assert: Verify that the internally stored salt remains unchanged.
    expect(metadata.salt[0], 1);
  });

  /// Verifies that the original password verifier cannot modify
  /// the metadata stored inside the entity.
  ///
  /// The constructor must create an independent copy of the
  /// supplied password verifier.
  test('should protect password verifier from external modifications', () {
    // Arrange: Create a verifier and initialize the metadata entity.
    final salt = Uint8List(16);
    final passwordVerifier = Uint8List.fromList(List.filled(32, 2));

    final metadata = VaultMetadata(
      salt: salt,
      passwordVerifier: passwordVerifier,
    );

    // Act: Modify the original password verifier.
    passwordVerifier[0] = 99;

    // Assert: Verify that the internally stored verifier remains unchanged.
    expect(metadata.passwordVerifier[0], 2);
  });

  /// Verifies that the salt getter returns an independent copy.
  ///
  /// Modifying the returned value must not affect the internal
  /// salt stored by the VaultMetadata entity.
  test('should return an independent copy of the salt', () {
    // Arrange: Create metadata with a predefined salt.
    final metadata = VaultMetadata(
      salt: Uint8List.fromList(List.filled(16, 3)),
      passwordVerifier: Uint8List(32),
    );

    // Act: Retrieve the salt and modify the returned copy.
    final returnedSalt = metadata.salt;
    returnedSalt[0] = 99;

    // Assert: Verify that the original internal salt is unchanged.
    expect(metadata.salt[0], 3);
  });

  /// Verifies that the password verifier getter returns an independent copy.
  ///
  /// Modifying the returned value must not affect the internal
  /// password verifier stored by the entity.
  test('should return an independent copy of the password verifier', () {
    // Arrange: Create metadata with a predefined password verifier.
    final metadata = VaultMetadata(
      salt: Uint8List(16),
      passwordVerifier: Uint8List.fromList(List.filled(32, 4)),
    );

    // Act: Retrieve the verifier and modify the returned copy.
    final returnedVerifier = metadata.passwordVerifier;
    returnedVerifier[0] = 99;

    // Assert: Verify that the internal verifier remains unchanged.
    expect(metadata.passwordVerifier[0], 4);
  });

  /// Verifies that a salt with an invalid length is rejected.
  ///
  /// A cryptographic salt must contain exactly 16 bytes.
  test('should throw an ArgumentError when salt length is invalid', () {
    // Arrange: Create a salt with an invalid length.
    final invalidSalt = Uint8List(15);
    final validVerifier = Uint8List(32);

    // Act: Attempt to construct metadata with the invalid salt.

    // Assert: Verify that the constructor throws an ArgumentError.
    expect(
          () => VaultMetadata(
        salt: invalidSalt,
        passwordVerifier: validVerifier,
      ),
      throwsArgumentError,
    );
  });

  /// Verifies that a password verifier with an invalid length is rejected.
  ///
  /// A password verifier must contain exactly 32 bytes.
  test(
    'should throw an ArgumentError when password verifier length is invalid',
        () {
      // Arrange: Create a verifier with an invalid length.
      final validSalt = Uint8List(16);
      final invalidVerifier = Uint8List(31);

      // Act: Attempt to construct metadata with the invalid verifier.

      // Assert: Verify that the constructor throws an ArgumentError.
      expect(
            () => VaultMetadata(
          salt: validSalt,
          passwordVerifier: invalidVerifier,
        ),
        throwsArgumentError,
      );
    },
  );

  /// Verifies that an empty salt is rejected.
  ///
  /// An empty salt does not satisfy the required 16-byte length.
  test('should throw an ArgumentError when salt is empty', () {
    // Arrange: Create an empty salt and a valid verifier.
    final emptySalt = Uint8List(0);
    final validVerifier = Uint8List(32);

    // Act: Attempt to construct metadata with the empty salt.

    // Assert: Verify that the constructor rejects the invalid salt.
    expect(
          () => VaultMetadata(
        salt: emptySalt,
        passwordVerifier: validVerifier,
      ),
      throwsArgumentError,
    );
  });

  /// Verifies that an empty password verifier is rejected.
  ///
  /// An empty verifier does not satisfy the required 32-byte length.
  test('should throw an ArgumentError when password verifier is empty', () {
    // Arrange: Create a valid salt and an empty verifier.
    final validSalt = Uint8List(16);
    final emptyVerifier = Uint8List(0);

    // Act: Attempt to construct metadata with the empty verifier.

    // Assert: Verify that the constructor rejects the invalid verifier.
    expect(
          () => VaultMetadata(
        salt: validSalt,
        passwordVerifier: emptyVerifier,
      ),
      throwsArgumentError,
    );
  });


  /// Verifies that a salt longer than 16 bytes is rejected.
  test('should throw an ArgumentError when salt exceeds required length', () {
    // Arrange: Create a salt containing 17 bytes.
    final invalidSalt = Uint8List(17);
    final validVerifier = Uint8List(32);

    // Act and Assert: Verify that the invalid salt is rejected.
    expect(
          () => VaultMetadata(
        salt: invalidSalt,
        passwordVerifier: validVerifier,
      ),
      throwsArgumentError,
    );
  });

  /// Verifies that a password verifier longer than 32 bytes is rejected.
  test(
    'should throw an ArgumentError when password verifier exceeds required length',
        () {
      // Arrange: Create a verifier containing 33 bytes.
      final validSalt = Uint8List(16);
      final invalidVerifier = Uint8List(33);

      // Act and Assert: Verify that the invalid verifier is rejected.
      expect(
            () => VaultMetadata(
          salt: validSalt,
          passwordVerifier: invalidVerifier,
        ),
        throwsArgumentError,
      );
    },
  );

  /// Verifies that separate metadata instances preserve independent data.
  test('should maintain independent metadata instances', () {
    // Arrange: Create shared input arrays with known values.
    final salt = Uint8List(16)..[0] = 10;
    final verifier = Uint8List(32)..[0] = 20;

    final firstMetadata = VaultMetadata(
      salt: salt,
      passwordVerifier: verifier,
    );

    final secondMetadata = VaultMetadata(
      salt: salt,
      passwordVerifier: verifier,
    );

    // Act: Modify the original input arrays.
    salt[0] = 99;
    verifier[0] = 88;

    // Assert: Both instances must preserve their original values.
    expect(firstMetadata.salt[0], 10);
    expect(firstMetadata.passwordVerifier[0], 20);
    expect(secondMetadata.salt[0], 10);
    expect(secondMetadata.passwordVerifier[0], 20);
  });

}