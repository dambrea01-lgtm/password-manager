import 'dart:convert';
import 'dart:math';
import 'dart:typed_data';

import 'package:cryptography/cryptography.dart';
import 'package:password_manager/application/ports/master_key_derivation.dart';
import 'package:password_manager/infrastructure/security/credential_encryptor.dart';
import 'package:password_manager/infrastructure/security/master_key_deriver.dart';

/// Exception thrown when encoding or decoding portable Felink encrypted files
/// (`.flkimg` or `.flkmsg`) fails.
class EncryptedFileException implements Exception {
  /// Creates an [EncryptedFileException].
  const EncryptedFileException(this.code, this.message);

  /// Machine-readable error code for localized UI feedback.
  final String code;

  /// Human-readable diagnostic message.
  final String message;

  @override
  String toString() => 'EncryptedFileException($code): $message';
}

/// Decoded content of a portable encrypted Felink image file (`.flkimg`).
class DecodedFelinkImageFile {
  /// Creates a [DecodedFelinkImageFile].
  const DecodedFelinkImageFile({
    required this.title,
    required this.originalFileName,
    required this.mimeType,
    required this.imageBytes,
    this.notes,
  });

  /// Human-readable title associated with the image.
  final String title;

  /// Original file name preserved for re-import into a vault gallery.
  final String originalFileName;

  /// MIME type of the underlying image bytes (e.g. `image/png`, `image/jpeg`).
  final String mimeType;

  /// Decrypted raw image bytes ready to be re-encrypted into a target vault.
  final Uint8List imageBytes;

  /// Optional private notes associated with the image.
  final String? notes;
}

/// Decoded content of a portable encrypted Felink message file (`.flkmsg`).
class DecodedFelinkMessageFile {
  /// Creates a [DecodedFelinkMessageFile].
  const DecodedFelinkMessageFile({
    required this.message,
    required this.createdAt,
  });

  /// Decrypted UTF-8 secret text message.
  final String message;

  /// UTC timestamp recorded when the `.flkmsg` package was created.
  final DateTime createdAt;
}

/// Encodes and decodes portable Felink encrypted image files (`.flkimg`) and
/// encrypted secret message files (`.flkmsg`).
///
/// Security model:
/// - **Vault-bound `.flkimg` (version 2):** encrypts the entire image pixel
///   payload and metadata directly with the originating vault's AES-256-GCM
///   master encryption key and embeds only the vault's public 16-byte KDF salt.
///   Decrypting and importing the `.flkimg` into any vault therefore requires
///   the exact master password of the vault that encrypted it.
/// - **Portable `.flkmsg` (version 1) & legacy `.flkimg` (version 1):** encrypt
///   their payload with PBKDF2-HMAC-SHA-256 + AES-256-GCM using a fresh random
///   16-byte salt and 12-byte IV.
///
/// Zero plaintext image bytes, headers, titles, or messages are ever written
/// outside the AES-256-GCM authenticated ciphertext envelope.
class FelinkEncryptedFileCodec {
  /// Creates a [FelinkEncryptedFileCodec].
  ///
  /// Supplying [vaultKeyDeriver] aligns v2 `.flkimg` master-password derivation
  /// directly with the application's [MasterKeyDerivation] implementation
  /// (PBKDF2-HMAC-SHA-256 with 600,000 iterations in production, or a fast
  /// test double in widget tests).
  FelinkEncryptedFileCodec({
    CredentialEncryptor? encryptor,
    MasterKeyDerivation? vaultKeyDeriver,
    int pbkdf2Iterations = defaultPbkdf2Iterations,
    int vaultKdfIterations = MasterKeyDeriver.iterationCount,
  })  : _encryptor = encryptor ?? CredentialEncryptor(),
        _vaultKeyDeriver = vaultKeyDeriver,
        _pbkdf2Iterations = pbkdf2Iterations,
        _vaultKdfIterations = vaultKdfIterations;

  /// Default PBKDF2-HMAC-SHA-256 iterations for standalone `.flkmsg` files.
  static const int defaultPbkdf2Iterations = 150000;

  /// Format tag for encrypted Felink image packages (`.flkimg`).
  static const String imageFormatTag = 'FLKIMG';

  /// Format tag for encrypted Felink message packages (`.flkmsg`).
  static const String messageFormatTag = 'FLKMSG';

