import 'dart:async';

import 'package:flutter/foundation.dart';

/// Monitors user inactivity and triggers [onTimeout] when no activity is
/// reported for [timeout].
///
/// Used by the vault workspace to automatically lock the active session
/// after an idle period.
class InactivityMonitor {
  /// Default inactivity timeout before automatically locking the vault.
  static const Duration defaultTimeout = Duration(minutes: 5);

  /// Creates an [InactivityMonitor].
  InactivityMonitor({
    this.timeout = defaultTimeout,
    required this.onTimeout,
  }) {
    if (timeout <= Duration.zero) {
      throw ArgumentError('Inactivity timeout must be greater than zero.');
    }
  }

  /// Duration of inactivity after which [onTimeout] is invoked.
  final Duration timeout;

  /// Callback invoked when the inactivity timeout expires.
  final VoidCallback onTimeout;

  Timer? _timer;
  bool _active = false;

  /// Whether the inactivity timer is currently running.
  bool get isActive => _active;

  /// Starts monitoring inactivity from now.
  void start() {
    _active = true;
    _restartTimer();
  }

  /// Resets the countdown when user activity is detected.
  ///
  /// Does nothing if the monitor is not currently active.
  void reset() {
    if (!_active) {
      return;
    }
    _restartTimer();
  }

  /// Stops monitoring and cancels any pending timeout.
  void stop() {
    _active = false;
    _timer?.cancel();
    _timer = null;
  }

  /// Releases timer resources.
  void dispose() {
    stop();
  }

  void _restartTimer() {
    _timer?.cancel();
    _timer = Timer(timeout, () {
      _active = false;
      _timer = null;
      onTimeout();
    });
  }
}
