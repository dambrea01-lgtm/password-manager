import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/domain/repositories/credential_repository.dart';

/// Application use case responsible for retrieving all stored credentials.
///
/// This use case delegates credential retrieval to the
/// [CredentialRepository] abstraction.
///
/// The retrieved credentials are returned without modification,
/// keeping persistence details outside the application layer.
class FindAllCredentials {
  /// Repository used to retrieve stored credentials.
  final CredentialRepository _repository;

  /// Creates the use case with its required repository dependency.
  ///
  /// Parameters:
  /// - [repository]: Repository responsible for credential retrieval.
  FindAllCredentials({
    required CredentialRepository repository,
  }) : _repository = repository;

  /// Retrieves all credentials stored in the repository.
  ///
  /// The operation delegates retrieval to the repository
  /// without modifying or transforming the returned credentials.
  ///
  /// Returns a [Future] containing a list of stored credentials.
  /// The list is empty if no credentials exist.
  ///
  /// Repository errors are propagated to the caller.
  Future<List<Credential>> execute() async {
    // Delegate credential retrieval to the repository.
    return await _repository.findAll();
  }
}