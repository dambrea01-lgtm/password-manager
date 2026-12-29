import 'package:password_manager/application/services/authentication_throttler.dart';
import 'package:password_manager/application/services/master_password_service.dart';
import 'package:password_manager/application/services/vault_service.dart';
import 'package:password_manager/application/services/vault_session.dart';
import 'package:password_manager/application/use_cases/create_credential.dart';
import 'package:password_manager/application/use_cases/delete_credential.dart';
import 'package:password_manager/application/use_cases/find_all_credentials.dart';
import 'package:password_manager/application/use_cases/find_credential_by_id.dart';
import 'package:password_manager/application/use_cases/update_credential.dart';

/// Container holding the application's shared dependencies.
///
/// Centralizes the services and use cases required by the presentation
/// layer and ensures that the same [VaultSession] instance is shared
/// across the application.
class ApplicationDependencies {
  /// Creates an [ApplicationDependencies] container.
  ApplicationDependencies({
    required this.vaultService,
    required this.vaultSession,
    required this.masterPasswordService,
    required this.createCredential,
    required this.deleteCredential,
    required this.findAllCredentials,
    required this.findCredentialById,
    required this.updateCredential,
    AuthenticationThrottler? authenticationThrottler,
  }) : authenticationThrottler =
            authenticationThrottler ?? AuthenticationThrottler();

  /// Service responsible for vault creation, unlocking, and deletion.
  final VaultService vaultService;

  /// Shared session containing the unlocked master encryption key.
  final VaultSession vaultSession;

  /// Service responsible for generating and validating master passwords.
  final MasterPasswordService masterPasswordService;

  /// Use case for creating credentials.
  final CreateCredential createCredential;

  /// Use case for deleting credentials.
  final DeleteCredential deleteCredential;

  /// Use case for retrieving all stored credentials.
  final FindAllCredentials findAllCredentials;

  /// Use case for retrieving a single credential by ID.
  final FindCredentialById findCredentialById;

  /// Use case for updating an existing credential.
  final UpdateCredential updateCredential;

  /// Shared throttler enforcing progressive cooldowns on failed master password attempts.
  final AuthenticationThrottler authenticationThrottler;
}
