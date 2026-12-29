import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/domain/repositories/credential_repository.dart';

/// Application use case responsible for finding a credential by its identifier.
///
/// This use case delegates credential retrieval to the
/// [CredentialRepository] abstraction.
///
/// The application layer does not implement the search logic itself.
/// That responsibility belongs to the repository implementation.
class FindCredentialById {
  /// Repository used to retrieve credentials.
  final CredentialRepository _repository;

  /// Creates the use case with its required repository dependency.
  ///
  /// Parameters:
  /// - [repository]: Repository responsible for credential retrieval.
  FindCredentialById({
    required CredentialRepository repository,
  }) : _repository = repository;

  /// Finds a credential using its unique identifier.
  ///
  /// The identifier is validated before delegating the search
  /// operation to the repository.
  ///
  /// Parameters:
  /// - [id]: Unique identifier of the credential.
  ///
  /// Returns the matching [Credential], or `null` if no
  /// credential with the specified identifier exists.
  ///
  /// Throws [ArgumentError] if the identifier is null,
  /// empty or contains only whitespace.
  ///
  /// Repository errors are propagated to the caller.
  Future<Credential?> execute(String id) async {
    // Validate the identifier before accessing the repository.
    if (id.trim().isEmpty) {
      throw ArgumentError('Credential ID cannot be empty.');
    }

    // Delegate the search operation to the repository.
    return await _repository.findById(id);
  }
}