import 'dart:async';

import 'package:flutter/services.dart';

/// Function signature for writing text to the system clipboard.
typedef ClipboardWriter = Future<void> Function(String text);

/// Function signature for reading text from the system clipboard.
typedef ClipboardReader = Future<String?> Function();

/// Copies sensitive strings (such as credential passwords) to the system
/// clipboard and automatically clears the clipboard after a short delay
/// if its contents have not been replaced by the user.
class SecureClipboardService {
  /// Creates a [SecureClipboardService].
  ///
  /// Optional [writeClipboard], [readClipboard], and [defaultClearDelay]
  /// parameters can be overridden for automated testing.
  SecureClipboardService({
    ClipboardWriter? writeClipboard,
    ClipboardReader? readClipboard,
    this.defaultClearDelay = const Duration(seconds: 30),
  })  : _writeClipboard = writeClipboard ?? _defaultWrite,
        _readClipboard = readClipboard ?? _defaultRead;

  /// Default duration before sensitive clipboard data is automatically cleared.
  final Duration defaultClearDelay;

  final ClipboardWriter _writeClipboard;
  final ClipboardReader _readClipboard;

  Timer? _clearTimer;
  String? _lastCopiedValue;

  /// Copies [value] to the clipboard and schedules automatic clearing after
  /// [clearAfter] (defaults to [defaultClearDelay]).
  Future<void> copySensitiveText(
    String value, {
    Duration? clearAfter,
  }) async {
    _clearTimer?.cancel();
    await _writeClipboard(value);
    _lastCopiedValue = value;

    final Duration delay = clearAfter ?? defaultClearDelay;
    _clearTimer = Timer(delay, () {
      unawaited(clearIfUnchanged());
    });
  }

  /// Clears the clipboard only if it still contains the last sensitive value
  /// copied through this service.
  ///
  /// Returns `true` if the clipboard was cleared, `false` otherwise.
  Future<bool> clearIfUnchanged() async {
    _clearTimer?.cancel();
    _clearTimer = null;

    final String? expected = _lastCopiedValue;
    _lastCopiedValue = null;

    if (expected == null) {
      return false;
    }

    try {
      final String? current = await _readClipboard();
      if (current == expected) {
        await _writeClipboard('');
        return true;
      }
    } catch (_) {
      // Ignore platform clipboard read errors during cleanup.
    }

    return false;
  }

  /// Cancels any pending clipboard clear timer and drops the stored reference.
  void dispose() {
    _clearTimer?.cancel();
    _clearTimer = null;
    _lastCopiedValue = null;
  }

  static Future<void> _defaultWrite(String text) async {
    await Clipboard.setData(ClipboardData(text: text));
  }

  static Future<String?> _defaultRead() async {
    final ClipboardData? data = await Clipboard.getData(Clipboard.kTextPlain);
    return data?.text;
  }
}
