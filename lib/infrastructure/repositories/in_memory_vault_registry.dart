import 'package:password_manager/domain/entities/vault_profile.dart';
import 'package:password_manager/domain/repositories/vault_registry.dart';

/// In-memory implementation of [VaultRegistry] for unit and widget tests.
class InMemoryVaultRegistry implements VaultRegistry {
  final List<VaultProfile> _profiles = [];

  @override
  Future<List<VaultProfile>> findAll() async {
    return List<VaultProfile>.unmodifiable(_profiles);
  }

  @override
  Future<VaultProfile?> findById(String id) async {
    for (final VaultProfile profile in _profiles) {
      if (profile.id == id) {
        return profile;
      }
    }
    return null;
  }

  @override
  Future<void> save(VaultProfile profile) async {
    final int index = _profiles.indexWhere((item) => item.id == profile.id);
    if (index == -1) {
      _profiles.add(profile);
    } else {
      _profiles[index] = profile;
    }
  }

  @override
  Future<void> deleteById(String id) async {
    _profiles.removeWhere((item) => item.id == id);
  }
}
