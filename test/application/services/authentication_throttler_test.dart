import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/application/services/authentication_throttler.dart';

void main() {
  group('AuthenticationThrottler', () {
    late DateTime now;
    late AuthenticationThrottler throttler;

    setUp(() {
      now = DateTime.utc(2026, 12, 29, 20, 0, 0);
      throttler = AuthenticationThrottler(clock: () => now);
    });

    test('should not lock out during the first two consecutive failures', () {
      expect(throttler.isLockedOut, isFalse);

      expect(throttler.recordFailure(), Duration.zero);
      expect(throttler.isLockedOut, isFalse);
      expect(throttler.failedAttempts, 1);

      expect(throttler.recordFailure(), Duration.zero);
      expect(throttler.isLockedOut, isFalse);
      expect(throttler.failedAttempts, 2);
    });

    test('should apply escalating cooldowns starting on the 3rd failure', () {
      throttler.recordFailure();
      throttler.recordFailure();

      // 3rd failure -> 5s
      expect(throttler.recordFailure(), const Duration(seconds: 5));
      expect(throttler.isLockedOut, isTrue);
      expect(throttler.remainingLockout, const Duration(seconds: 5));

      // Advance 2 seconds -> 3s left
      now = now.add(const Duration(seconds: 2));
      expect(throttler.remainingLockout, const Duration(seconds: 3));

      // Advance past lockout -> unlocked
      now = now.add(const Duration(seconds: 3));
      expect(throttler.isLockedOut, isFalse);
      expect(throttler.remainingLockout, Duration.zero);

      // 4th failure -> 15s
      expect(throttler.recordFailure(), const Duration(seconds: 15));
      expect(throttler.remainingLockout, const Duration(seconds: 15));

      now = now.add(const Duration(seconds: 15));

      // 5th failure -> 30s
      expect(throttler.recordFailure(), const Duration(seconds: 30));
      expect(throttler.remainingLockout, const Duration(seconds: 30));

      now = now.add(const Duration(seconds: 30));

      // 6th failure -> capped at 30s
      expect(throttler.recordFailure(), const Duration(seconds: 30));
    });

    test('should reset attempts and lockout on recordSuccess', () {
      throttler.recordFailure();
      throttler.recordFailure();
      throttler.recordFailure();

      expect(throttler.isLockedOut, isTrue);

      throttler.recordSuccess();

      expect(throttler.isLockedOut, isFalse);
      expect(throttler.failedAttempts, 0);
      expect(throttler.remainingLockout, Duration.zero);
    });

    test('should reject empty cooldown schedule', () {
      expect(
        () => AuthenticationThrottler(cooldownSchedule: const []),
        throwsArgumentError,
      );
    });
  });
}
