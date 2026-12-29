import 'dart:typed_data';

/// Defines the application-level contract for generating cryptographic salts.
///
/// Implementations are responsible for generating secure random salts
/// without exposing the application layer to infrastructure details.
abstract interface class SaltGenerator {
  /// Generates a new cryptographically secure salt.
  ///
  /// Returns a newly generated salt as a byte array.
  Uint8List generateSalt();
}