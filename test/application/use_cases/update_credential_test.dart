import 'package:flutter_test/flutter_test.dart';

import 'package:password_manager/application/use_cases/update_credential.dart';
import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/domain/repositories/credential_repository.dart';

/// Unit tests for the UpdateCredential use case.
void main() {
  late FakeCredentialRepository repository;
  late UpdateCredential updateCredential;

  /// Creates the test dependencies before each test.
  setUp(() {
    repository = FakeCredentialRepository();

    updateCredential = UpdateCredential(
      repository: repository,
    );
  });

  /// Verifies that an existing credential can be updated.
  test('should update an existing credential', () async {
    // Arrange: Create and store an original credential.
    final originalCredential = Credential(
      service: 'GitHub',
      username: 'old-user',
      password: 'old-password',
      notes: 'Original notes',
    );

    await repository.save(originalCredential);

    // Act: Update the existing credential.
    final result = await updateCredential.execute(
      id: originalCredential.id,
      service: 'Google',
      username: 'new-user',
      password: 'new-password',
      notes: 'Updated notes',
    );

    // Assert: Verify that the updated information is returned.
    expect(result.service, 'Google');
    expect(result.username, 'new-user');
    expect(result.password, 'new-password');
    expect(result.notes, 'Updated notes');
  });

  /// Verifies that the original identifier is preserved.
  test('should preserve the original credential identifier', () async {
    // Arrange: Create and store an original credential.
    final originalCredential = Credential(
      service: 'GitHub',
      username: 'developer',
      password: 'old-password',
    );

    await repository.save(originalCredential);

    // Act: Update the credential.
    final result = await updateCredential.execute(
      id: originalCredential.id,
      service: 'Google',
      username: 'developer',
      password: 'new-password',
    );

    // Assert: Verify that the original identifier is preserved.
    expect(result.id, originalCredential.id);
  });

  /// Verifies that the original creation timestamp is preserved.
  test('should preserve the original creation timestamp', () async {
    // Arrange: Create and store an original credential.
    final originalCredential = Credential(
      service: 'GitHub',
      username: 'developer',
      password: 'old-password',
    );

    await repository.save(originalCredential);

    // Act: Update the credential.
    final result = await updateCredential.execute(
      id: originalCredential.id,
      service: 'Google',
      username: 'developer',
      password: 'new-password',
    );

    // Assert: Verify that the original creation timestamp is preserved.
    expect(result.createdAt, originalCredential.createdAt);
  });

  /// Verifies that the repository stores the updated credential.
  test('should save the updated credential in the repository', () async {
    // Arrange: Create and store an original credential.
    final originalCredential = Credential(
      service: 'GitHub',
      username: 'developer',
      password: 'old-password',
    );

    await repository.save(originalCredential);

    // Act: Update the credential.
    await updateCredential.execute(
      id: originalCredential.id,
      service: 'Google',
      username: 'new-user',
      password: 'new-password',
    );

    // Assert: Verify that the repository contains the updated information.
    final storedCredential = await repository.findById(
      originalCredential.id,
    );

    expect(storedCredential, isNotNull);
    expect(storedCredential!.service, 'Google');
    expect(storedCredential.username, 'new-user');
    expect(storedCredential.password, 'new-password');
  });

  /// Verifies that updating a nonexistent credential is rejected.
  test('should throw ArgumentError when the credential does not exist',
          () async {
        // Arrange: Define an identifier that does not exist.
        const unknownId = 'unknown-credential-id';

        // Act and Assert: Verify that the operation rejects the identifier.
        await expectLater(
          updateCredential.execute(
            id: unknownId,
            service: 'GitHub',
            username: 'developer',
            password: 'new-password',
          ),
          throwsArgumentError,
        );

        // Assert: Verify that no credential was saved.
        expect(repository.saveCallCount, 0);
      });

  /// Verifies that an empty identifier is rejected.
  test('should throw ArgumentError when the identifier is empty', () async {
    // Arrange: Define an empty identifier.
    const invalidId = '';

    // Act and Assert: Verify that the operation rejects the identifier.
    await expectLater(
      updateCredential.execute(
        id: invalidId,
        service: 'GitHub',
        username: 'developer',
        password: 'new-password',
      ),
      throwsArgumentError,
    );

    // Assert: Verify that the repository was not accessed.
    expect(repository.findByIdCallCount, 0);
    expect(repository.saveCallCount, 0);
  });

  /// Verifies that a whitespace-only identifier is rejected.
  test('should throw ArgumentError when the identifier contains only whitespace',
          () async {
        // Arrange: Define an identifier containing only whitespace.
        const invalidId = '   ';

        // Act and Assert: Verify that the operation rejects the identifier.
        await expectLater(
          updateCredential.execute(
            id: invalidId,
            service: 'GitHub',
            username: 'developer',
            password: 'new-password',
          ),
          throwsArgumentError,
        );

        // Assert: Verify that the repository was not accessed.
        expect(repository.findByIdCallCount, 0);
        expect(repository.saveCallCount, 0);
      });

  /// Verifies that invalid updated information is rejected.
  test('should reject updated credentials with an empty service', () async {
    // Arrange: Create and store an original credential.
    final originalCredential = Credential(
      service: 'GitHub',
      username: 'developer',
      password: 'old-password',
    );

    await repository.save(originalCredential);

    // Act and Assert: Verify that an empty service is rejected.
    await expectLater(
      updateCredential.execute(
        id: originalCredential.id,
        service: '   ',
        username: 'developer',
        password: 'new-password',
      ),
      throwsArgumentError,
    );

    // Assert: Verify that the original credential remains unchanged.
    final storedCredential = await repository.findById(
      originalCredential.id,
    );

    expect(storedCredential!.service, 'GitHub');
    expect(storedCredential.password, 'old-password');
  });

  /// Verifies that optional notes can be updated to null.
  test('should allow clearing optional notes', () async {
    // Arrange: Create and store a credential with notes.
    final originalCredential = Credential(
      service: 'GitHub',
      username: 'developer',
      password: 'old-password',
      notes: 'Original notes',
    );

    await repository.save(originalCredential);

    // Act: Update the credential without providing notes.
    final result = await updateCredential.execute(
      id: originalCredential.id,
      service: 'GitHub',
      username: 'developer',
      password: 'new-password',
    );

    // Assert: Verify that the notes have been cleared.
    expect(result.notes, isNull);
  });
}

/// In-memory fake implementation of [CredentialRepository]
/// used to isolate use case tests from persistence details.
class FakeCredentialRepository implements CredentialRepository {
  /// Stores credentials during tests.
  final List<Credential> _credentials = [];

  /// Number of times the findById method has been called.
  int findByIdCallCount = 0;

  /// Number of times the save method has been called.
  int saveCallCount = 0;

  /// Saves or replaces a credential in the in-memory collection.
  @override
  Future<void> save(Credential credential) async {
    saveCallCount++;

    final existingIndex = _credentials.indexWhere(
          (storedCredential) => storedCredential.id == credential.id,
    );

    if (existingIndex == -1) {
      _credentials.add(credential);
    } else {
      _credentials[existingIndex] = credential;
    }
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