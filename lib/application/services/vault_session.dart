import 'dart:typed_data';

import 'package:cryptography/cryptography.dart';
import 'package:password_manager/application/ports/master_key_derivation.dart';

/// Represents an active or locked vault session.
///
/// A vault session manages the master encryption key while the vault
/// is unlocked. It provides controlled access to the key and allows
/// the session to be locked when access is no longer required.
///
/// Locking a session removes the application's reference to the
/// master key. However, this does not guarantee that the key material
/// has been physically erased from memory.
class VaultSession {
  /// Creates a new locked vault session.
  ///
  /// The [masterKeyDerivation] dependency is required to derive
  /// the encryption key when unlocking the vault.
  VaultSession(this._masterKeyDerivation);

  final MasterKeyDerivation _masterKeyDerivation;

  SecretKey? _masterKey;
  Uint8List? _vaultSalt;

  /// Indicates whether the vault session is currently unlocked.
  bool get isUnlocked => _masterKey != null;

  /// Unlocks the vault by deriving its master encryption key.
  ///
  /// The supplied [salt] must belong to the vault being unlocked.
  /// Password verification must be performed by the application
  /// service before this method is called.
  ///
  /// The existing key and salt are preserved if derivation fails.
  ///
  /// Throws [ArgumentError] if the password or salt is invalid.
  /// Propagates errors raised by the key derivation dependency.
  Future<void> unlock(
      String masterPassword,
      Uint8List salt,
      ) async {
    final derivedKey = await _masterKeyDerivation.deriveKey(
      masterPassword,
      salt,
    );

    // Wipe any previously cached salt before storing the new defensive copy.
    _wipeSalt();
    _masterKey = derivedKey;
    _vaultSalt = Uint8List.fromList(salt);
  }

  /// Returns the master encryption key if the session is unlocked.
  ///
  /// Throws [StateError] if the session is locked.
  SecretKey getMasterKey() {
    final masterKey = _masterKey;

    if (masterKey == null) {
      throw StateError('Vault is locked.');
    }

    return masterKey;
  }

  /// Returns a defensive copy of the unlocked vault's cryptographic salt.
  ///
  /// Used to bind exported `.flkimg` encrypted image packages directly to the
  /// originating vault's master password derivation parameters.
  ///
  /// Throws [StateError] if the session is locked.
  Uint8List getVaultSalt() {
    final salt = _vaultSalt;

    if (salt == null || _masterKey == null) {
      throw StateError('Vault is locked.');
    }

    return Uint8List.fromList(salt);
  }

  /// Locks the vault session and removes the master key reference.
  ///
  /// Also zeroes out the cached salt buffer. This operation is idempotent.
  /// It does not guarantee physical memory erasure of the key object.
  void lock() {
    _masterKey = null;
    _wipeSalt();
  }

  void _wipeSalt() {
    final salt = _vaultSalt;
    if (salt != null) {
      salt.fillRange(0, salt.length, 0);
      _vaultSalt = null;
    }
  }
}