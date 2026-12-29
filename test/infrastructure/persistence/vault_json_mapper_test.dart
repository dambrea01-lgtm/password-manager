
import 'dart:convert';
import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/infrastructure/persistence/credential_data.dart';
import 'package:password_manager/infrastructure/persistence/encrypted_credential_data.dart';
import 'package:password_manager/infrastructure/persistence/vault_file.dart';
import 'package:password_manager/infrastructure/persistence/vault_json_mapper.dart';

void main() {
  late VaultJsonMapper mapper;

  setUp(() {
    mapper = VaultJsonMapper();
  });

  group('VaultJsonMapper', () {
    group('toJson', () {
      test('shouldSerializeVaultFileToJson', () {
        // Arrange
        final VaultFile vaultFile = VaultFile(
          formatVersion: 1,
          salt: Uint8List(16),
          credentials: [],
        );

        // Act
        final String json = mapper.toJson(vaultFile);

        // Assert
        expect(json, contains('"formatVersion":1'));
        expect(json, contains('"credentials":[]'));
        expect(json, contains('"salt"'));
      });

      test('shouldRejectNullVaultFileWhenSerializingToJson', () {
        // Arrange
        // The mapper is initialized in setUp.

        // Act
        // Assert
        expect(
              () => mapper.toJson(null),
          throwsA(
            isA<ArgumentError>().having(
                  (error) => error.message,
              'message',
              'VaultFile must not be null.',
            ),
          ),
        );
      });

      test('shouldSerializeByteArraysAsBase64', () {
        // Arrange
        final Uint8List salt = Uint8List.fromList([
          1, 2, 3, 4, 5, 6, 7, 8,
          9, 10, 11, 12, 13, 14, 15, 16,
        ]);

        final VaultFile vaultFile = VaultFile(
          formatVersion: 1,
          salt: salt,
          credentials: [],
        );

        final String expectedBase64 = base64Encode(salt);

        // Act
        final String json = mapper.toJson(vaultFile);

        // Assert
        expect(json, contains(expectedBase64));
      });

      test('shouldSerializeEncryptedCredentialDataAsBase64', () {
        // Arrange
        final Uint8List encryptedData = Uint8List.fromList([
          10, 20, 30, 40,
        ]);

        final VaultFile vaultFile = VaultFile(
          formatVersion: 1,
          salt: Uint8List(16),
          credentials: [
            EncryptedCredentialData(
              id: 'test-credential-id',
              encryptedData: encryptedData,
            ),
          ],
        );

        // Act
        final String json = mapper.toJson(vaultFile);

        // Assert
        expect(json, contains(base64Encode(encryptedData)));
        expect(json, contains('"id":"test-credential-id"'));
      });
    });

    group('fromJson', () {
      test('shouldDeserializeVaultFileFromJson', () {
        // Arrange
        final Uint8List salt = Uint8List(16);
        final Uint8List encryptedData = Uint8List.fromList([
          10, 20, 30, 40,
        ]);

        final VaultFile expectedVaultFile = VaultFile(
          formatVersion: 1,
          salt: salt,
          credentials: [
            EncryptedCredentialData(
              id: 'test-credential-id',
              encryptedData: encryptedData,
            ),
          ],
        );

        final String json = mapper.toJson(expectedVaultFile);

        // Act
        final VaultFile actualVaultFile = mapper.fromJson(json);

        // Assert
        expect(
          actualVaultFile.formatVersion,
          expectedVaultFile.formatVersion,
        );
        expect(actualVaultFile.salt, expectedVaultFile.salt);
        expect(
          actualVaultFile.credentials.length,
          expectedVaultFile.credentials.length,
        );
        expect(
          actualVaultFile.credentials.first.id,
          expectedVaultFile.credentials.first.id,
        );
        expect(
          actualVaultFile.credentials.first.encryptedData,
          expectedVaultFile.credentials.first.encryptedData,
        );
      });

      test('shouldRejectNullJsonWhenDeserializing', () {
        // Arrange
        // The mapper is initialized in setUp.

        // Act
        // Assert
        expect(
              () => mapper.fromJson(null),
          throwsA(
            isA<ArgumentError>().having(
                  (error) => error.message,
              'message',
              'JSON must not be null.',
            ),
          ),
        );
      });

      test('shouldRejectBlankJsonWhenDeserializing', () {
        // Arrange
        const String emptyJson = '';
        const String whitespaceJson = '   ';

        // Act
        // Assert
        expect(
              () => mapper.fromJson(emptyJson),
          throwsA(
            isA<ArgumentError>().having(
                  (error) => error.message,
              'message',
              'JSON must not be blank.',
            ),
          ),
        );

        expect(
              () => mapper.fromJson(whitespaceJson),
          throwsA(
            isA<ArgumentError>().having(
                  (error) => error.message,
              'message',
              'JSON must not be blank.',
            ),
          ),
        );
      });

      test('shouldRejectMalformedJsonWhenDeserializing', () {
        // Arrange
        const String malformedJson = '{';

        // Act
        // Assert
        expect(
              () => mapper.fromJson(malformedJson),
          throwsA(
            isA<FormatException>().having(
                  (error) => error.message,
              'message',
              'Failed to deserialize JSON into vault data.',
            ),
          ),
        );
      });

      test('shouldRejectInvalidVaultDataWhenDeserializing', () {
        // Arrange
        const String json = '''
        {
          "formatVersion": 0,
          "salt": "AAAAAAAAAAAAAAAAAAAAAA==",
          "credentials": []
        }
        ''';

        // Act
        // Assert
        expect(
              () => mapper.fromJson(json),
          throwsA(
            isA<FormatException>().having(
                  (error) => error.message,
              'message',
              'Failed to deserialize JSON into vault data.',
            ),
          ),
        );
      });

      test('shouldRejectInvalidSaltLengthWhenDeserializing', () {
        // Arrange
        const String json = '''
        {
          "formatVersion": 1,
          "salt": "AQID",
          "credentials": []
        }
        ''';

        // Act
        // Assert
        expect(
              () => mapper.fromJson(json),
          throwsA(
            isA<FormatException>().having(
                  (error) => error.message,
              'message',
              'Failed to deserialize JSON into vault data.',
            ),
          ),
        );
      });

      test('shouldRejectNullCredentialWhenDeserializing', () {
        // Arrange
        const String json = '''
        {
          "formatVersion": 1,
          "salt": "AAAAAAAAAAAAAAAAAAAAAA==",
          "credentials": [null]
        }
        ''';

        // Act
        // Assert
        expect(
              () => mapper.fromJson(json),
          throwsA(
            isA<FormatException>().having(
                  (error) => error.message,
              'message',
              'Failed to deserialize JSON into vault data.',
            ),
          ),
        );
      });
    });

    group('credentialDataToJson', () {
      test('shouldSerializeCredentialDataToJson', () {
        // Arrange
        final DateTime createdAt = DateTime.utc(2026, 1, 15, 10, 30);

        final CredentialData credentialData = CredentialData()
          ..id = 'test-credential-id'
          ..service = 'Example Service'
          ..username = 'test-user'
          ..password = 'FakePassword123!'
          ..notes = 'Test notes'
          ..createdAt = createdAt;

        // Act
        final String json = mapper.credentialDataToJson(credentialData);

        // Assert
        final Map<String, dynamic> decoded =
        jsonDecode(json) as Map<String, dynamic>;

        expect(decoded['id'], 'test-credential-id');
        expect(decoded['service'], 'Example Service');
        expect(decoded['username'], 'test-user');
        expect(decoded['password'], 'FakePassword123!');
        expect(decoded['notes'], 'Test notes');
        expect(
          DateTime.parse(decoded['createdAt'] as String),
          createdAt,
        );
      });

      test('shouldSerializeNullCredentialDataFields', () {
        // Arrange
        final CredentialData credentialData = CredentialData();

        // Act
        final String json = mapper.credentialDataToJson(credentialData);

        // Assert
        final Map<String, dynamic> decoded =
        jsonDecode(json) as Map<String, dynamic>;

        expect(decoded['id'], isNull);
        expect(decoded['service'], isNull);
        expect(decoded['username'], isNull);
        expect(decoded['password'], isNull);
        expect(decoded['notes'], isNull);
        expect(decoded['createdAt'], isNull);
      });

      test('shouldRejectNullCredentialDataWhenSerializing', () {
        // Arrange
        // The mapper is initialized in setUp.

        // Act
        // Assert
        expect(
              () => mapper.credentialDataToJson(null),
          throwsA(
            isA<ArgumentError>().having(
                  (error) => error.message,
              'message',
              'CredentialData must not be null.',
            ),
          ),
        );
      });
    });

    group('credentialDataFromJson', () {
      test('shouldDeserializeCredentialDataFromJson', () {
        // Arrange
        const String json = '''
        {
          "id": "test-credential-id",
          "service": "Example Service",
          "username": "test-user",
          "password": "FakePassword123!",
          "notes": "Test notes",
          "createdAt": "2026-01-15T10:30:00.000Z"
        }
        ''';

        // Act
        final CredentialData credentialData =
        mapper.credentialDataFromJson(json);

        // Assert
        expect(credentialData.id, 'test-credential-id');
        expect(credentialData.service, 'Example Service');
        expect(credentialData.username, 'test-user');
        expect(credentialData.password, 'FakePassword123!');
        expect(credentialData.notes, 'Test notes');
        expect(
          credentialData.createdAt,
          DateTime.utc(2026, 1, 15, 10, 30),
        );
      });

      test('shouldPreserveNullNotesWhenDeserializing', () {
        // Arrange
        const String json = '''
        {
          "id": "test-credential-id",
          "service": "Example Service",
          "username": "test-user",
          "password": "FakePassword123!",
          "notes": null,
          "createdAt": "2026-01-15T10:30:00.000Z"
        }
        ''';

        // Act
        final CredentialData credentialData =
        mapper.credentialDataFromJson(json);

        // Assert
        expect(credentialData.notes, isNull);
      });

      test('shouldRejectNullJsonWhenDeserializingCredentialData', () {
        // Arrange
        // The mapper is initialized in setUp.

        // Act
        // Assert
        expect(
              () => mapper.credentialDataFromJson(null),
          throwsA(
            isA<ArgumentError>().having(
                  (error) => error.message,
              'message',
              'JSON must not be null.',
            ),
          ),
        );
      });

      test('shouldRejectBlankJsonWhenDeserializingCredentialData', () {
        // Arrange
        const String emptyJson = '';
        const String whitespaceJson = '   ';

        // Act
        // Assert
        expect(
              () => mapper.credentialDataFromJson(emptyJson),
          throwsA(isA<ArgumentError>()),
        );

        expect(
              () => mapper.credentialDataFromJson(whitespaceJson),
          throwsA(isA<ArgumentError>()),
        );
      });

      test('shouldDeserializeJacksonLocalDateTimeArrayCreatedAt', () {
        // Arrange
        const String json = '''
        {
          "id": "legacy-java-id",
          "service": "GitHub",
          "username": "miguel",
          "password": "LegacyPassword123!",
          "notes": "From Java v0.2.0",
          "createdAt": [2026, 12, 23, 2, 27, 15, 500000000]
        }
        ''';

        // Act
        final CredentialData result = mapper.credentialDataFromJson(json);

        // Assert
        expect(result.id, 'legacy-java-id');
        expect(result.service, 'GitHub');
        expect(result.createdAt, DateTime(2026, 12, 23, 2, 27, 15, 500));
      });

      test('shouldRejectMalformedJsonWhenDeserializingCredentialData', () {
        // Arrange
        const String malformedJson = '{';

        // Act
        // Assert
        expect(
              () => mapper.credentialDataFromJson(malformedJson),
          throwsA(
            isA<FormatException>().having(
                  (error) => error.message,
              'message',
              'Failed to deserialize JSON into credential data.',
            ),
          ),
        );
      });
    });
  });
}
