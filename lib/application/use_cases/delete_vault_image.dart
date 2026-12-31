import 'package:password_manager/domain/repositories/vault_image_repository.dart';

/// Use case for permanently deleting an encrypted image from a vault.
class DeleteVaultImage {
  /// Creates a [DeleteVaultImage] use case.
  const DeleteVaultImage({required VaultImageRepository repository})
      : _repository = repository;

  final VaultImageRepository _repository;

  /// Deletes the image metadata and encrypted binary files for [id].
  Future<void> execute(String id) => _repository.deleteById(id);
}
