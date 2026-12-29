import 'dart:typed_data';

import 'package:cryptography/cryptography.dart';

/// Defines the application-level contract for deriving a master encryption key.
///
/// Implementations are responsible for deriving cryptographic keys
/// without exposing the application layer to infrastructure details.
abstract interface class MasterKeyDerivation {
  /// Derives an encryption key from a master password and salt.
  ///
  /// Parameters:
  /// - [masterPassword]: Master password used as derivation input.
  /// - [salt]: Salt associated with the vault.
  ///
  /// Returns the derived cryptographic secret key.
  Future<SecretKey> deriveKey(String masterPassword, Uint8List salt);
}