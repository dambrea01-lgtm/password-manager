import 'dart:convert';
import 'dart:typed_data';

import 'package:cryptography/cryptography.dart';
import 'package:password_manager/application/services/vault_session.dart';
import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/domain/repositories/credential_repository.dart';
import 'package:password_manager/infrastructure/persistence/credential_data.dart';
import 'package:password_manager/infrastructure/persistence/encrypted_credential_data.dart';
import 'package:password_manager/infrastructure/persistence/vault_file.dart';
import 'package:password_manager/infrastructure/persistence/vault_file_storage.dart';
import 'package:password_manager/infrastructure/persistence/vault_json_mapper.dart';
import 'package:password_manager/infrastructure/security/credential_encryptor.dart';

/// Stores credentials encrypted inside the vault file.
///
/// This repository requires an unlocked vault session before accessing
/// credential data. Credential information is serialized to JSON, encoded
/// as UTF-8 and encrypted before being persisted.
class EncryptedCredentialRepository implements CredentialRepository {
  /// Creates an encrypted credential repository.
  EncryptedCredentialRepository({
    required this.vaultFileStorage,
    required this.vaultJsonMapper,
    required this.credentialEncryptor,
    required this.vaultSession,
  });

  final VaultFileStorage vaultFileStorage;
  final VaultJsonMapper vaultJsonMapper;
  final CredentialEncryptor credentialEncryptor;
  final VaultSession vaultSession;

  /// Encrypts and saves a credential in the vault.
  ///
  /// If a credential with the same ID already exists, it is replaced
  /// without changing its position in the list.
  @override
  Future<void> save(Credential credential) async {
    final SecretKey masterKey = vaultSession.getMasterKey();
    final VaultFile vault = await vaultFileStorage.load();

    final CredentialData credentialData =
    CredentialData.fromCredential(credential);

    final String json =
    vaultJsonMapper.credentialDataToJson(credentialData);

    final Uint8List plaintext = Uint8List.fromList(utf8.encode(json));

    try {
      final Uint8List encryptedData =
      await credentialEncryptor.encrypt(plaintext, masterKey);

      final EncryptedCredentialData encryptedCredential =
      EncryptedCredentialData(
        id: credential.id,
        encryptedData: encryptedData,
      );

      final List<EncryptedCredentialData> credentials =
      List<EncryptedCredentialData>.from(vault.credentials);

      final int existingIndex =
      credentials.indexWhere((item) => item.id == credential.id);

      if (existingIndex == -1) {
        credentials.add(encryptedCredential);
      } else {
        credentials[existingIndex] = encryptedCredential;

        for (int i = credentials.length - 1; i > existingIndex; i--) {
          if (credentials[i].id == credential.id) {
            credentials.removeAt(i);
          }
        }
      }

      await vaultFileStorage.save(
        VaultFile(
          formatVersion: vault.formatVersion,
          salt: vault.salt,
          credentials: credentials,
        ),
      );
    } finally {
      plaintext.fillRange(0, plaintext.length, 0);
    }
  }

  /// Retrieves and decrypts all credentials in their stored order.
  ///
  /// The returned list is unmodifiable.
  @override
  Future<List<Credential>> findAll() async {
    _ensureVaultIsUnlocked();

    final SecretKey masterKey = vaultSession.getMasterKey();
    final VaultFile vault = await vaultFileStorage.load();

    final List<Credential> credentials = [];

    for (final EncryptedCredentialData encryptedCredential
    in vault.credentials) {
      final Uint8List plaintext = await _decryptCredential(
        encryptedCredential.encryptedData,
        masterKey,
      );

      try {
        final String json = utf8.decode(plaintext);

        final CredentialData credentialData =
        vaultJsonMapper.credentialDataFromJson(json);

        if (credentialData.id != encryptedCredential.id) {
          throw StateError(
            'Credential ID does not match encrypted entry ID.',
          );
        }

        credentials.add(credentialData.toCredential());
      } finally {
        plaintext.fillRange(0, plaintext.length, 0);
      }
    }

    return List<Credential>.unmodifiable(credentials);
  }

  /// Finds and decrypts a credential by its ID.
  ///
  /// Returns null if no matching credential exists.
  /// Only the matching credential is decrypted.
  @override
  Future<Credential?> findById(String id) async {
    _ensureVaultIsUnlocked();

    final SecretKey masterKey = vaultSession.getMasterKey();
    final VaultFile vault = await vaultFileStorage.load();

    for (final EncryptedCredentialData encryptedCredential
    in vault.credentials) {
      if (encryptedCredential.id != id) {
        continue;
      }

      final Uint8List plaintext = await _decryptCredential(
        encryptedCredential.encryptedData,
        masterKey,
      );

      try {
        final String json = utf8.decode(plaintext);

        final CredentialData credentialData =
        vaultJsonMapper.credentialDataFromJson(json);

        if (credentialData.id != encryptedCredential.id) {
          throw StateError(
            'Credential ID does not match encrypted entry ID.',
          );
        }

        return credentialData.toCredential();
      } finally {
        plaintext.fillRange(0, plaintext.length, 0);
      }
    }

    return null;
  }

  /// Deletes all entries matching the specified credential ID.
  ///
  /// The vault is not rewritten if no matching entry exists.
  @override
  Future<void> deleteById(String id) async {
    _ensureVaultIsUnlocked();

    // Accessing the master key also verifies that the session is usable.
    vaultSession.getMasterKey();

    final VaultFile vault = await vaultFileStorage.load();

    final List<EncryptedCredentialData> remainingCredentials =
    vault.credentials
        .where((credential) => credential.id != id)
        .toList();

    if (remainingCredentials.length == vault.credentials.length) {
      return;
    }

    await vaultFileStorage.save(
      VaultFile(
        formatVersion: vault.formatVersion,
        salt: vault.salt,
        credentials: remainingCredentials,
      ),
    );
  }

  /// Checks that the vault session is unlocked.
  void _ensureVaultIsUnlocked() {
    if (!vaultSession.isUnlocked) {
      throw StateError('Vault is locked.');
    }
  }

  /// Decrypts credential data and wraps cryptographic failures.
  Future<Uint8List> _decryptCredential(
      Uint8List encryptedData,
      SecretKey masterKey,
      ) async {
    try {
      return await credentialEncryptor.decrypt(encryptedData, masterKey);
    } catch (error) {
      throw StateError('Unable to decrypt credential data: $error');
    }
  }
}