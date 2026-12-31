import 'dart:convert';
import 'dart:io';
import 'dart:typed_data';

import 'package:cryptography/cryptography.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:image/image.dart' as img;
import 'package:password_manager/application/ports/master_key_derivation.dart';
import 'package:password_manager/application/services/vault_session.dart';
import 'package:password_manager/application/use_cases/import_vault_image.dart';
import 'package:password_manager/domain/entities/vault_image.dart';
import 'package:password_manager/infrastructure/persistence/vault_images_file_storage.dart';
import 'package:password_manager/infrastructure/repositories/encrypted_vault_image_repository.dart';
import 'package:password_manager/infrastructure/security/credential_encryptor.dart';

class _FastKeyDeriver implements MasterKeyDerivation {
  @override
  Future<SecretKey> deriveKey(String masterPassword, Uint8List salt) async {
    final List<int> key = List<int>.filled(32, 0);
    final List<int> encoded = utf8.encode(masterPassword);
    for (int i = 0; i < encoded.length; i++) {
      key[i % 32] = (key[i % 32] + encoded[i] + salt[i % salt.length]) & 0xFF;
    }
    return SecretKey(key);
  }
}

Uint8List _samplePngBytes() {
  final img.Image canvas = img.Image(width: 48, height: 32);
  for (int y = 0; y < 32; y++) {
    for (int x = 0; x < 48; x++) {
      canvas.setPixelRgba(x, y, 240, 120, 40, 255);
    }
  }
  return Uint8List.fromList(img.encodePng(canvas));
}

void main() {
  late Directory tempDir;
  late VaultImagesFileStorage storage;
  late VaultSession session;
  late EncryptedVaultImageRepository repository;
  late CredentialEncryptor encryptor;
  late _FastKeyDeriver deriver;

  setUp(() async {
    tempDir = await Directory.systemTemp.createTemp('felink_images_test_');
    storage = VaultImagesFileStorage(imagesDirectory: tempDir);
    deriver = _FastKeyDeriver();
    session = VaultSession(deriver);
    encryptor = CredentialEncryptor();
    repository = EncryptedVaultImageRepository(
      storage: storage,
      encryptor: encryptor,
      vaultSession: session,
    );

    await session.unlock(
      'MasterPassword123!',
      Uint8List.fromList(List<int>.filled(16, 7)),
    );
  });

  tearDown(() async {
    session.lock();
    if (await tempDir.exists()) {
      await tempDir.delete(recursive: true);
    }
  });

  group('EncryptedVaultImageRepository', () {
    test(
      'encrypts metadata, full image, and thumbnail on disk with zero plaintext leakage',
      () async {
        final Uint8List originalBytes = _samplePngBytes();
        final ImportVaultImage importUseCase =
            ImportVaultImage(repository: repository);

        final VaultImage saved = await importUseCase.execute(
          title: 'SecretPassportScan',
          originalFileName: 'my_passport_secret.png',
          imageBytes: originalBytes,
          notes: 'Never store unencrypted notes on disk',
        );

        // Verify disk files exist and contain zero plaintext metadata or PNG signature.
        final List<File> diskFiles = tempDir
            .listSync(recursive: true)
            .whereType<File>()
            .toList();
        expect(diskFiles.length, 3); // index + img.enc + thumb.enc

        for (final File file in diskFiles) {
          final Uint8List raw = await file.readAsBytes();
          final String asLatin = String.fromCharCodes(raw);
          expect(asLatin.contains('SecretPassportScan'), isFalse);
          expect(asLatin.contains('my_passport_secret.png'), isFalse);
          expect(asLatin.contains('Never store unencrypted notes'), isFalse);
          // PNG magic bytes must NOT appear unencrypted at start of blob.
          if (file.path.endsWith('.enc')) {
            expect(
              raw.length >= 4 &&
                  raw[0] == 0x89 &&
                  raw[1] == 0x50 &&
                  raw[2] == 0x4E &&
                  raw[3] == 0x47,
              isFalse,
            );
          }
        }

        // Verify full round-trip decryption.
        final List<VaultImage> listed = await repository.findAll();
        expect(listed, hasLength(1));
        expect(listed.single.id, saved.id);
        expect(listed.single.title, 'SecretPassportScan');
        expect(listed.single.width, 48);
        expect(listed.single.height, 32);

        final Uint8List? decryptedFull =
            await repository.loadImageBytes(saved.id);
        expect(decryptedFull, equals(originalBytes));

        final Uint8List? decryptedThumb =
            await repository.loadThumbnailBytes(saved.id);
        expect(decryptedThumb, isNotNull);
        expect(img.decodeImage(decryptedThumb!), isNotNull);
      },
    );

    test('updates metadata, deletes blobs, and re-encrypts on key rotation',
        () async {
      final Uint8List originalBytes = _samplePngBytes();
      final ImportVaultImage importUseCase =
          ImportVaultImage(repository: repository);

      final VaultImage saved = await importUseCase.execute(
        title: 'Initial Title',
        originalFileName: 'photo.png',
        imageBytes: originalBytes,
      );

      await repository.updateMetadata(
        saved.copyWith(title: 'Renamed Title', notes: 'Updated note'),
      );
      expect((await repository.findAll()).single.title, 'Renamed Title');

      // Rotate key and confirm old key can no longer decrypt while new key can.
      final SecretKey oldKey = session.getMasterKey();
      final Uint8List newSalt = Uint8List.fromList(List<int>.filled(16, 9));
      final SecretKey newKey = await deriver.deriveKey(
        'RotatedMasterPassword456!',
        newSalt,
      );

      await repository.reencryptAll(oldKey: oldKey, newKey: newKey);

      // Unlocking with old key must fail decryption.
      await expectLater(
        repository.findAll(),
        throwsA(isA<SecretBoxAuthenticationError>()),
      );

      // Unlocking with new key succeeds and preserves full image bytes.
      session.lock();
      await session.unlock('RotatedMasterPassword456!', newSalt);
      expect((await repository.findAll()).single.title, 'Renamed Title');
      expect(await repository.loadImageBytes(saved.id), equals(originalBytes));

      // Delete removes metadata and encrypted blob files.
      await repository.deleteById(saved.id);
      expect(await repository.findAll(), isEmpty);
      expect(await storage.readEncryptedImage(saved.id), isNull);
      expect(await storage.readEncryptedThumbnail(saved.id), isNull);
    });
  });
}
