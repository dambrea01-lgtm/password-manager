import 'package:flutter_test/flutter_test.dart';

import 'package:password_manager/application/use_cases/find_credential_by_id.dart';
import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/domain/repositories/credential_repository.dart';

/// Unit tests for the FindCredentialById use case.
void main() {
  late FakeCredentialRepository repository;
  late FindCredentialById findCredentialById;

  /// Creates the test dependencies before each test.
  setUp(() {
    repository = FakeCredentialRepository();
    findCredentialById = FindCredentialById(
      repository: repository,
    );
  });

  /// Verifies that an existing credential can be retrieved by its identifier.
  test('should return a credential when the identifier exists', () async {
    // Arrange: Create and store a credential.
    final credential = Credential(
      service: 'GitHub',
      username: 'developer',
      password: 'test-password',
    );

    await repository.save(credential);

    // Act: Retrieve the credential using its identifier.
    final result = await findCredentialById.execute(credential.id);

    // Assert: Verify that the expected credential is returned.
    expect(result, isNotNull);
    expect(result!.id, credential.id);
    expect(result.service, credential.service);
    expect(result.username, credential.username);
    expect(result.password, credential.password);
  });

  /// Verifies that null is returned when the identifier does not exist.
  test('should return null when the identifier does not exist', () async {
    // Arrange: Define an identifier that is not stored in the repository.
    const unknownId = 'unknown-credential-id';

    // Act: Search for a credential using the unknown identifier.
    final result = await findCredentialById.execute(unknownId);

    // Assert: Verify that no credential is returned.
    expect(result, isNull);
  });

  /// Verifies that an empty identifier is rejected.
  test('should throw ArgumentError when the identifier is empty', () async {
    // Arrange: Define an empty identifier.
    const invalidId = '';

    // Act and Assert: Verify that the operation rejects the identifier.
    expect(
          () => findCredentialById.execute(invalidId),
      throwsArgumentError,
    );

    // Assert: Verify that the repository was not accessed.
    expect(repository.findByIdCallCount, 0);
  });

  /// Verifies that a whitespace-only identifier is rejected.
  test('should throw ArgumentError when the identifier contains only whitespace',
          () async {
        // Arrange: Define an identifier containing only whitespace.
        const invalidId = '   ';

        // Act and Assert: Verify that the operation rejects the identifier.
        expect(
              () => findCredentialById.execute(invalidId),
          throwsArgumentError,
        );

        // Assert: Verify that the repository was not accessed.
        expect(repository.findByIdCallCount, 0);
      });

  /// Verifies that the identifier is delegated unchanged to the repository.
  test('should delegate the original identifier to the repository', () async {
    // Arrange: Create and store a credential.
    final credential = Credential(
      service: 'GitHub',
      username: 'developer',
      password: 'test-password',
    );

    await repository.save(credential);

    // Act: Search using the credential identifier.
    await findCredentialById.execute(credential.id);

    // Assert: Verify that the original identifier was delegated.
    expect(repository.lastRequestedId, credential.id);
    expect(repository.findByIdCallCount, 1);
  });
}

/// In-memory fake implementation of [CredentialRepository]
/// used to isolate use case tests from persistence details.
class FakeCredentialRepository implements CredentialRepository {
  /// Stores credentials during tests.
  final List<Credential> _credentials = [];

  /// Number of times the findById method has been called.
  int findByIdCallCount = 0;

  /// Last identifier received by the findById method.
  String? lastRequestedId;

  /// Saves a credential in the in-memory collection.
  @override
  Future<void> save(Credential credential) async {
    _credentials.add(credential);
  }

  /// Returns all credentials stored in memory.
  @override
  Future<List<Credential>> findAll() async {
    return List.unmodifiable(_credentials);
  }

  /// Finds a credential by its identifier.
  @override
  Future<Credential?> findById(String id) async {
    findByIdCallCount++;
    lastRequestedId = id;

    for (final credential in _credentials) {
      if (credential.id == id) {
        return credential;
      }
    }

    return null;
  }

  /// Deletes a credential by its identifier.
  @override
  Future<void> deleteById(String id) async {
    _credentials.removeWhere(
          (credential) => credential.id == id,
    );
  }
}