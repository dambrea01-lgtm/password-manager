import 'dart:convert';
import 'dart:io';
import 'dart:typed_data';

import 'package:cryptography/cryptography.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:image/image.dart' as img;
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
import 'package:password_manager/infrastructure/repositories/in_memory_vault_image_repository.dart';
import 'package:password_manager/infrastructure/repositories/in_memory_vault_registry.dart';
import 'package:password_manager/infrastructure/security/encrypted_file_codec.dart';
import 'package:password_manager/infrastructure/security/master_password_validator.dart';
import 'package:password_manager/infrastructure/security/password_generator.dart';
import 'package:password_manager/infrastructure/security/pixel_steganography_service.dart';
import 'package:password_manager/presentation/localization/language_manager.dart';
import 'package:password_manager/presentation/localization/message_provider.dart';
import 'package:password_manager/presentation/security/secure_clipboard_service.dart';
import 'package:password_manager/presentation/widgets/image_file_picker.dart';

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
  int _saltSeed = 1;

  @override
  Uint8List generateSalt() =>
      Uint8List.fromList(List<int>.filled(16, _saltSeed++));

  @override
  Future<SecretKey> deriveKey(String masterPassword, Uint8List salt) async {
    final List<int> bytes = List<int>.filled(32, 0);
    final List<int> encoded = utf8.encode(masterPassword);
    for (int i = 0; i < encoded.length; i++) {
      bytes[i % 32] ^= (encoded[i] + salt[i % salt.length]) & 0xFF;
    }
    return SecretKey(bytes);
  }

  @override
  Future<Uint8List> generateVerifier(String password, Uint8List salt) async {
    final Uint8List bytes = Uint8List(32);
    final List<int> encoded = utf8.encode(password);
    for (int i = 0; i < encoded.length; i++) {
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
    final Uint8List actual = await generateVerifier(password, salt);
    for (int i = 0; i < actual.length; i++) {
      if (actual[i] != expectedVerifier[i]) {
        return false;
      }
    }
    return true;
  }
}

class _FakeImageFilePicker implements ImageFilePicker {
  _FakeImageFilePicker({
    this.nextOpenFile,
    this.nextSavePath,
  });

  PickedImageFile? nextOpenFile;
  PickedImageFile? nextCustomFile;
  String? nextSavePath;

  @override
  Future<PickedImageFile?> pickImageToOpen({bool pngOnly = false}) async {
    return nextOpenFile;
  }

  @override
  Future<PickedImageFile?> pickCustomFileToOpen({
    required String label,
    required List<String> extensions,
  }) async {
    return nextCustomFile;
  }

  @override
  Future<String?> pickImageSavePath({
    required String suggestedFileName,
    required String extension,
    String? initialDirectory,
  }) async {
    return nextSavePath;
  }
}

Uint8List _samplePng() {
  final img.Image canvas = img.Image(width: 80, height: 80);
  for (int y = 0; y < 80; y++) {
    for (int x = 0; x < 80; x++) {
      canvas.setPixelRgba(x, y, 250, 140, 40, 255);
    }
  }
  return Uint8List.fromList(img.encodePng(canvas));
}

