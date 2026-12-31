import 'package:password_manager/domain/entities/vault_image.dart';
import 'package:password_manager/domain/repositories/vault_image_repository.dart';

/// Use case for updating an encrypted vault image's title or notes.
class UpdateVaultImage {
  /// Creates an [UpdateVaultImage] use case.
  const UpdateVaultImage({required VaultImageRepository repository})
      : _repository = repository;

  final VaultImageRepository _repository;

  /// Persists [updated] metadata in encrypted storage.
  Future<void> execute(VaultImage updated) =>
      _repository.updateMetadata(updated);
}
