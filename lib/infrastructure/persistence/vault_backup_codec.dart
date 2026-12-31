import 'dart:convert';
import 'dart:typed_data';

import 'package:password_manager/domain/entities/vault_metadata.dart';
import 'package:password_manager/infrastructure/persistence/vault_images_file_storage.dart';
import 'package:password_manager/infrastructure/persistence/vault_json_mapper.dart';

/// Represents a decoded encrypted vault backup bundle.
///
/// Credentials, metadata, and optional private images all remain fully
/// encrypted/hashed; no plaintext secrets or master password material are ever
/// written to a backup file.
class VaultBackupBundle {
  /// Creates a [VaultBackupBundle].
  const VaultBackupBundle({
    required this.backupVersion,
    required this.vaultName,
    required this.exportedAt,
    required this.vaultJson,
    required this.metadataJson,
    this.encryptedImages,
  });

  /// Schema version of the backup bundle format (`1` for v0.3.0 credentials-only,
  /// `2` for v0.4.0 bundles including encrypted private images).
  final int backupVersion;

  /// Original display name of the exported vault.
  final String vaultName;

  /// UTC timestamp when the backup was created.
  final DateTime exportedAt;

  /// Raw JSON content of `vault.json` (contains only encrypted credentials).
  final String vaultJson;

  /// Raw JSON content of `vault-metadata.json` (salt + password verifier).
  final String metadataJson;

  /// Optional encrypted private images bundle (present in v2 backups).
  final RawEncryptedImageFiles? encryptedImages;
}

/// Encodes and decodes encrypted vault backup bundles (`.pmvault.json`).
///
/// Supports backward-compatible decoding of both v1 (v0.3.0) and v2 (v0.4.0
/// with encrypted images) backups.
class VaultBackupCodec {
  /// Legacy credentials-only backup version (v0.3.0).
  static const int v1BackupVersion = 1;

  /// Extended backup version supporting encrypted private images (v0.4.0+).
  static const int v2BackupVersion = 2;

  /// Alias retained for compatibility with v0.3.0 tests.
  static const int currentBackupVersion = v1BackupVersion;

  /// Creates a [VaultBackupCodec].
  VaultBackupCodec({VaultJsonMapper? vaultJsonMapper})
      : _vaultJsonMapper = vaultJsonMapper ?? VaultJsonMapper();

  final VaultJsonMapper _vaultJsonMapper;

  /// Serializes an encrypted vault backup into formatted JSON.
  ///
  /// Uses schema version `1` when no encrypted images are present (keeping
  /// backward compatibility with v0.3.0) and schema version `2` when encrypted
  /// images are included.
  String encode({
    required String vaultName,
    required String vaultJson,
    required String metadataJson,
    RawEncryptedImageFiles? encryptedImages,
    DateTime? exportedAt,
  }) {
    _validateVaultPayload(vaultJson);
    _validateMetadataPayload(metadataJson);

    final bool hasImages = encryptedImages != null &&
        encryptedImages.indexJson != null &&
        encryptedImages.indexJson!.trim().isNotEmpty;

    final Map<String, dynamic> bundle = <String, dynamic>{
      'backupVersion': hasImages ? v2BackupVersion : v1BackupVersion,
      'vaultName': vaultName.trim(),
      'exportedAt': (exportedAt ?? DateTime.now().toUtc()).toIso8601String(),
      'vault': jsonDecode(vaultJson),
      'metadata': jsonDecode(metadataJson),
    };

    if (hasImages) {
      bundle['images'] = <String, dynamic>{
        'index': jsonDecode(encryptedImages.indexJson!),
        'blobs': encryptedImages.encryptedBlobs,
      };
    }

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

      if (version is! int ||
          (version != v1BackupVersion && version != v2BackupVersion)) {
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

      RawEncryptedImageFiles? encryptedImages;
      if (decoded.containsKey('images') && decoded['images'] != null) {
        final dynamic imagesSection = decoded['images'];
        if (imagesSection is! Map<String, dynamic>) {
          throw const FormatException('Backup images section is invalid.');
        }
        final dynamic indexObj = imagesSection['index'];
        final dynamic blobsObj = imagesSection['blobs'];
        if (indexObj is! Map<String, dynamic> ||
            blobsObj is! Map<String, dynamic>) {
          throw const FormatException(
            'Backup images section must contain index and blobs.',
          );
        }
        final Map<String, String> blobs = <String, String>{};
        for (final MapEntry<String, dynamic> entry in blobsObj.entries) {
          if (entry.value is! String) {
            throw const FormatException('Encrypted image blob must be base64.');
          }
          blobs[entry.key] = entry.value as String;
        }
        encryptedImages = RawEncryptedImageFiles(
          indexJson: jsonEncode(indexObj),
          encryptedBlobs: blobs,
        );
      }

      return VaultBackupBundle(
        backupVersion: version,
        vaultName: vaultName.trim(),
        exportedAt: DateTime.parse(exportedAtRaw),
        vaultJson: vaultJson,
        metadataJson: metadataJson,
        encryptedImages: encryptedImages,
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

    VaultMetadata(salt: salt, passwordVerifier: verifier);
  }
}