ApplicationDependencies _buildDependencies(Directory tempDir) {
  final _FastCrypto crypto = _FastCrypto();
  const MasterPasswordValidator validator = MasterPasswordValidator();
  final PasswordGenerator generator = PasswordGenerator();
  final InMemoryVaultRegistry registry = InMemoryVaultRegistry();
  final Map<String, VaultScope> scopes = <String, VaultScope>{};

  VaultScope buildScope(String id) {
    return scopes.putIfAbsent(id, () {
      final _MemVaultStorage vaultStorage = _MemVaultStorage();
      final _MemMetadataStorage metadataStorage = _MemMetadataStorage();
      final VaultSession session = VaultSession(crypto);
      final InMemoryCredentialRepository credentialRepo =
          InMemoryCredentialRepository();
      final InMemoryVaultImageRepository imageRepo =
          InMemoryVaultImageRepository();
      final VaultService vaultService = VaultService(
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
        createCredential: CreateCredential(repository: credentialRepo),
        deleteCredential: DeleteCredential(repository: credentialRepo),
        findAllCredentials: FindAllCredentials(repository: credentialRepo),
        findCredentialById: FindCredentialById(repository: credentialRepo),
        updateCredential: UpdateCredential(repository: credentialRepo),
        imageRepository: imageRepo,
        rotateMasterPassword: (_, _) async {},
        cleanupStorage: () async {
          await vaultStorage.delete();
          await metadataStorage.delete();
          scopes.remove(id);
        },
      );
    });
  }

  final VaultScope rootScope = buildScope('root');
  final VaultManagerService manager = VaultManagerService(
    vaultRegistry: registry,
    scopeFactory: buildScope,
    masterPasswordValidation: validator,
    defaultBackupDirectoryPath: tempDir.path,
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
    steganographyService: PixelSteganographyService(pbkdf2Iterations: 1000),
    encryptedFileCodec: FelinkEncryptedFileCodec(
      vaultKeyDeriver: crypto,
      pbkdf2Iterations: 1000,
      vaultKdfIterations: 1000,
    ),
  );
}

