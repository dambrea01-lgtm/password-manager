import 'dart:convert';
import 'dart:io';
import 'dart:typed_data';

import 'package:password_manager/infrastructure/persistence/file_permissions.dart';

/// Encrypted metadata entry stored inside `images-index.json`.
class EncryptedVaultImageEntry {
  /// Creates an [EncryptedVaultImageEntry].
  const EncryptedVaultImageEntry({
    required this.id,
    required this.encryptedMetadata,
  });

  /// Unique image ID (UUID v4).
  final String id;

  /// AES-256-GCM encrypted UTF-8 JSON metadata (`IV[12] + ciphertext + tag[16]`).
  final Uint8List encryptedMetadata;

  /// Serializes this entry to a JSON-compatible map.
  Map<String, dynamic> toJson() => <String, dynamic>{
        'id': id,
        'encryptedMetadata': base64Encode(encryptedMetadata),
      };

  /// Deserializes an entry from a JSON map.
  factory EncryptedVaultImageEntry.fromJson(Map<String, dynamic> json) {
    final String? id = json['id'] as String?;
    final String? encoded = json['encryptedMetadata'] as String?;
    if (id == null || id.trim().isEmpty || encoded == null || encoded.isEmpty) {
      throw const FormatException('Invalid encrypted vault image entry.');
    }
    return EncryptedVaultImageEntry(
      id: id.trim(),
      encryptedMetadata: Uint8List.fromList(base64Decode(encoded)),
    );
  }
}

/// Raw encrypted image files bundle used for encrypted vault backups.
class RawEncryptedImageFiles {
  /// Creates a [RawEncryptedImageFiles] snapshot.
  const RawEncryptedImageFiles({
    required this.indexJson,
    required this.encryptedBlobs,
  });

  /// Raw `images-index.json` content (null if the vault has no images yet).
  final String? indexJson;

  /// Map of relative file names (`<id>.img.enc`, `<id>.thumb.enc`) to base64
  /// encoded encrypted bytes.
  final Map<String, String> encryptedBlobs;
}

/// Manages encrypted private image files isolated inside a vault directory.
///
/// Storage layout inside `<vaultDir>/images/`:
/// - `images-index.json`: AES-256-GCM encrypted metadata records.
/// - `<id>.img.enc`: AES-256-GCM encrypted full image bytes.
/// - `<id>.thumb.enc`: AES-256-GCM encrypted gallery thumbnail bytes.
class VaultImagesFileStorage {
  /// Creates a [VaultImagesFileStorage] rooted at [imagesDirectory].
  VaultImagesFileStorage({required Directory imagesDirectory})
      : _imagesDirectory = imagesDirectory,
        _indexFile = File(
          '${imagesDirectory.path}${Platform.pathSeparator}$indexFileName',
        );

  /// File name storing the encrypted image metadata index.
  static const String indexFileName = 'images-index.json';

  final Directory _imagesDirectory;
  final File _indexFile;

  /// Loads all encrypted image metadata entries, or an empty list if none exist.
  Future<List<EncryptedVaultImageEntry>> loadIndex() async {
    if (!await _indexFile.exists()) {
      return const <EncryptedVaultImageEntry>[];
    }

    final String raw = await _indexFile.readAsString();
    if (raw.trim().isEmpty) {
      return const <EncryptedVaultImageEntry>[];
    }

    final Object? decoded = jsonDecode(raw);
    if (decoded is! Map<String, dynamic>) {
      throw const FormatException('Invalid images-index.json root object.');
    }

    final Object? list = decoded['images'];
    if (list is! List<dynamic>) {
      throw const FormatException('Invalid images list in images-index.json.');
    }

    return list
        .map(
          (dynamic item) => EncryptedVaultImageEntry.fromJson(
            item as Map<String, dynamic>,
          ),
        )
        .toList();
  }

  /// Atomically persists the encrypted metadata index with restricted
  /// owner-only file permissions.
  Future<void> saveIndex(List<EncryptedVaultImageEntry> entries) async {
    await _imagesDirectory.create(recursive: true);
    final String json = const JsonEncoder.withIndent('  ').convert(
      <String, dynamic>{
        'formatVersion': 1,
        'images': entries.map((e) => e.toJson()).toList(),
      },
    );

    final File tempFile = File('${_indexFile.path}.tmp');
    await tempFile.writeAsString(json, flush: true);
    await FilePermissions.restrictToOwner(tempFile);
    await _replaceAtomically(tempFile, _indexFile);
    await FilePermissions.restrictToOwner(_indexFile);
  }

