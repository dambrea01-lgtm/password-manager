import 'dart:convert';
import 'dart:io';
import 'dart:typed_data';

import 'package:cryptography/cryptography.dart';
import 'package:password_manager/application/services/authentication_throttler.dart';
import 'package:password_manager/application/services/master_password_service.dart';
import 'package:password_manager/application/services/vault_manager_service.dart';
import 'package:password_manager/application/services/vault_scope.dart';
import 'package:password_manager/application/services/vault_service.dart';
import 'package:password_manager/application/services/vault_session.dart';
import 'package:password_manager/application/use_cases/create_credential.dart';
import 'package:password_manager/application/use_cases/delete_credential.dart';
import 'package:password_manager/application/use_cases/find_all_credentials.dart';
import 'package:password_manager/application/use_cases/find_credential_by_id.dart';
import 'package:password_manager/application/use_cases/update_credential.dart';
import 'package:password_manager/config/application_dependencies.dart';
import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/domain/entities/vault_metadata.dart';
import 'package:password_manager/infrastructure/persistence/credential_data.dart';
import 'package:password_manager/infrastructure/persistence/encrypted_credential_data.dart';
import 'package:password_manager/infrastructure/persistence/file_permissions.dart';
import 'package:password_manager/infrastructure/persistence/legacy_vault_migrator.dart';
import 'package:password_manager/infrastructure/persistence/vault_file.dart';
import 'package:password_manager/infrastructure/persistence/vault_file_storage.dart';
import 'package:password_manager/infrastructure/persistence/vault_images_file_storage.dart';
import 'package:password_manager/infrastructure/persistence/vault_json_mapper.dart';
import 'package:password_manager/infrastructure/persistence/vault_metadata_file_storage.dart';
import 'package:password_manager/infrastructure/persistence/vault_registry_file_storage.dart';
import 'package:password_manager/infrastructure/repositories/encrypted_credential_repository.dart';
import 'package:password_manager/infrastructure/repositories/encrypted_vault_image_repository.dart';
import 'package:password_manager/infrastructure/security/credential_encryptor.dart';
import 'package:password_manager/infrastructure/security/encrypted_file_codec.dart';
import 'package:password_manager/infrastructure/security/master_key_deriver.dart';
import 'package:password_manager/infrastructure/security/master_password_validator.dart';
import 'package:password_manager/infrastructure/security/password_generator.dart';
import 'package:password_manager/infrastructure/security/password_verifier.dart';
import 'package:password_manager/infrastructure/security/pixel_steganography_service.dart';

/// Factory responsible for creating and wiring the application's dependencies.
///
/// Configures both multi-vault management (`VaultManagerService`) and
/// cryptographically isolated per-vault scopes (`VaultScope`).
abstract final class ApplicationFactory {
  /// Directory name used to store application data files.
  static const String applicationDirectoryName = 'PasswordManager';

  /// Default file name of the encrypted vault file.
  static const String vaultFileName = 'vault.json';

  /// Default file name of the vault authentication metadata file.
  static const String vaultMetadataFileName = 'vault-metadata.json';

  /// Default file name of the multi-vault profile registry index.
  static const String vaultsIndexFileName = 'vaults-index.json';

  /// Subdirectory containing individual per-vault storage folders.
  static const String vaultsDirectoryName = 'vaults';

  /// Resolves and ensures the existence of the application data directory.
  ///
  /// When [customDirectory] is provided, it is created if necessary and
  /// returned directly. Otherwise, a platform-appropriate user data directory
  /// is selected (e.g. `LOCALAPPDATA/PasswordManager` on Windows).
  static Directory resolveApplicationDataDirectory({
    Directory? customDirectory,
  }) {
    final Directory targetDirectory =
        customDirectory ?? _defaultApplicationDataDirectory();

    if (!targetDirectory.existsSync()) {
      targetDirectory.createSync(recursive: true);
    }

    return targetDirectory;
  }

