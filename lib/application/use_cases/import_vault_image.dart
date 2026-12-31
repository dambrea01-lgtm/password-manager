import 'dart:typed_data';

import 'package:password_manager/domain/entities/vault_image.dart';
import 'package:password_manager/domain/repositories/vault_image_repository.dart';
import 'package:password_manager/infrastructure/security/image_thumbnail_generator.dart';

/// Use case for importing and encrypting a private image into a Felink vault.
class ImportVaultImage {
  /// Creates an [ImportVaultImage] use case.
  ImportVaultImage({
    required VaultImageRepository repository,
    ImageThumbnailGenerator? thumbnailGenerator,
  })  : _repository = repository,
        _thumbnailGenerator = thumbnailGenerator ?? ImageThumbnailGenerator();

  final VaultImageRepository _repository;
  final ImageThumbnailGenerator _thumbnailGenerator;

  /// Validates [imageBytes], optionally strips EXIF/GPS metadata when
  /// [stripExifMetadata] is `true` and [hasHiddenMessage] is `false`, creates
  /// a preview thumbnail, encrypts both with the unlocked vault's master key,
  /// and returns the saved [VaultImage].
  Future<VaultImage> execute({
    required String title,
    required String originalFileName,
    required Uint8List imageBytes,
    String? notes,
    bool hasHiddenMessage = false,
    bool stripExifMetadata = false,
  }) async {
    // Never re-encode images carrying LSB steganographic payloads.
    final bool shouldStripExif = stripExifMetadata && !hasHiddenMessage;

    final PreparedVaultImage prepared = _thumbnailGenerator.prepare(
      imageBytes: imageBytes,
      fileName: originalFileName,
      stripExifMetadata: shouldStripExif,
    );

    final VaultImage metadata = VaultImage(
      title: title,
      originalFileName: originalFileName,
      mimeType: prepared.mimeType,
      width: prepared.width,
      height: prepared.height,
      byteSize: prepared.sanitizedBytes.length,
      notes: notes,
      hasHiddenMessage: hasHiddenMessage,
    );

    await _repository.saveImage(
      metadata: metadata,
      imageBytes: prepared.sanitizedBytes,
      thumbnailBytes: prepared.thumbnailBytes,
    );

    return metadata;
  }
}
