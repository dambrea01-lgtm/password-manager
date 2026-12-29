import 'dart:io';
import 'dart:typed_data';

import 'package:password_manager/application/ports/vault_storage.dart';
import 'package:password_manager/infrastructure/persistence/file_permissions.dart';
import 'package:password_manager/infrastructure/persistence/vault_file.dart';
import 'package:password_manager/infrastructure/persistence/vault_json_mapper.dart';

/// Provides file-based persistence for the application's encrypted vault.
///
/// This class belongs to the infrastructure layer. It coordinates
/// communication between vault data and the local file system.
///
/// JSON serialization and deserialization are delegated to
/// [VaultJsonMapper], keeping file operations separate from data conversion.
///
/// The vault file contains encrypted credential data. This class does not
/// perform encryption or decryption.
///
/// Saving uses a temporary file in the destination directory before
/// replacing the existing vault file. This reduces the risk of leaving
/// partially written vault data when a write operation fails.
class VaultFileStorage implements VaultStorage {
  /// Creates a file storage component for the specified vault location.
  ///
  /// The [filePath] identifies the destination JSON file.
  /// The [jsonMapper] handles JSON serialization and deserialization.
  ///
  /// Both dependencies are required.
  VaultFileStorage({
    required this.filePath,
    required this.jsonMapper,
  });

  /// Location of the JSON file used to persist the vault.
  final File filePath;

  /// Component responsible for converting vault data to and from JSON.
  final VaultJsonMapper jsonMapper;

  /// Checks whether the configured vault file exists.
  ///
  /// Returns `true` if the file exists, otherwise `false`.
  @override
  Future<bool> exists() async {
    return filePath.exists();
  }

  /// Saves encrypted vault data to the configured JSON file.
  ///
  /// The JSON content is first written to a temporary file in the same
  /// directory. Once writing succeeds, the temporary file replaces
  /// the destination file.
  ///
  /// The temporary file is removed in the cleanup phase if it still exists.
  ///
  /// Throws [ArgumentError] if [vaultFile] is null.
  /// File-system errors are propagated to the caller.
  Future<void> save(VaultFile? vaultFile) async {
    if (vaultFile == null) {
      throw ArgumentError('VaultFile must not be null.');
    }

    final String json = jsonMapper.toJson(vaultFile);

    final Directory parentDirectory =
        filePath.absolute.parent;

    await parentDirectory.create(recursive: true);

    final File temporaryFile = await File(
      '${parentDirectory.path}${Platform.pathSeparator}'
          'vault-${DateTime.now().microsecondsSinceEpoch}.tmp',
    ).create();

    try {
      await FilePermissions.restrictToOwner(temporaryFile);

      await temporaryFile.writeAsString(
        json,
        mode: FileMode.write,
        flush: true,
      );

      // Rename the completed temporary file to the destination.
      // Both files are located in the same directory.
      await temporaryFile.rename(filePath.path);
      await FilePermissions.restrictToOwner(filePath);
    } finally {
      // Remove the temporary file if it still exists.
      if (await temporaryFile.exists()) {
        await temporaryFile.delete();
      }
    }
  }

  /// Loads encrypted vault data from the configured JSON file.
  ///
  /// Reads the complete file and delegates JSON deserialization to
  /// [VaultJsonMapper].
  ///
  /// Returns the reconstructed [VaultFile].
  /// File-system and deserialization errors are propagated to the caller.
  Future<VaultFile> load() async {
    final String json = await filePath.readAsString();

    return jsonMapper.fromJson(json);
  }

  /// Creates a new empty vault using the supplied cryptographic salt.
  ///
  /// The initial format version is `1`, and the credential list starts empty.
  ///
  /// Throws [FileSystemException] if a vault already exists.
  @override
  Future<void> createEmptyVault(Uint8List salt) async {
    if (await filePath.exists()) {
      throw FileSystemException('A vault already exists.', filePath.path);
    }

    final VaultFile emptyVault = VaultFile(
      formatVersion: 1,
      salt: salt,
      credentials: [],
    );

    await save(emptyVault);
  }

  /// Deletes the vault file if it exists.
  ///
  /// Does nothing when the file is absent.
  /// File-system errors are propagated to the caller.
  @override
  Future<void> delete() async {
    if (await filePath.exists()) {
      await filePath.delete();
    }
  }
}