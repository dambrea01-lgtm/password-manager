import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/infrastructure/persistence/encrypted_credential_data.dart';

void main() {
  group('EncryptedCredentialData', () {
    test('should preserve the credential identifier', () {
      // Arrange
      const String id = '550e8400-e29b-41d4-a716-446655440000';
      final Uint8List encryptedData = Uint8List.fromList([1, 2, 3, 4]);

      // Act
      final EncryptedCredentialData data = EncryptedCredentialData(
        id: id,
        encryptedData: encryptedData,
      );

      // Assert
      expect(data.id, id);
    });

    test('should preserve the encrypted data', () {
      // Arrange
      final Uint8List encryptedData = Uint8List.fromList([1, 2, 3, 4]);

      // Act
      final EncryptedCredentialData data = EncryptedCredentialData(
        id: '550e8400-e29b-41d4-a716-446655440000',
        encryptedData: encryptedData,
      );

      // Assert
      expect(data.encryptedData, orderedEquals([1, 2, 3, 4]));
    });

    test('should create a defensive copy of the input data', () {
      // Arrange
      final Uint8List encryptedData = Uint8List.fromList([1, 2, 3, 4]);

      // Act
      final EncryptedCredentialData data = EncryptedCredentialData(
        id: '550e8400-e29b-41d4-a716-446655440000',
        encryptedData: encryptedData,
      );

      encryptedData[0] = 99;

      // Assert
      expect(data.encryptedData, orderedEquals([1, 2, 3, 4]));
    });

    test('should return a defensive copy of encrypted data', () {
      // Arrange
      final EncryptedCredentialData data = EncryptedCredentialData(
        id: '550e8400-e29b-41d4-a716-446655440000',
        encryptedData: Uint8List.fromList([1, 2, 3, 4]),
      );

      // Act
      final Uint8List returnedData = data.encryptedData;
      returnedData[0] = 99;

      // Assert
      expect(data.encryptedData, orderedEquals([1, 2, 3, 4]));
    });

    test('should return a different array instance on each access', () {
      // Arrange
      final EncryptedCredentialData data = EncryptedCredentialData(
        id: '550e8400-e29b-41d4-a716-446655440000',
        encryptedData: Uint8List.fromList([1, 2, 3, 4]),
      );

      // Act
      final Uint8List firstAccess = data.encryptedData;
      final Uint8List secondAccess = data.encryptedData;

      // Assert
      expect(identical(firstAccess, secondAccess), isFalse);
    });

    test('should allow empty encrypted data', () {
      // Arrange
      final Uint8List encryptedData = Uint8List(0);

      // Act
      final EncryptedCredentialData data = EncryptedCredentialData(
        id: '550e8400-e29b-41d4-a716-446655440000',
        encryptedData: encryptedData,
      );

      // Assert
      expect(data.encryptedData, isEmpty);
    });

    test('should preserve an empty identifier string', () {
      // Arrange
      final Uint8List encryptedData = Uint8List.fromList([1, 2, 3]);

      // Act
      final EncryptedCredentialData data = EncryptedCredentialData(
        id: '',
        encryptedData: encryptedData,
      );

      // Assert
      expect(data.id, isEmpty);
    });
  });
}