import 'dart:convert';
import 'dart:io';
import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:image/image.dart' as img;
import 'package:password_manager/config/application_dependencies.dart';
import 'package:password_manager/config/application_factory.dart';
import 'package:password_manager/domain/entities/vault_image.dart';
import 'package:password_manager/infrastructure/security/encrypted_file_codec.dart';
import 'package:password_manager/infrastructure/security/pixel_steganography_service.dart';

Uint8List _createSamplePng() {
  final img.Image canvas = img.Image(width: 96, height: 64);
  for (int y = 0; y < 64; y++) {
    for (int x = 0; x < 96; x++) {
      canvas.setPixelRgba(x, y, (x * 2) % 256, (y * 3) % 256, 180, 255);
    }
  }
  return Uint8List.fromList(img.encodePng(canvas));
}

bool _containsSequence(Uint8List haystack, List<int> needle) {
  if (needle.isEmpty || haystack.length < needle.length) return false;
  for (int i = 0; i <= haystack.length - needle.length; i++) {
    bool match = true;
    for (int j = 0; j < needle.length; j++) {
      if (haystack[i + j] != needle[j]) {
        match = false;
        break;
      }
    }
    if (match) return true;
  }
  return false;
}

/// Returns `true` only if `package:image` can successfully decode [bytes]
/// into a valid image (returning `false` on both `null` and decoder exceptions
/// such as headerless TGA heuristics rejecting random ciphertext).
bool _canDecodeAsImage(Uint8List bytes) {
  try {
    return img.decodeImage(bytes) != null;
  } catch (_) {
    return false;
  }
}

