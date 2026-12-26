import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/domain/repositories/credential_repository.dart';

/// Handles the application use case for creating credentials.
///
/// This use case coordinates the creation and storage of a
/// credential. It receives the required information, creates
/// a [Credential] domain entity and delegates its persistence
/// to the [CredentialRepository] abstraction.
///
/// It depends on the repository contract rather than a concrete
/// implementation, following the Dependency Inversion Principle.
class CreateCredential {
  /// Repository used to store credentials.
  final CredentialRepository _repository;

  /// Creates the use case with its required repository dependency.
  ///
  /// Parameters:
  /// - [repository]: Repository responsible for credential persistence.
  ///
  /// The repository is required and cannot be null.
  CreateCredential({
    required CredentialRepository repository,
  }) : _repository = repository;

  /// Creates a new credential and delegates its persistence
  /// to the configured repository.
  ///
  /// The operation consists of three steps:
  /// 1. Creates a [Credential], which validates its required fields
  ///    and generates its identifier and creation timestamp.
  /// 2. Delegates persistence to the repository.
  /// 3. Returns the created credential after persistence completes.
  ///
  /// Parameters:
  /// - [service]: Name of the platform or service.
  /// - [username]: Username associated with the account.
  /// - [password]: Password associated with the account.
  /// - [notes]: Optional additional information.
  ///
  /// Returns the newly created [Credential].
  ///
  /// Throws [ArgumentError] if the required credential fields
  /// are invalid.
  ///
  /// Repository errors are propagated to the caller.
  Future<Credential> execute({
    required String service,
    required String username,
    required String password,
    String? notes,
  }) async {
    // Arrange: Create the domain entity.
    final credential = Credential(
      service: service,
      username: username,
      password: password,
      notes: notes,
    );

    // Act: Delegate credential persistence to the repository.
    await _repository.save(credential);

    // Assert/Result: Return the persisted credential.
    return credential;
  }
}