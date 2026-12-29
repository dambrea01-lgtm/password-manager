
import 'package:password_manager/domain/entities/vault_metadata.dart';

/// Defines the storage operations required to manage vault security metadata.
///
/// This interface belongs to the application layer and acts as an output
/// port for metadata persistence.
///
/// It allows application services to store and retrieve vault metadata
/// without depending on a specific persistence technology or infrastructure
/// implementation.
///
/// Infrastructure components are responsible for implementing this
/// interface and handling the actual persistence operations.
abstract interface class VaultMetadataStorage {
  /// Checks whether vault security metadata already exists.
  ///
  /// Returns `true` if metadata exists, or `false` otherwise.
  Future<bool> exists();

  /// Stores the security metadata associated with a password vault.
  ///
  /// Implementations should replace any previously stored metadata.
  Future<void> save(VaultMetadata metadata);

  /// Loads the security metadata associated with a password vault.
  ///
  /// Returns the stored metadata, or `null` if no metadata exists.
  Future<VaultMetadata?> load();

  /// Deletes the stored security metadata.
  ///
  /// This operation can be used by application services to compensate
  /// for a failed vault creation process.
  Future<void> delete();
}
