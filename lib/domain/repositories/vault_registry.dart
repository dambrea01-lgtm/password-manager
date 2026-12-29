import 'package:password_manager/domain/entities/vault_profile.dart';

/// Contract for persisting and querying registered [VaultProfile] entries.
///
/// Allows application services to manage multiple named vaults without
/// depending on a specific storage mechanism.
abstract interface class VaultRegistry {
  /// Returns all registered vault profiles in their stored order.
  Future<List<VaultProfile>> findAll();

  /// Finds a vault profile by its unique [id], or `null` if not found.
  Future<VaultProfile?> findById(String id);

  /// Persists a vault profile, updating it in place if its [id] already exists.
  Future<void> save(VaultProfile profile);

  /// Removes the vault profile identified by [id] if it exists.
  Future<void> deleteById(String id);
}
