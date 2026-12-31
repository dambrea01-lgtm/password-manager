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
import 'package:password_manager/application/services/vault_manager_service.dart';
import 'package:password_manager/application/services/vault_scope.dart';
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
import 'package:password_manager/infrastructure/repositories/in_memory_vault_registry.dart';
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
  int _counter = 1;

  @override
  Uint8List generateSalt() =>
      Uint8List.fromList(List<int>.filled(16, _counter++));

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
      bytes[i % 32] =
          (bytes[i % 32] + encoded[i] + salt[i % salt.length]) & 0xFF;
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
    for (var i = 0; i < actual.length; i++) {
      if (actual[i] != expectedVerifier[i]) {
        return false;
      }
    }
    return true;
  }
}

ApplicationDependencies _createTestDependencies() {
  final crypto = _FastCrypto();
  const validator = MasterPasswordValidator();
  final generator = PasswordGenerator();
  final registry = InMemoryVaultRegistry();
  final Map<String, VaultScope> scopes = {};

  VaultScope buildScope(String id) {
    return scopes.putIfAbsent(id, () {
      final vaultStorage = _FastVaultStorage();
      final metadataStorage = _FastVaultMetadataStorage();
      final session = VaultSession(crypto);
      final repository = InMemoryCredentialRepository();
      final vaultService = VaultService(
        vaultStorage: vaultStorage,
        saltGenerator: crypto,
        vaultMetadataStorage: metadataStorage,
        passwordVerifierGenerator: crypto,
        masterKeyDerivation: crypto,
        passwordVerification: crypto,
        masterPasswordValidation: validator,
        vaultSession: session,
      );

      return VaultScope(
        vaultService: vaultService,
        vaultSession: session,
        createCredential: CreateCredential(repository: repository),
        deleteCredential: DeleteCredential(repository: repository),
        findAllCredentials: FindAllCredentials(repository: repository),
        findCredentialById: FindCredentialById(repository: repository),
        updateCredential: UpdateCredential(repository: repository),
        rotateMasterPassword: (currentPassword, newPassword) async {
          final unlocked = await vaultService.unlockVault(currentPassword);
          final existing = await repository.findAll();
          unlocked.lock();

          final newSalt = crypto.generateSalt();
          final newVerifier =
              await crypto.generateVerifier(newPassword, newSalt);
          await metadataStorage.save(
            VaultMetadata(salt: newSalt, passwordVerifier: newVerifier),
          );
          await vaultStorage.delete();
          await vaultStorage.createEmptyVault(newSalt);

          for (final credential in existing) {
            await repository.save(credential);
          }
        },
        cleanupStorage: () async {
          await vaultStorage.delete();
          await metadataStorage.delete();
          scopes.remove(id);
        },
      );
    });
  }

  final rootScope = buildScope('legacy-root');

  final manager = VaultManagerService(
    vaultRegistry: registry,
    scopeFactory: buildScope,
    masterPasswordValidation: validator,
  );

  return ApplicationDependencies(
    vaultService: rootScope.vaultService,
    vaultSession: rootScope.vaultSession,
    masterPasswordService: MasterPasswordService(
      generator: generator,
      validation: validator,
    ),
    createCredential: rootScope.createCredential,
    deleteCredential: rootScope.deleteCredential,
    findAllCredentials: rootScope.findAllCredentials,
    findCredentialById: rootScope.findCredentialById,
    updateCredential: rootScope.updateCredential,
    vaultManagerService: manager,
  );
}

