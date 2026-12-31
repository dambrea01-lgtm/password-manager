/// Curated collection of Felink cybersecurity kitten avatars assignable to
/// user vaults during creation or editing.
enum VaultAvatar {
  /// Classic Felink orange tabby guarding a royal-blue padlock shield.
  shield('shield', 'avatar.shield'),

  /// Joyful winking kitten holding a shiny golden cryptographic key.
  key('key', 'avatar.key'),

  /// Cool cybersecurity kitten wearing sleek tech-blue sunglasses.
  cyber('cyber', 'avatar.cyber'),

  /// Playful superhero kitten wearing a blue cyber mask and cape.
  hero('hero', 'avatar.hero'),

  /// Curious detective kitten inspecting secrets with a cyan magnifying glass.
  detective('detective', 'avatar.detective'),

  /// Tech-savvy kitten peeking cheerfully behind a glowing blue laptop.
  hacker('hacker', 'avatar.hacker'),

  /// Proud vault king kitten wearing a golden crown with a sapphire emblem.
  king('king', 'avatar.king'),

  /// Calm smiling kitten resting on a secure cloud padlock cushion.
  cloud('cloud', 'avatar.cloud');

  const VaultAvatar(this.id, this.labelKey);

  /// Stable serialized identifier persisted in `vaults-index.json`.
  final String id;

  /// Localization key for the avatar's friendly display name.
  final String labelKey;

  /// Resolves a [VaultAvatar] from a stored [id], defaulting cleanly to
  /// [VaultAvatar.shield] for legacy vault profiles without an avatar field.
  static VaultAvatar fromId(String? id) {
    if (id == null || id.trim().isEmpty) {
      return VaultAvatar.shield;
    }
    final String normalized = id.trim().toLowerCase();
    for (final VaultAvatar avatar in VaultAvatar.values) {
      if (avatar.id == normalized) {
        return avatar;
      }
    }
    return VaultAvatar.shield;
  }
}
