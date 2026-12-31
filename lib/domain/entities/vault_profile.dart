import 'package:password_manager/domain/entities/vault_avatar.dart';
import 'package:uuid/uuid.dart';

/// Represents a named password vault profile managed by the application.
///
/// Each [VaultProfile] uniquely identifies an isolated encrypted vault
/// with its own master password, cryptographic salt, password verifier,
/// kitten avatar, and credential/image storage.
class VaultProfile {
  /// Maximum permitted length for a vault name.
  static const int maxNameLength = 60;

  static const Uuid _uuidGenerator = Uuid();

  /// Unique identifier (UUID v4) of the vault.
  final String id;

  /// User-chosen display name of the vault.
  final String name;

  /// Identifier of the chosen Felink kitten avatar (see [VaultAvatar]).
  final String avatarId;

  /// UTC timestamp when the vault profile was created.
  final DateTime createdAt;

  /// Returns the resolved [VaultAvatar] enum for this vault.
  VaultAvatar get avatar => VaultAvatar.fromId(avatarId);

  /// Creates a new [VaultProfile] with a generated UUID and current UTC timestamp.
  ///
  /// Throws [ArgumentError] if [name] is empty, blank, or exceeds [maxNameLength].
  factory VaultProfile({
    required String name,
    String? avatarId,
  }) {
    final String normalizedName = _validateName(name);
    return VaultProfile._(
      id: _uuidGenerator.v4(),
      name: normalizedName,
      avatarId: VaultAvatar.fromId(avatarId).id,
      createdAt: DateTime.now().toUtc(),
    );
  }

  /// Restores an existing [VaultProfile] from persistent storage.
  ///
  /// Preserves the original [id] and [createdAt] timestamp, and defaults
  /// [avatarId] to [VaultAvatar.shield] when reading legacy registry files.
  /// Throws [ArgumentError] if [id] or [name] is invalid.
  factory VaultProfile.restore({
    required String id,
    required String name,
    required DateTime createdAt,
    String? avatarId,
  }) {
    final String normalizedId = _validateId(id);
    final String normalizedName = _validateName(name);
    return VaultProfile._(
      id: normalizedId,
      name: normalizedName,
      avatarId: VaultAvatar.fromId(avatarId).id,
      createdAt: createdAt,
    );
  }

  const VaultProfile._({
    required this.id,
    required this.name,
    required this.avatarId,
    required this.createdAt,
  });

  /// Returns a copy of this profile with an updated [name] and/or [avatarId],
  /// preserving its original [id] and [createdAt].
  VaultProfile copyWith({String? name, String? avatarId}) {
    return VaultProfile.restore(
      id: id,
      name: name ?? this.name,
      avatarId: avatarId ?? this.avatarId,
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
        other.avatarId == avatarId &&
        other.createdAt == createdAt;
  }

  @override
  int get hashCode => Object.hash(id, name, avatarId, createdAt);
}
