import 'package:flutter_test/flutter_test.dart';

import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/domain/repositories/credential_repository.dart';

/// Unit tests for the [CredentialRepository] contract.
///
/// These tests verify the expected behavior of the repository operations:
/// - Saving credentials.
/// - Retrieving all credentials.
/// - Finding credentials by identifier.
/// - Deleting credentials.
///
/// A fake in-memory implementation is used to test the repository contract
/// without depending on files, databases, or external storage systems.
void main() {
  /// Repository instance used throughout the tests.
  late FakeCredentialRepository repository;

  /// First sample credential used in the test scenarios.
  late Credential credential;

  /// Second sample credential used to test multiple stored credentials.
  late Credential anotherCredential;

  /// Initializes the test dependencies before each test.
  ///
  /// A new repository and new sample credentials are created before
  /// every test to ensure that tests remain independent.
  setUp(() {
    // Arrange: Create a fresh repository with empty in-memory storage.
    repository = FakeCredentialRepository();

    // Create a sample credential using fictitious test information.
    credential = Credential(
      service: 'Example Service',
      username: 'test_user',
      password: 'FakePassword123!',
      notes: 'First test credential',
    );

    // Create another sample credential for collection-related tests.
    anotherCredential = Credential(
      service: 'Another Service',
      username: 'another_user',
      password: 'AnotherFakePassword456!',
      notes: 'Second test credential',
    );
  });

  /// Verifies that a credential can be successfully saved.
  test('should save a credential', () async {
    // Arrange: Use the repository initialized in setUp.

    // Act: Store the sample credential in the repository.
    await repository.save(credential);

    // Assert: Verify that the stored credential can be retrieved.
    expect(await repository.findAll(), contains(credential));
  });

  /// Verifies that all stored credentials can be retrieved.
  ///
  /// The repository must return every credential currently stored.
  test('should return all stored credentials', () async {
    // Arrange: Store two different credentials.
    await repository.save(credential);
    await repository.save(anotherCredential);

    // Act: Retrieve all credentials from the repository.
    final result = await repository.findAll();

    // Assert: Verify that both credentials are present.
    expect(result, hasLength(2));
    expect(result, contains(credential));
    expect(result, contains(anotherCredential));
  });

  /// Verifies that an empty list is returned when no credentials exist.
  ///
  /// The repository must return an empty collection instead of null
  /// when there are no stored credentials.
  test('should return an empty list when no credentials exist', () async {
    // Arrange: Use the empty repository initialized in setUp.

    // Act: Request all credentials from the repository.
    final result = await repository.findAll();

    // Assert: Verify that the returned collection is empty.
    expect(result, isEmpty);
  });

  /// Verifies that a credential can be found using its unique identifier.
  test('should find a credential by its identifier', () async {
    // Arrange: Store the credential before searching for it.
    await repository.save(credential);

    // Act: Retrieve the credential using its unique identifier.
    final result = await repository.findById(credential.id);

    // Assert: Verify that the returned credential matches the original.
    expect(result, isNotNull);
    expect(result, credential);
  });

  /// Verifies that null is returned when a credential cannot be found.
  ///
  /// This behavior corresponds to Java's Optional.empty().
  test('should return null when a credential is not found', () async {
    // Arrange: Define an identifier that does not exist in the repository.
    const unknownId = 'unknown-credential-id';

    // Act: Search for a credential using the unknown identifier.
    final result = await repository.findById(unknownId);

    // Assert: Verify that the repository returns null.
    expect(result, isNull);
  });

  /// Verifies that a credential can be deleted using its identifier.
  test('should delete a credential by its identifier', () async {
    // Arrange: Store the credential that will be deleted.
    await repository.save(credential);

    // Act: Delete the credential using its unique identifier.
    await repository.deleteById(credential.id);

    // Assert: Verify that the credential no longer exists.
    expect(await repository.findById(credential.id), isNull);
    expect(await repository.findAll(), isEmpty);
  });

  /// Verifies that deleting an unknown identifier does not modify storage.
  ///
  /// The repository must preserve its existing credentials when
  /// the requested identifier does not exist.
  test(
    'should not modify the repository when deleting an unknown identifier',
        () async {
      // Arrange: Store a credential that must remain unchanged.
      await repository.save(credential);

      // Act: Attempt to delete a credential using an unknown identifier.
      await repository.deleteById('unknown-credential-id');

      // Assert: Verify that the original credential is still stored.
      expect(await repository.findAll(), [credential]);
    },
  );

  /// Verifies that saving an existing identifier replaces its stored value.
  ///
  /// The repository contract allows an implementation to update
  /// an existing credential when the same identifier is saved again.
  test(
    'should update a credential when saving an existing identifier',
        () async {
      // Arrange: Store the original credential.
      await repository.save(credential);

      // Create an updated credential while preserving its original ID
      // and creation timestamp.
      final updatedCredential = Credential.restore(
        id: credential.id,
        service: 'Updated Service',
        username: 'updated_user',
        password: 'UpdatedFakePassword789!',
        notes: 'Updated test credential',
        createdAt: credential.createdAt,
      );

      // Act: Save the updated credential using the same identifier.
      await repository.save(updatedCredential);

      // Assert: Retrieve the credential and verify its updated information.
      final result = await repository.findById(credential.id);

      expect(result, isNotNull);
      expect(result!.service, 'Updated Service');
      expect(result.username, 'updated_user');
      expect(result.password, 'UpdatedFakePassword789!');

      // Verify that updating did not create an additional entry.
      expect(await repository.findAll(), hasLength(1));
    },
  );
}

