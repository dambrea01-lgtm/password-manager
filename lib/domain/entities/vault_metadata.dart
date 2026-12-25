import 'dart:typed_data';

/// Represents the security metadata associated with a password vault.
///
/// This entity stores the cryptographic salt and password verifier
/// required for master password validation.
///
/// The original master password and derived master key are never
/// stored in this entity.
///
/// The salt is used during master key derivation, while the password
/// verifier is independently derived for authentication purposes.
///
/// Both values are protected through defensive copying to prevent
/// external modifications of the internal binary data.
class VaultMetadata {
  /// Required length of the cryptographic salt in bytes.
  static const int saltLength = 16;

  /// Required length of the password verifier in bytes.
  static const int passwordVerifierLength = 32;

  /// Internal copy of the cryptographic salt.
  final Uint8List _salt;

  /// Internal copy of the password verifier.
  final Uint8List _passwordVerifier;

  /// Creates a new instance of vault security metadata.
  ///
  /// Both binary values are validated and copied before being stored.
  ///
  /// The salt must contain exactly [saltLength] bytes.
  /// The password verifier must contain exactly
  /// [passwordVerifierLength] bytes.
  ///
  /// Parameters:
  /// - [salt]: Cryptographic salt used during key derivation.
  /// - [passwordVerifier]: Cryptographic password verifier.
  ///
  /// Throws [ArgumentError] if either value is null or has
  /// an invalid length.
  VaultMetadata({
    required Uint8List salt,
    required Uint8List passwordVerifier,
  })  : _salt = _validateAndCopy(
    salt,
    saltLength,
    'Salt',
  ),
        _passwordVerifier = _validateAndCopy(
          passwordVerifier,
          passwordVerifierLength,
          'Password verifier',
        );

  /// Returns a defensive copy of the cryptographic salt.
  ///
  /// Returning a new copy prevents external code from modifying
  /// the internal salt stored by this entity.
  ///
  /// Returns a [Uint8List] containing the original salt bytes.
  Uint8List get salt => Uint8List.fromList(_salt);

  /// Returns a defensive copy of the password verifier.
  ///
  /// Returning a new copy prevents external code from modifying
  /// the internal password verifier stored by this entity.
  ///
  /// Returns a [Uint8List] containing the original verifier bytes.
  Uint8List get passwordVerifier =>
      Uint8List.fromList(_passwordVerifier);

  /// Validates and creates an independent copy of binary data.
  ///
  /// The supplied value must not be null and must contain
  /// exactly the expected number of bytes.
  ///
  /// Parameters:
  /// - [value]: Binary data to validate and copy.
  /// - [expectedLength]: Required number of bytes.
  /// - [fieldName]: Name of the field being validated.
  ///
  /// Returns an independent copy of the supplied binary data.
  ///
  /// Throws [ArgumentError] if the value is null or its length
  /// does not match [expectedLength].
  static Uint8List _validateAndCopy(
      Uint8List value,
      int expectedLength,
      String fieldName,
      ) {
    if (value.length != expectedLength) {
      throw ArgumentError(
        '$fieldName must contain exactly $expectedLength bytes.',
      );
    }

    // Create an independent copy to protect the internal data.
    return Uint8List.fromList(value);
  }
}