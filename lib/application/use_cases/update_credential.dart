import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/domain/repositories/credential_repository.dart';

/// Application use case responsible for updating existing credentials.
///
/// This use case retrieves an existing credential, reconstructs it
/// with the updated information and saves it through the repository.
///
/// The original identifier and creation timestamp are preserved
/// so that updating a credential does not change its identity
/// or creation date.
///
/// If the requested credential does not exist, the operation
/// is rejected instead of creating a new credential.
class UpdateCredential {
  /// Repository used to retrieve and update credentials.
  final CredentialRepository _repository;

  /// Creates the use case with its required repository dependency.
  ///
  /// Parameters:
  /// - [repository]: Repository responsible for credential persistence.
  UpdateCredential({
    required CredentialRepository repository,
  }) : _repository = repository;

  /// Updates an existing credential using its unique identifier.
  ///
  /// The original identifier and creation timestamp are preserved.
  /// The repository is only updated if the credential already exists.
  ///
  /// Parameters:
  /// - [id]: Identifier of the credential to update.
  /// - [service]: Updated service name.
  /// - [username]: Updated username.
  /// - [password]: Updated password.
  /// - [notes]: Updated optional notes.
  ///
  /// Returns the updated [Credential] after persistence completes.
  ///
  /// Throws [ArgumentError] if the identifier is empty or blank,
  /// if the credential does not exist, or if the updated
  /// credential contains invalid required fields.
  ///
  /// Repository errors are propagated to the caller.
  Future<Credential> execute({
    required String id,
    required String service,
    required String username,
    required String password,
    String? notes,
  }) async {
    // Validate the identifier before accessing the repository.
    if (id.trim().isEmpty) {
      throw ArgumentError('Credential ID cannot be empty.');
    }

    // Retrieve the existing credential to preserve its identity
    // and original creation timestamp.
    final existingCredential = await _repository.findById(id);

    // Reject the operation if the credential does not exist.
    if (existingCredential == null) {
      throw ArgumentError('Credential not found: $id');
    }

    // Reconstruct the credential with the updated information.
    // The original identifier and creation timestamp remain unchanged.
    final updatedCredential = Credential.restore(
      id: existingCredential.id,
      service: service,
      username: username,
      password: password,
      notes: notes,
      createdAt: existingCredential.createdAt,
    );

    // Save the updated credential.
    // The repository replaces the existing record using its identifier.
    await _repository.save(updatedCredential);

    // Return the updated credential.
    return updatedCredential;
  }
}