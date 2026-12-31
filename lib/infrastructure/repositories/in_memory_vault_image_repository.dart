import 'dart:typed_data';

import 'package:password_manager/domain/entities/vault_image.dart';
import 'package:password_manager/domain/repositories/vault_image_repository.dart';

/// In-memory [VaultImageRepository] for fast unit and widget tests.
class InMemoryVaultImageRepository implements VaultImageRepository {
  final Map<String, VaultImage> _metadata = <String, VaultImage>{};
  final Map<String, Uint8List> _images = <String, Uint8List>{};
  final Map<String, Uint8List> _thumbnails = <String, Uint8List>{};

  @override
  Future<void> saveImage({
    required VaultImage metadata,
    required Uint8List imageBytes,
    required Uint8List thumbnailBytes,
  }) async {
    _metadata[metadata.id] = metadata;
    _images[metadata.id] = Uint8List.fromList(imageBytes);
    _thumbnails[metadata.id] = Uint8List.fromList(thumbnailBytes);
  }

  @override
  Future<List<VaultImage>> findAll() async => _metadata.values.toList();

  @override
  Future<Uint8List?> loadImageBytes(String id) async {
    final Uint8List? bytes = _images[id];
    return bytes == null ? null : Uint8List.fromList(bytes);
  }

  @override
  Future<Uint8List?> loadThumbnailBytes(String id) async {
    final Uint8List? bytes = _thumbnails[id];
    return bytes == null ? null : Uint8List.fromList(bytes);
  }

  @override
  Future<void> updateMetadata(VaultImage updated) async {
    if (!_metadata.containsKey(updated.id)) {
      throw StateError('Vault image not found.');
    }
    _metadata[updated.id] = updated;
  }

  @override
  Future<void> deleteById(String id) async {
    _metadata.remove(id);
    _images.remove(id);
    _thumbnails.remove(id);
  }
}
