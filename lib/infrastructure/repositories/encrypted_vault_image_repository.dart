import 'dart:convert';
import 'dart:typed_data';

import 'package:cryptography/cryptography.dart';
import 'package:password_manager/application/services/vault_session.dart';
import 'package:password_manager/domain/entities/vault_image.dart';
import 'package:password_manager/domain/repositories/vault_image_repository.dart';
import 'package:password_manager/infrastructure/persistence/vault_images_file_storage.dart';
import 'package:password_manager/infrastructure/security/credential_encryptor.dart';

/// Encrypted [VaultImageRepository] implementation backed by
/// [VaultImagesFileStorage] and AES-256-GCM via [CredentialEncryptor].
class EncryptedVaultImageRepository implements VaultImageRepository {
  /// Creates an [EncryptedVaultImageRepository].
  EncryptedVaultImageRepository({
    required VaultImagesFileStorage storage,
    required CredentialEncryptor encryptor,
    required VaultSession vaultSession,
  })  : _storage = storage,
        _encryptor = encryptor,
        _vaultSession = vaultSession;

  final VaultImagesFileStorage _storage;
  final CredentialEncryptor _encryptor;
  final VaultSession _vaultSession;

  @override
  Future<void> saveImage({
    required VaultImage metadata,
    required Uint8List imageBytes,
    required Uint8List thumbnailBytes,
  }) async {
    final SecretKey key = _vaultSession.getMasterKey();

    final Uint8List encryptedMetadata = await _encryptMetadata(metadata, key);
    final Uint8List encryptedImage = await _encryptor.encrypt(imageBytes, key);
    final Uint8List encryptedThumbnail =
        await _encryptor.encrypt(thumbnailBytes, key);

    await _storage.writeEncryptedImage(metadata.id, encryptedImage);
    await _storage.writeEncryptedThumbnail(metadata.id, encryptedThumbnail);

    final List<EncryptedVaultImageEntry> entries =
        List<EncryptedVaultImageEntry>.from(await _storage.loadIndex());
    entries.removeWhere((e) => e.id == metadata.id);
    entries.add(
      EncryptedVaultImageEntry(
        id: metadata.id,
        encryptedMetadata: encryptedMetadata,
      ),
    );
    await _storage.saveIndex(entries);
  }

  @override
  Future<List<VaultImage>> findAll() async {
    final SecretKey key = _vaultSession.getMasterKey();
    final List<EncryptedVaultImageEntry> entries = await _storage.loadIndex();
    final List<VaultImage> results = <VaultImage>[];

    for (final EncryptedVaultImageEntry entry in entries) {
      final VaultImage image = await _decryptMetadata(entry, key);
      results.add(image);
    }

    return results;
  }

  @override
  Future<Uint8List?> loadImageBytes(String id) async {
    final SecretKey key = _vaultSession.getMasterKey();
    final Uint8List? encrypted = await _storage.readEncryptedImage(id);
    if (encrypted == null) {
      return null;
    }
    return _encryptor.decrypt(encrypted, key);
  }

  @override
  Future<Uint8List?> loadThumbnailBytes(String id) async {
    final SecretKey key = _vaultSession.getMasterKey();
    final Uint8List? encrypted = await _storage.readEncryptedThumbnail(id);
    if (encrypted == null) {
      return null;
    }
    return _encryptor.decrypt(encrypted, key);
  }

  @override
  Future<void> updateMetadata(VaultImage updated) async {
    final SecretKey key = _vaultSession.getMasterKey();
    final List<EncryptedVaultImageEntry> entries =
        List<EncryptedVaultImageEntry>.from(await _storage.loadIndex());
    final int index = entries.indexWhere((e) => e.id == updated.id);
    if (index == -1) {
      throw StateError('Vault image not found.');
    }

    final Uint8List encryptedMetadata = await _encryptMetadata(updated, key);
    entries[index] = EncryptedVaultImageEntry(
      id: updated.id,
      encryptedMetadata: encryptedMetadata,
    );
    await _storage.saveIndex(entries);
  }

