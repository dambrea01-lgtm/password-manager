import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/domain/entities/vault_avatar.dart';

void main() {
  group('VaultAvatar', () {
    test('defines 8 unique cybersecurity kitten avatars', () {
      expect(VaultAvatar.values, hasLength(8));
      final Set<String> ids = VaultAvatar.values.map((a) => a.id).toSet();
      expect(ids, hasLength(8));
    });

    test('resolves known IDs case-insensitively and defaults unknown/null to shield',
        () {
      expect(VaultAvatar.fromId('cyber'), VaultAvatar.cyber);
      expect(VaultAvatar.fromId('  KING  '), VaultAvatar.king);
      expect(VaultAvatar.fromId(null), VaultAvatar.shield);
      expect(VaultAvatar.fromId(''), VaultAvatar.shield);
      expect(VaultAvatar.fromId('unknown_avatar'), VaultAvatar.shield);
    });
  });
}
