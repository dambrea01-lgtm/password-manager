import 'package:password_manager/application/services/vault_service.dart';
import 'package:password_manager/application/services/vault_session.dart';
import 'package:password_manager/application/use_cases/create_credential.dart';
import 'package:password_manager/application/use_cases/delete_credential.dart';
import 'package:password_manager/application/use_cases/delete_vault_image.dart';
import 'package:password_manager/application/use_cases/find_all_credentials.dart';
import 'package:password_manager/application/use_cases/find_all_vault_images.dart';
import 'package:password_manager/application/use_cases/find_credential_by_id.dart';
import 'package:password_manager/application/use_cases/import_vault_image.dart';
import 'package:password_manager/application/use_cases/load_vault_image_bytes.dart';
import 'package:password_manager/application/use_cases/update_credential.dart';
import 'package:password_manager/application/use_cases/update_vault_image.dart';
import 'package:password_manager/domain/repositories/vault_image_repository.dart';
import 'package:password_manager/infrastructure/persistence/vault_images_file_storage.dart';
import 'package:password_manager/infrastructure/repositories/in_memory_vault_image_repository.dart';

/// Isolated set of services and use cases scoped to a single named vault.
///
/// Each vault gets its own [VaultSession], encrypted credential storage, and
/// encrypted private image storage so multiple vaults never share cryptographic
/// keys or data.
class VaultScope {
  /// Creates a [VaultScope].
  factory VaultScope({
    required VaultService vaultService,
    required VaultSession vaultSession,
    required CreateCredential createCredential,
    required DeleteCredential deleteCredential,
    required FindAllCredentials findAllCredentials,
    required FindCredentialById findCredentialById,
    required UpdateCredential updateCredential,
    required Future<void> Function(
      String currentMasterPassword,
      String newMasterPassword,
    ) rotateMasterPassword,
    required Future<void> Function() cleanupStorage,
    VaultImageRepository? imageRepository,
    ImportVaultImage? importVaultImage,
    FindAllVaultImages? findAllVaultImages,
    LoadVaultImageBytes? loadVaultImageBytes,
    UpdateVaultImage? updateVaultImage,
    DeleteVaultImage? deleteVaultImage,
    Future<({String vaultJson, String metadataJson})> Function()?
        exportRawEncryptedFiles,
    Future<void> Function({
      required String vaultJson,
      required String metadataJson,
    })? importRawEncryptedFiles,
    Future<RawEncryptedImageFiles> Function()? exportRawEncryptedImages,
    Future<void> Function(RawEncryptedImageFiles files)?
        importRawEncryptedImages,
  }) {
    final VaultImageRepository resolvedImageRepo =
        imageRepository ?? InMemoryVaultImageRepository();

    return VaultScope._internal(
      vaultService: vaultService,
      vaultSession: vaultSession,
      createCredential: createCredential,
      deleteCredential: deleteCredential,
      findAllCredentials: findAllCredentials,
      findCredentialById: findCredentialById,
      updateCredential: updateCredential,
      importVaultImage:
          importVaultImage ?? ImportVaultImage(repository: resolvedImageRepo),
      findAllVaultImages: findAllVaultImages ??
          FindAllVaultImages(repository: resolvedImageRepo),
      loadVaultImageBytes: loadVaultImageBytes ??
          LoadVaultImageBytes(repository: resolvedImageRepo),
      updateVaultImage:
          updateVaultImage ?? UpdateVaultImage(repository: resolvedImageRepo),
      deleteVaultImage:
          deleteVaultImage ?? DeleteVaultImage(repository: resolvedImageRepo),
      rotateMasterPassword: rotateMasterPassword,
      cleanupStorage: cleanupStorage,
      exportRawEncryptedFiles: exportRawEncryptedFiles,
      importRawEncryptedFiles: importRawEncryptedFiles,
      exportRawEncryptedImages: exportRawEncryptedImages,
      importRawEncryptedImages: importRawEncryptedImages,
    );
  }

  const VaultScope._internal({
    required this.vaultService,
    required this.vaultSession,
    required this.createCredential,
    required this.deleteCredential,
    required this.findAllCredentials,
    required this.findCredentialById,
    required this.updateCredential,
    required this.importVaultImage,
    required this.findAllVaultImages,
    required this.loadVaultImageBytes,
    required this.updateVaultImage,
    required this.deleteVaultImage,
    required this.rotateMasterPassword,
    required this.cleanupStorage,
    this.exportRawEncryptedFiles,
    this.importRawEncryptedFiles,
    this.exportRawEncryptedImages,
    this.importRawEncryptedImages,
  });

  /// Service managing this vault's lifecycle and authentication.
  final VaultService vaultService;

  /// Active session holding this vault's master encryption key while unlocked.
  final VaultSession vaultSession;

  /// Use case for creating credentials inside this vault.
  final CreateCredential createCredential;

  /// Use case for deleting credentials inside this vault.
  final DeleteCredential deleteCredential;

  /// Use case for listing all credentials inside this vault.
  final FindAllCredentials findAllCredentials;

  /// Use case for finding a single credential inside this vault.
  final FindCredentialById findCredentialById;

  /// Use case for updating credentials inside this vault.
  final UpdateCredential updateCredential;

  /// Use case for encrypting and importing a private image into this vault.
  final ImportVaultImage importVaultImage;

  /// Use case for listing all private images stored in this vault.
  final FindAllVaultImages findAllVaultImages;

  /// Use case for decrypting private image or thumbnail bytes on demand.
  final LoadVaultImageBytes loadVaultImageBytes;

  /// Use case for updating an encrypted image's metadata.
  final UpdateVaultImage updateVaultImage;

  /// Use case for permanently deleting an encrypted image from this vault.
  final DeleteVaultImage deleteVaultImage;

  /// Rotates this vault's master password, re-encrypting all stored credentials
  /// and encrypted images with a freshly generated salt, verifier, and key.
  final Future<void> Function(
    String currentMasterPassword,
    String newMasterPassword,
  ) rotateMasterPassword;

  /// Deletes all storage files and directories belonging to this vault
  /// without requiring authentication.
  final Future<void> Function() cleanupStorage;

  /// Reads raw encrypted `vault.json` and `vault-metadata.json` payloads
  /// without decrypting any credential data.
  final Future<({String vaultJson, String metadataJson})> Function()?
      exportRawEncryptedFiles;

  /// Writes validated raw encrypted `vault.json` and `vault-metadata.json`
  /// payloads directly into this vault's isolated storage.
  final Future<void> Function({
    required String vaultJson,
    required String metadataJson,
  })? importRawEncryptedFiles;

  /// Reads raw encrypted image index and blobs without decrypting them.
  final Future<RawEncryptedImageFiles> Function()? exportRawEncryptedImages;

  /// Writes raw encrypted image index and blobs directly from a backup.
  final Future<void> Function(RawEncryptedImageFiles files)?
      importRawEncryptedImages;
}
