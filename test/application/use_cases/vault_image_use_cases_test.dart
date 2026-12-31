import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:image/image.dart' as img;
import 'package:password_manager/application/use_cases/delete_vault_image.dart';
import 'package:password_manager/application/use_cases/find_all_vault_images.dart';
import 'package:password_manager/application/use_cases/import_vault_image.dart';
import 'package:password_manager/application/use_cases/load_vault_image_bytes.dart';
import 'package:password_manager/application/use_cases/update_vault_image.dart';
import 'package:password_manager/domain/entities/vault_image.dart';
import 'package:password_manager/infrastructure/repositories/in_memory_vault_image_repository.dart';

Uint8List _samplePng() {
  final img.Image canvas = img.Image(width: 48, height: 32);
  for (int y = 0; y < 32; y++) {
    for (int x = 0; x < 48; x++) {
      canvas.setPixelRgba(x, y, 250, 115, 22, 255);
    }
  }
  return Uint8List.fromList(img.encodePng(canvas));
}

void main() {
  late InMemoryVaultImageRepository repository;
  late ImportVaultImage importImage;
  late FindAllVaultImages findAllImages;
  late LoadVaultImageBytes loadImageBytes;
  late UpdateVaultImage updateImage;
  late DeleteVaultImage deleteImage;

  setUp(() {
    repository = InMemoryVaultImageRepository();
    importImage = ImportVaultImage(repository: repository);
    findAllImages = FindAllVaultImages(repository: repository);
    loadImageBytes = LoadVaultImageBytes(repository: repository);
    updateImage = UpdateVaultImage(repository: repository);
    deleteImage = DeleteVaultImage(repository: repository);
  });

  group('Vault image use cases', () {
    test('supports full CRUD lifecycle (import, list, load, update, delete)',
        () async {
      final Uint8List png = _samplePng();

      final VaultImage saved = await importImage.execute(
        title: 'ID Card',
        originalFileName: 'id_card.png',
        imageBytes: png,
        notes: 'Front side',
        hasHiddenMessage: false,
      );

      expect(saved.width, 48);
      expect(saved.height, 32);
      expect(saved.mimeType, 'image/png');

      final List<VaultImage> listed = await findAllImages.execute();
      expect(listed, hasLength(1));
      expect(listed.first.title, 'ID Card');

      final Uint8List? fullBytes = await loadImageBytes.loadFull(saved.id);
      final Uint8List? thumbBytes =
          await loadImageBytes.loadThumbnail(saved.id);
      expect(fullBytes, equals(png));
      expect(thumbBytes, isNotNull);
      expect(thumbBytes, isNotEmpty);

      await updateImage.execute(
        saved.copyWith(title: 'National ID', notes: 'Updated note'),
      );
      final List<VaultImage> afterUpdate = await findAllImages.execute();
      expect(afterUpdate.first.title, 'National ID');
      expect(afterUpdate.first.notes, 'Updated note');

      await deleteImage.execute(saved.id);
      expect(await findAllImages.execute(), isEmpty);
      expect(await loadImageBytes.loadFull(saved.id), isNull);
    });
  });
}
