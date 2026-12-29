
import 'dart:convert';
import 'dart:typed_data';

import 'package:password_manager/infrastructure/persistence/credential_data.dart';
import 'package:password_manager/infrastructure/persistence/encrypted_credential_data.dart';
import 'package:password_manager/infrastructure/persistence/vault_file.dart';

/// Converts vault and credential persistence objects to and from JSON.
///
/// This class centralizes JSON serialization and deserialization
/// for the persistence layer.
///
/// Binary data is represented using Base64 strings, preserving
/// compatibility with the default Jackson byte-array representation.
///
/// This class does not perform encryption or decryption.
class VaultJsonMapper {
  /// Creates a [VaultJsonMapper].
  VaultJsonMapper();

  /// Converts a [VaultFile] into its JSON representation.
  ///
  /// The salt and encrypted credential data are encoded as Base64.
  ///
  /// Throws [ArgumentError] if [vaultFile] is null.
  /// Throws [StateError] if serialization fails.
  String toJson(VaultFile? vaultFile) {
    if (vaultFile == null) {
      throw ArgumentError('VaultFile must not be null.');
    }

    try {
      final Map<String, dynamic> json = {
        'formatVersion': vaultFile.formatVersion,
        'salt': base64Encode(vaultFile.salt),
        'credentials': vaultFile.credentials.map((credential) {
          return {
            'id': credential.id,
            'encryptedData': base64Encode(credential.encryptedData),
          };
        }).toList(),
      };

      return jsonEncode(json);
    } catch (exception) {
      throw StateError(
        'Failed to serialize vault data to JSON. $exception',
      );
    }
  }

  /// Reconstructs a [VaultFile] from its JSON representation.
  ///
  /// The JSON must contain a valid format version, a Base64-encoded
  /// 16-byte salt and a list of encrypted credentials.
  ///
  /// Throws [ArgumentError] if [json] is null or blank.
  /// Throws [FormatException] if deserialization fails.
  VaultFile fromJson(String? json) {
    if (json == null) {
      throw ArgumentError('JSON must not be null.');
    }

    if (json.trim().isEmpty) {
      throw ArgumentError('JSON must not be blank.');
    }

    try {
      final dynamic decoded = jsonDecode(json);

      if (decoded is! Map<String, dynamic>) {
        throw const FormatException('Vault JSON must be an object.');
      }

      final dynamic version = decoded['formatVersion'];
      final dynamic encodedSalt = decoded['salt'];
      final dynamic encodedCredentials = decoded['credentials'];

      if (version is! int ||
          encodedSalt is! String ||
          encodedCredentials is! List) {
        throw const FormatException('Invalid vault JSON structure.');
      }

      final Uint8List salt = base64Decode(encodedSalt);

      final List<EncryptedCredentialData> credentials =
      encodedCredentials.map((dynamic item) {
        if (item is! Map<String, dynamic>) {
          throw const FormatException(
            'Invalid encrypted credential data.',
          );
        }

        final dynamic id = item['id'];
        final dynamic encryptedData = item['encryptedData'];

        if (id is! String || encryptedData is! String) {
          throw const FormatException(
            'Invalid encrypted credential fields.',
          );
        }

        return EncryptedCredentialData(
          id: id,
          encryptedData: base64Decode(encryptedData),
        );
      }).toList();

      return VaultFile(
        formatVersion: version,
        salt: salt,
        credentials: credentials,
      );
    } catch (exception) {
      throw FormatException(
        'Failed to deserialize JSON into vault data.',
        exception,
      );
    }
  }

  /// Converts [CredentialData] into its JSON representation.
  ///
  /// This representation contains plaintext credential information.
  /// It must only be used temporarily before encryption.
  ///
  /// Throws [ArgumentError] if [credentialData] is null.
  /// Throws [StateError] if serialization fails.
  String credentialDataToJson(CredentialData? credentialData) {
    if (credentialData == null) {
      throw ArgumentError('CredentialData must not be null.');
    }

    try {
      return jsonEncode({
        'id': credentialData.id,
        'service': credentialData.service,
        'username': credentialData.username,
        'password': credentialData.password,
        'notes': credentialData.notes,
        'createdAt': credentialData.createdAt?.toIso8601String(),
      });
    } catch (exception) {
      throw StateError(
        'Failed to serialize credential data to JSON. $exception',
      );
    }
  }

  /// Reconstructs [CredentialData] from its JSON representation.
  ///
  /// Throws [ArgumentError] if [json] is null or blank.
  /// Throws [FormatException] if deserialization fails.
  CredentialData credentialDataFromJson(String? json) {
    if (json == null) {
      throw ArgumentError('JSON must not be null.');
    }

    if (json.trim().isEmpty) {
      throw ArgumentError('JSON must not be blank.');
    }

    try {
      final dynamic decoded = jsonDecode(json);

      if (decoded is! Map<String, dynamic>) {
        throw const FormatException(
          'Credential JSON must be an object.',
        );
      }

      final CredentialData credentialData = CredentialData()
        ..id = decoded['id'] as String?
        ..service = decoded['service'] as String?
        ..username = decoded['username'] as String?
        ..password = decoded['password'] as String?
        ..notes = decoded['notes'] as String?
        ..createdAt = _parseCreatedAt(decoded['createdAt']);

      return credentialData;
    } catch (exception) {
      throw FormatException(
        'Failed to deserialize JSON into credential data.',
        exception,
      );
    }
  }

  /// Parses `createdAt` from either an ISO-8601 string or a Jackson
  /// `JavaTimeModule` LocalDateTime array `[year, month, day, hour, minute, ...]`.
  DateTime? _parseCreatedAt(dynamic rawValue) {
    if (rawValue == null) {
      return null;
    }

    if (rawValue is String) {
      return DateTime.parse(rawValue);
    }

    if (rawValue is List && rawValue.length >= 3) {
      final int year = (rawValue[0] as num).toInt();
      final int month = (rawValue[1] as num).toInt();
      final int day = (rawValue[2] as num).toInt();
      final int hour = rawValue.length > 3 ? (rawValue[3] as num).toInt() : 0;
      final int minute =
          rawValue.length > 4 ? (rawValue[4] as num).toInt() : 0;
      final int second =
          rawValue.length > 5 ? (rawValue[5] as num).toInt() : 0;
      final int nanos =
          rawValue.length > 6 ? (rawValue[6] as num).toInt() : 0;
      final int millisecond = nanos ~/ 1000000;
      final int microsecond = (nanos % 1000000) ~/ 1000;

      return DateTime(
        year,
        month,
        day,
        hour,
        minute,
        second,
        millisecond,
        microsecond,
      );
    }

    throw const FormatException('Unsupported createdAt JSON format.');
  }
}
