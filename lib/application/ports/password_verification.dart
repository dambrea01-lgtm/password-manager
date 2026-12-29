
import 'dart:typed_data';

/// Defines the application-level contract for verifying a master password.
///
/// Implementations compare a supplied password against a previously
/// generated and stored password verifier.
abstract interface class PasswordVerification {
  /// Checks whether the supplied password matches the expected verifier.
  ///
  /// Parameters:
  /// - [password]: Password to verify.
  /// - [salt]: Salt associated with the stored verifier.
  /// - [expectedVerifier]: Previously stored password verifier.
  ///
  /// Returns `true` if the password matches; otherwise, `false`.
  ///
  /// Throws [ArgumentError] if any required argument is invalid.
  Future<bool> verifyPassword(
      String password,
      Uint8List salt,
      Uint8List expectedVerifier,
      );
}
