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
import 'package:password_manager/application/services/authentication_throttler.dart';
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
import 'package:password_manager/presentation/security/secure_clipboard_service.dart';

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
  Uint8List generateSalt() => Uint8List.fromList(List<int>.filled(16, 9));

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

Future<({ApplicationDependencies dependencies, VaultScope vaultScope})>
    _createSeededDependencies({
  required String vaultName,
  required String masterPassword,
  AuthenticationThrottler? throttler,
}) async {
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
        rotateMasterPassword: (_, _) async {},
        cleanupStorage: () async {
          await vaultStorage.delete();
          await metadataStorage.delete();
          scopes.remove(id);
        },
      );
    });
  }

  final manager = VaultManagerService(
    vaultRegistry: registry,
    scopeFactory: buildScope,
    masterPasswordValidation: validator,
  );

  final created = await manager.createVault(
    name: vaultName,
    masterPassword: masterPassword,
  );
  created.scope.vaultSession.lock();

  final rootScope = buildScope('legacy-root');

  final dependencies = ApplicationDependencies(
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
    authenticationThrottler: throttler,
  );

  return (dependencies: dependencies, vaultScope: created.scope);
}

void main() {
  const validPassword = 'ValidMasterPassword123!';

  group('UI Security Features', () {
    testWidgets('auto-locks vault and returns to MainScreen after inactivity',
        (WidgetTester tester) async {
      tester.view.physicalSize = const Size(1200, 900);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(() {
        tester.view.resetPhysicalSize();
        tester.view.resetDevicePixelRatio();
      });

      final seeded = await _createSeededDependencies(
        vaultName: 'Personal',
        masterPassword: validPassword,
      );
      final languageManager = LanguageManager(Language.english);
      final messageProvider = MessageProvider(languageManager);

      await tester.pumpWidget(
        PasswordManagerApp(
          dependencies: seeded.dependencies,
          languageManager: languageManager,
          messageProvider: messageProvider,
          inactivityTimeout: const Duration(seconds: 2),
        ),
      );
      await tester.pumpAndSettle();

      // Unlock vault.
      await tester.tap(find.byKey(const Key('main_unlock_vault_button')));
      await tester.pumpAndSettle();
      await tester.enterText(
        find.byKey(const Key('unlock_vault_password')),
        validPassword,
      );
      await tester.tap(find.byKey(const Key('unlock_vault_submit')));
      await tester.pumpAndSettle();

      expect(find.text('Personal'), findsAtLeastNWidgets(1));
      expect(seeded.vaultScope.vaultSession.isUnlocked, isTrue);

      // Remain idle past the inactivity timeout.
      await tester.pump(const Duration(seconds: 3));
      await tester.pumpAndSettle();

      // Should have locked and popped back to MainScreen.
      expect(seeded.vaultScope.vaultSession.isUnlocked, isFalse);
      expect(find.byKey(const Key('main_unlock_vault_button')), findsOneWidget);
      expect(find.text('Session locked due to inactivity.'), findsOneWidget);
    });

    testWidgets('copies credential password and clears clipboard on vault lock',
        (WidgetTester tester) async {
      tester.view.physicalSize = const Size(1200, 900);
      tester.view.devicePixelRatio = 1.0;
      addTearDown(() {
        tester.view.resetPhysicalSize();
        tester.view.resetDevicePixelRatio();
      });

      final seeded = await _createSeededDependencies(
        vaultName: 'Personal',
        masterPassword: validPassword,
      );
      await seeded.vaultScope.vaultService.unlockVault(validPassword);
      await seeded.vaultScope.createCredential.execute(
        service: 'GitHub',
        username: 'dev',
        password: 'SuperSecretPassword!99',
      );
      seeded.vaultScope.vaultSession.lock();

      String fakeClipboard = '';
      final clipboardService = SecureClipboardService(
        writeClipboard: (text) async => fakeClipboard = text,
        readClipboard: () async => fakeClipboard,
        defaultClearDelay: const Duration(seconds: 30),
      );
      addTearDown(clipboardService.dispose);

      final languageManager = LanguageManager(Language.english);
      final messageProvider = MessageProvider(languageManager);

      await tester.pumpWidget(
        PasswordManagerApp(
          dependencies: seeded.dependencies,
          languageManager: languageManager,
          messageProvider: messageProvider,
          clipboardService: clipboardService,
        ),
      );
      await tester.pumpAndSettle();

      await tester.tap(find.byKey(const Key('main_unlock_vault_button')));
      await tester.pumpAndSettle();
      await tester.enterText(
        find.byKey(const Key('unlock_vault_password')),
        validPassword,
      );
      await tester.tap(find.byKey(const Key('unlock_vault_submit')));
      await tester.pumpAndSettle();

      // Open Credentials section from the Overview hub.
      await tester.tap(find.byKey(const Key('overview_card_credentials')));
      await tester.pumpAndSettle();

      // Select credential, open password dialog, copy password.
      await tester.tap(find.text('GitHub'));
      await tester.pumpAndSettle();
      await tester.tap(find.byKey(const Key('vault_view_password_button')));
      await tester.pumpAndSettle();
      await tester.tap(find.byKey(const Key('vault_copy_password_button')));
      await tester.pumpAndSettle();

      expect(fakeClipboard, 'SuperSecretPassword!99');

      // Close dialog, test exit confirmation "No" keeps vault unlocked, then "Yes" locks and clears clipboard.
      await tester.tap(find.text('Close'));
      await tester.pumpAndSettle();
      await tester.tap(find.byKey(const Key('vault_back_button')));
      await tester.pumpAndSettle();
      expect(
        find.text('Do you want to exit your vault and return to the main menu?'),
        findsOneWidget,
      );
      await tester.tap(find.byKey(const Key('vault_exit_confirm_no')));
      await tester.pumpAndSettle();
      expect(seeded.vaultScope.vaultSession.isUnlocked, isTrue);

      await tester.tap(find.byKey(const Key('vault_back_button')));
      await tester.pumpAndSettle();
      await tester.tap(find.byKey(const Key('vault_exit_confirm_yes')));
      await tester.pumpAndSettle();

      expect(seeded.vaultScope.vaultSession.isUnlocked, isFalse);
      expect(fakeClipboard, isEmpty);
    });

    testWidgets(
      'enforces temporary cooldown after 3 consecutive failed unlock attempts',
      (WidgetTester tester) async {
        tester.view.physicalSize = const Size(1200, 900);
        tester.view.devicePixelRatio = 1.0;
        addTearDown(() {
          tester.view.resetPhysicalSize();
          tester.view.resetDevicePixelRatio();
        });

        DateTime now = DateTime.utc(2026, 12, 29, 20, 0, 0);
        final throttler = AuthenticationThrottler(
          clock: () => now,
          cooldownSchedule: const [Duration(seconds: 2)],
        );
        final seeded = await _createSeededDependencies(
          vaultName: 'Personal',
          masterPassword: validPassword,
          throttler: throttler,
        );
        final languageManager = LanguageManager(Language.english);
        final messageProvider = MessageProvider(languageManager);

        await tester.pumpWidget(
          PasswordManagerApp(
            dependencies: seeded.dependencies,
            languageManager: languageManager,
            messageProvider: messageProvider,
          ),
        );
        await tester.pumpAndSettle();

        await tester.tap(find.byKey(const Key('main_unlock_vault_button')));
        await tester.pumpAndSettle();

        // 3 consecutive wrong passwords.
        for (var attempt = 0; attempt < 3; attempt++) {
          await tester.enterText(
            find.byKey(const Key('unlock_vault_password')),
            'WrongPassword123456!',
          );
          await tester.tap(find.byKey(const Key('unlock_vault_submit')));
          await tester.pump();
          await tester.pump(const Duration(milliseconds: 50));
        }

        expect(throttler.isLockedOut, isTrue);
        expect(find.textContaining('Too many failed attempts.'), findsOneWidget);

        // Submit button should be disabled during cooldown.
        final ElevatedButton submitButton = tester.widget<ElevatedButton>(
          find.byKey(const Key('unlock_vault_submit')),
        );
        expect(submitButton.onPressed, isNull);

        // Advance both the throttler clock and Flutter's timer clock past cooldown.
        now = now.add(const Duration(seconds: 3));
        await tester.pump(const Duration(seconds: 3));
        await tester.pumpAndSettle();

        expect(throttler.isLockedOut, isFalse);

        // Correct password now unlocks and resets throttler.
        await tester.enterText(
          find.byKey(const Key('unlock_vault_password')),
          validPassword,
        );
        await tester.tap(find.byKey(const Key('unlock_vault_submit')));
        await tester.pumpAndSettle();

        expect(find.text('Personal'), findsOneWidget);
        expect(throttler.failedAttempts, 0);
      },
    );
  });
}
