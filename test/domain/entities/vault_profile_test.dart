import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/domain/entities/vault_profile.dart';

void main() {
  group('VaultProfile', () {
    test('should create a profile with trimmed name and generated id', () {
      final profile = VaultProfile(name: '  Personal Vault  ');

      expect(profile.id, isNotEmpty);
      expect(profile.name, 'Personal Vault');
      expect(profile.createdAt.isUtc, isTrue);
    });

    test('should reject empty or whitespace-only name', () {
      expect(() => VaultProfile(name: ''), throwsArgumentError);
      expect(() => VaultProfile(name: '   '), throwsArgumentError);
    });

    test('should reject name exceeding maximum length', () {
      final tooLong = 'A' * (VaultProfile.maxNameLength + 1);

      expect(() => VaultProfile(name: tooLong), throwsArgumentError);
    });

    test('should restore profile preserving id and createdAt', () {
      final createdAt = DateTime.utc(2026, 12, 29, 10, 0);
      final profile = VaultProfile.restore(
        id: 'vault-123',
        name: 'Work',
        createdAt: createdAt,
      );

      expect(profile.id, 'vault-123');
      expect(profile.name, 'Work');
      expect(profile.createdAt, createdAt);
    });

    test('should reject blank id when restoring', () {
      expect(
        () => VaultProfile.restore(
          id: '   ',
          name: 'Work',
          createdAt: DateTime.utc(2026, 1, 1),
        ),
        throwsArgumentError,
      );
    });

    test('copyWith should update name while preserving id and createdAt', () {
      final original = VaultProfile.restore(
        id: 'vault-1',
        name: 'Old Name',
        createdAt: DateTime.utc(2026, 1, 1),
      );

      final renamed = original.copyWith(name: 'New Name');

      expect(renamed.id, original.id);
      expect(renamed.createdAt, original.createdAt);
      expect(renamed.name, 'New Name');
    });
  });
}
