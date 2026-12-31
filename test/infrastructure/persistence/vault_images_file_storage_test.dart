import 'dart:io';
import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/infrastructure/persistence/vault_images_file_storage.dart';

void main() {
  late Directory tempDir;
  late VaultImagesFileStorage storage;

  setUp(() async {
    tempDir = await Directory.systemTemp.createTemp('vault_images_storage_');
    storage = VaultImagesFileStorage(
      imagesDirectory: Directory('${tempDir.path}${Platform.pathSeparator}images'),
    );
  });

  tearDown(() async {
    if (await tempDir.exists()) {
      await tempDir.delete(recursive: true);
    }
  });

  group('VaultImagesFileStorage', () {
    test('persists, reads, exports, imports, and deletes encrypted blobs safely',
        () async {
      expect(await storage.loadIndex(), isEmpty);

      final Uint8List fakeEncMeta = Uint8List.fromList(<int>[10, 20, 30, 40]);
      final Uint8List fakeEncImg = Uint8List.fromList(<int>[1, 2, 3, 4, 5, 6]);
      final Uint8List fakeEncThumb = Uint8List.fromList(<int>[7, 8, 9]);

      await storage.saveIndex(<EncryptedVaultImageEntry>[
        EncryptedVaultImageEntry(
          id: 'img-abc',
          encryptedMetadata: fakeEncMeta,
        ),
      ]);
      await storage.writeEncryptedImage('img-abc', fakeEncImg);
      await storage.writeEncryptedThumbnail('img-abc', fakeEncThumb);

      final List<EncryptedVaultImageEntry> loaded = await storage.loadIndex();
      expect(loaded, hasLength(1));
      expect(loaded.first.id, 'img-abc');
      expect(loaded.first.encryptedMetadata, equals(fakeEncMeta));
      expect(await storage.readEncryptedImage('img-abc'), equals(fakeEncImg));
      expect(
        await storage.readEncryptedThumbnail('img-abc'),
        equals(fakeEncThumb),
      );

      // Export raw encrypted bundle and restore into a separate storage dir.
      final RawEncryptedImageFiles exported =
          await storage.exportRawEncryptedFiles();
      expect(exported.indexJson, isNotNull);
      expect(exported.encryptedBlobs.containsKey('img-abc.img.enc'), isTrue);
      expect(exported.encryptedBlobs.containsKey('img-abc.thumb.enc'), isTrue);

      final VaultImagesFileStorage restoredStorage = VaultImagesFileStorage(
        imagesDirectory:
            Directory('${tempDir.path}${Platform.pathSeparator}restored'),
      );
      await restoredStorage.importRawEncryptedFiles(exported);
      expect(
        await restoredStorage.readEncryptedImage('img-abc'),
        equals(fakeEncImg),
      );
      expect(
        await restoredStorage.readEncryptedThumbnail('img-abc'),
        equals(fakeEncThumb),
      );

      // Delete individual blobs and full directory.
      await storage.deleteImageBlobs('img-abc');
      expect(await storage.readEncryptedImage('img-abc'), isNull);
      expect(await storage.readEncryptedThumbnail('img-abc'), isNull);

      await storage.deleteAll();
      expect(await storage.loadIndex(), isEmpty);
    });

    test('rejects path-traversal blob names during backup import', () async {
      final RawEncryptedImageFiles malicious = RawEncryptedImageFiles(
        indexJson: '{"formatVersion":1,"images":[]}',
        encryptedBlobs: const <String, String>{
          '../escape.img.enc': 'AAAA',
        },
      );

      await expectLater(
        storage.importRawEncryptedFiles(malicious),
        throwsFormatException,
      );
    });
  });
}
