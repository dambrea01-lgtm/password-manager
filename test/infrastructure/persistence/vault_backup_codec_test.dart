import 'dart:convert';
import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/infrastructure/persistence/vault_backup_codec.dart';

void main() {
  final codec = VaultBackupCodec();

  final validSalt = base64Encode(Uint8List.fromList(List<int>.filled(16, 5)));
  final validVerifier =
      base64Encode(Uint8List.fromList(List<int>.filled(32, 9)));
  final validEncrypted =
      base64Encode(Uint8List.fromList(List<int>.filled(48, 3)));

  final validVaultJson = jsonEncode({
    'formatVersion': 1,
    'salt': validSalt,
    'credentials': [
      {
        'id': '00000000-0000-4000-8000-000000000001',
        'encryptedData': validEncrypted,
      },
    ],
  });

  final validMetadataJson = jsonEncode({
    'salt': validSalt,
    'passwordVerifier': validVerifier,
  });

  group('VaultBackupCodec', () {
    test('should encode and decode an encrypted vault backup faithfully', () {
      final exportedAt = DateTime.utc(2026, 12, 29, 22, 0);

      final encoded = codec.encode(
        vaultName: 'Personal',
        vaultJson: validVaultJson,
        metadataJson: validMetadataJson,
        exportedAt: exportedAt,
      );

      final decoded = codec.decode(encoded);

      expect(decoded.backupVersion, VaultBackupCodec.currentBackupVersion);
      expect(decoded.vaultName, 'Personal');
      expect(decoded.exportedAt, exportedAt);
      expect(jsonDecode(decoded.vaultJson), jsonDecode(validVaultJson));
      expect(jsonDecode(decoded.metadataJson), jsonDecode(validMetadataJson));
    });

    test('should reject empty or malformed JSON', () {
      expect(() => codec.decode(''), throwsFormatException);
      expect(() => codec.decode('{broken'), throwsFormatException);
    });

    test('should reject unsupported backup versions', () {
      final invalidVersion = jsonEncode({
        'backupVersion': 99,
        'vaultName': 'Personal',
        'exportedAt': DateTime.utc(2026, 12, 29).toIso8601String(),
        'vault': jsonDecode(validVaultJson),
        'metadata': jsonDecode(validMetadataJson),
      });

      expect(() => codec.decode(invalidVersion), throwsFormatException);
    });

    test('should reject backups with invalid salt or verifier length', () {
      final badMetadata = jsonEncode({
        'backupVersion': 1,
        'vaultName': 'Personal',
        'exportedAt': DateTime.utc(2026, 12, 29).toIso8601String(),
        'vault': jsonDecode(validVaultJson),
        'metadata': {
          'salt': base64Encode([1, 2, 3]),
          'passwordVerifier': validVerifier,
        },
      });

      expect(() => codec.decode(badMetadata), throwsFormatException);
    });
  });
}
