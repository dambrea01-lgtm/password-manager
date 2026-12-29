import '../entities/credential.dart';

/// Defines the contract for managing credential persistence.
///
/// This abstract class establishes the operations that the application
/// requires to store, retrieve, search, and delete credentials without
/// depending on a specific storage technology or implementation.
///
/// It belongs to the domain layer because it represents a repository
/// abstraction required by the business logic.
///
/// The domain layer defines which operations are available, while
/// the infrastructure layer provides their concrete implementations.
///
/// This abstraction supports the Dependency Inversion Principle (DIP),
/// allowing higher-level application logic to depend on an abstraction
/// rather than on a concrete storage implementation.
///
/// Implementations of this contract may use different storage
/// technologies, such as local files, databases, or encrypted storage.
abstract class CredentialRepository {
  /// Stores a credential using the repository implementation.
  ///
  /// If a credential with the same identifier already exists,
  /// the implementation may update the existing credential.
  ///
  /// Parameters:
  /// - [credential]: The credential to be stored.
  Future<void> save(Credential credential);

  /// Retrieves all credentials currently managed by the repository.
  ///
  /// If no credentials are available, an empty list must be returned
  /// rather than `null`.
  ///
  /// Returns a list containing all stored credentials.
  /// The list is empty if no credentials are available.
  Future<List<Credential>> findAll();

  /// Retrieves a credential using its unique identifier.
  ///
  /// If no credential matches the supplied identifier,
  /// `null` is returned.
  ///
  /// Parameters:
  /// - [id]: The unique identifier of the credential.
  ///
  /// Returns the matching credential if found;
  /// otherwise, `null`.
  Future<Credential?> findById(String id);

  /// Deletes a credential using its unique identifier.
  ///
  /// If no credential matches the supplied identifier,
  /// the operation does not modify the repository.
  ///
  /// Parameters:
  /// - [id]: The unique identifier of the credential to delete.
  Future<void> deleteById(String id);
}