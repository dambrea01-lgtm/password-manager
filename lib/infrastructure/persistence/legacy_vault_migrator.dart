import 'dart:io';

import 'package:password_manager/domain/entities/vault_profile.dart';
import 'package:password_manager/infrastructure/persistence/file_permissions.dart';
import 'package:password_manager/infrastructure/persistence/vault_registry_file_storage.dart';

/// Performs a safe, one-time migration from the legacy single-vault file layout
/// (`<dataDir>/vault.json` and `<dataDir>/vault-metadata.json`) into the
/// multi-vault directory layout (`<dataDir>/vaults/<id>/...` + `vaults-index.json`).
///
/// The encrypted vault bytes are copied verbatim without decrypting or modifying
/// any sensitive data. Legacy root files are removed only after both destination
/// files and the registry index have been safely persisted.
class LegacyVaultMigrator {
  /// Creates a [LegacyVaultMigrator].
  LegacyVaultMigrator({
    required this.dataDirectory,
    required this.registryStorage,
    this.defaultVaultName = 'Default Vault',
    this.vaultFileName = 'vault.json',
    this.vaultMetadataFileName = 'vault-metadata.json',
    this.vaultsDirectoryName = 'vaults',
  });

  final Directory dataDirectory;
  final VaultRegistryFileStorage registryStorage;
  final String defaultVaultName;
  final String vaultFileName;
  final String vaultMetadataFileName;
  final String vaultsDirectoryName;

  /// Migrates legacy single-vault files if no multi-vault index exists yet
  /// and both legacy files are present.
  ///
  /// Returns the migrated [VaultProfile], or `null` if no migration was needed.
  Future<VaultProfile?> migrateIfNeeded() async {
    if (await registryStorage.exists()) {
      return null;
    }

    final String sep = Platform.pathSeparator;
    final File legacyVaultFile = File('${dataDirectory.path}$sep$vaultFileName');
    final File legacyMetadataFile = File(
      '${dataDirectory.path}$sep$vaultMetadataFileName',
    );

    if (!await legacyVaultFile.exists() || !await legacyMetadataFile.exists()) {
      return null;
    }

    final VaultProfile profile = VaultProfile(name: defaultVaultName);
    final Directory targetDirectory = Directory(
      '${dataDirectory.path}$sep$vaultsDirectoryName$sep${profile.id}',
    );
    await targetDirectory.create(recursive: true);

    final File targetVaultFile = File('${targetDirectory.path}$sep$vaultFileName');
    final File targetMetadataFile = File(
      '${targetDirectory.path}$sep$vaultMetadataFileName',
    );

    await legacyVaultFile.copy(targetVaultFile.path);
    await FilePermissions.restrictToOwner(targetVaultFile);

    await legacyMetadataFile.copy(targetMetadataFile.path);
    await FilePermissions.restrictToOwner(targetMetadataFile);

    await registryStorage.save(profile);

    if (await targetVaultFile.exists() &&
        await targetMetadataFile.exists() &&
        await registryStorage.exists()) {
      await legacyVaultFile.delete();
      await legacyMetadataFile.delete();
    }

    return profile;
  }
}
