import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/infrastructure/security/password_strength_evaluator.dart';

void main() {
  group('PasswordStrengthEvaluator', () {
    test('should rate empty or short simple passwords as weak', () {
      expect(PasswordStrengthEvaluator.evaluate(''), PasswordStrength.weak);
      expect(
        PasswordStrengthEvaluator.evaluate('short1!'),
        PasswordStrength.weak,
      );
      expect(
        PasswordStrengthEvaluator.evaluate('onlylowercaseletters'),
        PasswordStrength.weak,
      );
    });

    test('should rate moderately long mixed passwords as medium', () {
      expect(
        PasswordStrengthEvaluator.evaluate('Abcdefgh1234'),
        PasswordStrength.medium,
      );
      expect(
        PasswordStrengthEvaluator.evaluate('LongPassword12345'),
        PasswordStrength.medium,
      );
    });

    test('should rate 16+ char passwords with all 4 categories as strong', () {
      expect(
        PasswordStrengthEvaluator.evaluate('ValidMasterPass123!'),
        PasswordStrength.strong,
      );
    });

    test('should not rate passwords with leading/trailing spaces as strong', () {
      expect(
        PasswordStrengthEvaluator.evaluate(' ValidMasterPass123! '),
        PasswordStrength.medium,
      );
    });
  });
}
