import 'dart:convert';
import 'dart:typed_data';

import 'package:cryptography/cryptography.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/app.dart';
import 'package:password_manager/application/ports/master_key_derivation.dart';
import 'package:password_manager/application/ports/password_verification.dart';
import 'package:password_manager/application/ports/password_verifier_generator.dart';
import 'package:password_manager/application/ports/salt_generator.dart';
import 'package:password_manager/application/ports/vault_metadata_storage.dart';
import 'package:password_manager/application/ports/vault_storage.dart';
import 'package:password_manager/application/services/master_password_service.dart';
import 'package:password_manager/application/services/vault_service.dart';
import 'package:password_manager/application/services/vault_session.dart';
import 'package:password_manager/application/use_cases/create_credential.dart';
import 'package:password_manager/application/use_cases/delete_credential.dart';
import 'package:password_manager/application/use_cases/find_all_credentials.dart';
import 'package:password_manager/application/use_cases/find_credential_by_id.dart';
import 'package:password_manager/application/use_cases/update_credential.dart';
import 'package:password_manager/config/application_dependencies.dart';
import 'package:password_manager/domain/entities/language.dart';
import 'package:password_manager/domain/entities/vault_metadata.dart';
import 'package:password_manager/infrastructure/repositories/in_memory_credential_repository.dart';
import 'package:password_manager/infrastructure/security/master_password_validator.dart';
import 'package:password_manager/infrastructure/security/password_generator.dart';
import 'package:password_manager/presentation/localization/language_manager.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';

class _FastVaultStorage implements VaultStorage {
  Uint8List? _salt;

  @override
  Future<bool> exists() async => _salt != null;

  @override
  Future<void> createEmptyVault(Uint8List salt) async {
    _salt = Uint8List.fromList(salt);
  }

  @override
  Future<void> delete() async {
    _salt = null;
  }
}

class _FastVaultMetadataStorage implements VaultMetadataStorage {
  VaultMetadata? _metadata;

  @override
  Future<bool> exists() async => _metadata != null;

  @override
  Future<void> save(VaultMetadata metadata) async {
    _metadata = metadata;
  }

  @override
  Future<VaultMetadata?> load() async => _metadata;

  @override
  Future<void> delete() async {
    _metadata = null;
  }
}

class _FastCrypto
    implements
        SaltGenerator,
        MasterKeyDerivation,
        PasswordVerifierGenerator,
        PasswordVerification {
  @override
  Uint8List generateSalt() => Uint8List.fromList(List<int>.filled(16, 7));

  @override
  Future<SecretKey> deriveKey(String masterPassword, Uint8List salt) async {
    final bytes = List<int>.filled(32, 0);
    final encoded = utf8.encode(masterPassword);
    for (var i = 0; i < encoded.length; i++) {
      bytes[i % 32] ^= encoded[i];
    }
    return SecretKey(bytes);
  }

  @override
  Future<Uint8List> generateVerifier(String password, Uint8List salt) async {
    final bytes = Uint8List(32);
    final encoded = utf8.encode(password);
    for (var i = 0; i < encoded.length; i++) {
      bytes[i % 32] = (bytes[i % 32] + encoded[i] + salt[i % salt.length]) & 0xFF;
    }
    return bytes;
  }

  @override
  Future<bool> verifyPassword(
    String password,
    Uint8List salt,
    Uint8List expectedVerifier,
  ) async {
    final actual = await generateVerifier(password, salt);
    if (actual.length != expectedVerifier.length) {
      return false;
    }
    for (var i = 0; i < actual.length; i++) {
      if (actual[i] != expectedVerifier[i]) {
        return false;
      }
    }
    return true;
  }
}

