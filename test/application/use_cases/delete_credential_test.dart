import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/application/use_cases/delete_credential.dart';
import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/domain/repositories/credential_repository.dart';

/// Unit tests for the DeleteCredential use case.
void main() {
  late FakeCredentialRepository repository;
  late DeleteCredential deleteCredential;
  late Credential credential;

  /// Initializes the repository and use case before each test.
  setUp(() async {
    repository = FakeCredentialRepository();

    deleteCredential = DeleteCredential(
      repository: repository,
    );

    // Arrange: Create and store a test credential.
    credential = Credential(
      service: 'Example Service',
      username: 'test_user',
      password: 'FakePassword123!',
    );

    await repository.save(credential);
  });

  /// Verifies that an existing credential is deleted.
  test('should delete an existing credential', () async {
    // Arrange: Use the identifier of the stored credential.
    final credentialId = credential.id;

    // Act: Execute the credential deletion use case.
    await deleteCredential.execute(credentialId);

    // Assert: Verify that the credential no longer exists.
    final result = await repository.findById(credentialId);

    expect(result, isNull);
  });

  /// Verifies that deleting a credential removes it from the collection.
  test('should remove the credential from the repository', () async {
    // Arrange: Verify that the credential is initially stored.
    expect(await repository.findAll(), hasLength(1));

    // Act: Delete the stored credential.
    await deleteCredential.execute(credential.id);

    // Assert: Verify that the repository is empty.
    expect(await repository.findAll(), isEmpty);
  });

  /// Verifies that deleting an unknown identifier does not fail.
  test('should not fail when deleting an unknown identifier', () async {
    // Arrange: Define an identifier that does not exist.
    const unknownId = 'unknown-credential-id';

    // Act: Execute deletion using the unknown identifier.
    await deleteCredential.execute(unknownId);

    // Assert: Verify that the existing credential remains stored.
    expect(await repository.findAll(), hasLength(1));
    expect(
      await repository.findById(credential.id),
      isNotNull,
    );
  });

  /// Verifies that an empty identifier is rejected.
  test('should reject an empty identifier', () async {
    // Arrange: Define an empty identifier.
    const invalidId = '';

    // Act and Assert: Verify that execution throws an ArgumentError.
    await expectLater(
      deleteCredential.execute(invalidId),
      throwsArgumentError,
    );

    // Assert: Verify that the stored credential remains unchanged.
    expect(await repository.findAll(), hasLength(1));
  });

  /// Verifies that an identifier containing only whitespace is rejected.
  test('should reject a blank identifier', () async {
    // Arrange: Define an identifier containing only whitespace.
    const invalidId = '   ';

    // Act and Assert: Verify that execution throws an ArgumentError.
    await expectLater(
      deleteCredential.execute(invalidId),
      throwsArgumentError,
    );

    // Assert: Verify that the stored credential remains unchanged.
    expect(await repository.findAll(), hasLength(1));
  });

  /// Verifies that deleting one credential preserves other credentials.
  test('should preserve other credentials when deleting one', () async {
    // Arrange: Create and store another credential.
    final anotherCredential = Credential(
      service: 'Another Service',
      username: 'another_user',
      password: 'AnotherFakePassword456!',
    );

    await repository.save(anotherCredential);

    // Act: Delete only the first credential.
    await deleteCredential.execute(credential.id);

    // Assert: Verify that the second credential remains stored.
    expect(await repository.findAll(), hasLength(1));

    final result = await repository.findById(anotherCredential.id);

    expect(result, isNotNull);
    expect(result!.service, 'Another Service');
  });
}

/// In-memory fake implementation of the credential repository.
///
/// This implementation stores credentials in memory and allows
/// the use case to be tested without external persistence dependencies.
class FakeCredentialRepository implements CredentialRepository {
  /// Stores credentials using their unique identifiers.
  final Map<String, Credential> _credentials = {};

  /// Saves a credential in the in-memory collection.
  @override
  Future<void> save(Credential credential) async {
    _credentials[credential.id] = credential;
  }

  /// Returns all credentials currently stored.
  @override
  Future<List<Credential>> findAll() async {
    return List<Credential>.unmodifiable(_credentials.values);
  }

  /// Finds a credential by its identifier.
  ///
  /// Returns null if no matching credential exists.
  @override
  Future<Credential?> findById(String id) async {
    return _credentials[id];
  }

  /// Deletes a credential using its identifier.
  @override
  Future<void> deleteById(String id) async {
    _credentials.remove(id);
  }
}