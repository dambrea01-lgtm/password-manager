import 'dart:typed_data';

import 'package:image/image.dart' as img;

/// Decoded image inspection result including dimensions, sanitized payload,
/// and preview thumbnail.
class PreparedVaultImage {
  /// Creates a [PreparedVaultImage].
  const PreparedVaultImage({
    required this.width,
    required this.height,
    required this.mimeType,
    required this.sanitizedBytes,
    required this.thumbnailBytes,
  });

  /// Original (or orientation-baked) image width in pixels.
  final int width;

  /// Original (or orientation-baked) image height in pixels.
  final int height;

  /// Detected MIME type (e.g. `image/png`, `image/jpeg`, `image/webp`).
  final String mimeType;

  /// Image bytes ready to be encrypted into the vault (EXIF/GPS stripped when
  /// requested, or original untouched bytes when preserving LSB stego bits).
  final Uint8List sanitizedBytes;

  /// Compact JPEG preview thumbnail bytes ready to be encrypted on disk.
  final Uint8List thumbnailBytes;
}

/// Decodes user-supplied images, extracts dimensions/MIME type, optionally
/// strips privacy-sensitive EXIF/GPS metadata, and generates compact
/// thumbnails ready to be encrypted in the vault.
class ImageThumbnailGenerator {
  /// Maximum width or height (in pixels) for generated gallery thumbnails.
  static const int maxThumbnailDimension = 360;

  /// Decodes [imageBytes], optionally strips EXIF/GPS metadata when
  /// [stripExifMetadata] is `true`, and produces a thumbnail JPEG for fast
  /// gallery display.
  ///
  /// Throws [FormatException] if [imageBytes] cannot be decoded as a supported
  /// image format.
  PreparedVaultImage prepare({
    required Uint8List imageBytes,
    required String fileName,
    bool stripExifMetadata = false,
  }) {
    final img.Image? decoded = img.decodeImage(imageBytes);
    if (decoded == null || decoded.width <= 0 || decoded.height <= 0) {
      throw const FormatException(
        'Unsupported or corrupted image file. Please select a PNG, JPG, or WebP image.',
      );
    }

    String resolvedMimeType = detectMimeType(fileName, imageBytes);
    img.Image workingImage = decoded;
    Uint8List finalBytes = imageBytes;

    if (stripExifMetadata) {
      // Bake EXIF orientation into the pixel grid before clearing EXIF/GPS
      // metadata so portrait smartphone photos keep their upright rotation.
      workingImage = img.bakeOrientation(decoded);
      workingImage.exif.clear();

      if (resolvedMimeType == 'image/png') {
        finalBytes = Uint8List.fromList(img.encodePng(workingImage));
      } else {
        finalBytes = Uint8List.fromList(
          img.encodeJpg(workingImage, quality: 92),
        );
        resolvedMimeType = 'image/jpeg';
      }
    }

    final img.Image thumbnail;
    if (workingImage.width > maxThumbnailDimension ||
        workingImage.height > maxThumbnailDimension) {
      if (workingImage.width >= workingImage.height) {
        thumbnail = img.copyResize(
          workingImage,
          width: maxThumbnailDimension,
          interpolation: img.Interpolation.linear,
        );
      } else {
        thumbnail = img.copyResize(
          workingImage,
          height: maxThumbnailDimension,
          interpolation: img.Interpolation.linear,
        );
      }
    } else {
      thumbnail = workingImage;
    }

    thumbnail.exif.clear();
    final Uint8List thumbnailBytes =
        Uint8List.fromList(img.encodeJpg(thumbnail, quality: 82));

    return PreparedVaultImage(
      width: workingImage.width,
      height: workingImage.height,
      mimeType: resolvedMimeType,
      sanitizedBytes: finalBytes,
      thumbnailBytes: thumbnailBytes,
    );
  }

  /// Infers an image MIME type from magic header bytes or file extension.
  static String detectMimeType(String fileName, Uint8List bytes) {
    if (bytes.length >= 8 &&
        bytes[0] == 0x89 &&
        bytes[1] == 0x50 &&
        bytes[2] == 0x4E &&
        bytes[3] == 0x47) {
      return 'image/png';
    }
    if (bytes.length >= 3 &&
        bytes[0] == 0xFF &&
        bytes[1] == 0xD8 &&
        bytes[2] == 0xFF) {
      return 'image/jpeg';
    }
    if (bytes.length >= 12 &&
        bytes[0] == 0x52 &&
        bytes[1] == 0x49 &&
        bytes[2] == 0x46 &&
        bytes[3] == 0x46 &&
        bytes[8] == 0x57 &&
        bytes[9] == 0x45 &&
        bytes[10] == 0x42 &&
        bytes[11] == 0x50) {
      return 'image/webp';
    }

    final String lower = fileName.toLowerCase();
    if (lower.endsWith('.png')) {
      return 'image/png';
    }
    if (lower.endsWith('.webp')) {
      return 'image/webp';
    }
    return 'image/jpeg';
  }
}