  /// Creates and configures all application dependencies.
  ///
  /// Optional [dataDirectory] and [backupDirectory] paths can be supplied for
  /// testing or platform-specific storage locations (such as Android/iOS).
  static ApplicationDependencies createApplicationDependencies({
    Directory? dataDirectory,
    Directory? backupDirectory,
  }) {
    final Directory applicationDataDirectory = resolveApplicationDataDirectory(
      customDirectory: dataDirectory,
    );

    final String separator = Platform.pathSeparator;
    final VaultJsonMapper vaultJsonMapper = VaultJsonMapper();
    final MasterKeyDeriver masterKeyDeriver = MasterKeyDeriver();
    final PasswordVerifier passwordVerifier = PasswordVerifier();
    const MasterPasswordValidator masterPasswordValidator =
        MasterPasswordValidator();
    final PasswordGenerator passwordGenerator = PasswordGenerator();
    final CredentialEncryptor credentialEncryptor = CredentialEncryptor();

    final MasterPasswordService masterPasswordService = MasterPasswordService(
      generator: passwordGenerator,
      validation: masterPasswordValidator,
    );

    // Legacy root-level single-vault wiring (retained for compatibility).
    final VaultScope legacyRootScope = _createFileVaultScope(
      vaultDirectory: applicationDataDirectory,
      vaultJsonMapper: vaultJsonMapper,
      masterKeyDeriver: masterKeyDeriver,
      passwordVerifier: passwordVerifier,
      masterPasswordValidator: masterPasswordValidator,
      credentialEncryptor: credentialEncryptor,
      deleteDirectoryOnCleanup: false,
    );

    // Multi-vault registry and one-time legacy migration.
    final VaultRegistryFileStorage vaultRegistryStorage =
        VaultRegistryFileStorage(
      filePath: File(
        '${applicationDataDirectory.path}$separator$vaultsIndexFileName',
      ),
    );

    final LegacyVaultMigrator legacyVaultMigrator = LegacyVaultMigrator(
      dataDirectory: applicationDataDirectory,
      registryStorage: vaultRegistryStorage,
      vaultFileName: vaultFileName,
      vaultMetadataFileName: vaultMetadataFileName,
      vaultsDirectoryName: vaultsDirectoryName,
    );

    final VaultManagerService vaultManagerService = VaultManagerService(
      vaultRegistry: vaultRegistryStorage,
      masterPasswordValidation: masterPasswordValidator,
      migrateLegacyVault: legacyVaultMigrator.migrateIfNeeded,
      defaultBackupDirectoryPath: backupDirectory?.path ??
          '${applicationDataDirectory.path}${separator}backups',
      scopeFactory: (String vaultId) {
        final Directory vaultDirectory = Directory(
          '${applicationDataDirectory.path}$separator$vaultsDirectoryName$separator$vaultId',
        );
        return _createFileVaultScope(
          vaultDirectory: vaultDirectory,
          vaultJsonMapper: vaultJsonMapper,
          masterKeyDeriver: masterKeyDeriver,
          passwordVerifier: passwordVerifier,
          masterPasswordValidator: masterPasswordValidator,
          credentialEncryptor: credentialEncryptor,
          deleteDirectoryOnCleanup: true,
        );
      },
    );

    return ApplicationDependencies(
      vaultService: legacyRootScope.vaultService,
      vaultSession: legacyRootScope.vaultSession,
      masterPasswordService: masterPasswordService,
      createCredential: legacyRootScope.createCredential,
      deleteCredential: legacyRootScope.deleteCredential,
      findAllCredentials: legacyRootScope.findAllCredentials,
      findCredentialById: legacyRootScope.findCredentialById,
      updateCredential: legacyRootScope.updateCredential,
      vaultManagerService: vaultManagerService,
      authenticationThrottler: AuthenticationThrottler(),
      steganographyService: PixelSteganographyService(
        encryptor: credentialEncryptor,
      ),
      encryptedFileCodec: FelinkEncryptedFileCodec(
        encryptor: credentialEncryptor,
        vaultKeyDeriver: masterKeyDeriver,
        vaultKdfIterations: MasterKeyDeriver.iterationCount,
      ),
    );
  }

  /// Creates and configures a [VaultService] instance.
  ///
  /// Retained for parity with the legacy Java factory.
  static VaultService createVaultService({Directory? dataDirectory}) {
    return createApplicationDependencies(
      dataDirectory: dataDirectory,
    ).vaultService;
  }

