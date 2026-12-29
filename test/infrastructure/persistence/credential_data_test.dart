import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/infrastructure/persistence/credential_data.dart';

void main() {
  group('CredentialData', () {
    late Credential credential;

    setUp(() {
      credential = Credential.restore(
        id: '550e8400-e29b-41d4-a716-446655440000',
        service: 'Example Service',
        username: 'test_user',
        password: 'TestPassword123!',
        notes: 'Test notes',
        createdAt: DateTime(2025, 1, 15, 10, 30),
      );
    });

    group('fromCredential', () {
      test('should preserve all credential fields', () {
        // Arrange
        // The credential is initialized in setUp.

        // Act
        final result = CredentialData.fromCredential(credential);

        // Assert
        expect(result.id, credential.id);
        expect(result.service, credential.service);
        expect(result.username, credential.username);
        expect(result.password, credential.password);
        expect(result.notes, credential.notes);
        expect(result.createdAt, credential.createdAt);
      });

      test('should preserve null notes', () {
        // Arrange
        final credentialWithoutNotes = Credential.restore(
          id: '550e8400-e29b-41d4-a716-446655440001',
          service: 'Example Service',
          username: 'test_user',
          password: 'TestPassword123!',
          notes: null,
          createdAt: DateTime(2025, 1, 15, 10, 30),
        );

        // Act
        final result = CredentialData.fromCredential(
          credentialWithoutNotes,
        );

        // Assert
        expect(result.notes, isNull);
      });

      test('should preserve the original identifier', () {
        // Arrange
        // The credential is initialized in setUp.

        // Act
        final result = CredentialData.fromCredential(credential);

        // Assert
        expect(result.id, '550e8400-e29b-41d4-a716-446655440000');
      });

      test('should preserve the original creation timestamp', () {
        // Arrange
        // The credential is initialized in setUp.

        // Act
        final result = CredentialData.fromCredential(credential);

        // Assert
        expect(result.createdAt, DateTime(2025, 1, 15, 10, 30));
      });
    });

    group('toCredential', () {
      test('should reconstruct the original credential', () {
        // Arrange
        final credentialData = CredentialData.fromCredential(credential);

        // Act
        final result = credentialData.toCredential();

        // Assert
        expect(result.id, credential.id);
        expect(result.service, credential.service);
        expect(result.username, credential.username);
        expect(result.password, credential.password);
        expect(result.notes, credential.notes);
        expect(result.createdAt, credential.createdAt);
      });

      test('should preserve null notes when reconstructing a credential', () {
        // Arrange
        final credentialWithoutNotes = Credential.restore(
          id: '550e8400-e29b-41d4-a716-446655440002',
          service: 'Example Service',
          username: 'test_user',
          password: 'TestPassword123!',
          notes: null,
          createdAt: DateTime(2025, 1, 15, 10, 30),
        );

        final credentialData = CredentialData.fromCredential(
          credentialWithoutNotes,
        );

        // Act
        final result = credentialData.toCredential();

        // Assert
        expect(result.notes, isNull);
      });

      test('should preserve the original identifier and timestamp', () {
        // Arrange
        final credentialData = CredentialData.fromCredential(credential);

        // Act
        final result = credentialData.toCredential();

        // Assert
        expect(result.id, credential.id);
        expect(result.createdAt, credential.createdAt);
      });
    });

    group('round-trip conversion', () {
      test('should preserve all fields after converting in both directions',
              () {
            // Arrange
            // The credential is initialized in setUp.

            // Act
            final credentialData = CredentialData.fromCredential(credential);
            final result = credentialData.toCredential();

            // Assert
            expect(result.id, credential.id);
            expect(result.service, credential.service);
            expect(result.username, credential.username);
            expect(result.password, credential.password);
            expect(result.notes, credential.notes);
            expect(result.createdAt, credential.createdAt);
          });
    });

    group('toCredential validation', () {
      test('should reject missing identifier', () {
        // Arrange
        final credentialData = CredentialData.fromCredential(credential)
          ..id = null;

        // Act
        // Assert
        expect(
          credentialData.toCredential,
          throwsA(isA<TypeError>()),
        );
      });

      test('should reject missing creation timestamp', () {
        // Arrange
        final credentialData = CredentialData.fromCredential(credential)
          ..createdAt = null;

        // Act
        // Assert
        expect(
          credentialData.toCredential,
          throwsA(isA<TypeError>()),
        );
      });
    });
  });
}