import 'dart:io';

import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/domain/entities/vault_profile.dart';
import 'package:password_manager/infrastructure/persistence/vault_registry_file_storage.dart';

void main() {
  late Directory temporaryDirectory;
  late File indexFile;
  late VaultRegistryFileStorage storage;

  setUp(() async {
    temporaryDirectory = await Directory.systemTemp.createTemp(
      'vault_registry_file_storage_test_',
    );
    indexFile = File(
      '${temporaryDirectory.path}${Platform.pathSeparator}vaults-index.json',
    );
    storage = VaultRegistryFileStorage(filePath: indexFile);
  });

  tearDown(() async {
    if (await temporaryDirectory.exists()) {
      await temporaryDirectory.delete(recursive: true);
    }
  });

  group('VaultRegistryFileStorage', () {
    test('should return empty list when index file does not exist', () async {
      expect(await storage.findAll(), isEmpty);
    });

    test('should save, load, update in place, and delete vault profiles',
        () async {
      final first = VaultProfile(name: 'Personal');
      final second = VaultProfile(name: 'Work');

      await storage.save(first);
      await storage.save(second);

      final loaded = await storage.findAll();
      expect(loaded, [first, second]);

      final renamedFirst = first.copyWith(name: 'Home');
      await storage.save(renamedFirst);

      final afterRename = await storage.findAll();
      expect(afterRename, [renamedFirst, second]);
      expect(await storage.findById(first.id), renamedFirst);

      await storage.deleteById(first.id);
      expect(await storage.findAll(), [second]);
      expect(await storage.findById(first.id), isNull);
    });

    test('should remove temporary files after save', () async {
      await storage.save(VaultProfile(name: 'Personal'));

      final entries = await temporaryDirectory.list().toList();
      final hasTempFile = entries.any(
        (entity) => entity.uri.pathSegments.last.startsWith('vaults-index-'),
      );

      expect(hasTempFile, isFalse);
    });

    test('should throw FormatException on corrupted index JSON', () async {
      await indexFile.writeAsString('{ invalid json');

      await expectLater(
        storage.findAll(),
        throwsA(isA<FormatException>()),
      );
    });
  });
}
