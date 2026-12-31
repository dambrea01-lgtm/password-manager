import 'dart:typed_data';

import 'package:password_manager/domain/repositories/vault_image_repository.dart';

/// Use case for decrypting image or thumbnail bytes on demand in memory.
class LoadVaultImageBytes {
  /// Creates a [LoadVaultImageBytes] use case.
  const LoadVaultImageBytes({required VaultImageRepository repository})
      : _repository = repository;

  final VaultImageRepository _repository;

  /// Decrypts and returns full-resolution bytes for [id].
  Future<Uint8List?> loadFull(String id) => _repository.loadImageBytes(id);

  /// Decrypts and returns thumbnail bytes for [id].
  Future<Uint8List?> loadThumbnail(String id) =>
      _repository.loadThumbnailBytes(id);
}
