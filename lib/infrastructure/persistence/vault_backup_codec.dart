import 'dart:convert';
import 'dart:typed_data';

import 'package:password_manager/domain/entities/vault_metadata.dart';
import 'package:password_manager/infrastructure/persistence/vault_json_mapper.dart';

/// Represents a decoded encrypted vault backup bundle.
///
/// Both [vaultJson] and [metadataJson] remain fully encrypted/hashed; no
/// plaintext credentials or master password material are ever stored in a backup.
class VaultBackupBundle {
  /// Creates a [VaultBackupBundle].
  const VaultBackupBundle({
    required this.backupVersion,
    required this.vaultName,
    required this.exportedAt,
    required this.vaultJson,
    required this.metadataJson,
  });

  /// Schema version of the backup bundle format.
  final int backupVersion;

  /// Original display name of the exported vault.
  final String vaultName;

  /// UTC timestamp when the backup was created.
  final DateTime exportedAt;

  /// Raw JSON content of `vault.json` (contains only encrypted credentials).
  final String vaultJson;

  /// Raw JSON content of `vault-metadata.json` (salt + password verifier).
  final String metadataJson;
}

/// Encodes and decodes encrypted vault backup bundles (`.pmvault.json`).
///
/// Validates both vault and metadata schemas during decoding so malformed or
/// corrupted backup files are rejected before writing anything to storage.
class VaultBackupCodec {
  /// Current backup format version.
  static const int currentBackupVersion = 1;

  /// Creates a [VaultBackupCodec].
  VaultBackupCodec({VaultJsonMapper? vaultJsonMapper})
      : _vaultJsonMapper = vaultJsonMapper ?? VaultJsonMapper();

  final VaultJsonMapper _vaultJsonMapper;

  /// Serializes an encrypted vault backup into formatted JSON.
  String encode({
    required String vaultName,
    required String vaultJson,
    required String metadataJson,
    DateTime? exportedAt,
  }) {
    // Validate the payloads before creating a backup file.
    _validateVaultPayload(vaultJson);
    _validateMetadataPayload(metadataJson);

    final Map<String, dynamic> bundle = {
      'backupVersion': currentBackupVersion,
      'vaultName': vaultName.trim(),
      'exportedAt': (exportedAt ?? DateTime.now().toUtc()).toIso8601String(),
      'vault': jsonDecode(vaultJson),
      'metadata': jsonDecode(metadataJson),
    };

    return const JsonEncoder.withIndent('  ').convert(bundle);
  }

  /// Parses and validates an encrypted vault backup JSON string.
  ///
  /// Throws [FormatException] if the JSON structure or cryptographic fields
  /// are malformed or invalid.
  VaultBackupBundle decode(String rawJson) {
    if (rawJson.trim().isEmpty) {
      throw const FormatException('Backup file is empty.');
    }

    try {
      final dynamic decoded = jsonDecode(rawJson);
      if (decoded is! Map<String, dynamic>) {
        throw const FormatException('Backup JSON must be an object.');
      }

      final dynamic version = decoded['backupVersion'];
      final dynamic vaultName = decoded['vaultName'];
      final dynamic exportedAtRaw = decoded['exportedAt'];
      final dynamic vaultObject = decoded['vault'];
      final dynamic metadataObject = decoded['metadata'];

      if (version is! int || version != currentBackupVersion) {
        throw const FormatException('Unsupported backup version.');
      }
      if (vaultName is! String || vaultName.trim().isEmpty) {
        throw const FormatException('Backup vaultName is missing or empty.');
      }
      if (exportedAtRaw is! String) {
        throw const FormatException('Backup exportedAt timestamp is missing.');
      }
      if (vaultObject is! Map<String, dynamic> ||
          metadataObject is! Map<String, dynamic>) {
        throw const FormatException('Backup vault or metadata section missing.');
      }

      final String vaultJson = jsonEncode(vaultObject);
      final String metadataJson = jsonEncode(metadataObject);

      _validateVaultPayload(vaultJson);
      _validateMetadataPayload(metadataJson);

      return VaultBackupBundle(
        backupVersion: version,
        vaultName: vaultName.trim(),
        exportedAt: DateTime.parse(exportedAtRaw),
        vaultJson: vaultJson,
        metadataJson: metadataJson,
      );
    } on FormatException {
      rethrow;
    } catch (error) {
      throw FormatException('Invalid vault backup file: $error');
    }
  }

  void _validateVaultPayload(String vaultJson) {
    _vaultJsonMapper.fromJson(vaultJson);
  }

  void _validateMetadataPayload(String metadataJson) {
    final dynamic decoded = jsonDecode(metadataJson);
    if (decoded is! Map<String, dynamic>) {
      throw const FormatException('Backup metadata must be a JSON object.');
    }
    final dynamic saltRaw = decoded['salt'];
    final dynamic verifierRaw = decoded['passwordVerifier'];
    if (saltRaw is! String || verifierRaw is! String) {
      throw const FormatException('Backup metadata is missing required fields.');
    }

    final Uint8List salt = base64Decode(saltRaw);
    final Uint8List verifier = base64Decode(verifierRaw);

    // Validates required salt (16B) and verifier (32B) lengths.
    VaultMetadata(salt: salt, passwordVerifier: verifier);
  }
}