void main() {
  late Directory tempDir;

  setUp(() async {
    tempDir = await Directory.systemTemp.createTemp('felink_security_audit_');
  });

  tearDown(() async {
    if (await tempDir.exists()) {
      await tempDir.delete(recursive: true);
    }
  });

  group('Felink Production Security Audit (Real PBKDF2 600k + AES-256-GCM)', () {
    test(
      'on-disk private images and exported .flkimg are unreadable externally and enforce originating vault master password across vaults',
      () async {
        final ApplicationDependencies deps =
            ApplicationFactory.createApplicationDependencies(
          dataDirectory: tempDir,
        );

        const String vaultAPassword = 'VaultA_StrongMaster#2026!';
        const String vaultBPassword = 'VaultB_OtherMaster@2026!';
        final Uint8List originalPng = _createSamplePng();

        // 1. Create Vault A and import a sensitive private image.
        final createdA = await deps.vaultManagerService.createVault(
          name: 'VaultA',
          masterPassword: vaultAPassword,
        );

        final VaultImage savedImage =
            await createdA.scope.importVaultImage.execute(
          title: 'TopSecretPassport',
          originalFileName: 'my_dni_2026.png',
          imageBytes: originalPng,
          notes: 'CONFIDENTIAL_PASSPORT_NUMBER_998877',
        );

        // 2. Inspect EVERY file written inside Vault A's local images directory.
        final Directory imagesDir = Directory(
          '${tempDir.path}${Platform.pathSeparator}vaults'
          '${Platform.pathSeparator}${createdA.profile.id}'
          '${Platform.pathSeparator}images',
        );
        expect(await imagesDir.exists(), isTrue);

        final File indexFile = File(
          '${imagesDir.path}${Platform.pathSeparator}images-index.json',
        );
        final File encImgFile = File(
          '${imagesDir.path}${Platform.pathSeparator}${savedImage.id}.img.enc',
        );
        final File encThumbFile = File(
          '${imagesDir.path}${Platform.pathSeparator}${savedImage.id}.thumb.enc',
        );
        expect(await indexFile.exists(), isTrue);
        expect(await encImgFile.exists(), isTrue);
        expect(await encThumbFile.exists(), isTrue);

        // Verify metadata index leaks ZERO plaintext title, file name, or notes.
        final String indexRaw = await indexFile.readAsString();
        expect(indexRaw.contains('TopSecretPassport'), isFalse);
        expect(indexRaw.contains('my_dni_2026.png'), isFalse);
        expect(indexRaw.contains('CONFIDENTIAL_PASSPORT_NUMBER'), isFalse);

        // Verify external image viewers cannot decode encrypted image/thumbnail blobs.
        final Uint8List diskImgBytes = await encImgFile.readAsBytes();
        final Uint8List diskThumbBytes = await encThumbFile.readAsBytes();
        expect(_canDecodeAsImage(diskImgBytes), isFalse);
        expect(_canDecodeAsImage(diskThumbBytes), isFalse);

        // Verify neither PNG nor JPEG magic signatures exist in encrypted blobs.
        expect(
          _containsSequence(diskImgBytes, const <int>[0x89, 0x50, 0x4E, 0x47]),
          isFalse,
        );
        expect(
          _containsSequence(diskThumbBytes, const <int>[0xFF, 0xD8, 0xFF]),
          isFalse,
        );

        // 3. Export image from Vault A as a vault-bound .flkimg file.
        final Uint8List? decryptedForExport =
            await createdA.scope.loadVaultImageBytes.loadFull(savedImage.id);
        expect(decryptedForExport, equals(originalPng));

        final String flkimgContent =
            await deps.encryptedFileCodec.encodeVaultBoundImage(
          title: savedImage.title,
          originalFileName: savedImage.originalFileName,
          mimeType: savedImage.mimeType,
          imageBytes: decryptedForExport!,
          vaultMasterKey: createdA.scope.vaultSession.getMasterKey(),
          vaultSalt: createdA.scope.vaultSession.getVaultSalt(),
          notes: savedImage.notes,
        );

        final File exportedFlkimg = File(
          '${tempDir.path}${Platform.pathSeparator}exported.flkimg',
        );
        await exportedFlkimg.writeAsString(flkimgContent, flush: true);

        // External image viewers cannot open .flkimg, and zero plaintext leaks.
        expect(_canDecodeAsImage(await exportedFlkimg.readAsBytes()), isFalse);
        expect(flkimgContent.contains('TopSecretPassport'), isFalse);
        expect(flkimgContent.contains('CONFIDENTIAL_PASSPORT_NUMBER'), isFalse);

        createdA.scope.vaultSession.lock();

        // 4. Create Vault B with a completely different master password.
        final createdB = await deps.vaultManagerService.createVault(
          name: 'VaultB',
          masterPassword: vaultBPassword,
        );

        // Vault B's master password CANNOT decrypt Vault A's .flkimg file!
        await expectLater(
          deps.encryptedFileCodec.decodeEncryptedImage(
            rawContent: flkimgContent,
            passphrase: vaultBPassword,
          ),
          throwsA(
            isA<EncryptedFileException>().having(
              (e) => e.code,
              'code',
              'wrong_passphrase',
            ),
          ),
        );

        // Only Vault A's exact master password decrypts it for import into Vault B.
        final DecodedFelinkImageFile decoded =
            await deps.encryptedFileCodec.decodeEncryptedImage(
          rawContent: flkimgContent,
          passphrase: vaultAPassword,
        );
        expect(decoded.title, 'TopSecretPassport');
        expect(decoded.notes, 'CONFIDENTIAL_PASSPORT_NUMBER_998877');
        expect(decoded.imageBytes, equals(originalPng));

        // Re-import into Vault B re-encrypts it under Vault B's own master key.
        final VaultImage importedIntoB =
            await createdB.scope.importVaultImage.execute(
          title: decoded.title,
          originalFileName: decoded.originalFileName,
          imageBytes: decoded.imageBytes,
          notes: decoded.notes,
        );
        expect(
          await createdB.scope.loadVaultImageBytes.loadFull(importedIntoB.id),
          equals(originalPng),
        );

        createdB.scope.vaultSession.lock();
      },
    );

    test(
      'steganography encrypted payload resists plaintext extraction and detects JPEG recompression',
      () async {
        final PixelSteganographyService stego = PixelSteganographyService(
          pbkdf2Iterations: 1000,
        );
        final Uint8List coverPng = _createSamplePng();
        const String secret = 'SECRET_COORDINATES_40.4168N_3.7038W';
        const String passphrase = 'StegoStrongKey!2026';

        final Uint8List stegoPng = await stego.embedMessage(
          sourceImageBytes: coverPng,
          message: secret,
          passphrase: passphrase,
        );

        // Raw PNG bytes must not contain the secret in UTF-8 plaintext.
        expect(
          _containsSequence(stegoPng, utf8.encode(secret)),
          isFalse,
        );

        // Inspect confirms encrypted payload; extracting without or with wrong key fails.
        final StegoInspectionResult info = stego.inspectImage(stegoPng);
        expect(info.hasMessage, isTrue);
        expect(info.isEncrypted, isTrue);

        await expectLater(
          stego.extractMessage(imageBytes: stegoPng),
          throwsA(
            isA<SteganographyException>().having(
              (e) => e.code,
              'code',
              'passphrase_required',
            ),
          ),
        );
        await expectLater(
          stego.extractMessage(imageBytes: stegoPng, passphrase: 'WrongKey'),
          throwsA(
            isA<SteganographyException>().having(
              (e) => e.code,
              'code',
              'wrong_passphrase',
            ),
          ),
        );

        // Correct passphrase recovers exact secret.
        expect(
          await stego.extractMessage(
            imageBytes: stegoPng,
            passphrase: passphrase,
          ),
          secret,
        );

        // Lossy JPEG recompression destroys LSBs and is cleanly detected as invalid/corrupted.
        final img.Image decoded = img.decodePng(stegoPng)!;
        final Uint8List jpegBytes =
            Uint8List.fromList(img.encodeJpg(decoded, quality: 92));
        expect(stego.inspectImage(jpegBytes).hasMessage, isFalse);
      },
    );
  });
}
