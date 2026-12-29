import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/presentation/security/secure_clipboard_service.dart';

void main() {
  group('SecureClipboardService', () {
    test('should copy text and automatically clear it after the configured delay',
        () async {
      String clipboard = '';
      final service = SecureClipboardService(
        writeClipboard: (text) async => clipboard = text,
        readClipboard: () async => clipboard,
        defaultClearDelay: const Duration(milliseconds: 50),
      );
      addTearDown(service.dispose);

      await service.copySensitiveText('TopSecret#123');
      expect(clipboard, 'TopSecret#123');

      await Future<void>.delayed(const Duration(milliseconds: 90));
      expect(clipboard, isEmpty);
    });

    test('should NOT clear clipboard if user copied something else afterward',
        () async {
      String clipboard = '';
      final service = SecureClipboardService(
        writeClipboard: (text) async => clipboard = text,
        readClipboard: () async => clipboard,
        defaultClearDelay: const Duration(milliseconds: 50),
      );
      addTearDown(service.dispose);

      await service.copySensitiveText('TopSecret#123');
      expect(clipboard, 'TopSecret#123');

      // User copies unrelated text before timeout expires.
      clipboard = 'Normal Note';

      await Future<void>.delayed(const Duration(milliseconds: 90));
      expect(clipboard, 'Normal Note');
    });

    test('clearIfUnchanged clears immediately when called manually', () async {
      String clipboard = '';
      final service = SecureClipboardService(
        writeClipboard: (text) async => clipboard = text,
        readClipboard: () async => clipboard,
        defaultClearDelay: const Duration(seconds: 30),
      );
      addTearDown(service.dispose);

      await service.copySensitiveText('SecretValue');
      final cleared = await service.clearIfUnchanged();

      expect(cleared, isTrue);
      expect(clipboard, isEmpty);
    });
  });
}
