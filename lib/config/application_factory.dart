import 'dart:io';

import 'package:password_manager/application/services/master_password_service.dart';
import 'package:password_manager/application/services/vault_service.dart';
import 'package:password_manager/application/services/vault_session.dart';
import 'package:password_manager/application/use_cases/create_credential.dart';
import 'package:password_manager/application/use_cases/delete_credential.dart';
import 'package:password_manager/application/use_cases/find_all_credentials.dart';
import 'package:password_manager/application/use_cases/find_credential_by_id.dart';
import 'package:password_manager/application/use_cases/update_credential.dart';
import 'package:password_manager/config/application_dependencies.dart';
import 'package:password_manager/infrastructure/persistence/vault_file_storage.dart';
import 'package:password_manager/infrastructure/persistence/vault_json_mapper.dart';
import 'package:password_manager/infrastructure/persistence/vault_metadata_file_storage.dart';
import 'package:password_manager/infrastructure/repositories/encrypted_credential_repository.dart';
import 'package:password_manager/infrastructure/security/credential_encryptor.dart';
import 'package:password_manager/infrastructure/security/master_key_deriver.dart';
import 'package:password_manager/infrastructure/security/master_password_validator.dart';
import 'package:password_manager/infrastructure/security/password_generator.dart';
import 'package:password_manager/infrastructure/security/password_verifier.dart';

/// Factory responsible for creating and wiring the application's dependencies.
///
/// Ensures that components requiring access to the derived master key
/// (such as [VaultService] and [EncryptedCredentialRepository]) share
/// the same [VaultSession] instance.
abstract final class ApplicationFactory {
  /// Directory name used to store application data files.
  static const String applicationDirectoryName = 'PasswordManager';

  /// Default file name of the encrypted vault file.
  static const String vaultFileName = 'vault.json';

  /// Default file name of the vault authentication metadata file.
  static const String vaultMetadataFileName = 'vault-metadata.json';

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
  /// An optional [dataDirectory] can be supplied for testing or custom
  /// storage locations.
  static ApplicationDependencies createApplicationDependencies({
    Directory? dataDirectory,
  }) {
    final Directory applicationDataDirectory = resolveApplicationDataDirectory(
      customDirectory: dataDirectory,
    );

    final String separator = Platform.pathSeparator;
    final File vaultFilePath = File(
      '${applicationDataDirectory.path}$separator$vaultFileName',
    );
    final File vaultMetadataFilePath = File(
      '${applicationDataDirectory.path}$separator$vaultMetadataFileName',
    );

    final VaultJsonMapper vaultJsonMapper = VaultJsonMapper();

    final VaultFileStorage vaultFileStorage = VaultFileStorage(
      filePath: vaultFilePath,
      jsonMapper: vaultJsonMapper,
    );

    final VaultMetadataFileStorage vaultMetadataFileStorage =
        VaultMetadataFileStorage(
      filePath: vaultMetadataFilePath,
    );

    final MasterKeyDeriver masterKeyDeriver = MasterKeyDeriver();
    final PasswordVerifier passwordVerifier = PasswordVerifier();
    const MasterPasswordValidator masterPasswordValidator =
        MasterPasswordValidator();
    final PasswordGenerator passwordGenerator = PasswordGenerator();

    final MasterPasswordService masterPasswordService = MasterPasswordService(
      generator: passwordGenerator,
      validation: masterPasswordValidator,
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

    final CredentialEncryptor credentialEncryptor = CredentialEncryptor();

    final EncryptedCredentialRepository credentialRepository =
        EncryptedCredentialRepository(
      vaultFileStorage: vaultFileStorage,
      vaultJsonMapper: vaultJsonMapper,
      credentialEncryptor: credentialEncryptor,
      vaultSession: vaultSession,
    );

    return ApplicationDependencies(
      vaultService: vaultService,
      vaultSession: vaultSession,
      masterPasswordService: masterPasswordService,
      createCredential: CreateCredential(repository: credentialRepository),
      deleteCredential: DeleteCredential(repository: credentialRepository),
      findAllCredentials: FindAllCredentials(repository: credentialRepository),
      findCredentialById: FindCredentialById(repository: credentialRepository),
      updateCredential: UpdateCredential(repository: credentialRepository),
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