  /// Atomically writes encrypted full image bytes for [id].
  Future<void> writeEncryptedImage(String id, Uint8List encryptedBytes) async {
    await _writeEncryptedFile(_imageFile(id), encryptedBytes);
  }

  /// Atomically writes encrypted thumbnail bytes for [id].
  Future<void> writeEncryptedThumbnail(
    String id,
    Uint8List encryptedBytes,
  ) async {
    await _writeEncryptedFile(_thumbnailFile(id), encryptedBytes);
  }

  /// Reads encrypted full image bytes for [id], or `null` if absent.
  Future<Uint8List?> readEncryptedImage(String id) async {
    final File file = _imageFile(id);
    if (!await file.exists()) {
      return null;
    }
    return file.readAsBytes();
  }

  /// Reads encrypted thumbnail bytes for [id], or `null` if absent.
  Future<Uint8List?> readEncryptedThumbnail(String id) async {
    final File file = _thumbnailFile(id);
    if (!await file.exists()) {
      return null;
    }
    return file.readAsBytes();
  }

  /// Deletes the encrypted image and thumbnail binaries for [id].
  Future<void> deleteImageBlobs(String id) async {
    final File imgFile = _imageFile(id);
    if (await imgFile.exists()) {
      await imgFile.delete();
    }
    final File thumbFile = _thumbnailFile(id);
    if (await thumbFile.exists()) {
      await thumbFile.delete();
    }
  }

  /// Deletes the entire images directory if it exists.
  Future<void> deleteAll() async {
    if (await _imagesDirectory.exists()) {
      await _imagesDirectory.delete(recursive: true);
    }
  }

  /// Exports all encrypted image index and blob files without decrypting them.
  Future<RawEncryptedImageFiles> exportRawEncryptedFiles() async {
    if (!await _indexFile.exists()) {
      return const RawEncryptedImageFiles(
        indexJson: null,
        encryptedBlobs: <String, String>{},
      );
    }

    final String indexJson = await _indexFile.readAsString();
    final List<EncryptedVaultImageEntry> entries = await loadIndex();
    final Map<String, String> blobs = <String, String>{};

    for (final EncryptedVaultImageEntry entry in entries) {
      final Uint8List? imgBytes = await readEncryptedImage(entry.id);
      if (imgBytes != null) {
        blobs['${entry.id}.img.enc'] = base64Encode(imgBytes);
      }
      final Uint8List? thumbBytes = await readEncryptedThumbnail(entry.id);
      if (thumbBytes != null) {
        blobs['${entry.id}.thumb.enc'] = base64Encode(thumbBytes);
      }
    }

    return RawEncryptedImageFiles(
      indexJson: indexJson,
      encryptedBlobs: blobs,
    );
  }

  /// Restores encrypted image index and blob files directly from a backup.
  Future<void> importRawEncryptedFiles(RawEncryptedImageFiles files) async {
    if (files.indexJson == null || files.indexJson!.trim().isEmpty) {
      return;
    }

    await _imagesDirectory.create(recursive: true);
    await _indexFile.writeAsString(files.indexJson!, flush: true);
    await FilePermissions.restrictToOwner(_indexFile);

    for (final MapEntry<String, String> blob in files.encryptedBlobs.entries) {
      final String name = blob.key;
      if (!RegExp(r'^[a-zA-Z0-9_\-]+\.(img|thumb)\.enc$').hasMatch(name)) {
        throw const FormatException('Invalid encrypted image blob name.');
      }
      final File target = File(
        '${_imagesDirectory.path}${Platform.pathSeparator}$name',
      );
      final Uint8List bytes = Uint8List.fromList(base64Decode(blob.value));
      await target.writeAsBytes(bytes, flush: true);
      await FilePermissions.restrictToOwner(target);
    }
  }

  File _imageFile(String id) => File(
        '${_imagesDirectory.path}${Platform.pathSeparator}$id.img.enc',
      );

  File _thumbnailFile(String id) => File(
        '${_imagesDirectory.path}${Platform.pathSeparator}$id.thumb.enc',
      );

  Future<void> _writeEncryptedFile(File target, Uint8List bytes) async {
    await _imagesDirectory.create(recursive: true);
    final File tempFile = File('${target.path}.tmp');
    await tempFile.writeAsBytes(bytes, flush: true);
    await FilePermissions.restrictToOwner(tempFile);
    await _replaceAtomically(tempFile, target);
    await FilePermissions.restrictToOwner(target);
  }

  Future<void> _replaceAtomically(File tempFile, File targetFile) async {
    try {
      await tempFile.rename(targetFile.path);
    } on FileSystemException {
      if (await targetFile.exists()) {
        await targetFile.delete();
      }
      await tempFile.rename(targetFile.path);
    }
  }
}
