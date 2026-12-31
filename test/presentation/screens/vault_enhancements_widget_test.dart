import 'dart:convert';
import 'dart:io';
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
import 'package:password_manager/presentation/security/secure_clipboard_service.dart';
import 'package:password_manager/presentation/widgets/backup_file_picker.dart';

class _FakeBackupFilePicker implements BackupFilePicker {
  _FakeBackupFilePicker({this.exportPath, this.importPath});

  String? exportPath;
  String? importPath;

  @override
  Future<String?> pickExportPath({
    required String suggestedFileName,
    String? initialDirectory,
  }) async {
    return exportPath;
  }

  @override
  Future<String?> pickImportPath({String? initialDirectory}) async {
    return importPath;
  }
}

class _MemVaultStorage implements VaultStorage {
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

class _MemMetadataStorage implements VaultMetadataStorage {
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
  Uint8List generateSalt() => Uint8List.fromList(List<int>.filled(16, 4));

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

ApplicationDependencies _buildDependencies(Directory backupDir) {
  final crypto = _FastCrypto();
  const validator = MasterPasswordValidator();
  final generator = PasswordGenerator();
  final registry = InMemoryVaultRegistry();
  final Map<String, VaultScope> scopes = {};

  VaultScope buildScope(String id) {
    return scopes.putIfAbsent(id, () {
      final vaultStorage = _MemVaultStorage();
      final metadataStorage = _MemMetadataStorage();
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
        exportRawEncryptedFiles: () async {
          final metadata = await metadataStorage.load();
          return (
            vaultJson: jsonEncode({
              'formatVersion': 1,
              'salt': base64Encode(metadata!.salt),
              'credentials': const [],
            }),
            metadataJson: jsonEncode({
              'salt': base64Encode(metadata.salt),
              'passwordVerifier': base64Encode(metadata.passwordVerifier),
            }),
          );
        },
        importRawEncryptedFiles: ({
          required String vaultJson,
          required String metadataJson,
        }) async {
          final metaMap = jsonDecode(metadataJson) as Map<String, dynamic>;
          final salt = base64Decode(metaMap['salt'] as String);
          final verifier = base64Decode(metaMap['passwordVerifier'] as String);
          await metadataStorage.save(
            VaultMetadata(salt: salt, passwordVerifier: verifier),
          );
          await vaultStorage.createEmptyVault(salt);
        },
      );
    });
  }

