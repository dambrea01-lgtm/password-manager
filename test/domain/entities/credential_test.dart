import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/domain/entities/credential.dart';

/// Unit tests for the [Credential] entity.
void main() {
  /// Verifies that a new credential receives a valid UUID.
  test('should generate a unique identifier when created', () {
    // Arrange
    final credential = Credential(
      service: 'GitHub',
      username: 'test_user',
      password: 'TestPassword123!',
    );

    // Act
    final identifier = credential.id;

    // Assert
    expect(identifier, isNotEmpty);
    expect(identifier, matches(
      RegExp(
        r'^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$',
      ),
    ));
  });

  /// Verifies that different credentials receive different identifiers.
  test('should generate different identifiers for different credentials', () {
    // Arrange
    final firstCredential = Credential(
      service: 'GitHub',
      username: 'user_one',
      password: 'Password123!',
    );

    final secondCredential = Credential(
      service: 'GitHub',
      username: 'user_two',
      password: 'Password456!',
    );

    // Act
    final firstIdentifier = firstCredential.id;
    final secondIdentifier = secondCredential.id;

    // Assert
    expect(firstIdentifier, isNot(secondIdentifier));
  });

  /// Verifies that the creation timestamp is generated automatically.
  test('should generate a creation timestamp when created', () {
    // Arrange
    final beforeCreation = DateTime.now();

    // Act
    final credential = Credential(
      service: 'GitHub',
      username: 'test_user',
      password: 'TestPassword123!',
    );

    final afterCreation = DateTime.now();

    // Assert
    expect(
      credential.createdAt.isBefore(beforeCreation),
      isFalse,
    );
    expect(
      credential.createdAt.isAfter(afterCreation),
      isFalse,
    );
  });

  /// Verifies that service and username are trimmed.
  test('should trim service and username when created', () {
    // Arrange
    const service = '  GitHub  ';
    const username = '  test_user  ';

    // Act
    final credential = Credential(
      service: service,
      username: username,
      password: 'TestPassword123!',
    );

    // Assert
    expect(credential.service, 'GitHub');
    expect(credential.username, 'test_user');
  });

  /// Verifies that the password is preserved without modification.
  test('should preserve the original password', () {
    // Arrange
    const password = '  Test Password  ';

    // Act
    final credential = Credential(
      service: 'GitHub',
      username: 'test_user',
      password: password,
    );

    // Assert
    expect(credential.password, password);
  });

  /// Verifies that notes are optional.
  test('should allow null notes', () {
    // Arrange
    final credential = Credential(
      service: 'GitHub',
      username: 'test_user',
      password: 'TestPassword123!',
    );

    // Act
    final notes = credential.notes;

    // Assert
    expect(notes, isNull);
  });

  /// Verifies that empty notes are accepted.
  test('should allow empty notes', () {
    // Arrange
    final credential = Credential(
      service: 'GitHub',
      username: 'test_user',
      password: 'TestPassword123!',
      notes: '',
    );

    // Act
    final notes = credential.notes;

    // Assert
    expect(notes, '');
  });

  /// Verifies that an empty service is rejected.
  test('should throw an ArgumentError when service is empty', () {
    // Arrange
    // Act
    // Assert
    expect(
          () => Credential(
        service: '',
        username: 'test_user',
        password: 'TestPassword123!',
      ),
      throwsArgumentError,
    );
  });

  /// Verifies that a blank service is rejected.
  test('should throw an ArgumentError when service is blank', () {
    // Arrange
    // Act
    // Assert
    expect(
          () => Credential(
        service: '   ',
        username: 'test_user',
        password: 'TestPassword123!',
      ),
      throwsArgumentError,
    );
  });

  /// Verifies that an empty username is rejected.
  test('should throw an ArgumentError when username is empty', () {
    // Arrange
    // Act
    // Assert
    expect(
          () => Credential(
        service: 'GitHub',
        username: '',
        password: 'TestPassword123!',
      ),
      throwsArgumentError,
    );
  });

  /// Verifies that a blank username is rejected.
  test('should throw an ArgumentError when username is blank', () {
    // Arrange
    // Act
    // Assert
    expect(
          () => Credential(
        service: 'GitHub',
        username: '   ',
        password: 'TestPassword123!',
      ),
      throwsArgumentError,
    );
  });

  /// Verifies that an empty password is rejected.
  test('should throw an ArgumentError when password is empty', () {
    // Arrange
    // Act
    // Assert
    expect(
          () => Credential(
        service: 'GitHub',
        username: 'test_user',
        password: '',
      ),
      throwsArgumentError,
    );
  });

  /// Verifies that a blank password is rejected.
  test('should throw an ArgumentError when password is blank', () {
    // Arrange
    // Act
    // Assert
    expect(
          () => Credential(
        service: 'GitHub',
        username: 'test_user',
        password: '   ',
      ),
      throwsArgumentError,
    );
  });

  /// Verifies that an existing credential can be restored.
  test('should restore a credential with its original information', () {
    // Arrange
    final originalDate = DateTime.utc(2025, 5, 10, 12, 30);
    const originalId = '123e4567-e89b-42d3-a456-426614174000';

    // Act
    final credential = Credential.restore(
      id: originalId,
      service: '  GitHub  ',
      username: '  test_user  ',
      password: 'TestPassword123!',
      notes: 'Test notes',
      createdAt: originalDate,
    );

    // Assert
    expect(credential.id, originalId);
    expect(credential.service, 'GitHub');
    expect(credential.username, 'test_user');
    expect(credential.password, 'TestPassword123!');
    expect(credential.notes, 'Test notes');
    expect(credential.createdAt, originalDate);
  });

  /// Verifies that restoring a credential rejects an empty identifier.
  test('should throw an ArgumentError when restored identifier is empty', () {
    // Arrange
    final originalDate = DateTime.utc(2025, 5, 10);

    // Act
    // Assert
    expect(
          () => Credential.restore(
        id: '',
        service: 'GitHub',
        username: 'test_user',
        password: 'TestPassword123!',
        createdAt: originalDate,
      ),
      throwsArgumentError,
    );
  });

  /// Verifies that restoring a credential rejects an invalid service.
  test('should throw an ArgumentError when restored service is blank', () {
    // Arrange
    final originalDate = DateTime.utc(2025, 5, 10);

    // Act
    // Assert
    expect(
          () => Credential.restore(
        id: '123e4567-e89b-42d3-a456-426614174000',
        service: '   ',
        username: 'test_user',
        password: 'TestPassword123!',
        createdAt: originalDate,
      ),
      throwsArgumentError,
    );
  });
}