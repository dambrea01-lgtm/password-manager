
import 'dart:convert';
import 'dart:typed_data';

import 'package:cryptography/cryptography.dart';

import '../../application/ports/password_verification.dart';
import '../../application/ports/password_verifier_generator.dart';

/// Generates and verifies password verifiers used to authenticate
/// access to the password vault.
///
/// This class uses PBKDF2 with HMAC-SHA256 to derive a dedicated
/// authentication verifier from the password and vault salt.
///
/// The verifier is independent of the AES encryption key.
/// Domain separation prevents the same derived key from being
/// reused for different cryptographic purposes.
class PasswordVerifier
    implements PasswordVerifierGenerator, PasswordVerification {
  /// Number of PBKDF2 iterations used for password verification.
  static const int iterationCount = 600000;

  /// Length of the generated verifier in bits.
  static const int verifierLengthBits = 256;

  /// Expected salt length in bytes.
  static const int saltLengthBytes = 16;

  /// Expected verifier length in bytes.
  static const int verifierLengthBytes = verifierLengthBits ~/ 8;

  /// Domain-separation label used exclusively for password verification.
  static const String verifierDomain =
      'PASSWORD_MANAGER_AUTH_VERIFIER_V1';

  /// UTF-8 encoded domain-separation label.
  static final Uint8List _verifierDomainBytes =
  Uint8List.fromList(utf8.encode(verifierDomain));

  /// PBKDF2 algorithm configured with HMAC-SHA256.
  final Pbkdf2 _keyDerivationAlgorithm;

  /// Creates a password verifier generator and validator.
  PasswordVerifier()
      : _keyDerivationAlgorithm = Pbkdf2(
    macAlgorithm: Hmac.sha256(),
    iterations: iterationCount,
    bits: verifierLengthBits,
  );

  /// Generates a password verifier using PBKDF2-HMAC-SHA256.
  ///
  /// The domain-separation label is combined with the original vault salt
  /// to ensure that the authentication verifier differs from the
  /// master encryption key derived by [MasterKeyDerivation].
  ///
  /// Parameters:
  /// - [password]: Password used to generate the verifier.
  /// - [salt]: Unique 16-byte salt associated with the vault.
  ///
  /// Returns a 32-byte password verifier.
  ///
  /// Throws [ArgumentError] if the password is empty or the salt
  /// does not contain exactly 16 bytes.
  /// Throws [StateError] if key derivation fails unexpectedly.
  @override
  Future<Uint8List> generateVerifier(
      String password,
      Uint8List salt,
      ) async {
    _validatePassword(password);
    _validateSalt(salt);

    final passwordBytes = Uint8List.fromList(
      utf8.encode(password),
    );

    final verifierSalt = Uint8List.fromList([
      ..._verifierDomainBytes,
      ...salt,
    ]);

    try {
      final derivedKey = await _keyDerivationAlgorithm.deriveKey(
        secretKey: SecretKey(passwordBytes),
        nonce: verifierSalt,
      );

      final verifierBytes = await derivedKey.extractBytes();

      if (verifierBytes.length != verifierLengthBytes) {
        throw StateError(
          'The password verifier has an invalid length.',
        );
      }

      return Uint8List.fromList(verifierBytes);
    } catch (error) {
      if (error is StateError) {
        rethrow;
      }

      throw StateError(
        'Unable to generate password verifier: $error',
      );
    } finally {
      // Clear temporary password and salt byte arrays.
      passwordBytes.fillRange(0, passwordBytes.length, 0);
      verifierSalt.fillRange(0, verifierSalt.length, 0);
    }
  }

  /// Verifies whether the supplied password matches an expected verifier.
  ///
  /// A new verifier is generated and compared with the stored verifier
  /// using a comparison that processes all bytes without returning
  /// early when a mismatch is encountered.
  ///
  /// Parameters:
  /// - [password]: Password to verify.
  /// - [salt]: Salt associated with the stored verifier.
  /// - [expectedVerifier]: Previously stored 32-byte verifier.
  ///
  /// Returns `true` if the generated verifier matches;
  /// otherwise, returns `false`.
  ///
  /// Throws [ArgumentError] if the expected verifier has an invalid
  /// length or if the password or salt is invalid.
  @override
  Future<bool> verifyPassword(
      String password,
      Uint8List salt,
      Uint8List expectedVerifier,
      ) async {
    if (expectedVerifier.length != verifierLengthBytes) {
      throw ArgumentError(
        'Expected verifier must contain exactly 32 bytes.',
      );
    }

    final actualVerifier = await generateVerifier(password, salt);

    try {
      return _constantTimeEquals(
        actualVerifier,
        expectedVerifier,
      );
    } finally {
      // Clear the temporary verifier after comparison.
      actualVerifier.fillRange(0, actualVerifier.length, 0);
    }
  }

  /// Compares two byte arrays without returning early on a mismatch.
  ///
  /// Both arrays must have the same length.
  bool _constantTimeEquals(
      Uint8List first,
      Uint8List second,
      ) {
    if (first.length != second.length) {
      return false;
    }

    var difference = 0;

    for (var index = 0; index < first.length; index++) {
      difference |= first[index] ^ second[index];
    }

    return difference == 0;
  }

  /// Validates the password before verifier generation.
  ///
  /// Throws [ArgumentError] if the password is empty.
  void _validatePassword(String password) {
    if (password.isEmpty) {
      throw ArgumentError('Password must not be empty.');
    }
  }

  /// Validates the salt length required by PBKDF2.
  ///
  /// Throws [ArgumentError] if the salt length is invalid.
  void _validateSalt(Uint8List salt) {
    if (salt.length != saltLengthBytes) {
      throw ArgumentError(
        'Salt must contain exactly 16 bytes.',
      );
    }
  }
}
