import 'package:uuid/uuid.dart';

/// Represents an encrypted private image stored inside a Felink vault.
///
/// Metadata fields (including [title], [originalFileName], and [notes]) are
/// encrypted on disk alongside the image binary payload using the vault's
/// master encryption key.
class VaultImage {
  static const Uuid _uuid = Uuid();

  /// Maximum allowed length for a vault image title.
  static const int maxTitleLength = 100;

  /// Creates a new [VaultImage] with an automatically generated UUID v4.
  VaultImage({
    required String title,
    required String originalFileName,
    required String mimeType,
    required int width,
    required int height,
    required int byteSize,
    String? notes,
    bool hasHiddenMessage = false,
  }) : this.restore(
          id: _uuid.v4(),
          title: title,
          originalFileName: originalFileName,
          mimeType: mimeType,
          width: width,
          height: height,
          byteSize: byteSize,
          notes: notes,
          hasHiddenMessage: hasHiddenMessage,
          createdAt: DateTime.now(),
        );

  /// Reconstructs an existing [VaultImage] from persisted encrypted storage.
  VaultImage.restore({
    required String id,
    required String title,
    required String originalFileName,
    required String mimeType,
    required int width,
    required int height,
    required int byteSize,
    String? notes,
    this.hasHiddenMessage = false,
    required this.createdAt,
  })  : id = _validateRequired(id, 'Image ID'),
        title = _validateTitle(title),
        originalFileName = _validateRequired(
          originalFileName,
          'Original file name',
        ),
        mimeType = _validateRequired(mimeType, 'MIME type'),
        width = _validatePositive(width, 'Image width'),
        height = _validatePositive(height, 'Image height'),
        byteSize = _validatePositive(byteSize, 'Image byte size'),
        notes = _normalizeOptional(notes);

  /// Unique identifier (UUID v4) for this encrypted image.
  final String id;

  /// User-defined display title for the image.
  final String title;

  /// Original file name when imported or created.
  final String originalFileName;

  /// MIME type of the decrypted image payload (e.g. `image/png`, `image/jpeg`).
  final String mimeType;

  /// Image width in pixels.
  final int width;

  /// Image height in pixels.
  final int height;

  /// Size of the decrypted image binary in bytes.
  final int byteSize;

  /// Optional private description or notes.
  final String? notes;

  /// Whether this image was saved with an embedded steganographic message.
  final bool hasHiddenMessage;

  /// Timestamp when the image was added to the vault.
  final DateTime createdAt;

  /// Returns a copy of this image metadata with updated fields.
  VaultImage copyWith({
    String? title,
    String? notes,
    bool clearNotes = false,
    bool? hasHiddenMessage,
  }) {
    return VaultImage.restore(
      id: id,
      title: title ?? this.title,
      originalFileName: originalFileName,
      mimeType: mimeType,
      width: width,
      height: height,
      byteSize: byteSize,
      notes: clearNotes ? null : (notes ?? this.notes),
      hasHiddenMessage: hasHiddenMessage ?? this.hasHiddenMessage,
      createdAt: createdAt,
    );
  }

  static String _validateRequired(String value, String fieldName) {
    final String trimmed = value.trim();
    if (trimmed.isEmpty) {
      throw ArgumentError('$fieldName must not be blank.');
    }
    return trimmed;
  }

  static String _validateTitle(String value) {
    final String trimmed = _validateRequired(value, 'Image title');
    if (trimmed.length > maxTitleLength) {
      throw ArgumentError(
        'Image title must be at most $maxTitleLength characters.',
      );
    }
    return trimmed;
  }

  static int _validatePositive(int value, String fieldName) {
    if (value <= 0) {
      throw ArgumentError('$fieldName must be greater than zero.');
    }
    return value;
  }

  static String? _normalizeOptional(String? value) {
    if (value == null) {
      return null;
    }
    final String trimmed = value.trim();
    return trimmed.isEmpty ? null : trimmed;
  }

  @override
  bool operator ==(Object other) {
    if (identical(this, other)) {
      return true;
    }
    return other is VaultImage &&
        other.id == id &&
        other.title == title &&
        other.originalFileName == originalFileName &&
        other.mimeType == mimeType &&
        other.width == width &&
        other.height == height &&
        other.byteSize == byteSize &&
        other.notes == notes &&
        other.hasHiddenMessage == hasHiddenMessage &&
        other.createdAt == createdAt;
  }

  @override
  int get hashCode => Object.hash(
        id,
        title,
        originalFileName,
        mimeType,
        width,
        height,
        byteSize,
        notes,
        hasHiddenMessage,
        createdAt,
      );
}
