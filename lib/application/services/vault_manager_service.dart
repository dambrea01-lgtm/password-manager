import 'dart:io';

import 'package:password_manager/application/ports/master_password_validation.dart';
import 'package:password_manager/application/services/vault_scope.dart';
import 'package:password_manager/domain/entities/vault_profile.dart';
import 'package:password_manager/domain/repositories/vault_registry.dart';
import 'package:password_manager/infrastructure/persistence/file_permissions.dart';
import 'package:password_manager/infrastructure/persistence/vault_backup_codec.dart';

/// Application service coordinating multiple named password vaults.
///
/// Manages vault registration, creation, unlocking, editing (renaming and
/// optional master password rotation), authenticated deletion, and confirmed
/// force-deletion for unreachable vaults.
class VaultManagerService {
  /// Creates a [VaultManagerService].
  VaultManagerService({
    required VaultRegistry vaultRegistry,
    required VaultScope Function(String vaultId) scopeFactory,
    required MasterPasswordValidation masterPasswordValidation,
    Future<void> Function()? migrateLegacyVault,
    VaultBackupCodec? backupCodec,
    String? defaultBackupDirectoryPath,
  })  : _vaultRegistry = vaultRegistry,
        _scopeFactory = scopeFactory,
        _masterPasswordValidation = masterPasswordValidation,
        _migrateLegacyVault = migrateLegacyVault,
        _backupCodec = backupCodec ?? VaultBackupCodec(),
        defaultBackupDirectoryPath = defaultBackupDirectoryPath ??
            Directory.systemTemp.path;

  final VaultRegistry _vaultRegistry;
  final VaultScope Function(String vaultId) _scopeFactory;
  final MasterPasswordValidation _masterPasswordValidation;
  final Future<void> Function()? _migrateLegacyVault;
  final VaultBackupCodec _backupCodec;

  /// Suggested directory for exporting encrypted vault backup files.
  final String defaultBackupDirectoryPath;

  bool _migrationChecked = false;

  /// Returns all registered vault profiles in insertion order.
  ///
  /// Performs one-time legacy single-vault migration if configured.
  Future<List<VaultProfile>> listVaults() async {
    await _ensureLegacyMigrated();
    return _vaultRegistry.findAll();
  }

  /// Returns master password validation errors for [masterPassword].
  List<String> getMasterPasswordValidationErrors(String masterPassword) {
    return _masterPasswordValidation.getValidationErrors(masterPassword);
  }

  /// Creates a new named password-protected vault, registers it, unlocks its
  /// session, and returns both the created [VaultProfile] and unlocked [VaultScope].
  ///
  /// Throws [ArgumentError] if [name] or [masterPassword] is invalid.
  /// Throws [StateError] if a vault with the same name already exists.
  Future<({VaultProfile profile, VaultScope scope})> createVault({
    required String name,
    required String masterPassword,
    String? avatarId,
  }) async {
    await _ensureLegacyMigrated();

    final VaultProfile profile = VaultProfile(
      name: name,
      avatarId: avatarId,
    );
    await _ensureUniqueName(profile.name);

    _masterPasswordValidation.validate(masterPassword);

    final VaultScope scope = _scopeFactory(profile.id);

    try {
      await scope.vaultService.createPasswordProtectedVault(masterPassword);
      await _vaultRegistry.save(profile);
      await scope.vaultService.unlockVault(masterPassword);
      return (profile: profile, scope: scope);
    } catch (_) {
      scope.vaultSession.lock();
      await _vaultRegistry.deleteById(profile.id);
      try {
        await scope.cleanupStorage();
      } catch (_) {
        // Preserve the original failure.
      }
      rethrow;
    }
  }

  /// Authenticates [masterPassword] for the vault identified by [vaultId]
  /// and returns its unlocked [VaultScope].
  ///
  /// Throws [StateError] if the vault does not exist or authentication fails.
  Future<VaultScope> unlockVault({
    required String vaultId,
    required String masterPassword,
  }) async {
    await _ensureLegacyMigrated();

    final VaultProfile? profile = await _vaultRegistry.findById(vaultId);
    if (profile == null) {
      throw StateError('Vault not found.');
    }

    final VaultScope scope = _scopeFactory(profile.id);
    await scope.vaultService.unlockVault(masterPassword);
    return scope;
  }

