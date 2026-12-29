import 'package:uuid/uuid.dart';

/// Represents a named password vault profile managed by the application.
///
/// Each [VaultProfile] uniquely identifies an isolated encrypted vault
/// with its own master password, cryptographic salt, password verifier,
/// and credential storage.
class VaultProfile {
  /// Maximum permitted length for a vault name.
  static const int maxNameLength = 60;

  static const Uuid _uuidGenerator = Uuid();

  /// Unique identifier (UUID v4) of the vault.
  final String id;

  /// User-chosen display name of the vault.
  final String name;

  /// UTC timestamp when the vault profile was created.
  final DateTime createdAt;

  /// Creates a new [VaultProfile] with a generated UUID and current UTC timestamp.
  ///
  /// Throws [ArgumentError] if [name] is empty, blank, or exceeds [maxNameLength].
  factory VaultProfile({required String name}) {
    final String normalizedName = _validateName(name);
    return VaultProfile._(
      id: _uuidGenerator.v4(),
      name: normalizedName,
      createdAt: DateTime.now().toUtc(),
    );
  }

  /// Restores an existing [VaultProfile] from persistent storage.
  ///
  /// Preserves the original [id] and [createdAt] timestamp.
  /// Throws [ArgumentError] if [id] or [name] is invalid.
  factory VaultProfile.restore({
    required String id,
    required String name,
    required DateTime createdAt,
  }) {
    final String normalizedId = _validateId(id);
    final String normalizedName = _validateName(name);
    return VaultProfile._(
      id: normalizedId,
      name: normalizedName,
      createdAt: createdAt,
    );
  }

  const VaultProfile._({
    required this.id,
    required this.name,
    required this.createdAt,
  });

  /// Returns a copy of this profile with an updated [name], preserving
  /// its original [id] and [createdAt].
  VaultProfile copyWith({String? name}) {
    return VaultProfile.restore(
      id: id,
      name: name ?? this.name,
      createdAt: createdAt,
    );
  }

  static String _validateId(String id) {
    final String trimmed = id.trim();
    if (trimmed.isEmpty) {
      throw ArgumentError('Vault ID cannot be empty.');
    }
    return trimmed;
  }

  static String _validateName(String name) {
    final String trimmed = name.trim();
    if (trimmed.isEmpty) {
      throw ArgumentError('Vault name cannot be empty.');
    }
    if (trimmed.length > maxNameLength) {
      throw ArgumentError(
        'Vault name must not exceed $maxNameLength characters.',
      );
    }
    return trimmed;
  }

  @override
  bool operator ==(Object other) {
    if (identical(this, other)) {
      return true;
    }
    return other is VaultProfile &&
        other.id == id &&
        other.name == name &&
        other.createdAt == createdAt;
  }

  @override
  int get hashCode => Object.hash(id, name, createdAt);
}