/// In-memory fake implementation of [CredentialRepository].
///
/// This class provides a lightweight storage mechanism for unit testing.
///
/// Instead of writing credentials to files or databases, it stores them
/// in a map indexed by their unique identifiers.
///
/// This implementation allows the repository contract to be tested
/// independently of infrastructure and external storage dependencies.
class FakeCredentialRepository implements CredentialRepository {
  /// Internal storage for credentials indexed by their unique identifiers.
  ///
  /// The credential ID is used as the map key to guarantee that
  /// each identifier corresponds to a single stored credential.
  final Map<String, Credential> _credentials = {};

  /// Stores a credential in the in-memory repository.
  ///
  /// If a credential with the same identifier already exists,
  /// its stored value is replaced.
  ///
  /// Parameters:
  /// - [credential]: The credential to store.
  ///
  /// Returns a [Future] that completes when the operation finishes.
  @override
  Future<void> save(Credential credential) async {
    // Store the credential using its unique identifier.
    //
    // Map assignment automatically replaces an existing value
    // when the same key is used again.
    _credentials[credential.id] = credential;
  }

  /// Retrieves all credentials currently stored in the repository.
  ///
  /// Returns an unmodifiable list containing all stored credentials.
  /// If the repository is empty, an empty list is returned.
  ///
  /// Returning an unmodifiable list prevents callers from modifying
  /// the collection maintained by this fake repository.
  @override
  Future<List<Credential>> findAll() async {
    // Create an independent, unmodifiable list from the stored values.
    return List<Credential>.unmodifiable(_credentials.values);
  }

  /// Retrieves a credential using its unique identifier.
  ///
  /// If the identifier exists, the corresponding credential is returned.
  /// Otherwise, null is returned.
  ///
  /// Parameters:
  /// - [id]: The unique identifier of the credential.
  ///
  /// Returns the matching [Credential], or null if it does not exist.
  @override
  Future<Credential?> findById(String id) async {
    // Retrieve the credential associated with the supplied identifier.
    return _credentials[id];
  }

  /// Deletes a credential using its unique identifier.
  ///
  /// If the identifier does not exist, the repository remains unchanged.
  ///
  /// Parameters:
  /// - [id]: The unique identifier of the credential to delete.
  ///
  /// Returns a [Future] that completes when the operation finishes.
  @override
  Future<void> deleteById(String id) async {
    // Remove the credential associated with the supplied identifier.
    //
    // If the identifier is not present, remove() does nothing.
    _credentials.remove(id);
  }
}