import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:image/image.dart' as img;
import 'package:password_manager/infrastructure/security/image_thumbnail_generator.dart';

Uint8List _createPng(int width, int height) {
  final img.Image canvas = img.Image(width: width, height: height);
  for (int y = 0; y < height; y++) {
    for (int x = 0; x < width; x++) {
      canvas.setPixelRgba(x, y, 40, 120, 240, 255);
    }
  }
  return Uint8List.fromList(img.encodePng(canvas));
}

void main() {
  final ImageThumbnailGenerator generator = ImageThumbnailGenerator();

  group('ImageThumbnailGenerator', () {
    test('extracts dimensions, MIME type, and resizes oversized landscape image',
        () {
      final Uint8List largePng = _createPng(720, 360);

      final PreparedVaultImage prepared = generator.prepare(
        imageBytes: largePng,
        fileName: 'landscape.png',
      );

      expect(prepared.width, 720);
      expect(prepared.height, 360);
      expect(prepared.mimeType, 'image/png');
      expect(prepared.thumbnailBytes, isNotEmpty);

      final img.Image? decodedThumb = img.decodeImage(prepared.thumbnailBytes);
      expect(decodedThumb, isNotNull);
      expect(decodedThumb!.width, ImageThumbnailGenerator.maxThumbnailDimension);
      expect(decodedThumb.height, 180);
    });

    test('preserves dimensions for images smaller than thumbnail limit', () {
      final Uint8List smallPng = _createPng(80, 120);

      final PreparedVaultImage prepared = generator.prepare(
        imageBytes: smallPng,
        fileName: 'portrait.png',
      );

      expect(prepared.width, 80);
      expect(prepared.height, 120);

      final img.Image? decodedThumb = img.decodeImage(prepared.thumbnailBytes);
      expect(decodedThumb, isNotNull);
      expect(decodedThumb!.width, 80);
      expect(decodedThumb.height, 120);
    });

    test('detects PNG, JPEG, and WebP MIME types from magic bytes', () {
      expect(
        ImageThumbnailGenerator.detectMimeType(
          'unknown.bin',
          Uint8List.fromList(<int>[0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A]),
        ),
        'image/png',
      );
      expect(
        ImageThumbnailGenerator.detectMimeType(
          'unknown.bin',
          Uint8List.fromList(<int>[0xFF, 0xD8, 0xFF, 0xE0]),
        ),
        'image/jpeg',
      );
      expect(
        ImageThumbnailGenerator.detectMimeType(
          'unknown.bin',
          Uint8List.fromList(<int>[
            0x52, 0x49, 0x46, 0x46, 0x00, 0x00, 0x00, 0x00, 0x57, 0x45, 0x42, 0x50,
          ]),
        ),
        'image/webp',
      );
    });

    test('throws FormatException for invalid/corrupted image bytes', () {
      expect(
        () => generator.prepare(
          imageBytes: Uint8List.fromList(<int>[1, 2, 3, 4, 5]),
          fileName: 'broken.png',
        ),
        throwsFormatException,
      );
    });

    test('strips EXIF/GPS metadata when requested and preserves exact bytes when disabled',
        () {
      final img.Image canvas = img.Image(width: 64, height: 48);
      for (int y = 0; y < 48; y++) {
        for (int x = 0; x < 64; x++) {
          canvas.setPixelRgba(x, y, 220, 120, 40, 255);
        }
      }
      canvas.exif.imageIfd['Make'] = 'SecretCamera';
      canvas.exif.gpsIfd.gpsLatitude = 40.4168;
      canvas.exif.gpsIfd.gpsLongitude = -3.7038;

      final Uint8List jpgWithExif = Uint8List.fromList(img.encodeJpg(canvas));
      final img.Image? checkBefore = img.decodeJpg(jpgWithExif);
      expect(checkBefore!.exif.isEmpty, isFalse);

      // Stripping enabled -> EXIF/GPS removed from sanitizedBytes.
      final PreparedVaultImage stripped = generator.prepare(
        imageBytes: jpgWithExif,
        fileName: 'photo.jpg',
        stripExifMetadata: true,
      );
      final img.Image? checkAfter = img.decodeJpg(stripped.sanitizedBytes);
      expect(checkAfter, isNotNull);
      expect(checkAfter!.exif.isEmpty, isTrue);

      // Stripping disabled -> original bytes preserved verbatim (required for PNG LSB).
      final PreparedVaultImage untouched = generator.prepare(
        imageBytes: jpgWithExif,
        fileName: 'photo.jpg',
        stripExifMetadata: false,
      );
      expect(untouched.sanitizedBytes, equals(jpgWithExif));
    });
  });
}