  static VaultScope _createFileVaultScope({
    required Directory vaultDirectory,
    required VaultJsonMapper vaultJsonMapper,
    required MasterKeyDeriver masterKeyDeriver,
    required PasswordVerifier passwordVerifier,
    required MasterPasswordValidator masterPasswordValidator,
    required CredentialEncryptor credentialEncryptor,
    required bool deleteDirectoryOnCleanup,
  }) {
    final String separator = Platform.pathSeparator;
    final File vaultFilePath = File(
      '${vaultDirectory.path}$separator$vaultFileName',
    );
    final File vaultMetadataFilePath = File(
      '${vaultDirectory.path}$separator$vaultMetadataFileName',
    );

    final VaultFileStorage vaultFileStorage = VaultFileStorage(
      filePath: vaultFilePath,
      jsonMapper: vaultJsonMapper,
    );

    final VaultMetadataFileStorage vaultMetadataFileStorage =
        VaultMetadataFileStorage(
      filePath: vaultMetadataFilePath,
    );

    final VaultSession vaultSession = VaultSession(masterKeyDeriver);

    final VaultService vaultService = VaultService(
      vaultStorage: vaultFileStorage,
      saltGenerator: masterKeyDeriver,
      vaultMetadataStorage: vaultMetadataFileStorage,
      passwordVerifierGenerator: passwordVerifier,
      masterKeyDerivation: masterKeyDeriver,
      passwordVerification: passwordVerifier,
      masterPasswordValidation: masterPasswordValidator,
      vaultSession: vaultSession,
    );

    final EncryptedCredentialRepository credentialRepository =
        EncryptedCredentialRepository(
      vaultFileStorage: vaultFileStorage,
      vaultJsonMapper: vaultJsonMapper,
      credentialEncryptor: credentialEncryptor,
      vaultSession: vaultSession,
    );

    final VaultImagesFileStorage imagesFileStorage = VaultImagesFileStorage(
      imagesDirectory: Directory('${vaultDirectory.path}${separator}images'),
    );

    final EncryptedVaultImageRepository imageRepository =
        EncryptedVaultImageRepository(
      storage: imagesFileStorage,
      encryptor: credentialEncryptor,
      vaultSession: vaultSession,
    );

    Future<void> rotateMasterPassword(
      String currentMasterPassword,
      String newMasterPassword,
    ) async {
      masterPasswordValidator.validate(newMasterPassword);

      // 1. Authenticate current password and decrypt all existing credentials.
      await vaultService.unlockVault(currentMasterPassword);

      late final List<Credential> decryptedCredentials;
      late final VaultMetadata? previousMetadata;
      late final SecretKey oldMasterKey;
      try {
        oldMasterKey = vaultSession.getMasterKey();
        decryptedCredentials = await credentialRepository.findAll();
        previousMetadata = await vaultMetadataFileStorage.load();
      } finally {
        vaultSession.lock();
      }

      // 2. Generate fresh salt, verifier, and encryption key for new password.
      final Uint8List newSalt = masterKeyDeriver.generateSalt();
      Uint8List? newVerifier;

      try {
        newVerifier = await passwordVerifier.generateVerifier(
          newMasterPassword,
          Uint8List.fromList(newSalt),
        );

        final SecretKey newMasterKey = await masterKeyDeriver.deriveKey(
          newMasterPassword,
          Uint8List.fromList(newSalt),
        );

        // 3. Re-encrypt every credential with the new key and fresh random IVs.
        final List<EncryptedCredentialData> reencryptedEntries = [];
        for (final Credential credential in decryptedCredentials) {
          final CredentialData data = CredentialData.fromCredential(credential);
          final String json = vaultJsonMapper.credentialDataToJson(data);
          final Uint8List plaintext = Uint8List.fromList(utf8.encode(json));

          try {
            final Uint8List encryptedBytes = await credentialEncryptor.encrypt(
              plaintext,
              newMasterKey,
            );
            reencryptedEntries.add(
              EncryptedCredentialData(
                id: credential.id,
                encryptedData: encryptedBytes,
              ),
            );
          } finally {
            plaintext.fillRange(0, plaintext.length, 0);
          }
        }

        final VaultMetadata newMetadata = VaultMetadata(
          salt: newSalt,
          passwordVerifier: newVerifier,
        );
        final VaultFile newVaultFile = VaultFile(
          formatVersion: 1,
          salt: newSalt,
          credentials: reencryptedEntries,
        );

        // 4. Persist metadata and re-encrypted vault; rollback metadata on failure.
        await vaultMetadataFileStorage.save(newMetadata);
        try {
          await vaultFileStorage.save(newVaultFile);
          await imageRepository.reencryptAll(
            oldKey: oldMasterKey,
            newKey: newMasterKey,
          );
        } catch (vaultSaveError, stackTrace) {
          if (previousMetadata != null) {
            try {
              await vaultMetadataFileStorage.save(previousMetadata);
            } catch (_) {
              // Preserve the original failure.
            }
          }
          Error.throwWithStackTrace(vaultSaveError, stackTrace);
        }
      } finally {
        newSalt.fillRange(0, newSalt.length, 0);
        newVerifier?.fillRange(0, newVerifier.length, 0);
      }
    }

    Future<void> cleanupStorage() async {
      await imagesFileStorage.deleteAll();
      await vaultFileStorage.delete();
      await vaultMetadataFileStorage.delete();
      if (deleteDirectoryOnCleanup && await vaultDirectory.exists()) {
        await vaultDirectory.delete(recursive: true);
      }
    }

    Future<({String vaultJson, String metadataJson})>
        exportRawEncryptedFiles() async {
      final String vaultJson = await vaultFilePath.readAsString();
      final String metadataJson = await vaultMetadataFilePath.readAsString();
      return (vaultJson: vaultJson, metadataJson: metadataJson);
    }

    Future<void> importRawEncryptedFiles({
      required String vaultJson,
      required String metadataJson,
    }) async {
      await vaultDirectory.create(recursive: true);
      await vaultMetadataFilePath.writeAsString(metadataJson, flush: true);
      await FilePermissions.restrictToOwner(vaultMetadataFilePath);
      await vaultFilePath.writeAsString(vaultJson, flush: true);
      await FilePermissions.restrictToOwner(vaultFilePath);
    }

    return VaultScope(
      vaultService: vaultService,
      vaultSession: vaultSession,
      createCredential: CreateCredential(repository: credentialRepository),
      deleteCredential: DeleteCredential(repository: credentialRepository),
      findAllCredentials: FindAllCredentials(repository: credentialRepository),
      findCredentialById: FindCredentialById(repository: credentialRepository),
      updateCredential: UpdateCredential(repository: credentialRepository),
      imageRepository: imageRepository,
      rotateMasterPassword: rotateMasterPassword,
      cleanupStorage: cleanupStorage,
      exportRawEncryptedFiles: exportRawEncryptedFiles,
      importRawEncryptedFiles: importRawEncryptedFiles,
      exportRawEncryptedImages: imagesFileStorage.exportRawEncryptedFiles,
      importRawEncryptedImages: imagesFileStorage.importRawEncryptedFiles,
    );
  }