  /// Key-binding marker identifying `.flkimg` files encrypted with the
  /// originating vault's master password/key.
  static const String vaultMasterPasswordBinding = 'vault_master_password';

  /// Envelope version for standalone passphrase-protected packages.
  static const int passphraseEnvelopeVersion = 1;

  /// Envelope version for vault-master-password-bound `.flkimg` packages.
  static const int vaultBoundImageVersion = 2;

  static const int _saltLength = 16;

  final CredentialEncryptor _encryptor;
  final MasterKeyDerivation? _vaultKeyDeriver;
  final int _pbkdf2Iterations;
  final int _vaultKdfIterations;
  final Random _random = Random.secure();

  /// Encrypts an image's raw bytes and metadata into a vault-bound `.flkimg`
  /// (version 2) JSON envelope using the originating vault's active
  /// [vaultMasterKey] and [vaultSalt].
  ///
  /// Importing the resulting `.flkimg` file into any vault requires the exact
  /// master password of the vault that created it.
  Future<String> encodeVaultBoundImage({
    required String title,
    required String originalFileName,
    required String mimeType,
    required Uint8List imageBytes,
    required SecretKey vaultMasterKey,
    required Uint8List vaultSalt,
    String? notes,
  }) async {
    if (vaultSalt.length != _saltLength) {
      throw const EncryptedFileException(
        'invalid_format',
        'Vault salt must contain exactly 16 bytes.',
      );
    }

    final Map<String, dynamic> inner = <String, dynamic>{
      'title': title.trim(),
      'originalFileName': originalFileName.trim(),
      'mimeType': mimeType.trim(),
      'notes': notes,
      'imageData': base64Encode(imageBytes),
    };

    final Uint8List plaintext =
        Uint8List.fromList(utf8.encode(jsonEncode(inner)));

    try {
      // Encrypt all image bytes + metadata with the originating vault's key.
      final Uint8List ciphertext =
          await _encryptor.encrypt(plaintext, vaultMasterKey);

      final Map<String, dynamic> envelope = <String, dynamic>{
        'format': imageFormatTag,
        'version': vaultBoundImageVersion,
        'keyBinding': vaultMasterPasswordBinding,
        'kdf': 'PBKDF2-HMAC-SHA256',
        'iterations': _vaultKdfIterations,
        'cipher': 'AES-256-GCM',
        'salt': base64Encode(vaultSalt),
        'payload': base64Encode(ciphertext),
      };

      return const JsonEncoder.withIndent('  ').convert(envelope);
    } finally {
      plaintext.fillRange(0, plaintext.length, 0);
    }
  }

  /// Encrypts an image's raw bytes and metadata into a standalone version 1
  /// `.flkimg` JSON envelope protected by [passphrase].
  ///
  /// Retained for backward compatibility with legacy passphrase-protected
  /// exports; new vault exports should prefer [encodeVaultBoundImage].
  Future<String> encodeEncryptedImage({
    required String title,
    required String originalFileName,
    required String mimeType,
    required Uint8List imageBytes,
    required String passphrase,
    String? notes,
  }) async {
    _validatePassphrase(passphrase);

    final Map<String, dynamic> inner = <String, dynamic>{
      'title': title.trim(),
      'originalFileName': originalFileName.trim(),
      'mimeType': mimeType.trim(),
      'notes': notes,
      'imageData': base64Encode(imageBytes),
    };

    return _encryptEnvelope(
      formatTag: imageFormatTag,
      innerPayload: inner,
      passphrase: passphrase,
    );
  }

