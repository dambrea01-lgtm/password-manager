import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/domain/entities/vault_image.dart';

void main() {
  group('VaultImage', () {
    test('creates a valid VaultImage with trimmed fields and UUID v4', () {
      final VaultImage image = VaultImage(
        title: '  Passport Scan  ',
        originalFileName: '  passport.png  ',
        mimeType: ' image/png ',
        width: 800,
        height: 600,
        byteSize: 42000,
        notes: '  Keep confidential  ',
        hasHiddenMessage: true,
      );

      expect(image.id, isNotEmpty);
      expect(image.title, 'Passport Scan');
      expect(image.originalFileName, 'passport.png');
      expect(image.mimeType, 'image/png');
      expect(image.width, 800);
      expect(image.height, 600);
      expect(image.byteSize, 42000);
      expect(image.notes, 'Keep confidential');
      expect(image.hasHiddenMessage, isTrue);
    });

    test('normalizes blank notes to null and supports copyWith', () {
      final DateTime createdAt = DateTime.utc(2026, 12, 30, 12, 0);
      final VaultImage original = VaultImage.restore(
        id: 'img-1',
        title: 'Family Photo',
        originalFileName: 'family.jpg',
        mimeType: 'image/jpeg',
        width: 640,
        height: 480,
        byteSize: 12345,
        notes: '   ',
        createdAt: createdAt,
      );

      expect(original.notes, isNull);

      final VaultImage updated = original.copyWith(
        title: 'Updated Photo',
        notes: 'Summer trip',
        hasHiddenMessage: true,
      );
      expect(updated.id, original.id);
      expect(updated.title, 'Updated Photo');
      expect(updated.notes, 'Summer trip');
      expect(updated.hasHiddenMessage, isTrue);
      expect(updated.createdAt, createdAt);

      final VaultImage cleared = updated.copyWith(clearNotes: true);
      expect(cleared.notes, isNull);
    });

    test('enforces validation rules on title, dimensions, and byte size', () {
      expect(
        () => VaultImage(
          title: '   ',
          originalFileName: 'a.png',
          mimeType: 'image/png',
          width: 10,
          height: 10,
          byteSize: 100,
        ),
        throwsArgumentError,
      );

      expect(
        () => VaultImage(
          title: 'A' * (VaultImage.maxTitleLength + 1),
          originalFileName: 'a.png',
          mimeType: 'image/png',
          width: 10,
          height: 10,
          byteSize: 100,
        ),
        throwsArgumentError,
      );

      expect(
        () => VaultImage(
          title: 'Valid',
          originalFileName: 'a.png',
          mimeType: 'image/png',
          width: 0,
          height: 10,
          byteSize: 100,
        ),
        throwsArgumentError,
      );

      expect(
        () => VaultImage(
          title: 'Valid',
          originalFileName: 'a.png',
          mimeType: 'image/png',
          width: 10,
          height: 10,
          byteSize: 0,
        ),
        throwsArgumentError,
      );
    });

    test('implements value equality and hashCode consistently', () {
      final DateTime ts = DateTime.utc(2026, 12, 30);
      final VaultImage a = VaultImage.restore(
        id: 'same-id',
        title: 'Doc',
        originalFileName: 'doc.png',
        mimeType: 'image/png',
        width: 100,
        height: 100,
        byteSize: 500,
        notes: 'Note',
        createdAt: ts,
      );
      final VaultImage b = VaultImage.restore(
        id: 'same-id',
        title: 'Doc',
        originalFileName: 'doc.png',
        mimeType: 'image/png',
        width: 100,
        height: 100,
        byteSize: 500,
        notes: 'Note',
        createdAt: ts,
      );

      expect(a, equals(b));
      expect(a.hashCode, equals(b.hashCode));
    });
  });
}