  @override
  Future<void> deleteById(String id) async {
    // Ensure session is unlocked before allowing mutations.
    _vaultSession.getMasterKey();

    final List<EncryptedVaultImageEntry> entries =
        List<EncryptedVaultImageEntry>.from(await _storage.loadIndex());
    entries.removeWhere((e) => e.id == id);
    await _storage.saveIndex(entries);
    await _storage.deleteImageBlobs(id);
  }

  /// Re-encrypts all stored images and metadata from [oldKey] to [newKey]
  /// during master password rotation.
  Future<void> reencryptAll({
    required SecretKey oldKey,
    required SecretKey newKey,
  }) async {
    final List<EncryptedVaultImageEntry> oldEntries =
        await _storage.loadIndex();
    if (oldEntries.isEmpty) {
      return;
    }

    final List<EncryptedVaultImageEntry> newEntries =
        <EncryptedVaultImageEntry>[];

    for (final EncryptedVaultImageEntry entry in oldEntries) {
      final VaultImage metadata = await _decryptMetadata(entry, oldKey);
      final Uint8List newEncryptedMetadata =
          await _encryptMetadata(metadata, newKey);
      newEntries.add(
        EncryptedVaultImageEntry(
          id: entry.id,
          encryptedMetadata: newEncryptedMetadata,
        ),
      );

      final Uint8List? oldImg = await _storage.readEncryptedImage(entry.id);
      if (oldImg != null) {
        final Uint8List plainImg = await _encryptor.decrypt(oldImg, oldKey);
        try {
          final Uint8List reencryptedImg =
              await _encryptor.encrypt(plainImg, newKey);
          await _storage.writeEncryptedImage(entry.id, reencryptedImg);
        } finally {
          plainImg.fillRange(0, plainImg.length, 0);
        }
      }

      final Uint8List? oldThumb =
          await _storage.readEncryptedThumbnail(entry.id);
      if (oldThumb != null) {
        final Uint8List plainThumb =
            await _encryptor.decrypt(oldThumb, oldKey);
        try {
          final Uint8List reencryptedThumb =
              await _encryptor.encrypt(plainThumb, newKey);
          await _storage.writeEncryptedThumbnail(entry.id, reencryptedThumb);
        } finally {
          plainThumb.fillRange(0, plainThumb.length, 0);
        }
      }
    }

    await _storage.saveIndex(newEntries);
  }

  Future<Uint8List> _encryptMetadata(
    VaultImage metadata,
    SecretKey key,
  ) async {
    final String json = jsonEncode(<String, dynamic>{
      'id': metadata.id,
      'title': metadata.title,
      'originalFileName': metadata.originalFileName,
      'mimeType': metadata.mimeType,
      'width': metadata.width,
      'height': metadata.height,
      'byteSize': metadata.byteSize,
      'notes': metadata.notes,
      'hasHiddenMessage': metadata.hasHiddenMessage,
      'createdAt': metadata.createdAt.toIso8601String(),
    });
    final Uint8List plaintext = Uint8List.fromList(utf8.encode(json));
    try {
      return await _encryptor.encrypt(plaintext, key);
    } finally {
      plaintext.fillRange(0, plaintext.length, 0);
    }
  }

  Future<VaultImage> _decryptMetadata(
    EncryptedVaultImageEntry entry,
    SecretKey key,
  ) async {
    final Uint8List decrypted =
        await _encryptor.decrypt(entry.encryptedMetadata, key);
    try {
      final Map<String, dynamic> map =
          jsonDecode(utf8.decode(decrypted)) as Map<String, dynamic>;
      final VaultImage image = VaultImage.restore(
        id: map['id'] as String,
        title: map['title'] as String,
        originalFileName: map['originalFileName'] as String,
        mimeType: map['mimeType'] as String,
        width: (map['width'] as num).toInt(),
        height: (map['height'] as num).toInt(),
        byteSize: (map['byteSize'] as num).toInt(),
        notes: map['notes'] as String?,
        hasHiddenMessage: map['hasHiddenMessage'] as bool? ?? false,
        createdAt: DateTime.parse(map['createdAt'] as String),
      );

      if (image.id != entry.id) {
        throw StateError('Decrypted image ID does not match encrypted entry.');
      }

      return image;
    } finally {
      decrypted.fillRange(0, decrypted.length, 0);
    }
  }
}
