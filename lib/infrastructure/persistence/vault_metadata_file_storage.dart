import 'dart:convert';
import 'dart:io';
import 'dart:typed_data';

import 'package:password_manager/application/ports/vault_metadata_storage.dart';
import 'package:password_manager/domain/entities/vault_metadata.dart';
import 'package:password_manager/infrastructure/persistence/file_permissions.dart';

/// Provides a file-based implementation of [VaultMetadataStorage].
///
/// This infrastructure component persists [VaultMetadata] as a JSON file
/// on the local file system. Binary values (`salt` and `passwordVerifier`)
/// are encoded as Base64 strings, matching the serialization format used
/// by the legacy Java implementation.
///
/// Saving writes the serialized JSON to a temporary file in the same
/// directory before replacing the destination file to reduce the risk
/// of leaving partially written metadata if an error occurs.
class VaultMetadataFileStorage implements VaultMetadataStorage {
  /// Creates a file-based vault metadata storage component.
  ///
  /// The [filePath] identifies the JSON file used to store metadata.
  VaultMetadataFileStorage({
    required this.filePath,
  });

  /// Location of the metadata JSON file.
  final File filePath;

  static int _temporaryFileCounter = 0;

  /// Checks whether the metadata file currently exists.
  @override
  Future<bool> exists() async {
    return filePath.exists();
  }

  /// Serializes and persists [metadata] as a JSON file.
  ///
  /// Parent directories are created automatically if they do not exist.
  /// The JSON content is first written to a temporary file in the same
  /// directory and then renamed to the destination path.
  @override
  Future<void> save(VaultMetadata metadata) async {
    final String json = jsonEncode({
      'salt': base64Encode(metadata.salt),
      'passwordVerifier': base64Encode(metadata.passwordVerifier),
    });

    final Directory parentDirectory = filePath.absolute.parent;
    await parentDirectory.create(recursive: true);

    final int uniqueSuffix = ++_temporaryFileCounter;
    final File temporaryFile = await File(
      '${parentDirectory.path}${Platform.pathSeparator}'
      'vault-metadata-${DateTime.now().microsecondsSinceEpoch}-$uniqueSuffix.tmp',
    ).create();

    try {
      await FilePermissions.restrictToOwner(temporaryFile);

      await temporaryFile.writeAsString(
        json,
        mode: FileMode.write,
        flush: true,
      );

      await temporaryFile.rename(filePath.path);
      await FilePermissions.restrictToOwner(filePath);
    } finally {
      if (await temporaryFile.exists()) {
        await temporaryFile.delete();
      }
    }
  }

  /// Loads vault security metadata from the configured JSON file.
  ///
  /// Returns `null` if the metadata file does not exist.
  ///
  /// Throws [FileSystemException] if the path cannot be read (for example,
  /// if it points to a directory).
  /// Throws [FormatException] if the JSON content is malformed, missing
  /// required fields, or contains invalid binary metadata values.
  @override
  Future<VaultMetadata?> load() async {
    final FileSystemEntityType entityType =
        await FileSystemEntity.type(filePath.path);

    if (entityType == FileSystemEntityType.notFound) {
      return null;
    }

    final String json = await filePath.readAsString();

    try {
      final dynamic decoded = jsonDecode(json);

      if (decoded is! Map<String, dynamic>) {
        throw const FormatException('Vault metadata JSON must be an object.');
      }

      final dynamic encodedSalt = decoded['salt'];
      final dynamic encodedVerifier = decoded['passwordVerifier'];

      if (encodedSalt is! String || encodedVerifier is! String) {
        throw const FormatException(
          'Vault metadata JSON must contain Base64 salt and passwordVerifier.',
        );
      }

      final Uint8List salt = base64Decode(encodedSalt);
      final Uint8List passwordVerifier = base64Decode(encodedVerifier);

      return VaultMetadata(
        salt: salt,
        passwordVerifier: passwordVerifier,
      );
    } on FormatException {
      rethrow;
    } catch (error) {
      throw FormatException(
        'Failed to deserialize vault metadata JSON: $error',
      );
    }
  }

  /// Deletes the vault metadata file if it exists.
  ///
  /// Does nothing when the file is absent.
  @override
  Future<void> delete() async {
    if (await filePath.exists()) {
      await filePath.delete();
    }
  }
}
