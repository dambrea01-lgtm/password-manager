import 'package:password_manager/application/services/authentication_throttler.dart';
import 'package:password_manager/application/services/master_password_service.dart';
import 'package:password_manager/application/services/vault_manager_service.dart';
import 'package:password_manager/application/services/vault_service.dart';
import 'package:password_manager/application/services/vault_session.dart';
import 'package:password_manager/application/use_cases/create_credential.dart';
import 'package:password_manager/application/use_cases/delete_credential.dart';
import 'package:password_manager/application/use_cases/find_all_credentials.dart';
import 'package:password_manager/application/use_cases/find_credential_by_id.dart';
import 'package:password_manager/application/use_cases/update_credential.dart';
import 'package:password_manager/infrastructure/security/encrypted_file_codec.dart';
import 'package:password_manager/infrastructure/security/pixel_steganography_service.dart';

/// Container holding the application's shared dependencies.
///
/// Centralizes the services and use cases required by the presentation
/// layer, including multi-vault management via [vaultManagerService].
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
    required this.vaultManagerService,
    AuthenticationThrottler? authenticationThrottler,
    PixelSteganographyService? steganographyService,
    FelinkEncryptedFileCodec? encryptedFileCodec,
  })  : authenticationThrottler =
            authenticationThrottler ?? AuthenticationThrottler(),
        steganographyService =
            steganographyService ?? PixelSteganographyService(),
        encryptedFileCodec =
            encryptedFileCodec ?? FelinkEncryptedFileCodec();

  /// Service responsible for single-vault operations (retained for compatibility).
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

  /// Service managing multiple named, cryptographically isolated vaults.
  final VaultManagerService vaultManagerService;

  /// Shared throttler enforcing progressive cooldowns on failed master password attempts.
  final AuthenticationThrottler authenticationThrottler;

  /// Service embedding and extracting hidden messages in PNG image pixels.
  final PixelSteganographyService steganographyService;

  /// Codec encrypting and decrypting portable `.flkimg` and `.flkmsg` files.
  final FelinkEncryptedFileCodec encryptedFileCodec;
}
