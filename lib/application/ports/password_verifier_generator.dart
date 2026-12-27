
import 'dart:typed_data';

/// Defines the application-level contract for generating password verifiers.
///
/// Implementations are responsible for generating cryptographic verifiers
/// without exposing the application layer to specific security algorithms.
abstract interface class PasswordVerifierGenerator {
  /// Generates a cryptographic verifier from a password and a salt.
  ///
  /// The implementation must not modify the original password or salt.
  ///
  /// Parameters:
  /// - [password]: Password used as derivation input.
  /// - [salt]: The 16-byte salt associated with the vault.
  ///
  /// Returns the generated password verifier as a byte array.
  ///
  /// Throws [ArgumentError] if the password is empty
  /// or the salt has an invalid length.
  Future<Uint8List> generateVerifier(
      String password,
      Uint8List salt,
      );
}