void main() {
  const firstPassword = 'ValidMasterPassword123!';
  const secondPassword = 'SecondVaultPassword456@';
  const rotatedPassword = 'RotatedMasterPass789#!';

  group('PasswordManagerApp multi-vault UI workflows', () {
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

      expect(find.text('Felink'), findsAtLeastNWidgets(1));
      expect(find.text('Your secrets, under its protection.'), findsOneWidget);
      expect(find.text('Create Vault'), findsOneWidget);

      await tester.tap(find.byKey(const Key('language_selector')));
      await tester.pumpAndSettle();
      await tester.tap(find.text('Español').last);
      await tester.pumpAndSettle();

      expect(find.text('Felink'), findsAtLeastNWidgets(1));
      expect(find.text('Tus secretos, bajo su protección.'), findsOneWidget);
      expect(find.text('Crear bóveda'), findsOneWidget);
    });

    testWidgets(
      'full multi-vault lifecycle: create two vaults, manage credentials, edit/rotate password, delete and force-delete',
      (WidgetTester tester) async {
        tester.view.physicalSize = const Size(1280, 960);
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

        // 1. Create first named vault: "Personal".
        await tester.tap(find.byKey(const Key('main_create_vault_button')));
        await tester.pumpAndSettle();

        await tester.enterText(
          find.byKey(const Key('create_vault_name')),
          'Personal',
        );
        await tester.enterText(
          find.byKey(const Key('create_vault_master_password')),
          firstPassword,
        );
        await tester.enterText(
          find.byKey(const Key('create_vault_confirm_password')),
          firstPassword,
        );
        await tester.ensureVisible(find.byKey(const Key('create_vault_submit')));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('create_vault_submit')));
        await tester.pumpAndSettle();

        // VaultScreen opens on the Overview hub displaying the vault name.
        expect(find.text('Personal'), findsAtLeastNWidgets(1));
        expect(
          find.byKey(const Key('overview_card_credentials')),
          findsOneWidget,
        );
        await tester.tap(find.byKey(const Key('overview_card_credentials')));
        await tester.pumpAndSettle();

        expect(find.text('No credentials saved yet.'), findsOneWidget);

        // Add a credential inside "Personal".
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
        await tester.tap(find.byKey(const Key('create_credential_save')));
        await tester.pumpAndSettle();

        expect(find.text('GitHub'), findsOneWidget);
        expect(find.text('SecretGitPass#2026'), findsNothing);

        // View password dialog.
        await tester.tap(find.text('GitHub'));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('vault_view_password_button')));
        await tester.pumpAndSettle();
        expect(find.text('SecretGitPass#2026'), findsOneWidget);
        await tester.tap(find.text('Close'));
        await tester.pumpAndSettle();

        // Return to MainScreen (confirm exit dialog).
        await tester.tap(find.byKey(const Key('vault_back_button')));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('vault_exit_confirm_yes')));
        await tester.pumpAndSettle();

        expect(find.text('Personal'), findsOneWidget);

        // 2. Create second named vault: "Work" (while "Personal" exists).
        await tester.tap(find.byKey(const Key('main_create_vault_button')));
        await tester.pumpAndSettle();

        await tester.enterText(
          find.byKey(const Key('create_vault_name')),
          'Work',
        );
        await tester.enterText(
          find.byKey(const Key('create_vault_master_password')),
          secondPassword,
        );
        await tester.enterText(
          find.byKey(const Key('create_vault_confirm_password')),
          secondPassword,
        );
        await tester.ensureVisible(find.byKey(const Key('create_vault_submit')));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('create_vault_submit')));
        await tester.pumpAndSettle();

        // "Work" opens on Overview hub and its Credentials section is isolated and empty.
        expect(find.text('Work'), findsAtLeastNWidgets(1));
        await tester.tap(find.byKey(const Key('overview_card_credentials')));
        await tester.pumpAndSettle();
        expect(find.text('No credentials saved yet.'), findsOneWidget);
        expect(find.text('GitHub'), findsNothing);

        await tester.tap(find.byKey(const Key('vault_back_button')));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('vault_exit_confirm_yes')));
        await tester.pumpAndSettle();

        // Both vaults listed on MainScreen.
        expect(find.text('Personal'), findsOneWidget);
        expect(find.text('Work'), findsOneWidget);

        // 3. Edit "Personal" from INSIDE the unlocked vault (footer Edit button):
        //    rename to "Home" and rotate its master password.
        await tester.tap(find.text('Personal'));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('main_unlock_vault_button')));
        await tester.pumpAndSettle();
        await tester.enterText(
          find.byKey(const Key('unlock_vault_password')),
          firstPassword,
        );
        await tester.tap(find.byKey(const Key('unlock_vault_submit')));
        await tester.pumpAndSettle();

        await tester.tap(find.byKey(const Key('footer_edit_vault_button')));
        await tester.pumpAndSettle();

        await tester.enterText(find.byKey(const Key('edit_vault_name')), 'Home');
        await tester.ensureVisible(
          find.byKey(const Key('edit_vault_current_password')),
        );
        await tester.pumpAndSettle();
        await tester.enterText(
          find.byKey(const Key('edit_vault_current_password')),
          firstPassword,
        );
        await tester.ensureVisible(
          find.byKey(const Key('edit_vault_new_password')),
        );
        await tester.pumpAndSettle();
        await tester.enterText(
          find.byKey(const Key('edit_vault_new_password')),
          rotatedPassword,
        );
        await tester.pumpAndSettle();
        await tester.ensureVisible(
          find.byKey(const Key('edit_vault_confirm_new_password')),
        );
        await tester.pumpAndSettle();
        await tester.enterText(
          find.byKey(const Key('edit_vault_confirm_new_password')),
          rotatedPassword,
        );
        await tester.ensureVisible(find.byKey(const Key('edit_vault_submit')));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('edit_vault_submit')));
        await tester.pumpAndSettle();

        // Exit updated vault back to MainScreen to verify name change and rotated login.
        await tester.tap(find.byKey(const Key('vault_back_button')));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('vault_exit_confirm_yes')));
        await tester.pumpAndSettle();

        expect(find.text('Home'), findsOneWidget);
        expect(find.text('Personal'), findsNothing);

        // Unlock "Home" with rotated password and verify GitHub credential survived.
        await tester.tap(find.text('Home'));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('main_unlock_vault_button')));
        await tester.pumpAndSettle();

        await tester.enterText(
          find.byKey(const Key('unlock_vault_password')),
          rotatedPassword,
        );
        await tester.tap(find.byKey(const Key('unlock_vault_submit')));
        await tester.pumpAndSettle();

        expect(find.text('Home'), findsAtLeastNWidgets(1));
        await tester.tap(find.byKey(const Key('overview_card_credentials')));
        await tester.pumpAndSettle();
        expect(find.text('GitHub'), findsOneWidget);

        await tester.tap(find.byKey(const Key('vault_back_button')));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('vault_exit_confirm_yes')));
        await tester.pumpAndSettle();

        // 4. Delete "Home" using its master password.
        await tester.tap(find.text('Home'));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('main_delete_vault_button')));
        await tester.pumpAndSettle();

        await tester.enterText(
          find.byKey(const Key('delete_vault_password')),
          rotatedPassword,
        );
        await tester.tap(find.byKey(const Key('delete_vault_submit')));
        await tester.pumpAndSettle();

        await tester.tap(find.text('Yes'));
        await tester.pumpAndSettle();

        expect(find.text('Home'), findsNothing);
        expect(find.text('Work'), findsOneWidget);

        // 5. Force-delete "Work" by typing its exact name (forgotten password flow).
        await tester.tap(find.text('Work'));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('main_delete_vault_button')));
        await tester.pumpAndSettle();

        await tester.tap(find.byKey(const Key('delete_vault_forgot_button')));
        await tester.pumpAndSettle();

        await tester.enterText(
          find.byKey(const Key('force_delete_name_input')),
          'Work',
        );
        await tester.tap(find.byKey(const Key('force_delete_confirm_button')));
        await tester.pumpAndSettle();

        expect(find.text('Work'), findsNothing);
        expect(await dependencies.vaultManagerService.listVaults(), isEmpty);
      },
    );
  });
}