  /// Edits a vault's name and optionally rotates its master password.
  ///
  /// Always authenticates [currentMasterPassword] before making any changes.
  /// When [newMasterPassword] is non-empty, it is validated and all stored
  /// credentials are re-encrypted under a freshly generated salt and key.
  ///
  /// Throws [ArgumentError] if [newName] or [newMasterPassword] is invalid.
  /// Throws [StateError] if the vault does not exist, the name conflicts with
  /// another vault, or [currentMasterPassword] is incorrect.
  Future<VaultProfile> editVault({
    required String vaultId,
    required String currentMasterPassword,
    required String newName,
    String? newMasterPassword,
    String? newAvatarId,
  }) async {
    await _ensureLegacyMigrated();

    final VaultProfile? existing = await _vaultRegistry.findById(vaultId);
    if (existing == null) {
      throw StateError('Vault not found.');
    }

    final VaultProfile updatedProfile = existing.copyWith(
      name: newName,
      avatarId: newAvatarId,
    );
    await _ensureUniqueName(updatedProfile.name, excludeVaultId: vaultId);

    final bool shouldRotatePassword =
        newMasterPassword != null && newMasterPassword.isNotEmpty;

    if (shouldRotatePassword) {
      _masterPasswordValidation.validate(newMasterPassword);
    }

    final VaultScope scope = _scopeFactory(existing.id);

    if (shouldRotatePassword) {
      await scope.rotateMasterPassword(
        currentMasterPassword,
        newMasterPassword,
      );
    } else {
      // Authenticate the current master password and lock immediately.
      final session =
          await scope.vaultService.unlockVault(currentMasterPassword);
      session.lock();
    }

    await _vaultRegistry.save(updatedProfile);
    return updatedProfile;
  }

  /// Authenticates [masterPassword] and permanently deletes the vault and its
  /// registry entry.
  Future<void> deleteVault({
    required String vaultId,
    required String masterPassword,
  }) async {
    await _ensureLegacyMigrated();

    final VaultProfile? existing = await _vaultRegistry.findById(vaultId);
    if (existing == null) {
      throw StateError('Vault not found.');
    }

    final VaultScope scope = _scopeFactory(existing.id);
    await scope.vaultService.deleteVault(masterPassword);
    await scope.cleanupStorage();
    await _vaultRegistry.deleteById(existing.id);
  }

  /// Permanently deletes a vault without requiring its master password after
  /// verifying that [confirmationName] matches the vault's exact name.
  ///
  /// Intended for removing an unreachable vault when the master password has
  /// been forgotten.
  Future<void> forceDeleteVault({
    required String vaultId,
    required String confirmationName,
  }) async {
    await _ensureLegacyMigrated();

    final VaultProfile? existing = await _vaultRegistry.findById(vaultId);
    if (existing == null) {
      throw StateError('Vault not found.');
    }

    if (confirmationName.trim() != existing.name.trim()) {
      throw ArgumentError('Confirmation vault name does not match.');
    }

    final VaultScope scope = _scopeFactory(existing.id);
    scope.vaultSession.lock();
    await scope.cleanupStorage();
    await _vaultRegistry.deleteById(existing.id);
  }

  /// Authenticates [masterPassword] for [vaultId] and immediately locks the
  /// session. Useful for verifying credentials before showing a destructive
  /// confirmation dialog.
  Future<void> verifyMasterPassword({
    required String vaultId,
    required String masterPassword,
  }) async {
    final VaultScope scope = await unlockVault(
      vaultId: vaultId,
      masterPassword: masterPassword,
    );
    scope.vaultSession.lock();
  }

  /// Exports a vault's encrypted payload and metadata into a single JSON
  /// backup string without decrypting any credentials.
  Future<String> exportVaultBackup({required String vaultId}) async {
    await _ensureLegacyMigrated();

    final VaultProfile? profile = await _vaultRegistry.findById(vaultId);
    if (profile == null) {
      throw StateError('Vault not found.');
    }

    final VaultScope scope = _scopeFactory(profile.id);
    final exporter = scope.exportRawEncryptedFiles;
    if (exporter == null) {
      throw StateError('Vault backup export is not supported by this storage.');
    }

    final rawFiles = await exporter();
    final rawImages = await scope.exportRawEncryptedImages?.call();
    return _backupCodec.encode(
      vaultName: profile.name,
      vaultJson: rawFiles.vaultJson,
      metadataJson: rawFiles.metadataJson,
      encryptedImages: rawImages,
    );
  }

  /// Exports an encrypted backup of [vaultId] to [destinationFile].
  Future<File> exportVaultBackupToFile({
    required String vaultId,
    required File destinationFile,
  }) async {
    final String backupJson = await exportVaultBackup(vaultId: vaultId);
    await destinationFile.absolute.parent.create(recursive: true);
    await destinationFile.writeAsString(backupJson, flush: true);
    await FilePermissions.restrictToOwner(destinationFile);
    return destinationFile;
  }

