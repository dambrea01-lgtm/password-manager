import 'dart:io';

import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/config/application_factory.dart';

void main() {
  late Directory temporaryDirectory;

  setUp(() async {
    temporaryDirectory = await Directory.systemTemp.createTemp(
      'application_factory_test_',
    );
  });

  tearDown(() async {
    if (await temporaryDirectory.exists()) {
      await temporaryDirectory.delete(recursive: true);
    }
  });

  group('ApplicationFactory', () {
    test('should create nested data directory when it does not exist', () {
      final nestedDirectory = Directory(
        '${temporaryDirectory.path}${Platform.pathSeparator}custom_data',
      );

      final resolved = ApplicationFactory.resolveApplicationDataDirectory(
        customDirectory: nestedDirectory,
      );

      expect(resolved.existsSync(), isTrue);
      expect(resolved.path, nestedDirectory.path);
    });

    test('should wire all application dependencies sharing one VaultSession',
        () async {
      final dependencies = ApplicationFactory.createApplicationDependencies(
        dataDirectory: temporaryDirectory,
      );

      expect(await dependencies.vaultService.vaultExists(), isFalse);
      expect(await dependencies.vaultManagerService.listVaults(), isEmpty);
      expect(dependencies.vaultSession.isUnlocked, isFalse);

      // Creating credentials while locked should fail because the repository
      // uses the shared VaultSession.
      await expectLater(
        dependencies.createCredential.execute(
          service: 'Example',
          username: 'user',
          password: 'Password123!',
        ),
        throwsA(isA<StateError>()),
      );
    });

    test('createVaultService should return a configured VaultService',
        () async {
      final vaultService = ApplicationFactory.createVaultService(
        dataDirectory: temporaryDirectory,
      );

      expect(await vaultService.vaultExists(), isFalse);
    });
  });
}
