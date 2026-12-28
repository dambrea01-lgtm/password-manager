import 'dart:typed_data';

import 'package:password_manager/application/ports/master_key_derivation.dart';
import 'package:password_manager/application/ports/master_password_validation.dart';
import 'package:password_manager/application/ports/password_verification.dart';
import 'package:password_manager/application/ports/password_verifier_generator.dart';
import 'package:password_manager/application/ports/salt_generator.dart';
import 'package:password_manager/application/ports/vault_metadata_storage.dart';
import 'package:password_manager/application/ports/vault_storage.dart';
import 'package:password_manager/application/services/vault_session.dart';
import 'package:password_manager/domain/entities/vault_metadata.dart';

/// Manages vault creation, authentication, unlocking and deletion.
///
/// The service coordinates the application ports responsible for
/// vault storage, metadata persistence and password verification.
/// Cryptographic operations are delegated to their respective
/// dependencies.
class VaultService {
  /// Creates a vault service with its required dependencies.
  ///
  /// Authentication dependencies are optional so that basic vault
  /// operations can be used independently of password authentication.
  VaultService({
    required VaultStorage vaultStorage,
    required SaltGenerator saltGenerator,
    required VaultMetadataStorage vaultMetadataStorage,
    required PasswordVerifierGenerator passwordVerifierGenerator,
    MasterKeyDerivation? masterKeyDerivation,
    PasswordVerification? passwordVerification,
    MasterPasswordValidation? masterPasswordValidation,
    VaultSession? vaultSession,
  })  : _vaultStorage = vaultStorage,
        _saltGenerator = saltGenerator,
        _vaultMetadataStorage = vaultMetadataStorage,
        _passwordVerifierGenerator = passwordVerifierGenerator,
        _masterKeyDerivation = masterKeyDerivation,
        _passwordVerification = passwordVerification,
        _masterPasswordValidation = masterPasswordValidation,
        _vaultSession = vaultSession;

  final VaultStorage _vaultStorage;
  final SaltGenerator _saltGenerator;
  final VaultMetadataStorage _vaultMetadataStorage;
  final PasswordVerifierGenerator _passwordVerifierGenerator;

  final MasterKeyDerivation? _masterKeyDerivation;
  final PasswordVerification? _passwordVerification;
  final MasterPasswordValidation? _masterPasswordValidation;
  final VaultSession? _vaultSession;

  static const int _saltLength = 16;
  static const int _verifierLength = 32;

  /// Checks whether both the vault and its metadata exist.
  ///
  /// Returns `true` only when both storage components are present.
  Future<bool> vaultExists() async {
    final vaultExists = await _vaultStorage.exists();
    final metadataExists = await _vaultMetadataStorage.exists();

    return vaultExists && metadataExists;
  }

  /// Creates an empty vault without password authentication metadata.
  ///
  /// Throws [StateError] if a vault or its metadata already exists,
  /// or if the generated salt has an invalid length.
  ///
  /// Storage errors are propagated to the caller.
  Future<void> createVault() async {
    await _ensureVaultDoesNotExist();

    final salt = _saltGenerator.generateSalt();

    try {
      _validateSalt(salt);

      await _vaultStorage.createEmptyVault(salt);
    } finally {
      salt.fillRange(0, salt.length, 0);
    }
  }

  /// Creates a vault protected by a master password.
  ///
  /// The password is validated before generating cryptographic
  /// material. Metadata is persisted before creating the vault.
  ///
  /// If vault creation fails, the saved metadata is removed.
  /// If both creation and rollback fail, [VaultCreationException]
  /// preserves both errors.
  Future<void> createPasswordProtectedVault(
      String masterPassword,
      ) async {
    _requireMasterPasswordValidation().validate(masterPassword);

    await _ensureVaultDoesNotExist();

    final salt = _saltGenerator.generateSalt();
    Uint8List? verifier;

    try {
      _validateSalt(salt);

      verifier = await _passwordVerifierGenerator.generateVerifier(
        masterPassword,
        Uint8List.fromList(salt),
      );

      _validateVerifier(verifier);

      final metadata = VaultMetadata(
        salt: salt,
        passwordVerifier: verifier,
      );

      await _vaultMetadataStorage.save(metadata);

      try {
        await _vaultStorage.createEmptyVault(salt);
      } catch (creationError, creationStackTrace) {
        try {
          await _vaultMetadataStorage.delete();
        } catch (rollbackError) {
          throw VaultCreationException(
            creationError: creationError,
            rollbackError: rollbackError,
          );
        }

        Error.throwWithStackTrace(
          creationError,
          creationStackTrace,
        );
      }
    } finally {
      salt.fillRange(0, salt.length, 0);

      verifier?.fillRange(0, verifier.length, 0);
    }
  }

