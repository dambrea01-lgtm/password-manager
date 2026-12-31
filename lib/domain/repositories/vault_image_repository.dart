import 'dart:typed_data';

import 'package:password_manager/domain/entities/vault_image.dart';

/// Domain repository contract for managing encrypted private images inside a
/// Felink vault.
abstract interface class VaultImageRepository {
  /// Encrypts and persists a new private image along with its metadata and
  /// preview thumbnail.
  Future<void> saveImage({
    required VaultImage metadata,
    required Uint8List imageBytes,
    required Uint8List thumbnailBytes,
  });

  /// Returns all decrypted image metadata entries stored in the vault.
  Future<List<VaultImage>> findAll();

  /// Decrypts and returns the full binary bytes of the image identified by [id],
  /// or `null` if it does not exist.
  Future<Uint8List?> loadImageBytes(String id);

  /// Decrypts and returns the thumbnail bytes of the image identified by [id],
  /// or `null` if it does not exist.
  Future<Uint8List?> loadThumbnailBytes(String id);

  /// Updates the encrypted metadata (such as title or notes) of an existing
  /// image.
  Future<void> updateMetadata(VaultImage updated);

  /// Permanently removes the image metadata, encrypted image binary, and
  /// encrypted thumbnail identified by [id].
  Future<void> deleteById(String id);
}
