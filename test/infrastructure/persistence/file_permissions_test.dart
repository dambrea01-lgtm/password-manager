import 'dart:io';

import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/infrastructure/persistence/file_permissions.dart';

void main() {
  late Directory temporaryDirectory;

  setUp(() async {
    temporaryDirectory = await Directory.systemTemp.createTemp(
      'file_permissions_test_',
    );
  });

  tearDown(() async {
    if (await temporaryDirectory.exists()) {
      await temporaryDirectory.delete(recursive: true);
    }
  });

  group('FilePermissions', () {
    test('restrictToOwner completes cleanly without altering file contents',
        () async {
      final file = File(
        '${temporaryDirectory.path}${Platform.pathSeparator}vault.json',
      );
      await file.writeAsString('{"formatVersion":1}');

      await FilePermissions.restrictToOwner(file);

      expect(await file.exists(), isTrue);
      expect(await file.readAsString(), '{"formatVersion":1}');
    });
  });
}
