import 'dart:typed_data';

import 'package:password_manager/infrastructure/persistence/encrypted_credential_data.dart';

/// Represents the complete data structure of a password vault.
///
/// A vault contains a format version, the cryptographic salt required
/// to derive the master encryption key, and a collection of encrypted
/// credentials.
///
/// This class belongs to the persistence layer. It does not contain
/// encryption or decryption logic; those responsibilities belong
/// to the security components.
class VaultFile {
  /// Creates a vault file representation.
  ///
  /// The [formatVersion] must be greater than zero.
  ///
  /// The [salt] must contain exactly 16 bytes.
  ///
  /// The [credentials] collection must not be null or contain null elements.
  ///
  /// A defensive copy of the salt and an unmodifiable copy of the
  /// credentials collection are created during construction.
  ///
  /// Throws [ArgumentError] if the format version or salt is invalid.
  /// Throws [ArgumentError] if the credentials collection contains null.
  VaultFile({
    required this.formatVersion,
    required Uint8List salt,
    required List<EncryptedCredentialData> credentials,
  })  : _salt = Uint8List.fromList(salt),
        credentials = List<EncryptedCredentialData>.unmodifiable(
          credentials,
        ) {
    if (formatVersion <= 0) {
      throw ArgumentError(
        'Vault format version must be greater than zero.',
      );
    }

    if (salt.length != 16) {
      throw ArgumentError(
        'Vault salt must contain exactly 16 bytes.',
      );
    }
  }

  /// The version of the vault file format.
  final int formatVersion;

  /// Internal cryptographic salt.
  ///
  /// This field is kept private to prevent external modifications.
  final Uint8List _salt;

  /// The encrypted credentials stored in the vault.
  ///
  /// This collection cannot be modified after construction.
  final List<EncryptedCredentialData> credentials;

  /// Returns a defensive copy of the cryptographic salt.
  ///
  /// Modifying the returned array does not affect the internal salt.
  Uint8List get salt => Uint8List.fromList(_salt);
}