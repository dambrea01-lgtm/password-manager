import 'dart:convert';
import 'dart:io';

import 'package:password_manager/domain/entities/vault_profile.dart';
import 'package:password_manager/domain/repositories/vault_registry.dart';
import 'package:password_manager/infrastructure/persistence/file_permissions.dart';

/// File-based implementation of [VaultRegistry].
///
/// Persists the list of registered [VaultProfile] entries in a JSON index file
/// (`vaults-index.json`) using temporary-file-and-rename atomic replacement
/// and owner-only POSIX file permissions.
class VaultRegistryFileStorage implements VaultRegistry {
  /// Creates a [VaultRegistryFileStorage] targeting [filePath].
  VaultRegistryFileStorage({required this.filePath});

  /// Location of the vaults index JSON file.
  final File filePath;

  static int _temporaryFileCounter = 0;

  /// Checks whether the vaults index file currently exists.
  Future<bool> exists() async => filePath.exists();

  @override
  Future<List<VaultProfile>> findAll() async {
    final FileSystemEntityType entityType =
        await FileSystemEntity.type(filePath.path);

    if (entityType == FileSystemEntityType.notFound) {
      return const [];
    }

    final String jsonText = await filePath.readAsString();

    try {
      final dynamic decoded = jsonDecode(jsonText);
      if (decoded is! Map<String, dynamic>) {
        throw const FormatException('Vault registry JSON must be an object.');
      }

      final dynamic rawVaults = decoded['vaults'];
      if (rawVaults is! List) {
        throw const FormatException('Vault registry must contain a vaults list.');
      }

      final List<VaultProfile> profiles = [];
      for (final dynamic item in rawVaults) {
        if (item is! Map<String, dynamic>) {
          throw const FormatException('Invalid vault profile entry.');
        }

        final dynamic id = item['id'];
        final dynamic name = item['name'];
        final dynamic createdAt = item['createdAt'];
        final dynamic avatarId = item['avatarId'];

        if (id is! String || name is! String || createdAt is! String) {
          throw const FormatException('Invalid vault profile fields.');
        }

        profiles.add(
          VaultProfile.restore(
            id: id,
            name: name,
            avatarId: avatarId is String ? avatarId : null,
            createdAt: DateTime.parse(createdAt),
          ),
        );
      }

      return List<VaultProfile>.unmodifiable(profiles);
    } on FormatException {
      rethrow;
    } catch (error) {
      throw FormatException('Failed to parse vault registry JSON: $error');
    }
  }

  @override
  Future<VaultProfile?> findById(String id) async {
    final List<VaultProfile> profiles = await findAll();
    for (final VaultProfile profile in profiles) {
      if (profile.id == id) {
        return profile;
      }
    }
    return null;
  }

  @override
  Future<void> save(VaultProfile profile) async {
    final List<VaultProfile> current = List<VaultProfile>.from(await findAll());
    final int existingIndex = current.indexWhere((item) => item.id == profile.id);

    if (existingIndex == -1) {
      current.add(profile);
    } else {
      current[existingIndex] = profile;
    }

    await _writeProfiles(current);
  }

  @override
  Future<void> deleteById(String id) async {
    final List<VaultProfile> current = await findAll();
    final List<VaultProfile> remaining =
        current.where((item) => item.id != id).toList();

    if (remaining.length == current.length) {
      return;
    }

    await _writeProfiles(remaining);
  }

  Future<void> _writeProfiles(List<VaultProfile> profiles) async {
    final String jsonText = jsonEncode({
      'vaults': profiles
          .map(
            (profile) => {
              'id': profile.id,
              'name': profile.name,
              'avatarId': profile.avatarId,
              'createdAt': profile.createdAt.toUtc().toIso8601String(),
            },
          )
          .toList(),
    });

    final Directory parentDirectory = filePath.absolute.parent;
    await parentDirectory.create(recursive: true);

    final int suffix = ++_temporaryFileCounter;
    final File temporaryFile = await File(
      '${parentDirectory.path}${Platform.pathSeparator}'
      'vaults-index-${DateTime.now().microsecondsSinceEpoch}-$suffix.tmp',
    ).create();

    try {
      await FilePermissions.restrictToOwner(temporaryFile);
      await temporaryFile.writeAsString(
        jsonText,
        mode: FileMode.write,
        flush: true,
      );
      await temporaryFile.rename(filePath.path);
      await FilePermissions.restrictToOwner(filePath);
    } finally {
      if (await temporaryFile.exists()) {
        await temporaryFile.delete();
      }
    }
  }
}
