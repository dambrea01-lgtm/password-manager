import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/presentation/security/inactivity_monitor.dart';

void main() {
  group('InactivityMonitor', () {
    test('should invoke onTimeout after inactivity period elapses', () async {
      var timedOut = false;
      final monitor = InactivityMonitor(
        timeout: const Duration(milliseconds: 50),
        onTimeout: () => timedOut = true,
      );
      addTearDown(monitor.dispose);

      monitor.start();
      expect(monitor.isActive, isTrue);

      await Future<void>.delayed(const Duration(milliseconds: 90));
      expect(timedOut, isTrue);
      expect(monitor.isActive, isFalse);
    });

    test('should postpone timeout when reset is called', () async {
      var timedOut = false;
      final monitor = InactivityMonitor(
        timeout: const Duration(milliseconds: 80),
        onTimeout: () => timedOut = true,
      );
      addTearDown(monitor.dispose);

      monitor.start();
      await Future<void>.delayed(const Duration(milliseconds: 45));
      monitor.reset();

      await Future<void>.delayed(const Duration(milliseconds: 45));
      expect(timedOut, isFalse);

      await Future<void>.delayed(const Duration(milliseconds: 60));
      expect(timedOut, isTrue);
    });

    test('should not trigger onTimeout after stop is called', () async {
      var timedOut = false;
      final monitor = InactivityMonitor(
        timeout: const Duration(milliseconds: 50),
        onTimeout: () => timedOut = true,
      );
      addTearDown(monitor.dispose);

      monitor.start();
      monitor.stop();

      await Future<void>.delayed(const Duration(milliseconds: 80));
      expect(timedOut, isFalse);
    });

    test('should reject non-positive timeout durations', () {
      expect(
        () => InactivityMonitor(
          timeout: Duration.zero,
          onTimeout: () {},
        ),
        throwsArgumentError,
      );
    });
  });
}
