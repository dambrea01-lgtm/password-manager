import 'package:password_manager/domain/entities/credential.dart';
import 'package:password_manager/domain/repositories/credential_repository.dart';

/// In-memory implementation of [CredentialRepository].
///
/// Stores credentials in memory while the application is running.
/// Intended for development, testing, and temporary storage rather
/// than permanent persistence.
class InMemoryCredentialRepository implements CredentialRepository {
  final List<Credential> _credentials = [];

  /// Stores a credential in memory.
  ///
  /// If a credential with the same ID already exists, it is replaced
  /// while preserving its original position in the list. Otherwise,
  /// the new credential is appended.
  @override
  Future<void> save(Credential credential) async {
    final int existingIndex = _credentials.indexWhere(
      (item) => item.id == credential.id,
    );

    if (existingIndex != -1) {
      _credentials[existingIndex] = credential;
      return;
    }

    _credentials.add(credential);
  }

  /// Returns an unmodifiable snapshot of all stored credentials
  /// in their insertion order.
  @override
  Future<List<Credential>> findAll() async {
    return List<Credential>.unmodifiable(_credentials);
  }

  /// Finds a credential by its unique identifier.
  ///
  /// Returns `null` if no matching credential exists.
  @override
  Future<Credential?> findById(String id) async {
    for (final Credential credential in _credentials) {
      if (credential.id == id) {
        return credential;
      }
    }

    return null;
  }

  /// Deletes all credentials matching the specified identifier.
  ///
  /// Does nothing if no matching credential exists.
  @override
  Future<void> deleteById(String id) async {
    _credentials.removeWhere((credential) => credential.id == id);
  }
}
