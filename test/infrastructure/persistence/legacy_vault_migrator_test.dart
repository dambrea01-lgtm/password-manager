import 'dart:io';

import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/infrastructure/persistence/legacy_vault_migrator.dart';
import 'package:password_manager/infrastructure/persistence/vault_registry_file_storage.dart';

void main() {
  late Directory temporaryDirectory;
  late VaultRegistryFileStorage registryStorage;
  late LegacyVaultMigrator migrator;

  setUp(() async {
    temporaryDirectory = await Directory.systemTemp.createTemp(
      'legacy_vault_migrator_test_',
    );
    registryStorage = VaultRegistryFileStorage(
      filePath: File(
        '${temporaryDirectory.path}${Platform.pathSeparator}vaults-index.json',
      ),
    );
    migrator = LegacyVaultMigrator(
      dataDirectory: temporaryDirectory,
      registryStorage: registryStorage,
    );
  });

  tearDown(() async {
    if (await temporaryDirectory.exists()) {
      await temporaryDirectory.delete(recursive: true);
    }
  });

  group('LegacyVaultMigrator', () {
    test('should do nothing when no legacy files exist', () async {
      final result = await migrator.migrateIfNeeded();

      expect(result, isNull);
      expect(await registryStorage.exists(), isFalse);
    });

    test('should migrate legacy root vault files into vaults/<id>/ and clean root',
        () async {
      final sep = Platform.pathSeparator;
      final legacyVault = File('${temporaryDirectory.path}${sep}vault.json');
      final legacyMeta = File(
        '${temporaryDirectory.path}${sep}vault-metadata.json',
      );
      await legacyVault.writeAsString('{"formatVersion":1,"salt":"abc","credentials":[]}');
      await legacyMeta.writeAsString('{"salt":"abc","passwordVerifier":"xyz"}');

      final migrated = await migrator.migrateIfNeeded();

      expect(migrated, isNotNull);
      expect(migrated!.name, 'Default Vault');
      expect(await registryStorage.findAll(), [migrated]);

      final newVault = File(
        '${temporaryDirectory.path}${sep}vaults$sep${migrated.id}${sep}vault.json',
      );
      final newMeta = File(
        '${temporaryDirectory.path}${sep}vaults$sep${migrated.id}${sep}vault-metadata.json',
      );

      expect(await newVault.exists(), isTrue);
      expect(await newMeta.exists(), isTrue);
      expect(
        await newVault.readAsString(),
        '{"formatVersion":1,"salt":"abc","credentials":[]}',
      );
      expect(
        await newMeta.readAsString(),
        '{"salt":"abc","passwordVerifier":"xyz"}',
      );
      expect(await legacyVault.exists(), isFalse);
      expect(await legacyMeta.exists(), isFalse);

      // Subsequent calls are no-ops.
      expect(await migrator.migrateIfNeeded(), isNull);
    });
  });
}
