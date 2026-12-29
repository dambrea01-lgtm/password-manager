import 'package:password_manager/application/ports/master_password_validation.dart';
import 'package:password_manager/application/services/vault_scope.dart';
import 'package:password_manager/domain/entities/vault_profile.dart';
import 'package:password_manager/domain/repositories/vault_registry.dart';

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
  })  : _vaultRegistry = vaultRegistry,
        _scopeFactory = scopeFactory,
        _masterPasswordValidation = masterPasswordValidation,
        _migrateLegacyVault = migrateLegacyVault;

  final VaultRegistry _vaultRegistry;
  final VaultScope Function(String vaultId) _scopeFactory;
  final MasterPasswordValidation _masterPasswordValidation;
  final Future<void> Function()? _migrateLegacyVault;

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
  }) async {
    await _ensureLegacyMigrated();

    final VaultProfile profile = VaultProfile(name: name);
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
  }) async {
    await _ensureLegacyMigrated();

    final VaultProfile? existing = await _vaultRegistry.findById(vaultId);
    if (existing == null) {
      throw StateError('Vault not found.');
    }

    final VaultProfile updatedProfile = existing.copyWith(name: newName);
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
