import 'package:password_manager/domain/entities/credential.dart';

/// Represents the persistence-oriented data structure of a credential.
///
/// This class acts as an intermediate representation between the domain
/// model ([Credential]) and the JSON serialization process.
///
/// It contains the same information as a domain credential, but its
/// responsibility is different: it allows the persistence layer to
/// prepare credential information for serialization and reconstruct
/// the domain entity after deserialization.
///
/// **Security note:** instances of this class contain sensitive information,
/// including passwords, in readable form. They must only be used temporarily
/// in memory during the encryption and decryption process. Their contents
/// must never be written directly to the vault file.
class CredentialData {
  /// Unique identifier of the credential.
  String? id;

  /// Name of the service associated with the credential.
  String? service;

  /// Username or account identifier used to access the service.
  String? username;

  /// Password associated with the service account.
  ///
  /// This value is sensitive and must only exist in readable form
  /// temporarily while processing the credential.
  String? password;

  /// Optional additional information associated with the credential.
  ///
  /// This field may be null or empty if no additional information exists.
  String? notes;

  /// Original date and time when the credential was created.
  ///
  /// Preserving this value ensures that restoring a credential does not
  /// replace its original creation date with the current time.
  DateTime? createdAt;

  /// Creates an empty [CredentialData] instance.
  ///
  /// Fields are populated after construction during deserialization.
  CredentialData();

  /// Creates a [CredentialData] instance from a domain [Credential].
  ///
  /// The original identifier and creation timestamp are preserved.
  /// No new identifier or timestamp is generated.
  ///
  /// The returned object contains sensitive information in readable form.
  /// It must be serialized and encrypted before being persisted.
  ///
  /// Throws [ArgumentError] if [credential] is null.
  factory CredentialData.fromCredential(Credential credential) {
    return CredentialData()
      ..id = credential.id
      ..service = credential.service
      ..username = credential.username
      ..password = credential.password
      ..notes = credential.notes
      ..createdAt = credential.createdAt;
  }

  /// Reconstructs a domain [Credential] from this persistence representation.
  ///
  /// The original identifier and creation timestamp are preserved.
  /// The domain restoration constructor performs the required validation.
  ///
  /// Throws [ArgumentError] if required credential data is missing or invalid.
  Credential toCredential() {
    return Credential.restore(
      id: id!,
      service: service!,
      username: username!,
      password: password!,
      notes: notes,
      createdAt: createdAt!,
    );
  }
}