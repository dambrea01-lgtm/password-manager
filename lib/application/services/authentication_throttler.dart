/// Tracks consecutive failed master password attempts and enforces
/// a progressive temporary cooldown to deter rapid brute-force guessing
/// through the user interface.
///
/// The first [maxAttemptsBeforeLockout] failures are permitted immediately.
/// Starting on the 3rd consecutive failure, cooldowns escalate progressively:
/// 5 seconds, 15 seconds, and 30 seconds for subsequent failures.
class AuthenticationThrottler {
  /// Creates an [AuthenticationThrottler].
  ///
  /// An optional [clock] function can be provided for deterministic unit tests.
  AuthenticationThrottler({
    DateTime Function()? clock,
    List<Duration>? cooldownSchedule,
  })  : _clock = clock ?? DateTime.now,
        _cooldownSchedule = List<Duration>.unmodifiable(
          cooldownSchedule ?? defaultCooldownSchedule,
        ) {
    if (_cooldownSchedule.isEmpty) {
      throw ArgumentError('Cooldown schedule must not be empty.');
    }
  }

  /// Number of failed attempts allowed before enforcing a cooldown.
  static const int maxAttemptsBeforeLockout = 3;

  /// Progressive lockout durations starting at the 3rd consecutive failure.
  static const List<Duration> defaultCooldownSchedule = [
    Duration(seconds: 5),
    Duration(seconds: 15),
    Duration(seconds: 30),
  ];

  final DateTime Function() _clock;
  final List<Duration> _cooldownSchedule;

  int _failedAttempts = 0;
  DateTime? _lockedUntil;

  /// Number of consecutive failed authentication attempts.
  int get failedAttempts => _failedAttempts;

  /// Returns whether authentication is currently temporarily locked out.
  bool get isLockedOut => remainingLockout > Duration.zero;

  /// Returns the remaining lockout duration, or [Duration.zero] if unlocked.
  Duration get remainingLockout {
    final DateTime? lockedUntil = _lockedUntil;
    if (lockedUntil == null) {
      return Duration.zero;
    }

    final Duration remaining = lockedUntil.difference(_clock());
    if (remaining <= Duration.zero) {
      return Duration.zero;
    }

    return remaining;
  }

  /// Records a failed authentication attempt and updates the lockout deadline
  /// once [maxAttemptsBeforeLockout] consecutive failures are reached.
  ///
  /// Returns the applied cooldown duration (or [Duration.zero] if below threshold).
  Duration recordFailure() {
    _failedAttempts++;

    if (_failedAttempts < maxAttemptsBeforeLockout) {
      return Duration.zero;
    }

    final int scheduleIndex = (_failedAttempts - maxAttemptsBeforeLockout)
        .clamp(0, _cooldownSchedule.length - 1);
    final Duration cooldown = _cooldownSchedule[scheduleIndex];

    _lockedUntil = _clock().add(cooldown);
    return cooldown;
  }

  /// Clears consecutive failure counters and any active lockout after a
  /// successful authentication.
  void recordSuccess() {
    _failedAttempts = 0;
    _lockedUntil = null;
  }
}