ApplicationDependencies _createTestDependencies() {
  final vaultStorage = _FastVaultStorage();
  final metadataStorage = _FastVaultMetadataStorage();
  final crypto = _FastCrypto();
  const validator = MasterPasswordValidator();
  final generator = PasswordGenerator();
  final vaultSession = VaultSession(crypto);
  final credentialRepository = InMemoryCredentialRepository();

  final vaultService = VaultService(
    vaultStorage: vaultStorage,
    saltGenerator: crypto,
    vaultMetadataStorage: metadataStorage,
    passwordVerifierGenerator: crypto,
    masterKeyDerivation: crypto,
    passwordVerification: crypto,
    masterPasswordValidation: validator,
    vaultSession: vaultSession,
  );

  return ApplicationDependencies(
    vaultService: vaultService,
    vaultSession: vaultSession,
    masterPasswordService: MasterPasswordService(
      generator: generator,
      validation: validator,
    ),
    createCredential: CreateCredential(repository: credentialRepository),
    deleteCredential: DeleteCredential(repository: credentialRepository),
    findAllCredentials: FindAllCredentials(repository: credentialRepository),
    findCredentialById: FindCredentialById(repository: credentialRepository),
    updateCredential: UpdateCredential(repository: credentialRepository),
  );
}

void main() {
  const validMasterPassword = 'ValidMasterPassword123!';

  group('PasswordManagerApp UI workflows', () {
    testWidgets('supports live language switching on MainScreen',
        (WidgetTester tester) async {
      final dependencies = _createTestDependencies();
      final languageManager = LanguageManager(Language.english);
      final messageProvider = MessageProvider(languageManager);

      await tester.pumpWidget(
        PasswordManagerApp(
          dependencies: dependencies,
          languageManager: languageManager,
          messageProvider: messageProvider,
        ),
      );
      await tester.pumpAndSettle();

      expect(find.text('Password Manager'), findsOneWidget);
      expect(find.text('Create Password Space'), findsOneWidget);

      await tester.tap(find.byKey(const Key('language_selector')));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Español').last);
      await tester.pumpAndSettle();

      expect(find.text('Gestor de contraseñas'), findsOneWidget);
      expect(find.text('Crear espacio de contraseñas'), findsOneWidget);
    });

    testWidgets(
      'full vault lifecycle: create, add/view/edit/delete credential, lock, unlock, and delete vault',
      (WidgetTester tester) async {
        tester.view.physicalSize = const Size(1200, 900);
        tester.view.devicePixelRatio = 1.0;
        addTearDown(() {
          tester.view.resetPhysicalSize();
          tester.view.resetDevicePixelRatio();
        });

        final dependencies = _createTestDependencies();
        final languageManager = LanguageManager(Language.english);
        final messageProvider = MessageProvider(languageManager);

        await tester.pumpWidget(
          PasswordManagerApp(
            dependencies: dependencies,
            languageManager: languageManager,
            messageProvider: messageProvider,
          ),
        );
        await tester.pumpAndSettle();

        // 1. Open Create Password Space screen.
        await tester.tap(find.text('Create Password Space'));
        await tester.pumpAndSettle();

        // Attempt empty submit -> shows empty fields error.
        await tester.tap(find.byKey(const Key('create_vault_submit')));
        await tester.pumpAndSettle();
        expect(find.text('Please complete both password fields.'), findsOneWidget);

        // Enter valid master password & confirmation.
        await tester.enterText(
          find.byKey(const Key('create_vault_master_password')),
          validMasterPassword,
        );
        await tester.enterText(
          find.byKey(const Key('create_vault_confirm_password')),
          validMasterPassword,
        );
        await tester.pumpAndSettle();

        await tester.tap(find.byKey(const Key('create_vault_submit')));
        await tester.pumpAndSettle();

        // Should now be on VaultScreen with empty state.
        expect(find.text('My Password Space'), findsOneWidget);
        expect(find.text('No credentials saved yet.'), findsOneWidget);
        expect(dependencies.vaultSession.isUnlocked, isTrue);

        // 2. Add a credential.
        await tester.tap(find.byKey(const Key('vault_add_button')));
        await tester.pumpAndSettle();

        await tester.enterText(
          find.byKey(const Key('create_credential_service')),
          'GitHub',
        );
        await tester.enterText(
          find.byKey(const Key('create_credential_username')),
          'miguel',
        );
        await tester.enterText(
          find.byKey(const Key('create_credential_password')),
          'SecretGitPass#2026',
        );
        await tester.enterText(
          find.byKey(const Key('create_credential_notes')),
          'Personal account',
        );

        await tester.tap(find.byKey(const Key('create_credential_save')));
        await tester.pumpAndSettle();

        // Credential appears in list, password is NOT displayed inline.
        expect(find.text('GitHub'), findsOneWidget);
        expect(find.text('Username: miguel'), findsOneWidget);
        expect(find.text('Description: Personal account'), findsOneWidget);
        expect(find.text('SecretGitPass#2026'), findsNothing);

        // 3. Select credential and view password.
        await tester.tap(find.text('GitHub'));
        await tester.pumpAndSettle();

        await tester.tap(find.byKey(const Key('vault_view_password_button')));
        await tester.pumpAndSettle();

        expect(find.text('Credential Password'), findsOneWidget);
        expect(find.text('SecretGitPass#2026'), findsOneWidget);

        await tester.tap(find.text('Close'));
        await tester.pumpAndSettle();

        // 4. Edit credential (update service, leave password unchanged).
        await tester.tap(find.byKey(const Key('vault_edit_button')));
        await tester.pumpAndSettle();

        await tester.enterText(
          find.byKey(const Key('edit_credential_service')),
          'GitHub Enterprise',
        );
        await tester.tap(find.byKey(const Key('edit_credential_save')));
        await tester.pumpAndSettle();

        expect(find.text('GitHub Enterprise'), findsOneWidget);

        // 5. Delete credential with confirmation.
        await tester.tap(find.text('GitHub Enterprise'));
        await tester.pumpAndSettle();

        await tester.tap(find.byKey(const Key('vault_delete_button')));
        await tester.pumpAndSettle();

        expect(find.text('Delete Credential'), findsWidgets);
        await tester.tap(find.text('OK'));
        await tester.pumpAndSettle();

        expect(find.text('No credentials saved yet.'), findsOneWidget);

        // 6. Return to Main Menu -> locks session & shows Unlock/Delete buttons.
        await tester.tap(find.byKey(const Key('vault_back_button')));
        await tester.pumpAndSettle();

        expect(dependencies.vaultSession.isUnlocked, isFalse);
        expect(find.text('Unlock Password Space'), findsOneWidget);
        expect(find.text('Delete Password Space'), findsOneWidget);

        // 7. Unlock vault: reject wrong password, accept valid password.
        await tester.tap(find.text('Unlock Password Space'));
        await tester.pumpAndSettle();

        await tester.enterText(
          find.byKey(const Key('unlock_vault_password')),
          'WrongPassword123456!',
        );
        await tester.tap(find.byKey(const Key('unlock_vault_submit')));
        await tester.pumpAndSettle();

        expect(
          find.text('Incorrect master password. Please try again.'),
          findsOneWidget,
        );

        await tester.enterText(
          find.byKey(const Key('unlock_vault_password')),
          validMasterPassword,
        );
        await tester.tap(find.byKey(const Key('unlock_vault_submit')));
        await tester.pumpAndSettle();

        expect(find.text('My Password Space'), findsOneWidget);

        await tester.tap(find.byKey(const Key('vault_back_button')));
        await tester.pumpAndSettle();

        // 8. Delete vault with confirmation.
        await tester.tap(find.text('Delete Password Space'));
        await tester.pumpAndSettle();

        await tester.enterText(
          find.byKey(const Key('delete_vault_password')),
          validMasterPassword,
        );
        await tester.tap(find.byKey(const Key('delete_vault_submit')));
        await tester.pumpAndSettle();

        expect(find.text('Confirm Password Space Deletion'), findsOneWidget);
        await tester.tap(find.text('Yes'));
        await tester.pumpAndSettle();

        // Vault deleted -> MainScreen shows Create Password Space again.
        expect(find.text('Create Password Space'), findsOneWidget);
        expect(await dependencies.vaultService.vaultExists(), isFalse);
      },
    );
  });
}