  /// Decrypts a portable `.flkimg` file (version 2 vault-bound or legacy
  /// version 1) using [passphrase] (the originating vault's master password
  /// for v2 files) and reconstructs the image bytes and metadata.
  Future<DecodedFelinkImageFile> decodeEncryptedImage({
    required String rawContent,
    required String passphrase,
  }) async {
    _validatePassphrase(passphrase);
    final Map<String, dynamic> inner = await _decryptEnvelope(
      rawContent: rawContent,
      expectedFormatTag: imageFormatTag,
      passphrase: passphrase,
      allowVaultBoundV2: true,
    );

    final String? title = inner['title'] as String?;
    final String? fileName = inner['originalFileName'] as String?;
    final String? mimeType = inner['mimeType'] as String?;
    final String? imageData = inner['imageData'] as String?;
    final String? notes = inner['notes'] as String?;

    if (title == null ||
        title.trim().isEmpty ||
        fileName == null ||
        fileName.trim().isEmpty ||
        mimeType == null ||
        mimeType.trim().isEmpty ||
        imageData == null ||
        imageData.isEmpty) {
      throw const EncryptedFileException(
        'invalid_format',
        'Decrypted .flkimg payload is missing required fields.',
      );
    }

    return DecodedFelinkImageFile(
      title: title.trim(),
      originalFileName: fileName.trim(),
      mimeType: mimeType.trim(),
      imageBytes: Uint8List.fromList(base64Decode(imageData)),
      notes: notes,
    );
  }

  /// Encrypts a secret text [message] into a portable `.flkmsg` envelope
  /// protected by [passphrase].
  Future<String> encodeEncryptedMessage({
    required String message,
    required String passphrase,
    DateTime? createdAt,
  }) async {
    if (message.trim().isEmpty) {
      throw const EncryptedFileException(
        'empty_message',
        'Message must not be empty.',
      );
    }
    _validatePassphrase(passphrase);

    final Map<String, dynamic> inner = <String, dynamic>{
      'message': message,
      'createdAt': (createdAt ?? DateTime.now().toUtc()).toIso8601String(),
    };

    return _encryptEnvelope(
      formatTag: messageFormatTag,
      innerPayload: inner,
      passphrase: passphrase,
    );
  }

  /// Decrypts a portable `.flkmsg` file using [passphrase] and returns the
  /// original hidden text message.
  Future<DecodedFelinkMessageFile> decodeEncryptedMessage({
    required String rawContent,
    required String passphrase,
  }) async {
    _validatePassphrase(passphrase);
    final Map<String, dynamic> inner = await _decryptEnvelope(
      rawContent: rawContent,
      expectedFormatTag: messageFormatTag,
      passphrase: passphrase,
      allowVaultBoundV2: false,
    );

    final String? message = inner['message'] as String?;
    final String? createdAtRaw = inner['createdAt'] as String?;
    if (message == null || message.isEmpty) {
      throw const EncryptedFileException(
        'invalid_format',
        'Decrypted .flkmsg payload is missing the message field.',
      );
    }

    return DecodedFelinkMessageFile(
      message: message,
      createdAt: createdAtRaw != null
          ? DateTime.tryParse(createdAtRaw) ?? DateTime.now().toUtc()
          : DateTime.now().toUtc(),
    );
  }

  /// Quickly inspects whether [rawContent] has the expected Felink envelope
  /// format tag (`FLKIMG` or `FLKMSG`) without decrypting it.
  bool hasValidEnvelope(String rawContent, {required String expectedFormatTag}) {
    try {
      final dynamic decoded = jsonDecode(rawContent);
      if (decoded is! Map<String, dynamic>) return false;
      final Object? version = decoded['version'];
      final bool versionValid = expectedFormatTag == imageFormatTag
          ? (version == passphraseEnvelopeVersion ||
              version == vaultBoundImageVersion)
          : version == passphraseEnvelopeVersion;
      return decoded['format'] == expectedFormatTag &&
          versionValid &&
          decoded['salt'] is String &&
          decoded['payload'] is String;
    } catch (_) {
      return false;
    }
  }

  void _validatePassphrase(String passphrase) {
    if (passphrase.trim().isEmpty) {
      throw const EncryptedFileException(
        'empty_passphrase',
        'Please enter a secret passphrase.',
      );
    }
  }

  Future<String> _encryptEnvelope({
    required String formatTag,
    required Map<String, dynamic> innerPayload,
    required String passphrase,
  }) async {
    final Uint8List salt = _generateSalt();
    final Uint8List plaintext =
        Uint8List.fromList(utf8.encode(jsonEncode(innerPayload)));

    try {
      final SecretKey key =
          await _deriveKey(passphrase, salt, _pbkdf2Iterations);
      final Uint8List ciphertext = await _encryptor.encrypt(plaintext, key);

      final Map<String, dynamic> envelope = <String, dynamic>{
        'format': formatTag,
        'version': passphraseEnvelopeVersion,
        'kdf': 'PBKDF2-HMAC-SHA256',
        'iterations': _pbkdf2Iterations,
        'cipher': 'AES-256-GCM',
        'salt': base64Encode(salt),
        'payload': base64Encode(ciphertext),
      };

      return const JsonEncoder.withIndent('  ').convert(envelope);
    } finally {
      salt.fillRange(0, salt.length, 0);
      plaintext.fillRange(0, plaintext.length, 0);
    }
  }

