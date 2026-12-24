import 'package:uuid/uuid.dart';

/// Represents a user credential stored in the password manager.
///
/// A credential contains the information required to identify
/// an account and access a particular service.
///
/// Each credential has a unique identifier and an immutable
/// creation timestamp. Its properties cannot be reassigned
/// after the object has been constructed.
///
/// The class provides two constructors:
/// - [Credential] creates a new credential.
/// - [Credential.restore] reconstructs an existing credential
///   using its original identifier and creation timestamp.
class Credential {
  /// UUID generator used to create unique credential identifiers.
  ///
  /// UUID version 4 generates random identifiers that do not
  /// depend on sequential numeric values.
  static const Uuid _uuid = Uuid();

  /// Unique identifier of the credential.
  ///
  /// Generated automatically when a new credential is created.
  /// Preserved when an existing credential is restored.
  final String id;

  /// Name of the platform or service.
  ///
  /// Leading and trailing whitespace characters are removed
  /// before the value is assigned.
  final String service;

  /// Username associated with the account.
  ///
  /// Leading and trailing whitespace characters are removed
  /// before the value is assigned.
  final String username;

  /// Password associated with the account.
  ///
  /// The original value is preserved without trimming or
  /// modifying its contents.
  final String password;

  /// Additional information associated with the credential.
  ///
  /// This field is optional and may be null or empty.
  final String? notes;

  /// Date and time when the credential was created.
  ///
  /// Generated automatically for new credentials and preserved
  /// when an existing credential is restored.
  final DateTime createdAt;

  /// Creates a new credential with the provided information.
  ///
  /// The identifier is generated automatically using UUID v4,
  /// and the creation timestamp is obtained from the system clock.
  ///
  /// The required text fields are validated before assignment.
  /// The service and username are trimmed, while the password
  /// is preserved without modification.
  ///
  /// Notes are optional and may be null or empty.
  ///
  /// Parameters:
  /// - [service]: Name of the platform or service.
  /// - [username]: Username associated with the account.
  /// - [password]: Password associated with the account.
  /// - [notes]: Optional additional information.
  ///
  /// Throws [ArgumentError] if a required text field is empty
  /// or contains only whitespace characters.
  Credential({
    required String service,
    required String username,
    required String password,
    this.notes,
  })  : service = _validateAndTrim(service, 'Service'),
        username = _validateAndTrim(username, 'Username'),
        password = _validateRequiredField(password, 'Password'),
        id = _uuid.v4(),
        createdAt = DateTime.now();

  /// Reconstructs an existing credential using its original information.
  ///
  /// Unlike [Credential], this constructor does not generate
  /// a new identifier or creation timestamp.
  ///
  /// It is intended for persistence operations, especially when
  /// restoring credentials from a previously saved vault.
  ///
  /// The original identifier and creation timestamp are preserved.
  /// Required text fields follow the same validation rules
  /// as those used by the standard constructor.
  ///
  /// Parameters:
  /// - [id]: Original unique identifier of the credential.
  /// - [service]: Name of the platform or service.
  /// - [username]: Username associated with the account.
  /// - [password]: Password associated with the account.
  /// - [notes]: Optional additional information.
  /// - [createdAt]: Original credential creation timestamp.
  ///
  /// Throws [ArgumentError] if the identifier is empty or
  /// a required text field contains only whitespace characters.
  Credential.restore({
    required this.id,
    required String service,
    required String username,
    required String password,
    this.notes,
    required this.createdAt,
  })  : service = _validateAndTrim(service, 'Service'),
        username = _validateAndTrim(username, 'Username'),
        password = _validateRequiredField(password, 'Password') {
    // Validate the original identifier before completing restoration.
    _validateIdentifier(id);
  }

  /// Validates a required text field.
  ///
  /// A value is considered invalid if it contains only whitespace
  /// characters. Empty strings are also rejected.
  ///
  /// The original value is returned without modification.
  ///
  /// Parameters:
  /// - [value]: Text value to validate.
  /// - [fieldName]: Name of the field being validated.
  ///
  /// Returns the original value if it is valid.
  ///
  /// Throws [ArgumentError] if the value is empty or blank.
  static String _validateRequiredField(String value, String fieldName) {
    if (value.trim().isEmpty) {
      throw ArgumentError('$fieldName cannot be null or blank.');
    }

    return value;
  }

  /// Validates and trims a required text field.
  ///
  /// First validates the value using [_validateRequiredField].
  /// If the value is valid, removes leading and trailing whitespace.
  ///
  /// Parameters:
  /// - [value]: Text value to validate and trim.
  /// - [fieldName]: Name of the field being validated.
  ///
  /// Returns the validated text without leading or trailing whitespace.
  ///
  /// Throws [ArgumentError] if the value is empty or blank.
  static String _validateAndTrim(String value, String fieldName) {
    _validateRequiredField(value, fieldName);

    return value.trim();
  }

  /// Validates the credential identifier.
  ///
  /// An identifier must not be empty.
  ///
  /// Parameters:
  /// - [value]: Identifier to validate.
  ///
  /// Returns the original identifier if it is valid.
  ///
  /// Throws [ArgumentError] if the identifier is empty.
  static String _validateIdentifier(String value) {
    if (value.isEmpty) {
      throw ArgumentError('Credential ID must not be empty.');
    }

    return value;
  }
}