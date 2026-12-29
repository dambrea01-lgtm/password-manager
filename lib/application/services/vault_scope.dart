import 'package:password_manager/application/services/vault_service.dart';
import 'package:password_manager/application/services/vault_session.dart';
import 'package:password_manager/application/use_cases/create_credential.dart';
import 'package:password_manager/application/use_cases/delete_credential.dart';
import 'package:password_manager/application/use_cases/find_all_credentials.dart';
import 'package:password_manager/application/use_cases/find_credential_by_id.dart';
import 'package:password_manager/application/use_cases/update_credential.dart';

/// Isolated set of services and use cases scoped to a single named vault.
///
/// Each vault gets its own [VaultSession], storage files, and credential
/// repository so multiple vaults never share cryptographic keys or data.
class VaultScope {
  /// Creates a [VaultScope].
  const VaultScope({
    required this.vaultService,
    required this.vaultSession,
    required this.createCredential,
    required this.deleteCredential,
    required this.findAllCredentials,
    required this.findCredentialById,
    required this.updateCredential,
    required this.rotateMasterPassword,
    required this.cleanupStorage,
    this.exportRawEncryptedFiles,
    this.importRawEncryptedFiles,
  });

  /// Service managing this vault's lifecycle and authentication.
  final VaultService vaultService;

  /// Active session holding this vault's master encryption key while unlocked.
  final VaultSession vaultSession;

  /// Use case for creating credentials inside this vault.
  final CreateCredential createCredential;

  /// Use case for deleting credentials inside this vault.
  final DeleteCredential deleteCredential;

  /// Use case for listing all credentials inside this vault.
  final FindAllCredentials findAllCredentials;

  /// Use case for finding a single credential inside this vault.
  final FindCredentialById findCredentialById;

  /// Use case for updating credentials inside this vault.
  final UpdateCredential updateCredential;

  /// Rotates this vault's master password, re-encrypting all stored credentials
  /// with a freshly generated salt, verifier, and encryption key.
  final Future<void> Function(
    String currentMasterPassword,
    String newMasterPassword,
  ) rotateMasterPassword;

  /// Deletes all storage files and directories belonging to this vault
  /// without requiring authentication (used during cleanup or confirmed
  /// force-deletion when the master password was forgotten).
  final Future<void> Function() cleanupStorage;

  /// Reads raw encrypted `vault.json` and `vault-metadata.json` payloads
  /// without decrypting any credential data.
  final Future<({String vaultJson, String metadataJson})> Function()?
      exportRawEncryptedFiles;

  /// Writes validated raw encrypted `vault.json` and `vault-metadata.json`
  /// payloads directly into this vault's isolated storage.
  final Future<void> Function({
    required String vaultJson,
    required String metadataJson,
  })? importRawEncryptedFiles;
}
