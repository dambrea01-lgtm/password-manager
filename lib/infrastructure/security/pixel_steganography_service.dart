import 'dart:convert';
import 'dart:math';
import 'dart:typed_data';

import 'package:cryptography/cryptography.dart';
import 'package:image/image.dart' as img;
import 'package:password_manager/infrastructure/security/credential_encryptor.dart';

/// Result of inspecting an image for a Felink steganographic header.
class StegoInspectionResult {
  /// Creates a [StegoInspectionResult].
  const StegoInspectionResult({
    required this.hasMessage,
    required this.isEncrypted,
    required this.imageWidth,
    required this.imageHeight,
  });

  /// Whether a valid Felink steganographic payload signature was found.
  final bool hasMessage;

  /// Whether the embedded payload is additionally protected with a passphrase.
  final bool isEncrypted;

  /// Width of the inspected image in pixels.
  final int imageWidth;

  /// Height of the inspected image in pixels.
  final int imageHeight;
}

/// Exception thrown when steganographic embedding or extraction fails due to
/// capacity limits, missing/invalid headers, corrupted pixels, or wrong keys.
class SteganographyException implements Exception {
  /// Creates a [SteganographyException].
  const SteganographyException(this.code, this.message);

  /// Machine-readable error code for localization in the UI.
  final String code;

  /// Human-readable diagnostic message.
  final String message;

  @override
  String toString() => 'SteganographyException($code): $message';
}

/// Embeds and extracts hidden text messages inside the least significant bits
/// (LSB) of RGB pixels in lossless PNG images.
///
/// Binary wire format stored sequentially across RGB LSBs (MSB-first per byte):
/// - `magic` (4 bytes): ASCII `"FLK1"` (`0x46 0x4C 0x4B 0x31`)
/// - `flags` (1 byte): `0x00` = UTF-8 plaintext, `0x01` = passphrase-encrypted
///   (`salt[16] || AES-256-GCM(IV[12] + ciphertext + tag[16])`)
/// - `payloadLength` (4 bytes): unsigned 32-bit big-endian length of `payload`
/// - `crc32` (4 bytes): unsigned 32-bit big-endian IEEE CRC-32 over
///   `magic || flags || payloadLength || payload`
/// - `payload` (`payloadLength` bytes)
///
/// Output images are always encoded as lossless PNG so hidden pixel bits are
/// never damaged by lossy compression.
class PixelSteganographyService {
  /// Creates a [PixelSteganographyService].
  PixelSteganographyService({
    CredentialEncryptor? encryptor,
    int pbkdf2Iterations = defaultPbkdf2Iterations,
  })  : _encryptor = encryptor ?? CredentialEncryptor(),
        _pbkdf2Iterations = pbkdf2Iterations;

  /// PBKDF2-HMAC-SHA-256 iteration count for passphrase-protected pixel messages.
  static const int defaultPbkdf2Iterations = 150000;

  static const List<int> _magic = <int>[0x46, 0x4C, 0x4B, 0x31]; // "FLK1"
  static const int _flagPlaintext = 0x00;
  static const int _flagEncrypted = 0x01;
  static const int _headerBytes = 13; // 4 magic + 1 flag + 4 len + 4 crc32
  static const int _saltLength = 16;
  static const int _aesGcmOverhead = 28; // 12 IV + 16 tag

  final CredentialEncryptor _encryptor;
  final int _pbkdf2Iterations;
  final Random _random = Random.secure();

  /// Returns the maximum UTF-8 message byte length that fits inside an image
  /// of dimensions [width] x [height].
  int maxMessageBytesForDimensions({
    required int width,
    required int height,
    bool encrypted = false,
  }) {
    if (width <= 0 || height <= 0) {
      return 0;
    }
    final int totalAvailableBytes = (width * height * 3) ~/ 8;
    final int overhead =
        _headerBytes + (encrypted ? (_saltLength + _aesGcmOverhead) : 0);
    final int remaining = totalAvailableBytes - overhead;
    return remaining > 0 ? remaining : 0;
  }

