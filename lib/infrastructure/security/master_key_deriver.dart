import 'dart:math';
import 'dart:typed_data';
import 'dart:convert';

import 'package:cryptography/cryptography.dart';

import '../../application/ports/master_key_derivation.dart';
import '../../application/ports/salt_generator.dart';

/// Implements secure salt generation and master encryption key derivation.
///
/// This class uses PBKDF2 with HMAC-SHA256 to derive a 256-bit
/// cryptographic key from a master password and a random salt.
///
/// The generated key is suitable for use with AES-256 encryption.
///
/// The master password is never stored by this class.
class MasterKeyDeriver implements SaltGenerator, MasterKeyDerivation {
  /// Required length of the generated cryptographic salt in bytes.
  static const int saltLengthBytes = 16;

  /// Required length of the derived encryption key in bits.
  static const int keyLengthBits = 256;

  /// Number of PBKDF2 iterations used during key derivation.
  static const int iterationCount = 600000;

  /// Cryptographically secure random number generator.
  final Random _secureRandom;

  /// PBKDF2 algorithm configured with HMAC-SHA256.
  final Pbkdf2 _keyDerivationAlgorithm;

  /// Creates a master key deriver.
  ///
  /// An optional random generator can be supplied for testing.
  /// Production instances use [Random.secure] by default.
  MasterKeyDeriver({Random? random})
      : _secureRandom = random ?? Random.secure(),
        _keyDerivationAlgorithm = Pbkdf2(
          macAlgorithm: Hmac.sha256(),
          iterations: iterationCount,
          bits: keyLengthBits,
        );

  /// Generates a new cryptographically secure random salt.
  ///
  /// Returns a newly allocated [Uint8List] containing exactly
  /// [saltLengthBytes] random bytes.
  @override
  Uint8List generateSalt() {
    final salt = Uint8List(saltLengthBytes);

    for (var index = 0; index < salt.length; index++) {
      salt[index] = _secureRandom.nextInt(256);
    }

    return salt;
  }

  /// Derives a 256-bit encryption key from a master password and salt.
  ///
  /// The derivation uses PBKDF2-HMAC-SHA256 with
  /// [iterationCount] iterations.
  ///
  /// Parameters:
  /// - [masterPassword]: Master password used as derivation input.
  /// - [salt]: Cryptographic salt associated with the vault.
  ///
  /// Returns the derived cryptographic secret key.
  ///
  /// Throws [ArgumentError] if the password is empty, contains
  /// only whitespace, or the salt has an invalid length.
  /// Throws [StateError] if key derivation fails unexpectedly.
  @override
  Future<SecretKey> deriveKey(
      String masterPassword,
      Uint8List salt,
      ) async {
    _validateMasterPassword(masterPassword);
    _validateSalt(salt);

    final passwordBytes = Uint8List.fromList(
      utf8.encode(masterPassword),
    );

    try {
      final derivedKey = await _keyDerivationAlgorithm.deriveKey(
        secretKey: SecretKey(passwordBytes),
        nonce: Uint8List.fromList(salt),
      );

      final derivedKeyBytes = await derivedKey.extractBytes();

      if (derivedKeyBytes.length != keyLengthBits ~/ 8) {
        throw StateError(
          'The key derivation process returned an invalid key length.',
        );
      }

      return derivedKey;
    } catch (error) {
      if (error is StateError) {
        rethrow;
      }

      throw StateError(
        'Unable to derive the master encryption key: $error',
      );
    } finally {
      // Clears the temporary password byte array after derivation.
      passwordBytes.fillRange(0, passwordBytes.length, 0);
    }
  }

  /// Validates the master password before key derivation.
  ///
  /// The password must not be empty or consist exclusively
  /// of whitespace characters.
  ///
  /// Throws [ArgumentError] if the password is invalid.
  void _validateMasterPassword(String masterPassword) {
    if (masterPassword.isEmpty) {
      throw ArgumentError('Master password cannot be empty.');
    }

    if (masterPassword.trim().isEmpty) {
      throw ArgumentError(
        'Master password cannot contain only whitespace characters.',
      );
    }
  }

  /// Validates the salt length required by PBKDF2.
  ///
  /// The salt must contain exactly [saltLengthBytes] bytes.
  ///
  /// Throws [ArgumentError] if the salt length is invalid.
  void _validateSalt(Uint8List salt) {
    if (salt.length != saltLengthBytes) {
      throw ArgumentError(
        'Salt must contain exactly $saltLengthBytes bytes.',
      );
    }
  }
}