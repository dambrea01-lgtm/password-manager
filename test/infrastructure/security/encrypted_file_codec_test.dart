import 'dart:convert';
import 'dart:typed_data';

import 'package:cryptography/cryptography.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:image/image.dart' as img;
import 'package:password_manager/infrastructure/security/encrypted_file_codec.dart';

Uint8List _samplePng() {
  final img.Image canvas = img.Image(width: 40, height: 30);
  for (int y = 0; y < 30; y++) {
    for (int x = 0; x < 40; x++) {
      canvas.setPixelRgba(x, y, 250, 130, 35, 255);
    }
  }
  return Uint8List.fromList(img.encodePng(canvas));
}

Future<SecretKey> _derivePbkdf2(
  String password,
  Uint8List salt,
  int iterations,
) {
  final Pbkdf2 pbkdf2 = Pbkdf2(
    macAlgorithm: Hmac.sha256(),
    iterations: iterations,
    bits: 256,
  );
  return pbkdf2.deriveKey(
    secretKey: SecretKey(utf8.encode(password)),
    nonce: salt,
  );
}

void main() {
  final FelinkEncryptedFileCodec codec = FelinkEncryptedFileCodec(
    pbkdf2Iterations: 1000,
    vaultKdfIterations: 1000,
  );

  group('FelinkEncryptedFileCodec', () {
    test(
      'v2 vault-bound .flkimg locks image to originating vault master password and blocks other vaults and external viewers',
      () async {
        final Uint8List originalPng = _samplePng();
        const String vaultAMasterPassword = 'VaultA_MasterPassword#2026!';
        const String vaultBMasterPassword = 'VaultB_OtherPassword@2026!';
        final Uint8List vaultASalt =
            Uint8List.fromList(List<int>.generate(16, (i) => i + 1));

        final SecretKey vaultAMasterKey = await _derivePbkdf2(
          vaultAMasterPassword,
          vaultASalt,
          1000,
        );

        final String flkimg = await codec.encodeVaultBoundImage(
          title: 'SecretIDCard',
          originalFileName: 'id_front.png',
          mimeType: 'image/png',
          imageBytes: originalPng,
          vaultMasterKey: vaultAMasterKey,
          vaultSalt: vaultASalt,
          notes: 'Only Vault A owner knows this key',
        );

        // 1. Valid v2 FLKIMG envelope bound to vault_master_password.
        expect(
          codec.hasValidEnvelope(
            flkimg,
            expectedFormatTag: FelinkEncryptedFileCodec.imageFormatTag,
          ),
          isTrue,
        );
        expect(flkimg.contains('"version": 2'), isTrue);
        expect(flkimg.contains('"keyBinding": "vault_master_password"'), isTrue);

        // 2. External image viewers cannot decode .flkimg as an image and zero
        //    plaintext metadata or PNG magic bytes leak in the exported file.
        final Uint8List exportedRawBytes = Uint8List.fromList(utf8.encode(flkimg));
        expect(img.decodeImage(exportedRawBytes), isNull);
        expect(flkimg.contains('SecretIDCard'), isFalse);
        expect(flkimg.contains('id_front.png'), isFalse);
        expect(flkimg.contains('Only Vault A owner'), isFalse);
        expect(flkimg.contains(base64Encode(originalPng)), isFalse);

        // 3. Attempting to open in Vault B using Vault B's master password MUST fail.
        await expectLater(
          codec.decodeEncryptedImage(
            rawContent: flkimg,
            passphrase: vaultBMasterPassword,
          ),
          throwsA(
            isA<EncryptedFileException>().having(
              (e) => e.code,
              'code',
              'wrong_passphrase',
            ),
          ),
        );

        // 4. Tampering with the encrypted payload fails AES-256-GCM authentication.
        final Map<String, dynamic> tamperedMap =
            jsonDecode(flkimg) as Map<String, dynamic>;
        final Uint8List payloadBytes =
            Uint8List.fromList(base64Decode(tamperedMap['payload'] as String));
        payloadBytes[payloadBytes.length - 1] ^= 0xFF;
        tamperedMap['payload'] = base64Encode(payloadBytes);
        await expectLater(
          codec.decodeEncryptedImage(
            rawContent: jsonEncode(tamperedMap),
            passphrase: vaultAMasterPassword,
          ),
          throwsA(
            isA<EncryptedFileException>().having(
              (e) => e.code,
              'code',
              'wrong_passphrase',
            ),
          ),
        );

        // 5. Providing Vault A's exact master password decrypts and restores the image.
        final DecodedFelinkImageFile restored =
            await codec.decodeEncryptedImage(
          rawContent: flkimg,
          passphrase: vaultAMasterPassword,
        );
        expect(restored.title, 'SecretIDCard');
        expect(restored.originalFileName, 'id_front.png');
        expect(restored.mimeType, 'image/png');
        expect(restored.notes, 'Only Vault A owner knows this key');
        expect(restored.imageBytes, equals(originalPng));
      },
    );

    test(
      'encrypts and reconstructs legacy v1 .flkimg image without exposing pixels or metadata',
      () async {
        final Uint8List originalPng = _samplePng();
        const String key = 'SuperSecretImageKey2026!';

        final String flkimg = await codec.encodeEncryptedImage(
          title: 'PrivatePassport',
          originalFileName: 'passport_front.png',
          mimeType: 'image/png',
          imageBytes: originalPng,
          notes: 'Only visible inside Felink',
          passphrase: key,
        );

        // Must be a valid FLKIMG envelope with zero plaintext metadata or PNG bytes.
        expect(
          codec.hasValidEnvelope(
            flkimg,
            expectedFormatTag: FelinkEncryptedFileCodec.imageFormatTag,
          ),
          isTrue,
        );
        expect(flkimg.contains('PrivatePassport'), isFalse);
        expect(flkimg.contains('passport_front.png'), isFalse);
        expect(flkimg.contains('Only visible inside Felink'), isFalse);

        // Wrong passphrase must be rejected.
        await expectLater(
          codec.decodeEncryptedImage(
            rawContent: flkimg,
            passphrase: 'WrongKey999!',
          ),
          throwsA(
            isA<EncryptedFileException>().having(
              (e) => e.code,
              'code',
              'wrong_passphrase',
            ),
          ),
        );

        // Correct passphrase reconstructs exact image bytes and metadata.
        final DecodedFelinkImageFile restored =
            await codec.decodeEncryptedImage(
          rawContent: flkimg,
          passphrase: key,
        );
        expect(restored.title, 'PrivatePassport');
        expect(restored.originalFileName, 'passport_front.png');
        expect(restored.mimeType, 'image/png');
        expect(restored.notes, 'Only visible inside Felink');
        expect(restored.imageBytes, equals(originalPng));
      },
    );

    test(
      'encrypts and decrypts .flkmsg secret text without exposing plaintext',
      () async {
        const String secretText = 'Felink secreto cifrado 🐱🔐 ¡hola!';
        const String key = 'MessageKey456#';

        final String flkmsg = await codec.encodeEncryptedMessage(
          message: secretText,
          passphrase: key,
        );

        expect(
          codec.hasValidEnvelope(
            flkmsg,
            expectedFormatTag: FelinkEncryptedFileCodec.messageFormatTag,
          ),
          isTrue,
        );
        expect(flkmsg.contains('Felink secreto'), isFalse);

        await expectLater(
          codec.decodeEncryptedMessage(
            rawContent: flkmsg,
            passphrase: 'WrongKey!',
          ),
          throwsA(
            isA<EncryptedFileException>().having(
              (e) => e.code,
              'code',
              'wrong_passphrase',
            ),
          ),
        );

        final DecodedFelinkMessageFile restored =
            await codec.decodeEncryptedMessage(
          rawContent: flkmsg,
          passphrase: key,
        );
        expect(restored.message, secretText);
      },
    );
  });
}