  /// Inspects [imageBytes] to determine image resolution and whether a valid
  /// Felink hidden message header is present.
  StegoInspectionResult inspectImage(Uint8List imageBytes) {
    final img.Image? decoded = img.decodeImage(imageBytes);
    if (decoded == null || decoded.width <= 0 || decoded.height <= 0) {
      throw const SteganographyException(
        'invalid_image',
        'Unable to decode the selected image.',
      );
    }

    final int totalBytes = (decoded.width * decoded.height * 3) ~/ 8;
    if (totalBytes < _headerBytes) {
      return StegoInspectionResult(
        hasMessage: false,
        isEncrypted: false,
        imageWidth: decoded.width,
        imageHeight: decoded.height,
      );
    }

    final Uint8List header = _extractBytes(decoded, _headerBytes);
    if (!_hasValidMagic(header)) {
      return StegoInspectionResult(
        hasMessage: false,
        isEncrypted: false,
        imageWidth: decoded.width,
        imageHeight: decoded.height,
      );
    }

    final int flags = header[4];
    if (flags != _flagPlaintext && flags != _flagEncrypted) {
      return StegoInspectionResult(
        hasMessage: false,
        isEncrypted: false,
        imageWidth: decoded.width,
        imageHeight: decoded.height,
      );
    }

    final int payloadLength = _readUint32BigEndian(header, 5);
    if (payloadLength <= 0 || _headerBytes + payloadLength > totalBytes) {
      return StegoInspectionResult(
        hasMessage: false,
        isEncrypted: false,
        imageWidth: decoded.width,
        imageHeight: decoded.height,
      );
    }

    // Verify CRC-32 to distinguish genuine Felink messages from random pixels.
    final Uint8List fullPacket =
        _extractBytes(decoded, _headerBytes + payloadLength);
    final int expectedCrc = _readUint32BigEndian(fullPacket, 9);
    final int actualCrc = _computePacketCrc32(
      flags: flags,
      payloadLength: payloadLength,
      payload: Uint8List.sublistView(fullPacket, _headerBytes),
    );

    if (expectedCrc != actualCrc) {
      return StegoInspectionResult(
        hasMessage: false,
        isEncrypted: false,
        imageWidth: decoded.width,
        imageHeight: decoded.height,
      );
    }

    return StegoInspectionResult(
      hasMessage: true,
      isEncrypted: flags == _flagEncrypted,
      imageWidth: decoded.width,
      imageHeight: decoded.height,
    );
  }

  /// Embeds [message] inside the RGB LSBs of [sourceImageBytes] and returns a
  /// lossless PNG binary.
  ///
  /// When [passphrase] is non-empty, [message] is encrypted with
  /// PBKDF2-HMAC-SHA-256 + AES-256-GCM before being embedded in the pixels.
  Future<Uint8List> embedMessage({
    required Uint8List sourceImageBytes,
    required String message,
    String? passphrase,
  }) async {
    if (message.isEmpty) {
      throw const SteganographyException(
        'empty_message',
        'Message must not be empty.',
      );
    }

    final img.Image? decoded = img.decodeImage(sourceImageBytes);
    if (decoded == null || decoded.width <= 0 || decoded.height <= 0) {
      throw const SteganographyException(
        'invalid_image',
        'Unable to decode the selected image.',
      );
    }

    // Ensure 8-bit 4-channel RGBA image so RGB LSB manipulation is lossless.
    final img.Image canvas = decoded.convert(
      format: img.Format.uint8,
      numChannels: 4,
    );

    final bool useEncryption =
        passphrase != null && passphrase.trim().isNotEmpty;
    final Uint8List messageBytes = Uint8List.fromList(utf8.encode(message));

    Uint8List? payload;
    try {
      if (useEncryption) {
        final Uint8List salt = _generateSalt();
        final SecretKey key = await _derivePassphraseKey(passphrase, salt);
        final Uint8List encrypted = await _encryptor.encrypt(messageBytes, key);
        payload = Uint8List(salt.length + encrypted.length)
          ..setRange(0, salt.length, salt)
          ..setRange(salt.length, salt.length + encrypted.length, encrypted);
        salt.fillRange(0, salt.length, 0);
      } else {
        payload = Uint8List.fromList(messageBytes);
      }

      final int totalPacketBytes = _headerBytes + payload.length;
      final int maxPacketBytes = (canvas.width * canvas.height * 3) ~/ 8;
      if (totalPacketBytes > maxPacketBytes) {
        throw SteganographyException(
          'message_too_large',
          'Message exceeds image pixel capacity '
              '($totalPacketBytes bytes needed, $maxPacketBytes bytes available).',
        );
      }

      final int flags = useEncryption ? _flagEncrypted : _flagPlaintext;
      final int crc32 = _computePacketCrc32(
        flags: flags,
        payloadLength: payload.length,
        payload: payload,
      );

      final Uint8List packet = Uint8List(totalPacketBytes);
      packet.setRange(0, 4, _magic);
      packet[4] = flags;
      _writeUint32BigEndian(packet, 5, payload.length);
      _writeUint32BigEndian(packet, 9, crc32);
      packet.setRange(_headerBytes, totalPacketBytes, payload);

      _embedBytes(canvas, packet);

      return Uint8List.fromList(img.encodePng(canvas));
    } finally {
      messageBytes.fillRange(0, messageBytes.length, 0);
      payload?.fillRange(0, payload.length, 0);
    }
  }