  Future<Map<String, dynamic>> _decryptEnvelope({
    required String rawContent,
    required String expectedFormatTag,
    required String passphrase,
    required bool allowVaultBoundV2,
  }) async {
    if (rawContent.trim().isEmpty) {
      throw const EncryptedFileException(
        'invalid_format',
        'The selected file is empty.',
      );
    }

    late final Map<String, dynamic> envelope;
    try {
      final dynamic decoded = jsonDecode(rawContent);
      if (decoded is! Map<String, dynamic>) {
        throw const EncryptedFileException(
          'invalid_format',
          'File is not a valid Felink encrypted package.',
        );
      }
      envelope = decoded;
    } on EncryptedFileException {
      rethrow;
    } catch (_) {
      throw const EncryptedFileException(
        'invalid_format',
        'File is not a valid Felink encrypted package.',
      );
    }

    final Object? format = envelope['format'];
    final Object? version = envelope['version'];
    final Object? saltRaw = envelope['salt'];
    final Object? payloadRaw = envelope['payload'];
    final Object? iterationsRaw = envelope['iterations'];

    final bool isV1 = version == passphraseEnvelopeVersion;
    final bool isV2 = allowVaultBoundV2 &&
        version == vaultBoundImageVersion &&
        envelope['keyBinding'] == vaultMasterPasswordBinding;

    if (format != expectedFormatTag ||
        (!isV1 && !isV2) ||
        saltRaw is! String ||
        payloadRaw is! String) {
      throw const EncryptedFileException(
        'invalid_format',
        'Unrecognized Felink encrypted file format.',
      );
    }

    final Uint8List salt = Uint8List.fromList(base64Decode(saltRaw));
    final Uint8List ciphertext = Uint8List.fromList(base64Decode(payloadRaw));
    Uint8List? decrypted;

    try {
      final SecretKey key;
      if (isV2) {
        if (_vaultKeyDeriver != null) {
          key = await _vaultKeyDeriver.deriveKey(passphrase, salt);
        } else {
          final int iterations = iterationsRaw is int &&
                  iterationsRaw >= 1000 &&
                  iterationsRaw <= 2000000
              ? iterationsRaw
              : _vaultKdfIterations;
          key = await _deriveKey(passphrase, salt, iterations);
        }
      } else {
        final int iterations = iterationsRaw is int &&
                iterationsRaw >= 1000 &&
                iterationsRaw <= 2000000
            ? iterationsRaw
            : _pbkdf2Iterations;
        key = await _deriveKey(passphrase, salt, iterations);
      }

      decrypted = await _encryptor.decrypt(ciphertext, key);
      final dynamic inner = jsonDecode(utf8.decode(decrypted));
      if (inner is! Map<String, dynamic>) {
        throw const EncryptedFileException(
          'invalid_format',
          'Corrupted decrypted payload.',
        );
      }
      return inner;
    } on EncryptedFileException {
      rethrow;
    } on SecretBoxAuthenticationError {
      throw const EncryptedFileException(
        'wrong_passphrase',
        'Incorrect secret passphrase.',
      );
    } on ArgumentError {
      throw const EncryptedFileException(
        'wrong_passphrase',
        'Incorrect secret passphrase.',
      );
    } on StateError {
      throw const EncryptedFileException(
        'wrong_passphrase',
        'Incorrect secret passphrase.',
      );
    } catch (_) {
      throw const EncryptedFileException(
        'invalid_format',
        'Unable to decrypt file.',
      );
    } finally {
      salt.fillRange(0, salt.length, 0);
      decrypted?.fillRange(0, decrypted.length, 0);
    }
  }

  Future<SecretKey> _deriveKey(
    String passphrase,
    Uint8List salt,
    int iterations,
  ) {
    final Pbkdf2 pbkdf2 = Pbkdf2(
      macAlgorithm: Hmac.sha256(),
      iterations: iterations,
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
}