  final rootScope = buildScope('root');
  final manager = VaultManagerService(
    vaultRegistry: registry,
    scopeFactory: buildScope,
    masterPasswordValidation: validator,
    defaultBackupDirectoryPath: backupDir.path,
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
  const validPassword = 'ValidMasterPassword123!';

  late Directory tempDir;

  setUp(() async {
    tempDir = await Directory.systemTemp.createTemp('vault_enhancements_test_');
  });

  tearDown(() async {
    if (await tempDir.exists()) {
      await tempDir.delete(recursive: true);
    }
  });

  group('Vault v0.3.0 Enhancements', () {
    testWidgets(
      'supports search, password-safe filtering, quick copy, generator dialog, and strength indicator',
      (WidgetTester tester) async {
        tester.view.physicalSize = const Size(1280, 960);
        tester.view.devicePixelRatio = 1.0;
        addTearDown(() {
          tester.view.resetPhysicalSize();
          tester.view.resetDevicePixelRatio();
        });

        final dependencies = _buildDependencies(tempDir);
        final created = await dependencies.vaultManagerService.createVault(
          name: 'Personal',
          masterPassword: validPassword,
        );
        final githubCred = await created.scope.createCredential.execute(
          service: 'GitHub',
          username: 'miguel',
          password: 'HiddenPasswordToken99!',
          notes: 'Code repositories',
        );
        await created.scope.createCredential.execute(
          service: 'Amazon',
          username: 'shopper',
          password: 'AnotherSecretPass88!',
          notes: 'Shopping account',
        );
        created.scope.vaultSession.lock();

        String fakeClipboard = '';
        final clipboardService = SecureClipboardService(
          writeClipboard: (text) async => fakeClipboard = text,
          readClipboard: () async => fakeClipboard,
        );
        addTearDown(clipboardService.dispose);

        final languageManager = LanguageManager(Language.english);
        final messageProvider = MessageProvider(languageManager);

        await tester.pumpWidget(
          PasswordManagerApp(
            dependencies: dependencies,
            languageManager: languageManager,
            messageProvider: messageProvider,
            clipboardService: clipboardService,
          ),
        );
        await tester.pumpAndSettle();

        // Unlock Personal vault.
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

        expect(find.text('2 credentials'), findsOneWidget);

        // Search by service name.
        await tester.enterText(
          find.byKey(const Key('vault_search_field')),
          'git',
        );
        await tester.pumpAndSettle();

        expect(find.text('GitHub'), findsOneWidget);
        expect(find.text('Amazon'), findsNothing);
        expect(find.text('1 of 2 credentials'), findsOneWidget);

        // Quick-copy password right from the credential row.
        await tester.tap(
          find.byKey(Key('quick_copy_password_${githubCred.id}')),
        );
        await tester.pumpAndSettle();
        expect(fakeClipboard, 'HiddenPasswordToken99!');

        // Searching by password text must NOT match anything.
        await tester.enterText(
          find.byKey(const Key('vault_search_field')),
          'HiddenPasswordToken99',
        );
        await tester.pumpAndSettle();
        expect(find.text('No credentials match your search.'), findsOneWidget);

        // Clear search.
        await tester.tap(find.byKey(const Key('vault_search_clear_button')));
        await tester.pumpAndSettle();
        expect(find.text('Amazon'), findsOneWidget);

        // Open Create Credential screen and test strength indicator, eye icon,
        // and generator dialog.
        await tester.tap(find.byKey(const Key('vault_add_button')));
        await tester.pumpAndSettle();

        final passwordFieldFinder =
            find.byKey(const Key('create_credential_password'));
        final innerTextFieldFinder = find.descendant(
          of: passwordFieldFinder,
          matching: find.byType(TextField),
        );

        // Initially hidden -> crossed-out eye icon.
        expect(
          tester.widget<TextField>(innerTextFieldFinder).obscureText,
          isTrue,
        );
        expect(
          find.descendant(
            of: passwordFieldFinder,
            matching: find.byIcon(Icons.visibility_off_outlined),
          ),
          findsOneWidget,
        );

        await tester.enterText(passwordFieldFinder, 'weak');
        await tester.pumpAndSettle();
        expect(find.text('Strength: Weak'), findsOneWidget);

        await tester.tap(
          find.byKey(const Key('generate_credential_password_button')),
        );
        await tester.pumpAndSettle();

        expect(find.text('Password Generator'), findsOneWidget);
        await tester.tap(find.byKey(const Key('generator_use_button')));
        await tester.pumpAndSettle();

        // After generating password -> visible plaintext + open eye icon.
        expect(
          tester.widget<TextField>(innerTextFieldFinder).obscureText,
          isFalse,
        );
        expect(
          find.descendant(
            of: passwordFieldFinder,
            matching: find.byIcon(Icons.visibility_outlined),
          ),
          findsOneWidget,
        );
        expect(find.text('Strength: Strong'), findsOneWidget);

        // Toggle back to hidden -> crossed-out eye icon.
        await tester.tap(
          find.descendant(
            of: passwordFieldFinder,
            matching: find.byIcon(Icons.visibility_outlined),
          ),
        );
        await tester.pumpAndSettle();
        expect(
          tester.widget<TextField>(innerTextFieldFinder).obscureText,
          isTrue,
        );
        expect(
          find.descendant(
            of: passwordFieldFinder,
            matching: find.byIcon(Icons.visibility_off_outlined),
          ),
          findsOneWidget,
        );

        // Clean up the injected clipboard timer before widget teardown.
        clipboardService.dispose();
      },
    );

    testWidgets(
      'requires master password and supports directory browser when exporting/importing backups from MainScreen and VaultScreen',
      (WidgetTester tester) async {
        tester.view.physicalSize = const Size(1280, 960);
        tester.view.devicePixelRatio = 1.0;
        addTearDown(() {
          tester.view.resetPhysicalSize();
          tester.view.resetDevicePixelRatio();
        });

        final dependencies = _buildDependencies(tempDir);
        final created = await dependencies.vaultManagerService.createVault(
          name: 'Personal',
          masterPassword: validPassword,
        );
        created.scope.vaultSession.lock();

        final mainBackupPath =
            '${tempDir.path}${Platform.pathSeparator}personal-main-export.pmvault.json';
        final vaultBackupPath =
            '${tempDir.path}${Platform.pathSeparator}personal-vault-export.pmvault.json';

        final fakePicker = _FakeBackupFilePicker(
          exportPath: mainBackupPath,
          importPath: mainBackupPath,
        );

        final languageManager = LanguageManager(Language.english);
        final messageProvider = MessageProvider(languageManager);

        await tester.pumpWidget(
          PasswordManagerApp(
            dependencies: dependencies,
            languageManager: languageManager,
            messageProvider: messageProvider,
            backupFilePicker: fakePicker,
          ),
        );
        await tester.pumpAndSettle();

        // 1. Export from MainScreen using Browse button + master password.
        await tester.tap(find.byKey(const Key('main_export_backup_button')));
        await tester.pumpAndSettle();

        await tester.tap(find.byKey(const Key('export_backup_browse_button')));
        await tester.pumpAndSettle();

        // Wrong master password must be rejected without writing the file.
        await tester.enterText(
          find.byKey(const Key('export_backup_password_input')),
          'WrongMasterPassword999!',
        );
        await tester.tap(find.byKey(const Key('export_backup_confirm_button')));
        await tester.pumpAndSettle();
        expect(
          find.text('Incorrect master password. Please try again.'),
          findsOneWidget,
        );
        expect(File(mainBackupPath).existsSync(), isFalse);

        // Correct master password exports the encrypted backup.
        await tester.enterText(
          find.byKey(const Key('export_backup_password_input')),
          validPassword,
        );
        await tester.tap(find.byKey(const Key('export_backup_confirm_button')));
        for (var i = 0; i < 40; i++) {
          await tester.runAsync(
            () => Future<void>.delayed(const Duration(milliseconds: 25)),
          );
          await tester.pump();
          if (find
              .byKey(const Key('export_backup_confirm_button'))
              .evaluate()
              .isEmpty) {
            break;
          }
        }
        await tester.pumpAndSettle();
        expect(File(mainBackupPath).existsSync(), isTrue);

        // 2. Import backup using Browse button with custom name "Restored".
        await tester.tap(find.byKey(const Key('main_import_backup_button')));
        await tester.pumpAndSettle();

        await tester.tap(find.byKey(const Key('import_backup_browse_button')));
        await tester.pumpAndSettle();
        await tester.enterText(
          find.byKey(const Key('import_backup_name_input')),
          'Restored',
        );
        await tester.tap(find.byKey(const Key('import_backup_confirm_button')));
        for (var i = 0; i < 40; i++) {
          await tester.runAsync(
            () => Future<void>.delayed(const Duration(milliseconds: 25)),
          );
          await tester.pump();
          if (find
              .byKey(const Key('import_backup_confirm_button'))
              .evaluate()
              .isEmpty) {
            break;
          }
        }
        await tester.pumpAndSettle();
        expect(find.text('Restored'), findsOneWidget);

        // 3. Unlock vault and export backup directly from inside VaultScreen
        //    WITHOUT requiring the master password again.
        fakePicker.exportPath = vaultBackupPath;
        await tester.tap(find.byKey(const Key('main_unlock_vault_button')));
        await tester.pumpAndSettle();
        await tester.enterText(
          find.byKey(const Key('unlock_vault_password')),
          validPassword,
        );
        await tester.tap(find.byKey(const Key('unlock_vault_submit')));
        await tester.pumpAndSettle();

        await tester.tap(find.byKey(const Key('vault_export_backup_button')));
        await tester.pumpAndSettle();
        expect(
          find.byKey(const Key('export_backup_password_input')),
          findsNothing,
        );
        await tester.tap(find.byKey(const Key('export_backup_browse_button')));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('export_backup_confirm_button')));
        for (var i = 0; i < 40; i++) {
          await tester.runAsync(
            () => Future<void>.delayed(const Duration(milliseconds: 25)),
          );
          await tester.pump();
          if (find
              .byKey(const Key('export_backup_confirm_button'))
              .evaluate()
              .isEmpty) {
            break;
          }
        }
        await tester.pumpAndSettle();
        expect(File(vaultBackupPath).existsSync(), isTrue);
      },
    );

    testWidgets(
      'keeps both vault master password fields masked with crossed-out eye after accepting generated password',
      (WidgetTester tester) async {
        tester.view.physicalSize = const Size(1280, 960);
        tester.view.devicePixelRatio = 1.0;
        addTearDown(() {
          tester.view.resetPhysicalSize();
          tester.view.resetDevicePixelRatio();
        });

        final dependencies = _buildDependencies(tempDir);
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

        await tester.tap(find.byKey(const Key('main_create_vault_button')));
        await tester.pumpAndSettle();

        final masterFieldFinder =
            find.byKey(const Key('create_vault_master_password'));
        final confirmFieldFinder =
            find.byKey(const Key('create_vault_confirm_password'));

        // Even if the user revealed the master password field beforehand,
        // accepting a generated password must mask both fields again.
        await tester.tap(
          find.descendant(
            of: masterFieldFinder,
            matching: find.byIcon(Icons.visibility_off_outlined),
          ),
        );
        await tester.pumpAndSettle();

        await tester.tap(
          find.byKey(const Key('generate_master_password_button')),
        );
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('generator_use_button')));
        await tester.pumpAndSettle();

        final masterTextField = tester.widget<TextField>(
          find.descendant(
            of: masterFieldFinder,
            matching: find.byType(TextField),
          ),
        );
        final confirmTextField = tester.widget<TextField>(
          find.descendant(
            of: confirmFieldFinder,
            matching: find.byType(TextField),
          ),
        );

        expect(masterTextField.obscureText, isTrue);
        expect(confirmTextField.obscureText, isTrue);
        expect(masterTextField.controller!.text, isNotEmpty);
        expect(
          confirmTextField.controller!.text,
          masterTextField.controller!.text,
        );
        expect(
          find.descendant(
            of: masterFieldFinder,
            matching: find.byIcon(Icons.visibility_off_outlined),
          ),
          findsOneWidget,
        );
        expect(
          find.descendant(
            of: confirmFieldFinder,
            matching: find.byIcon(Icons.visibility_off_outlined),
          ),
          findsOneWidget,
        );
      },
    );
  });
}