  static Directory _defaultApplicationDataDirectory() {
    final Map<String, String> env = Platform.environment;
    final String separator = Platform.pathSeparator;

    if (Platform.isWindows) {
      final String? localAppData = env['LOCALAPPDATA'];
      if (localAppData != null && localAppData.trim().isNotEmpty) {
        return Directory('$localAppData$separator$applicationDirectoryName');
      }

      final String? userProfile = env['USERPROFILE'];
      if (userProfile != null && userProfile.trim().isNotEmpty) {
        return Directory('$userProfile$separator$applicationDirectoryName');
      }
    } else if (Platform.isMacOS) {
      final String? home = env['HOME'];
      if (home != null && home.trim().isNotEmpty) {
        return Directory(
          '$home${separator}Library${separator}Application Support$separator$applicationDirectoryName',
        );
      }
    } else {
      final String? xdgDataHome = env['XDG_DATA_HOME'];
      if (xdgDataHome != null && xdgDataHome.trim().isNotEmpty) {
        return Directory('$xdgDataHome$separator$applicationDirectoryName');
      }

      final String? home = env['HOME'];
      if (home != null && home.trim().isNotEmpty) {
        return Directory(
          '$home$separator.local${separator}share$separator$applicationDirectoryName',
        );
      }
    }

    return Directory(
      '${Directory.systemTemp.path}$separator$applicationDirectoryName',
    );
  }
}