  /// Authenticates [masterPassword] for [vaultId] and exports an encrypted
  /// backup to [destinationFile].
  ///
  /// Throws [StateError] if the vault does not exist or [masterPassword] is
  /// incorrect, without writing any file to disk.
  Future<File> exportAuthenticatedVaultBackupToFile({
    required String vaultId,
    required String masterPassword,
    required File destinationFile,
  }) async {
    await verifyMasterPassword(
      vaultId: vaultId,
      masterPassword: masterPassword,
    );
    return exportVaultBackupToFile(
      vaultId: vaultId,
      destinationFile: destinationFile,
    );
  }

  /// Imports an encrypted vault backup JSON string as a new isolated vault.
  ///
  /// When [overrideName] is provided, that exact name must be unique.
  /// Otherwise, if the backup's original name already exists, a numeric suffix
  /// such as `"Personal (2)"` is appended automatically.
  Future<VaultProfile> importVaultBackup({
    required String backupJson,
    String? overrideName,
  }) async {
    await _ensureLegacyMigrated();

    final VaultBackupBundle bundle = _backupCodec.decode(backupJson);
    final String resolvedName = overrideName != null &&
            overrideName.trim().isNotEmpty
        ? overrideName.trim()
        : await _resolveAvailableName(bundle.vaultName);

    if (overrideName != null && overrideName.trim().isNotEmpty) {
      await _ensureUniqueName(resolvedName);
    }

    final VaultProfile profile = VaultProfile(name: resolvedName);
    final VaultScope scope = _scopeFactory(profile.id);
    final importer = scope.importRawEncryptedFiles;
    if (importer == null) {
      throw StateError('Vault backup import is not supported by this storage.');
    }

    try {
      await importer(
        vaultJson: bundle.vaultJson,
        metadataJson: bundle.metadataJson,
      );
      if (bundle.encryptedImages != null &&
          scope.importRawEncryptedImages != null) {
        await scope.importRawEncryptedImages!(bundle.encryptedImages!);
      }
      await _vaultRegistry.save(profile);
      return profile;
    } catch (_) {
      await _vaultRegistry.deleteById(profile.id);
      try {
        await scope.cleanupStorage();
      } catch (_) {
        // Preserve original import error.
      }
      rethrow;
    }
  }

  /// Reads an encrypted backup from [sourceFile] and imports it as a new vault.
  Future<VaultProfile> importVaultBackupFromFile({
    required File sourceFile,
    String? overrideName,
  }) async {
    if (!await sourceFile.exists()) {
      throw FileSystemException('Backup file not found.', sourceFile.path);
    }

    final String rawJson = await sourceFile.readAsString();
    return importVaultBackup(
      backupJson: rawJson,
      overrideName: overrideName,
    );
  }

  /// Suggests a default backup file name for [vaultName].
  String suggestedBackupFileName(String vaultName) {
    final String sanitized = vaultName
        .trim()
        .replaceAll(RegExp(r'[^a-zA-Z0-9_\-]+'), '_')
        .replaceAll(RegExp(r'_+'), '_');
    final String baseName = sanitized.isEmpty ? 'vault' : sanitized;
    return '$baseName-backup.pmvault.json';
  }

  /// Suggests a default backup file path for [vaultName].
  String suggestedBackupPath(String vaultName) {
    return '$defaultBackupDirectoryPath${Platform.pathSeparator}'
        '${suggestedBackupFileName(vaultName)}';
  }

  Future<String> _resolveAvailableName(String baseName) async {
    final List<VaultProfile> existing = await _vaultRegistry.findAll();
    final Set<String> usedLower =
        existing.map((p) => p.name.trim().toLowerCase()).toSet();

    final String trimmedBase = baseName.trim();
    if (!usedLower.contains(trimmedBase.toLowerCase())) {
      return trimmedBase;
    }

    int counter = 2;
    while (true) {
      final String suffix = ' ($counter)';
      final int maxBaseLen = VaultProfile.maxNameLength - suffix.length;
      final String truncatedBase = trimmedBase.length > maxBaseLen
          ? trimmedBase.substring(0, maxBaseLen).trimRight()
          : trimmedBase;
      final String candidate = '$truncatedBase$suffix';
      if (!usedLower.contains(candidate.toLowerCase())) {
        return candidate;
      }
      counter++;
    }
  }

  Future<void> _ensureLegacyMigrated() async {
    if (_migrationChecked) {
      return;
    }
    _migrationChecked = true;
    await _migrateLegacyVault?.call();
  }

  Future<void> _ensureUniqueName(
    String candidateName, {
    String? excludeVaultId,
  }) async {
    final String normalizedCandidate = candidateName.trim().toLowerCase();
    final List<VaultProfile> profiles = await _vaultRegistry.findAll();

    for (final VaultProfile profile in profiles) {
      if (excludeVaultId != null && profile.id == excludeVaultId) {
        continue;
      }
      if (profile.name.trim().toLowerCase() == normalizedCandidate) {
        throw StateError('A vault with this name already exists.');
      }
    }
  }
}
