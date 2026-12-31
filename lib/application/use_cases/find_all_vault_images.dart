import 'package:password_manager/domain/entities/vault_image.dart';
import 'package:password_manager/domain/repositories/vault_image_repository.dart';

/// Use case for retrieving all private image metadata entries in a vault.
class FindAllVaultImages {
  /// Creates a [FindAllVaultImages] use case.
  const FindAllVaultImages({required VaultImageRepository repository})
      : _repository = repository;

  final VaultImageRepository _repository;

  /// Returns all decrypted [VaultImage] metadata entries.
  Future<List<VaultImage>> execute() => _repository.findAll();
}
