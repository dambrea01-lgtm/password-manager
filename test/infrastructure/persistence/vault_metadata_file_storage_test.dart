import 'dart:io';
import 'dart:typed_data';

import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/domain/entities/vault_metadata.dart';
import 'package:password_manager/infrastructure/persistence/vault_metadata_file_storage.dart';

void main() {
  late Directory temporaryDirectory;
  late File metadataFile;
  late VaultMetadataFileStorage storage;

  setUp(() async {
    temporaryDirectory = await Directory.systemTemp.createTemp(
      'vault_metadata_file_storage_test_',
    );

    metadataFile = File(
      '${temporaryDirectory.path}${Platform.pathSeparator}vault-metadata.json',
    );

    storage = VaultMetadataFileStorage(filePath: metadataFile);
  });

  tearDown(() async {
    if (await temporaryDirectory.exists()) {
      await temporaryDirectory.delete(recursive: true);
    }
  });

  group('VaultMetadataFileStorage', () {
    group('exists', () {
      test('should return false when metadata file does not exist', () async {
        expect(await storage.exists(), isFalse);
      });

      test('should return true when metadata file exists', () async {
        await metadataFile.create();

        expect(await storage.exists(), isTrue);
      });
    });

    group('save', () {
      test('should create metadata file when saving valid metadata', () async {
        final metadata = VaultMetadata(
          salt: Uint8List(16),
          passwordVerifier: Uint8List(32),
        );

        await storage.save(metadata);

        expect(await storage.exists(), isTrue);
      });

      test('should load metadata with same values after saving', () async {
        final expectedSalt = Uint8List.fromList(List<int>.filled(16, 1));
        final expectedVerifier = Uint8List.fromList(List<int>.filled(32, 2));
        final metadata = VaultMetadata(
          salt: expectedSalt,
          passwordVerifier: expectedVerifier,
        );

        await storage.save(metadata);
        final loaded = await storage.load();

        expect(loaded, isNotNull);
        expect(loaded!.salt, orderedEquals(expectedSalt));
        expect(loaded.passwordVerifier, orderedEquals(expectedVerifier));
      });

      test('should replace existing metadata when saving new metadata',
          () async {
        final firstMetadata = VaultMetadata(
          salt: Uint8List.fromList(List<int>.filled(16, 1)),
          passwordVerifier: Uint8List.fromList(List<int>.filled(32, 2)),
        );
        await storage.save(firstMetadata);

        final secondSalt = Uint8List.fromList(List<int>.filled(16, 3));
        final secondVerifier = Uint8List.fromList(List<int>.filled(32, 4));
        final secondMetadata = VaultMetadata(
          salt: secondSalt,
          passwordVerifier: secondVerifier,
        );

        await storage.save(secondMetadata);
        final loaded = await storage.load();

        expect(loaded, isNotNull);
        expect(loaded!.salt, orderedEquals(secondSalt));
        expect(loaded.passwordVerifier, orderedEquals(secondVerifier));
      });

      test('should create parent directories when saving metadata', () async {
        final nestedFile = File(
          '${temporaryDirectory.path}'
          '${Platform.pathSeparator}vault'
          '${Platform.pathSeparator}metadata'
          '${Platform.pathSeparator}vault-metadata.json',
        );
        final nestedStorage = VaultMetadataFileStorage(filePath: nestedFile);

        final metadata = VaultMetadata(
          salt: Uint8List(16),
          passwordVerifier: Uint8List(32),
        );

        await nestedStorage.save(metadata);

        expect(await nestedFile.exists(), isTrue);
      });

      test('should delete temporary file after successful save', () async {
        final metadata = VaultMetadata(
          salt: Uint8List(16),
          passwordVerifier: Uint8List(32),
        );

        await storage.save(metadata);

        final entries = await temporaryDirectory.list().toList();
        final hasTempFile = entries.any(
          (entity) => entity.uri.pathSegments.last.startsWith('vault-metadata-'),
        );

        expect(await storage.exists(), isTrue);
        expect(hasTempFile, isFalse);
      });

      test('should throw FileSystemException when parent path is a file',
          () async {
        final conflictingParent = File(
          '${temporaryDirectory.path}${Platform.pathSeparator}vault-parent',
        );
        await conflictingParent.create();

        final conflictingStorage = VaultMetadataFileStorage(
          filePath: File(
            '${conflictingParent.path}${Platform.pathSeparator}vault-metadata.json',
          ),
        );

        final metadata = VaultMetadata(
          salt: Uint8List(16),
          passwordVerifier: Uint8List(32),
        );

        await expectLater(
          conflictingStorage.save(metadata),
          throwsA(isA<FileSystemException>()),
        );
      });
    });

    group('load', () {
      test('should return null when metadata file does not exist', () async {
        final loaded = await storage.load();

        expect(loaded, isNull);
      });

      test('should throw FormatException when loading invalid JSON', () async {
        await metadataFile.writeAsString('{ invalid json }');

        await expectLater(
          storage.load(),
          throwsA(isA<FormatException>()),
        );
      });

      test('should throw FormatException when required fields are missing',
          () async {
        await metadataFile.writeAsString('{}');

        await expectLater(
          storage.load(),
          throwsA(isA<FormatException>()),
        );
      });

      test('should throw FormatException when salt length is invalid',
          () async {
        await metadataFile.writeAsString('''
{
  "salt": "AAAAAAAAAAA=",
  "passwordVerifier": "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="
}
''');

        await expectLater(
          storage.load(),
          throwsA(isA<FormatException>()),
        );
      });

      test('should throw FormatException when verifier length is invalid',
          () async {
        await metadataFile.writeAsString('''
{
  "salt": "AAAAAAAAAAAAAAAAAAAAAA==",
  "passwordVerifier": "AAAAAAAAAAAAAAAAAAAAAA=="
}
''');

        await expectLater(
          storage.load(),
          throwsA(isA<FormatException>()),
        );
      });

      test('should throw FileSystemException when path is a directory',
          () async {
        final directory = Directory(
          '${temporaryDirectory.path}${Platform.pathSeparator}metadata-dir',
        );
        await directory.create();

        final directoryStorage = VaultMetadataFileStorage(
          filePath: File(directory.path),
        );

        await expectLater(
          directoryStorage.load(),
          throwsA(isA<FileSystemException>()),
        );
      });
    });

    group('delete', () {
      test('should delete existing metadata file', () async {
        await storage.save(
          VaultMetadata(
            salt: Uint8List(16),
            passwordVerifier: Uint8List(32),
          ),
        );

        await storage.delete();

        expect(await storage.exists(), isFalse);
      });

      test('should not throw when metadata file does not exist', () async {
        await storage.delete();

        expect(await storage.exists(), isFalse);
      });
    });
  });
}