void main() {
  const String validPassword = 'ValidMasterPassword123!';
  late Directory tempDir;

  setUp(() async {
    tempDir = await Directory.systemTemp.createTemp('felink_v040_widget_test_');
  });

  tearDown(() async {
    if (await tempDir.exists()) {
      await tempDir.delete(recursive: true);
    }
  });

  group('Felink v0.4.0 branding, private images, and steganography UI', () {
    testWidgets(
      'supports encrypted .flkimg export/import, .flkmsg secret text files, PNG pixel steganography, and feline footer navigation',
      (WidgetTester tester) async {
        tester.view.physicalSize = const Size(1280, 960);
        tester.view.devicePixelRatio = 1.0;
        addTearDown(() {
          tester.view.resetPhysicalSize();
          tester.view.resetDevicePixelRatio();
        });

        final ApplicationDependencies dependencies =
            _buildDependencies(tempDir);
        final created = await dependencies.vaultManagerService.createVault(
          name: 'Personal',
          masterPassword: validPassword,
        );
        created.scope.vaultSession.lock();

        final Uint8List pngBytes = _samplePng();
        final String flkimgExportPath =
            '${tempDir.path}${Platform.pathSeparator}private_photo.flkimg';
        final String flkmsgExportPath =
            '${tempDir.path}${Platform.pathSeparator}secret_note.flkmsg';
        final String stegoExportPath =
            '${tempDir.path}${Platform.pathSeparator}secret_cat.png';

        final _FakeImageFilePicker imagePicker = _FakeImageFilePicker(
          nextOpenFile: PickedImageFile(
            path: '${tempDir.path}${Platform.pathSeparator}vacation.png',
            fileName: 'vacation.png',
            bytes: pngBytes,
          ),
          nextSavePath: flkimgExportPath,
        );

        String fakeClipboard = '';
        final SecureClipboardService clipboardService = SecureClipboardService(
          writeClipboard: (text) async => fakeClipboard = text,
          readClipboard: () async => fakeClipboard,
        );
        addTearDown(clipboardService.dispose);

        final LanguageManager languageManager = LanguageManager(Language.english);
        final MessageProvider messageProvider =
            MessageProvider(languageManager);

        await tester.pumpWidget(
          PasswordManagerApp(
            dependencies: dependencies,
            languageManager: languageManager,
            messageProvider: messageProvider,
            clipboardService: clipboardService,
            imageFilePicker: imagePicker,
          ),
        );
        await tester.pumpAndSettle();

        // 1. Felink branding & mascot visible on main screen.
        expect(find.text('Felink'), findsAtLeastNWidgets(1));
        expect(
          find.text('Your secrets, under its protection.'),
          findsOneWidget,
        );
        expect(find.byKey(const Key('main_felink_mascot')), findsOneWidget);

        // Unlock vault -> lands directly on Overview hub with 3 modules + 4-icon footer.
        await tester.tap(find.byKey(const Key('main_unlock_vault_button')));
        await tester.pumpAndSettle();
        await tester.enterText(
          find.byKey(const Key('unlock_vault_password')),
          validPassword,
        );
        await tester.tap(find.byKey(const Key('unlock_vault_submit')));
        await tester.pumpAndSettle();

        expect(
          find.byKey(const Key('overview_card_credentials')),
          findsOneWidget,
        );
        expect(find.byKey(const Key('overview_card_images')), findsOneWidget);
        expect(find.byKey(const Key('overview_card_stego')), findsOneWidget);
        expect(find.byKey(const Key('footer_home_button')), findsOneWidget);
        expect(
          find.byKey(const Key('vault_export_backup_button')),
          findsOneWidget,
        );
        expect(
          find.byKey(const Key('footer_edit_vault_button')),
          findsOneWidget,
        );
        expect(find.byKey(const Key('vault_back_button')), findsOneWidget);

        // 2. Open Private Images, add image, and export it as encrypted .flkimg (NOT raw PNG).
        await tester.tap(find.byKey(const Key('overview_card_images')));
        await tester.pumpAndSettle();
        expect(find.byKey(const Key('images_empty_title')), findsOneWidget);

        await tester.tap(find.byKey(const Key('images_import_button')));
        await tester.pumpAndSettle();
        // EXIF/GPS metadata stripping checkbox is enabled by default.
        expect(
          tester
              .widget<CheckboxListTile>(
                find.byKey(const Key('image_strip_exif_checkbox')),
              )
              .value,
          isTrue,
        );
        await tester.enterText(
          find.byKey(const Key('image_metadata_title_input')),
          'My Private Photo',
        );
        await tester.tap(find.byKey(const Key('image_metadata_confirm_button')));
        await tester.pumpAndSettle();

        expect(find.text('My Private Photo'), findsOneWidget);

        // Open viewer and export encrypted .flkimg directly bound to Vault A's master key.
        await tester.tap(find.text('My Private Photo'));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('viewer_export_image_button')));
        await tester.pump();
        for (int i = 0; i < 80; i++) {
          await tester.runAsync(
            () => Future<void>.delayed(const Duration(milliseconds: 25)),
          );
          await tester.pump();
          if (File(flkimgExportPath).existsSync() &&
              File(flkimgExportPath).lengthSync() > 0) {
            break;
          }
        }
        await tester.pumpAndSettle();
        expect(File(flkimgExportPath).existsSync(), isTrue);
        final String exportedRaw = File(flkimgExportPath).readAsStringSync();
        expect(exportedRaw.contains('"format": "FLKIMG"'), isTrue);
        expect(exportedRaw.contains('"version": 2'), isTrue);
        expect(
          exportedRaw.contains('"keyBinding": "vault_master_password"'),
          isTrue,
        );
        expect(exportedRaw.contains('My Private Photo'), isFalse);

        // Close viewer and import .flkimg: wrong master password must fail!
        await tester.tap(find.byIcon(Icons.close));
        await tester.pumpAndSettle();

        imagePicker.nextCustomFile = PickedImageFile(
          path: flkimgExportPath,
          fileName: 'private_photo.flkimg',
          bytes: File(flkimgExportPath).readAsBytesSync(),
        );
        await tester.tap(find.byKey(const Key('images_import_flkimg_button')));
        await tester.pumpAndSettle();
        await tester.enterText(
          find.byKey(const Key('flkimg_passphrase_input')),
          'AnotherVaultMasterPass999!',
        );
        await tester.tap(find.byKey(const Key('flkimg_passphrase_confirm')));
        await tester.pump();
        for (int i = 0; i < 30; i++) {
          await tester.runAsync(
            () => Future<void>.delayed(const Duration(milliseconds: 20)),
          );
          await tester.pump();
        }
        await tester.pumpAndSettle();
        expect(find.text('1 image'), findsOneWidget);

        // Now import .flkimg with originating vault's exact master password -> succeeds!
        await tester.tap(find.byKey(const Key('images_import_flkimg_button')));
        await tester.pumpAndSettle();
        await tester.enterText(
          find.byKey(const Key('flkimg_passphrase_input')),
          validPassword,
        );
        await tester.tap(find.byKey(const Key('flkimg_passphrase_confirm')));
        for (int i = 0; i < 60; i++) {
          await tester.runAsync(
            () => Future<void>.delayed(const Duration(milliseconds: 25)),
          );
          await tester.pump();
          if (find.text('2 images').evaluate().isNotEmpty) {
            break;
          }
        }
        await tester.pumpAndSettle();
        expect(find.text('2 images'), findsOneWidget);

        // Open viewer with 2 images -> carousel counter & Next/Prev navigation work.
        await tester.tap(find.text('My Private Photo').first);
        await tester.pumpAndSettle();
        expect(find.text('1 / 2'), findsOneWidget);
        await tester.tap(find.byKey(const Key('viewer_next_image_button')));
        await tester.pumpAndSettle();
        expect(find.text('2 / 2'), findsOneWidget);
        await tester.tap(find.byKey(const Key('viewer_prev_image_button')));
        await tester.pumpAndSettle();
        expect(find.text('1 / 2'), findsOneWidget);
        await tester.tap(find.byIcon(Icons.close));
        await tester.pumpAndSettle();

        // 3. Return to Home via Footer and open Hidden Messages.
        await tester.tap(find.byKey(const Key('footer_home_button')));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('overview_card_stego')));
        await tester.pumpAndSettle();

        // 3a. Channel 1: Encrypted .flkmsg secret text file export + import/decrypt.
        imagePicker.nextSavePath = flkmsgExportPath;
        await tester.tap(find.byKey(const Key('stego_channel_file')));
        await tester.pumpAndSettle();
        await tester.enterText(
          find.byKey(const Key('flkmsg_message_input')),
          'Secret note in .flkmsg!',
        );
        await tester.enterText(
          find.byKey(const Key('flkmsg_create_passphrase_input')),
          'FileKey789!',
        );
        await tester.tap(find.byKey(const Key('flkmsg_export_button')));
        await tester.pump();
        for (int i = 0; i < 80; i++) {
          await tester.runAsync(
            () => Future<void>.delayed(const Duration(milliseconds: 25)),
          );
          await tester.pump();
          if (find.byType(CircularProgressIndicator).evaluate().isEmpty &&
              File(flkmsgExportPath).existsSync()) {
            break;
          }
        }
        await tester.pumpAndSettle();
        expect(File(flkmsgExportPath).existsSync(), isTrue);
        expect(
          File(flkmsgExportPath)
              .readAsStringSync()
              .contains('Secret note in .flkmsg!'),
          isFalse,
        );

        // Read back the .flkmsg file.
        imagePicker.nextCustomFile = PickedImageFile(
          path: flkmsgExportPath,
          fileName: 'secret_note.flkmsg',
          bytes: File(flkmsgExportPath).readAsBytesSync(),
        );
        await tester.tap(find.byKey(const Key('stego_action_read')));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('flkmsg_import_button')));
        await tester.pumpAndSettle();
        await tester.enterText(
          find.byKey(const Key('flkmsg_read_passphrase_input')),
          'FileKey789!',
        );
        await tester.tap(find.byKey(const Key('flkmsg_decrypt_button')));
        await tester.pump();
        for (int i = 0; i < 80; i++) {
          await tester.runAsync(
            () => Future<void>.delayed(const Duration(milliseconds: 25)),
          );
          await tester.pump();
          if (find
              .byKey(const Key('flkmsg_decrypted_message'))
              .evaluate()
              .isNotEmpty) {
            break;
          }
        }
        await tester.pumpAndSettle();
        expect(find.text('Secret note in .flkmsg!'), findsOneWidget);

        // 3b. Channel 2: Embed & reveal encrypted hidden message inside PNG pixels.
        imagePicker.nextSavePath = stegoExportPath;
        await tester.tap(find.byKey(const Key('stego_channel_pixels')));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('stego_action_create')));
        await tester.pumpAndSettle();

        await tester.tap(find.byKey(const Key('stego_hide_pick_device')));
        await tester.pumpAndSettle();
        await tester.enterText(
          find.byKey(const Key('stego_message_input')),
          'Meet Felink at 22:00!',
        );
        await tester.enterText(
          find.byKey(const Key('stego_hide_passphrase_input')),
          'CatSecret123',
        );
        // Dismiss any queued SnackBars so the bottom action button is unobstructed.
        ScaffoldMessenger.of(tester.element(find.byType(Scaffold)))
            .clearSnackBars();
        await tester.pumpAndSettle();
        await tester.ensureVisible(
          find.byKey(const Key('stego_embed_export_button')),
        );
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('stego_embed_export_button')));
        await tester.pump();
        for (int i = 0; i < 80; i++) {
          await tester.runAsync(
            () => Future<void>.delayed(const Duration(milliseconds: 25)),
          );
          await tester.pump();
          if (find.byType(CircularProgressIndicator).evaluate().isEmpty &&
              File(stegoExportPath).existsSync()) {
            break;
          }
        }
        await tester.pumpAndSettle();
        expect(File(stegoExportPath).existsSync(), isTrue);
        // Post-embed integrity verification badge is shown after export.
        expect(find.byKey(const Key('stego_verified_banner')), findsOneWidget);

        imagePicker.nextOpenFile = PickedImageFile(
          path: stegoExportPath,
          fileName: 'secret_cat.png',
          bytes: File(stegoExportPath).readAsBytesSync(),
        );
        await tester.ensureVisible(find.byKey(const Key('stego_action_read')));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('stego_action_read')));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('stego_reveal_pick_device')));
        await tester.pumpAndSettle();
        await tester.enterText(
          find.byKey(const Key('stego_reveal_passphrase_input')),
          'CatSecret123',
        );
        await tester.tap(find.byKey(const Key('stego_reveal_button')));
        await tester.pump();
        for (int i = 0; i < 80; i++) {
          await tester.runAsync(
            () => Future<void>.delayed(const Duration(milliseconds: 25)),
          );
          await tester.pump();
          if (find
              .byKey(const Key('stego_revealed_message'))
              .evaluate()
              .isNotEmpty) {
            break;
          }
        }
        await tester.pumpAndSettle();
        expect(find.text('Meet Felink at 22:00!'), findsOneWidget);

        await tester.ensureVisible(
          find.byKey(const Key('stego_copy_message_button')),
        );
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('stego_copy_message_button')));
        await tester.pumpAndSettle();
        expect(fakeClipboard, 'Meet Felink at 22:00!');

        // Clear recovered secret result with one tap.
        await tester.tap(find.byKey(const Key('stego_clear_result_button')));
        await tester.pumpAndSettle();
        expect(
          find.byKey(const Key('stego_revealed_message')),
          findsNothing,
        );

        clipboardService.dispose();
      },
    );

    testWidgets(
      'displays password health audit, reused/strength badges, and one-click quick password view in Credentials',
      (WidgetTester tester) async {
        tester.view.physicalSize = const Size(1280, 960);
        tester.view.devicePixelRatio = 1.0;
        addTearDown(() {
          tester.view.resetPhysicalSize();
          tester.view.resetDevicePixelRatio();
        });

        final ApplicationDependencies dependencies =
            _buildDependencies(tempDir);
        final created = await dependencies.vaultManagerService.createVault(
          name: 'Personal',
          masterPassword: validPassword,
        );
        final cred1 = await created.scope.createCredential.execute(
          service: 'MailA',
          username: 'alice',
          password: 'weak',
        );
        final cred2 = await created.scope.createCredential.execute(
          service: 'MailB',
          username: 'alice2',
          password: 'weak',
        );
        created.scope.vaultSession.lock();

        final LanguageManager languageManager = LanguageManager(Language.english);
        final MessageProvider messageProvider =
            MessageProvider(languageManager);

        await tester.pumpWidget(
          PasswordManagerApp(
            dependencies: dependencies,
            languageManager: languageManager,
            messageProvider: messageProvider,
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

        await tester.tap(find.byKey(const Key('overview_card_credentials')));
        await tester.pumpAndSettle();

        // Password health banner flags both reused and weak passwords.
        expect(
          find.byKey(const Key('vault_password_health_banner')),
          findsOneWidget,
        );
        expect(find.textContaining('2 reused'), findsOneWidget);
        expect(find.textContaining('2 weak'), findsOneWidget);
        expect(find.byKey(Key('reused_badge_${cred1.id}')), findsOneWidget);
        expect(find.byKey(Key('reused_badge_${cred2.id}')), findsOneWidget);
        expect(find.byKey(Key('strength_badge_${cred1.id}')), findsOneWidget);

        // Quick-view eye button directly opens the password dialog without selecting first.
        await tester.tap(find.byKey(Key('quick_view_password_${cred1.id}')));
        await tester.pumpAndSettle();
        expect(find.byKey(const Key('revealed_password_text')), findsOneWidget);
        expect(find.text('weak'), findsOneWidget);
      },
    );

    testWidgets(
      'displays animated Felink splash screen, transitions into floating bubble vaults login, and saves custom kitten avatar',
      (WidgetTester tester) async {
        tester.view.physicalSize = const Size(1280, 960);
        tester.view.devicePixelRatio = 1.0;
        addTearDown(() {
          tester.view.resetPhysicalSize();
          tester.view.resetDevicePixelRatio();
        });

        final ApplicationDependencies dependencies =
            _buildDependencies(tempDir);
        final LanguageManager languageManager = LanguageManager(Language.spanish);
        final MessageProvider messageProvider =
            MessageProvider(languageManager);

        await tester.pumpWidget(
          PasswordManagerApp(
            dependencies: dependencies,
            languageManager: languageManager,
            messageProvider: messageProvider,
            showSplash: true,
          ),
        );
        await tester.pump();

        // 1. Animated splash screen is visible on startup.
        expect(find.byKey(const Key('felink_splash_screen')), findsOneWidget);
        expect(find.byKey(const Key('splash_felink_mascot')), findsOneWidget);

        // Tap splash to transition cleanly into MainScreen.
        await tester.tap(find.byKey(const Key('felink_splash_screen')));
        await tester.pumpAndSettle();
        expect(find.byKey(const Key('main_felink_mascot')), findsOneWidget);
        // Edit Vault must NOT appear on the login screen (lives inside VaultScreen).
        expect(find.byKey(const Key('main_edit_vault_button')), findsNothing);

        // Temporary Replay Splash button works and returns cleanly to MainScreen.
        await tester.tap(find.byKey(const Key('main_replay_splash_button')));
        await tester.pumpAndSettle();
        expect(find.byKey(const Key('felink_splash_screen')), findsOneWidget);
        await tester.tap(find.byKey(const Key('felink_splash_screen')));
        await tester.pumpAndSettle();
        expect(find.byKey(const Key('main_felink_mascot')), findsOneWidget);

        // 2. Create a vault picking the "cyber" kitten avatar.
        await tester.tap(find.byKey(const Key('main_create_vault_button')));
        await tester.pumpAndSettle();
        await tester.enterText(
          find.byKey(const Key('create_vault_name')),
          'CyberGato',
        );
        await tester.tap(find.byKey(const Key('vault_avatar_option_cyber')));
        await tester.pumpAndSettle();
        await tester.enterText(
          find.byKey(const Key('create_vault_master_password')),
          validPassword,
        );
        await tester.enterText(
          find.byKey(const Key('create_vault_confirm_password')),
          validPassword,
        );
        await tester.ensureVisible(find.byKey(const Key('create_vault_submit')));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('create_vault_submit')));
        await tester.pumpAndSettle();

        // Exit back to MainScreen (confirming Yes) and verify floating bubble arena.
        await tester.tap(find.byKey(const Key('vault_back_button')));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('vault_exit_confirm_yes')));
        await tester.pumpAndSettle();

        expect(find.byKey(const Key('vault_bubbles_arena')), findsOneWidget);
        expect(find.text('CyberGato'), findsOneWidget);

        final vaults = await dependencies.vaultManagerService.listVaults();
        expect(vaults, hasLength(1));
        expect(vaults.first.avatarId, 'cyber');
      },
    );

    testWidgets(
      'renders cleanly with zero overflows on mobile-sized viewport (360x680) across all sections and footer',
      (WidgetTester tester) async {
        tester.view.physicalSize = const Size(360, 680);
        tester.view.devicePixelRatio = 1.0;
        addTearDown(() {
          tester.view.resetPhysicalSize();
          tester.view.resetDevicePixelRatio();
        });

        final ApplicationDependencies dependencies =
            _buildDependencies(tempDir);
        final created = await dependencies.vaultManagerService.createVault(
          name: 'Personal',
          masterPassword: validPassword,
        );
        created.scope.vaultSession.lock();

        final LanguageManager languageManager = LanguageManager(Language.spanish);
        final MessageProvider messageProvider =
            MessageProvider(languageManager);

        await tester.pumpWidget(
          PasswordManagerApp(
            dependencies: dependencies,
            languageManager: languageManager,
            messageProvider: messageProvider,
          ),
        );
        await tester.pumpAndSettle();

        await tester.ensureVisible(
          find.byKey(const Key('main_unlock_vault_button')),
        );
        await tester.tap(find.byKey(const Key('main_unlock_vault_button')));
        await tester.pumpAndSettle();

        await tester.enterText(
          find.byKey(const Key('unlock_vault_password')),
          validPassword,
        );
        await tester.tap(find.byKey(const Key('unlock_vault_submit')));
        await tester.pumpAndSettle();

        // Overview 2-per-row hub + 4-icon footer visible (no Drawer/hamburger).
        expect(find.byKey(const Key('footer_home_button')), findsOneWidget);
        expect(
          find.byKey(const Key('vault_export_backup_button')),
          findsOneWidget,
        );
        expect(
          find.byKey(const Key('footer_edit_vault_button')),
          findsOneWidget,
        );
        expect(find.byKey(const Key('vault_back_button')), findsOneWidget);

        // Private Images section -> zero overflow.
        await tester.tap(find.byKey(const Key('overview_card_images')));
        await tester.pumpAndSettle();
        expect(find.byKey(const Key('images_import_button')), findsOneWidget);
        expect(
          find.byKey(const Key('images_import_flkimg_button')),
          findsOneWidget,
        );

        // Return home via footer and open Hidden Messages -> zero overflow.
        await tester.tap(find.byKey(const Key('footer_home_button')));
        await tester.pumpAndSettle();
        await tester.ensureVisible(
          find.byKey(const Key('overview_card_stego')),
        );
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('overview_card_stego')));
        await tester.pumpAndSettle();
        expect(find.byKey(const Key('stego_channel_pixels')), findsOneWidget);
        expect(find.byKey(const Key('stego_channel_file')), findsOneWidget);

        // Switch to .flkmsg channel -> zero overflow.
        await tester.tap(find.byKey(const Key('stego_channel_file')));
        await tester.pumpAndSettle();
        expect(find.byKey(const Key('flkmsg_export_button')), findsOneWidget);

        // Return home via footer and open Credentials -> zero overflow.
        await tester.tap(find.byKey(const Key('footer_home_button')));
        await tester.pumpAndSettle();
        await tester.tap(find.byKey(const Key('overview_card_credentials')));
        await tester.pumpAndSettle();
        expect(find.byKey(const Key('vault_add_button')), findsOneWidget);
      },
    );
  });
}
