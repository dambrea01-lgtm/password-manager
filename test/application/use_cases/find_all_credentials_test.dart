import 'package:flutter_test/flutter_test.dart';

import 'package:password_manager/application/use_cases/find_all_credentials.dart';
import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/domain/repositories/credential_repository.dart';

/// Unit tests for the FindAllCredentials use case.
void main() {
  late FakeCredentialRepository repository;
  late FindAllCredentials findAllCredentials;

  /// Creates the test dependencies before each test.
  setUp(() {
    repository = FakeCredentialRepository();
    findAllCredentials = FindAllCredentials(
      repository: repository,
    );
  });

  /// Verifies that all stored credentials are returned.
  test('should return all stored credentials', () async {
    // Arrange: Create and store two credentials.
    final firstCredential = Credential(
      service: 'GitHub',
      username: 'developer',
      password: 'test-password-1',
    );

    final secondCredential = Credential(
      service: 'Google',
      username: 'user',
      password: 'test-password-2',
    );

    await repository.save(firstCredential);
    await repository.save(secondCredential);

    // Act: Retrieve all stored credentials.
    final result = await findAllCredentials.execute();

    // Assert: Verify that both credentials are returned.
    expect(result, hasLength(2));
    expect(result, contains(firstCredential));
    expect(result, contains(secondCredential));
  });

  /// Verifies that an empty list is returned when no credentials exist.
  test('should return an empty list when no credentials exist', () async {
    // Arrange: Keep the repository empty.

    // Act: Retrieve all stored credentials.
    final result = await findAllCredentials.execute();

    // Assert: Verify that the result is an empty list.
    expect(result, isEmpty);
  });

  /// Verifies that the use case does not modify stored credentials.
  test('should return credentials without modifying them', () async {
    // Arrange: Create and store a credential.
    final credential = Credential(
      service: 'GitHub',
      username: 'developer',
      password: 'test-password',
      notes: 'Development account',
    );

    await repository.save(credential);

    // Act: Retrieve all stored credentials.
    final result = await findAllCredentials.execute();

    // Assert: Verify that the retrieved credential remains unchanged.
    expect(result.single.id, credential.id);
    expect(result.single.service, credential.service);
    expect(result.single.username, credential.username);
    expect(result.single.password, credential.password);
    expect(result.single.notes, credential.notes);
    expect(result.single.createdAt, credential.createdAt);
  });
}

/// In-memory fake implementation of [CredentialRepository]
/// used to isolate use case tests from persistence details.
class FakeCredentialRepository implements CredentialRepository {
  /// Stores credentials during tests.
  final List<Credential> _credentials = [];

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