  /// Returns the validation errors associated with a master password.
  ///
  /// Throws [StateError] if password validation was not configured.
  List<String> getMasterPasswordValidationErrors(
      String masterPassword,
      ) {
    return _requireMasterPasswordValidation()
        .getValidationErrors(masterPassword);
  }

  /// Authenticates the master password and unlocks the vault.
  ///
  /// Password verification is performed before deriving the master
  /// encryption key.
  ///
  /// Returns the unlocked vault session.
  ///
  /// Throws [ArgumentError] if the password is empty or contains
  /// only whitespace.
  ///
  /// Throws [StateError] if authentication dependencies are missing,
  /// the vault does not exist, metadata is unavailable or the password
  /// is incorrect.
  Future<VaultSession> unlockVault(String masterPassword) async {
    if (masterPassword.isEmpty || masterPassword.trim().isEmpty) {
      throw ArgumentError(
        'Master password cannot be empty or contain only whitespace.',
      );
    }

    _ensureAuthenticationDependenciesAvailable();

    final derivation = _masterKeyDerivation!;
    final verification = _passwordVerification!;

    if (!await _vaultStorage.exists()) {
      throw StateError('Vault does not exist.');
    }

    final metadata = await _vaultMetadataStorage.load();

    if (metadata == null) {
      throw StateError('Vault metadata does not exist.');
    }

    final salt = metadata.salt;
    final expectedVerifier = metadata.passwordVerifier;

    try {
      final passwordMatches = await verification.verifyPassword(
        masterPassword,
        salt,
        expectedVerifier,
      );

      if (!passwordMatches) {
        throw StateError('Incorrect master password.');
      }

      final session = _vaultSession ?? VaultSession(derivation);

      await session.unlock(masterPassword, salt);

      return session;
    } finally {
      salt.fillRange(0, salt.length, 0);

      expectedVerifier.fillRange(
        0,
        expectedVerifier.length,
        0,
      );
    }
  }

  /// Authenticates the master password and deletes the vault.
  ///
  /// The vault is deleted before its metadata. The session is locked
  /// regardless of whether deletion succeeds or fails.
  ///
  /// Storage errors are propagated to the caller.
  Future<void> deleteVault(String masterPassword) async {
    final session = await unlockVault(masterPassword);

    try {
      await _vaultStorage.delete();
      await _vaultMetadataStorage.delete();
    } finally {
      session.lock();
    }
  }

  /// Ensures that neither the vault nor its metadata already exists.
  Future<void> _ensureVaultDoesNotExist() async {
    if (await _vaultStorage.exists()) {
      throw StateError('A vault already exists.');
    }

    if (await _vaultMetadataStorage.exists()) {
      throw StateError('Vault metadata already exists.');
    }
  }

  /// Validates the generated salt length.
  void _validateSalt(Uint8List salt) {
    if (salt.length != _saltLength) {
      throw StateError(
        'Generated salt must contain exactly $_saltLength bytes.',
      );
    }
  }

  /// Validates the generated password verifier length.
  void _validateVerifier(Uint8List verifier) {
    if (verifier.length != _verifierLength) {
      throw StateError(
        'Generated password verifier must contain '
            'exactly $_verifierLength bytes.',
      );
    }
  }

  /// Returns the configured master password validator.
  MasterPasswordValidation _requireMasterPasswordValidation() {
    final validation = _masterPasswordValidation;

    if (validation == null) {
      throw StateError(
        'Master password validation is not configured.',
      );
    }

    return validation;
  }

  /// Ensures that all authentication dependencies are available.
  void _ensureAuthenticationDependenciesAvailable() {
    if (_masterKeyDerivation == null) {
      throw StateError(
        'Master key derivation is not configured.',
      );
    }

    if (_passwordVerification == null) {
      throw StateError(
        'Password verification is not configured.',
      );
    }
  }
}

/// Represents a vault creation failure where metadata rollback also failed.
///
/// Both errors are retained so that the caller can inspect the original
/// creation failure and the subsequent rollback failure.
class VaultCreationException implements Exception {
  /// Creates an exception containing both failure causes.
  VaultCreationException({
    required this.creationError,
    required this.rollbackError,
  });

  /// The error raised while creating the vault.
  final Object creationError;

  /// The error raised while removing the saved metadata.
  final Object rollbackError;

  @override
  String toString() {
    return 'Vault creation failed: $creationError. '
        'Metadata rollback also failed: $rollbackError.';
  }
}