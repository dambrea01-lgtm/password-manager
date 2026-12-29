import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/application/use_cases/create_credential.dart';
import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/domain/repositories/credential_repository.dart';

/// Unit tests for the CreateCredential use case.
void main() {
  late FakeCredentialRepository repository;
  late CreateCredential createCredential;

  /// Initializes the repository and use case before each test.
  setUp(() {
    repository = FakeCredentialRepository();

    createCredential = CreateCredential(
      repository: repository,
    );
  });

  /// Verifies that a credential is created and persisted.
  test('should create and save a credential', () async {
    // Arrange: Define the credential information.
    const service = 'Example Service';
    const username = 'test_user';
    const password = 'FakePassword123!';

    // Act: Execute the credential creation use case.
    final result = await createCredential.execute(
      service: service,
      username: username,
      password: password,
    );

    // Assert: Verify the returned credential.
    expect(result, isA<Credential>());
    expect(result.service, service);
    expect(result.username, username);
    expect(result.password, password);

    // Assert: Verify that the credential was persisted.
    final storedCredential = await repository.findById(result.id);

    expect(storedCredential, isNotNull);
    expect(storedCredential!.id, result.id);
  });

  /// Verifies that the created credential receives a unique identifier.
  test('should generate a unique credential identifier', () async {
    // Arrange: Define the information for two credentials.
    // Act: Create both credentials.
    final firstCredential = await createCredential.execute(
      service: 'Service One',
      username: 'user_one',
      password: 'FakePassword123!',
    );

    final secondCredential = await createCredential.execute(
      service: 'Service Two',
      username: 'user_two',
      password: 'FakePassword456!',
    );

    // Assert: Verify that their identifiers are different.
    expect(firstCredential.id, isNot(secondCredential.id));
  });

  /// Verifies that the creation timestamp is assigned.
  test('should assign a creation timestamp', () async {
    // Arrange: Capture the current time.
    final beforeCreation = DateTime.now();

    // Act: Create a credential.
    final result = await createCredential.execute(
      service: 'Example Service',
      username: 'test_user',
      password: 'FakePassword123!',
    );

    final afterCreation = DateTime.now();

    // Assert: Verify that the timestamp belongs to the expected interval.
    expect(
      result.createdAt.isBefore(beforeCreation),
      isFalse,
    );

    expect(
      result.createdAt.isAfter(afterCreation),
      isFalse,
    );
  });

  /// Verifies that optional notes are preserved.
  test('should preserve optional notes', () async {
    // Arrange: Define optional credential notes.
    const notes = 'Test account information';

    // Act: Create a credential with notes.
    final result = await createCredential.execute(
      service: 'Example Service',
      username: 'test_user',
      password: 'FakePassword123!',
      notes: notes,
    );

    // Assert: Verify that the notes are preserved.
    expect(result.notes, notes);
  });

  /// Verifies that notes can be omitted.
  test('should allow credentials without notes', () async {
    // Arrange: Define the required credential information.
    // Act: Create a credential without optional notes.
    final result = await createCredential.execute(
      service: 'Example Service',
      username: 'test_user',
      password: 'FakePassword123!',
    );

    // Assert: Verify that notes are null.
    expect(result.notes, isNull);
  });

  /// Verifies that invalid service names are rejected.
  test('should reject an empty service name', () async {
    // Arrange: Define invalid credential information.
    // Act and Assert: Verify that credential creation throws an error.
    expect(
          () => createCredential.execute(
        service: '   ',
        username: 'test_user',
        password: 'FakePassword123!',
      ),
      throwsArgumentError,
    );

    // Assert: Verify that no credential was persisted.
    expect(await repository.findAll(), isEmpty);
  });

  /// Verifies that empty usernames are rejected.
  test('should reject an empty username', () async {
    // Arrange: Define invalid credential information.
    // Act and Assert: Verify that credential creation throws an error.
    expect(
          () => createCredential.execute(
        service: 'Example Service',
        username: '   ',
        password: 'FakePassword123!',
      ),
      throwsArgumentError,
    );

    // Assert: Verify that no credential was persisted.
    expect(await repository.findAll(), isEmpty);
  });

  /// Verifies that empty passwords are rejected.
  test('should reject an empty password', () async {
    // Arrange: Define invalid credential information.
    // Act and Assert: Verify that credential creation throws an error.
    expect(
          () => createCredential.execute(
        service: 'Example Service',
        username: 'test_user',
        password: '   ',
      ),
      throwsArgumentError,
    );

    // Assert: Verify that no credential was persisted.
    expect(await repository.findAll(), isEmpty);
  });
}

/// In-memory fake implementation of the credential repository.
///
/// This implementation stores credentials in memory and is used
/// to isolate the use case from external persistence dependencies.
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