  /// Extracts (and optionally decrypts) a hidden Felink message from
  /// [imageBytes].
  Future<String> extractMessage({
    required Uint8List imageBytes,
    String? passphrase,
  }) async {
    final img.Image? decoded = img.decodeImage(imageBytes);
    if (decoded == null || decoded.width <= 0 || decoded.height <= 0) {
      throw const SteganographyException(
        'invalid_image',
        'Unable to decode the selected image.',
      );
    }

    final int totalAvailableBytes = (decoded.width * decoded.height * 3) ~/ 8;
    if (totalAvailableBytes < _headerBytes) {
      throw const SteganographyException(
        'no_message_found',
        'No hidden Felink message was found in this image.',
      );
    }

    final Uint8List header = _extractBytes(decoded, _headerBytes);
    if (!_hasValidMagic(header)) {
      throw const SteganographyException(
        'no_message_found',
        'No hidden Felink message was found in this image.',
      );
    }

    final int flags = header[4];
    final int payloadLength = _readUint32BigEndian(header, 5);
    if (payloadLength <= 0 ||
        _headerBytes + payloadLength > totalAvailableBytes) {
      throw const SteganographyException(
        'corrupted_payload',
        'The hidden message header is corrupted or incomplete.',
      );
    }

    final Uint8List fullPacket =
        _extractBytes(decoded, _headerBytes + payloadLength);
    final Uint8List payload = Uint8List.fromList(
      Uint8List.sublistView(fullPacket, _headerBytes),
    );

    try {
      final int expectedCrc = _readUint32BigEndian(fullPacket, 9);
      final int actualCrc = _computePacketCrc32(
        flags: flags,
        payloadLength: payloadLength,
        payload: payload,
      );
      if (expectedCrc != actualCrc) {
        throw const SteganographyException(
          'corrupted_payload',
          'The hidden message data failed integrity verification.',
        );
      }

      if (flags == _flagPlaintext) {
        return utf8.decode(payload);
      }

      if (flags == _flagEncrypted) {
        if (passphrase == null || passphrase.trim().isEmpty) {
          throw const SteganographyException(
            'passphrase_required',
            'This hidden message is encrypted. Please enter the secret passphrase.',
          );
        }
        if (payload.length <= _saltLength + _aesGcmOverhead) {
          throw const SteganographyException(
            'corrupted_payload',
            'Encrypted hidden message payload is invalid.',
          );
        }

        final Uint8List salt = Uint8List.fromList(
          payload.sublist(0, _saltLength),
        );
        final Uint8List ciphertext = Uint8List.fromList(
          payload.sublist(_saltLength),
        );

        Uint8List? decrypted;
        try {
          final SecretKey key = await _derivePassphraseKey(passphrase, salt);
          decrypted = await _encryptor.decrypt(ciphertext, key);
          return utf8.decode(decrypted);
        } on SecretBoxAuthenticationError {
          throw const SteganographyException(
            'wrong_passphrase',
            'Incorrect secret passphrase for this hidden message.',
          );
        } on StateError {
          throw const SteganographyException(
            'wrong_passphrase',
            'Incorrect secret passphrase for this hidden message.',
          );
        } finally {
          salt.fillRange(0, salt.length, 0);
          decrypted?.fillRange(0, decrypted.length, 0);
        }
      }

      throw const SteganographyException(
        'corrupted_payload',
        'Unsupported hidden message format.',
      );
    } finally {
      payload.fillRange(0, payload.length, 0);
    }
  }

  Future<SecretKey> _derivePassphraseKey(
    String passphrase,
    Uint8List salt,
  ) {
    final Pbkdf2 pbkdf2 = Pbkdf2(
      macAlgorithm: Hmac.sha256(),
      iterations: _pbkdf2Iterations,
      bits: 256,
    );
    return pbkdf2.deriveKey(
      secretKey: SecretKey(utf8.encode(passphrase)),
      nonce: salt,
    );
  }

