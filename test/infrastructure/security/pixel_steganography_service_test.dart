import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:image/image.dart' as img;
import 'package:password_manager/infrastructure/security/pixel_steganography_service.dart';

Uint8List _createSamplePng({int width = 80, int height = 80}) {
  final img.Image canvas = img.Image(width: width, height: height);
  for (int y = 0; y < height; y++) {
    for (int x = 0; x < width; x++) {
      canvas.setPixelRgba(x, y, (x * 3) % 256, (y * 5) % 256, 120, 255);
    }
  }
  return Uint8List.fromList(img.encodePng(canvas));
}

void main() {
  // Use lower iteration count in unit tests for fast execution while exercising
  // the exact same PBKDF2-HMAC-SHA-256 + AES-256-GCM cryptographic pipeline.
  final PixelSteganographyService service = PixelSteganographyService(
    pbkdf2Iterations: 1000,
  );

  group('PixelSteganographyService', () {
    test('embeds and extracts UTF-8 plaintext message losslessly', () async {
      final Uint8List sourcePng = _createSamplePng(width: 96, height: 96);
      const String secret =
          'Felink protege tus secretos 🐱🔐 — ¡áéíóú ñ Ñ!';

      final Uint8List stegoPng = await service.embedMessage(
        sourceImageBytes: sourcePng,
        message: secret,
      );

      final StegoInspectionResult inspection = service.inspectImage(stegoPng);
      expect(inspection.hasMessage, isTrue);
      expect(inspection.isEncrypted, isFalse);
      expect(inspection.imageWidth, 96);
      expect(inspection.imageHeight, 96);

      final String extracted = await service.extractMessage(
        imageBytes: stegoPng,
      );
      expect(extracted, secret);
    });

    test(
      'embeds and extracts passphrase-encrypted message and rejects wrong key',
      () async {
        final Uint8List sourcePng = _createSamplePng(width: 96, height: 96);
        const String secret = 'Top secret coordinates: 40.4168, -3.7038';
        const String passphrase = 'MySharedSecretKey2026!';

        final Uint8List stegoPng = await service.embedMessage(
          sourceImageBytes: sourcePng,
          message: secret,
          passphrase: passphrase,
        );

        final StegoInspectionResult inspection = service.inspectImage(stegoPng);
        expect(inspection.hasMessage, isTrue);
        expect(inspection.isEncrypted, isTrue);

        // Missing passphrase rejected.
        await expectLater(
          service.extractMessage(imageBytes: stegoPng),
          throwsA(
            isA<SteganographyException>().having(
              (e) => e.code,
              'code',
              'passphrase_required',
            ),
          ),
        );

        // Wrong passphrase rejected.
        await expectLater(
          service.extractMessage(
            imageBytes: stegoPng,
            passphrase: 'WrongKey999!',
          ),
          throwsA(
            isA<SteganographyException>().having(
              (e) => e.code,
              'code',
              'wrong_passphrase',
            ),
          ),
        );

        // Correct passphrase recovers exact plaintext.
        final String recovered = await service.extractMessage(
          imageBytes: stegoPng,
          passphrase: passphrase,
        );
        expect(recovered, secret);
      },
    );

    test('reports no hidden message on ordinary images', () async {
      final Uint8List plainPng = _createSamplePng(width: 64, height: 64);

      final StegoInspectionResult inspection = service.inspectImage(plainPng);
      expect(inspection.hasMessage, isFalse);
      expect(inspection.isEncrypted, isFalse);

      await expectLater(
        service.extractMessage(imageBytes: plainPng),
        throwsA(
          isA<SteganographyException>().having(
            (e) => e.code,
            'code',
            'no_message_found',
          ),
        ),
      );
    });

    test('rejects messages that exceed pixel capacity', () async {
      final Uint8List tinyPng = _createSamplePng(width: 10, height: 10);
      final int maxBytes = service.maxMessageBytesForDimensions(
        width: 10,
        height: 10,
      );
      expect(maxBytes, greaterThan(0));

      final String oversized = 'A' * (maxBytes + 20);
      await expectLater(
        service.embedMessage(
          sourceImageBytes: tinyPng,
          message: oversized,
        ),
        throwsA(
          isA<SteganographyException>().having(
            (e) => e.code,
            'code',
            'message_too_large',
          ),
        ),
      );
    });

    test('detects lossy JPEG recompression / pixel tampering', () async {
      final Uint8List sourcePng = _createSamplePng(width: 96, height: 96);
      final Uint8List stegoPng = await service.embedMessage(
        sourceImageBytes: sourcePng,
        message: 'Must survive only lossless PNG',
      );

      // Simulate sending via lossy photo compression (JPEG).
      final img.Image decoded = img.decodeImage(stegoPng)!;
      final Uint8List recompressedJpg =
          Uint8List.fromList(img.encodeJpg(decoded, quality: 85));

      final StegoInspectionResult inspection =
          service.inspectImage(recompressedJpg);
      expect(inspection.hasMessage, isFalse);
    });
  });
}
