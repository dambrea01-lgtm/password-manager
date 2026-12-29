
import 'dart:typed_data';

/// Defines the storage operations required by the application to manage a vault.
///
/// This interface acts as an application output port. It allows application
/// services to interact with vault storage without depending on a concrete
/// infrastructure implementation or its persistence models.
///
/// The infrastructure layer is responsible for implementing this interface
/// and translating application requests into storage operations.
abstract interface class VaultStorage {
  /// Checks whether a vault already exists in persistent storage.
  ///
  /// Returns `true` if the vault exists, or `false` otherwise.
  Future<bool> exists();

  /// Creates and persists a new empty vault using the supplied salt.
  ///
  /// The salt is associated with the cryptographic operations of the vault.
  Future<void> createEmptyVault(Uint8List salt);

  /// Deletes the vault from persistent storage.
  ///
  /// This operation can be used by application services to compensate
  /// for a failed vault creation process.
  Future<void> delete();
}
