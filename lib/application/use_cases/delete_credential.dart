import 'package:password_manager/domain/repositories/credential_repository.dart';

/// Application use case responsible for deleting credentials.
///
/// This use case delegates credential deletion to the
/// [CredentialRepository] abstraction.
///
/// The application layer does not need to know how credentials
/// are stored or how the deletion is technically performed.
/// Those responsibilities belong to the infrastructure layer.
class DeleteCredential {
  /// Repository used to perform credential deletion.
  final CredentialRepository _repository;

  /// Creates the use case with its required repository dependency.
  ///
  /// Parameters:
  /// - [repository]: Repository responsible for credential deletion.
  DeleteCredential({
    required CredentialRepository repository,
  }) : _repository = repository;

  /// Deletes a credential identified by its unique identifier.
  ///
  /// The identifier is validated before delegating the deletion
  /// request to the repository.
  ///
  /// Parameters:
  /// - [id]: Identifier of the credential to delete.
  ///
  /// Returns a [Future] that completes when the deletion operation
  /// finishes.
  ///
  /// Throws [ArgumentError] if the identifier is empty or blank.
  ///
  /// Repository errors are propagated to the caller.
  Future<void> execute(String id) async {
    // Validate the credential identifier before accessing the repository.
    if (id.trim().isEmpty) {
      throw ArgumentError('Credential ID cannot be empty.');
    }

    // Delegate the deletion operation to the repository.
    await _repository.deleteById(id);
  }
}