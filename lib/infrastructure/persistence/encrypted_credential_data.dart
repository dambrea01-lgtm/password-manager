import 'dart:typed_data';

/// Represents the storage model of a single encrypted credential.
///
/// This class belongs to the infrastructure persistence layer. Its
/// responsibility is to represent the information required to store
/// one credential in the vault file without exposing sensitive
/// information in plain text.
///
/// Unlike the [Credential] domain model, this class stores only
/// the credential identifier and its encrypted binary data.
///
/// The encrypted data includes the Initialization Vector (IV)
/// and the authenticated ciphertext.
///
/// Defensive copying prevents external code from modifying the
/// internal encrypted data through references to the original
/// or returned arrays.
///
/// This class does not perform encryption or decryption.
/// Those operations are delegated to [CredentialEncryptor].
class EncryptedCredentialData {
  /// Creates an encrypted credential storage model.
  ///
  /// The [id] must not be null.
  /// The [encryptedData] must not be null.
  ///
  /// A defensive copy of [encryptedData] is created during construction.
  ///
  /// Throws [ArgumentError] if [id] or [encryptedData] is null.
  EncryptedCredentialData({
    required this.id,
    required Uint8List encryptedData,
  }) : _encryptedData = Uint8List.fromList(encryptedData);

  /// The unique identifier of the original credential.
  ///
  /// This value corresponds to the UUID used by the Java implementation.
  final String id;

  /// Internal encrypted credential data.
  ///
  /// This field is kept private to prevent external modifications.
  final Uint8List _encryptedData;

  /// Returns a defensive copy of the encrypted credential data.
  ///
  /// The returned array can be modified without affecting
  /// the data retained internally by this object.
  Uint8List get encryptedData => Uint8List.fromList(_encryptedData);
}