import 'dart:typed_data';

import 'package:image/image.dart' as img;

/// Decoded image inspection result including dimensions and preview thumbnail.
class PreparedVaultImage {
  /// Creates a [PreparedVaultImage].
  const PreparedVaultImage({
    required this.width,
    required this.height,
    required this.mimeType,
    required this.thumbnailBytes,
  });

  /// Original image width in pixels.
  final int width;

  /// Original image height in pixels.
  final int height;

  /// Detected MIME type (e.g. `image/png`, `image/jpeg`, `image/webp`).
  final String mimeType;

  /// Compact JPEG preview thumbnail bytes ready to be encrypted on disk.
  final Uint8List thumbnailBytes;
}

/// Decodes user-supplied images, extracts dimensions/MIME type, and generates
/// compact thumbnails ready to be encrypted in the vault.
class ImageThumbnailGenerator {
  /// Maximum width or height (in pixels) for generated gallery thumbnails.
  static const int maxThumbnailDimension = 360;

  /// Decodes [imageBytes] and produces a thumbnail PNG for fast gallery display.
  ///
  /// Throws [FormatException] if [imageBytes] cannot be decoded as a supported
  /// image format.
  PreparedVaultImage prepare({
    required Uint8List imageBytes,
    required String fileName,
  }) {
    final img.Image? decoded = img.decodeImage(imageBytes);
    if (decoded == null || decoded.width <= 0 || decoded.height <= 0) {
      throw const FormatException(
        'Unsupported or corrupted image file. Please select a PNG, JPG, or WebP image.',
      );
    }

    final img.Image thumbnail;
    if (decoded.width > maxThumbnailDimension ||
        decoded.height > maxThumbnailDimension) {
      if (decoded.width >= decoded.height) {
        thumbnail = img.copyResize(
          decoded,
          width: maxThumbnailDimension,
          interpolation: img.Interpolation.linear,
        );
      } else {
        thumbnail = img.copyResize(
          decoded,
          height: maxThumbnailDimension,
          interpolation: img.Interpolation.linear,
        );
      }
    } else {
      thumbnail = decoded;
    }

    final Uint8List thumbnailBytes =
        Uint8List.fromList(img.encodeJpg(thumbnail, quality: 82));

    return PreparedVaultImage(
      width: decoded.width,
      height: decoded.height,
      mimeType: detectMimeType(fileName, imageBytes),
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