  Uint8List _generateSalt() {
    final Uint8List salt = Uint8List(_saltLength);
    for (int i = 0; i < salt.length; i++) {
      salt[i] = _random.nextInt(256);
    }
    return salt;
  }

  void _embedBytes(img.Image image, Uint8List data) {
    final int totalBits = data.length * 8;
    int bitIndex = 0;

    for (int y = 0; y < image.height && bitIndex < totalBits; y++) {
      for (int x = 0; x < image.width && bitIndex < totalBits; x++) {
        final img.Pixel pixel = image.getPixel(x, y);
        int r = pixel.r.toInt();
        int g = pixel.g.toInt();
        int b = pixel.b.toInt();
        final int a = pixel.a.toInt();

        if (bitIndex < totalBits) {
          r = (r & 0xFE) | _getBit(data, bitIndex++);
        }
        if (bitIndex < totalBits) {
          g = (g & 0xFE) | _getBit(data, bitIndex++);
        }
        if (bitIndex < totalBits) {
          b = (b & 0xFE) | _getBit(data, bitIndex++);
        }

        image.setPixelRgba(x, y, r, g, b, a);
      }
    }
  }

  Uint8List _extractBytes(img.Image image, int byteCount) {
    final Uint8List out = Uint8List(byteCount);
    final int totalBits = byteCount * 8;
    int bitIndex = 0;

    for (int y = 0; y < image.height && bitIndex < totalBits; y++) {
      for (int x = 0; x < image.width && bitIndex < totalBits; x++) {
        final img.Pixel pixel = image.getPixel(x, y);
        if (bitIndex < totalBits) {
          _setBit(out, bitIndex++, pixel.r.toInt() & 1);
        }
        if (bitIndex < totalBits) {
          _setBit(out, bitIndex++, pixel.g.toInt() & 1);
        }
        if (bitIndex < totalBits) {
          _setBit(out, bitIndex++, pixel.b.toInt() & 1);
        }
      }
    }

    return out;
  }

  static int _getBit(Uint8List data, int bitIndex) {
    final int byteIdx = bitIndex >> 3;
    final int bitOffset = 7 - (bitIndex & 7);
    return (data[byteIdx] >> bitOffset) & 1;
  }

  static void _setBit(Uint8List data, int bitIndex, int bit) {
    if (bit == 0) {
      return;
    }
    final int byteIdx = bitIndex >> 3;
    final int bitOffset = 7 - (bitIndex & 7);
    data[byteIdx] |= 1 << bitOffset;
  }

  static bool _hasValidMagic(Uint8List bytes) {
    if (bytes.length < 4) {
      return false;
    }
    return bytes[0] == _magic[0] &&
        bytes[1] == _magic[1] &&
        bytes[2] == _magic[2] &&
        bytes[3] == _magic[3];
  }

  static void _writeUint32BigEndian(Uint8List buffer, int offset, int value) {
    buffer[offset] = (value >> 24) & 0xFF;
    buffer[offset + 1] = (value >> 16) & 0xFF;
    buffer[offset + 2] = (value >> 8) & 0xFF;
    buffer[offset + 3] = value & 0xFF;
  }

  static int _readUint32BigEndian(Uint8List buffer, int offset) {
    return (buffer[offset] << 24) |
        (buffer[offset + 1] << 16) |
        (buffer[offset + 2] << 8) |
        buffer[offset + 3];
  }

  static int _computePacketCrc32({
    required int flags,
    required int payloadLength,
    required Uint8List payload,
  }) {
    final Uint8List prefix = Uint8List(9);
    prefix.setRange(0, 4, _magic);
    prefix[4] = flags;
    _writeUint32BigEndian(prefix, 5, payloadLength);

    int crc = 0xFFFFFFFF;
    crc = _updateCrc32(crc, prefix);
    crc = _updateCrc32(crc, payload);
    return (crc ^ 0xFFFFFFFF) & 0xFFFFFFFF;
  }

  static int _updateCrc32(int crc, Uint8List bytes) {
    int current = crc;
    for (int i = 0; i < bytes.length; i++) {
      current ^= bytes[i];
      for (int bit = 0; bit < 8; bit++) {
        if ((current & 1) != 0) {
          current = (current >>> 1) ^ 0xEDB88320;
        } else {
          current = current >>> 1;
        }
      }
    }
    return current;
  }
}
