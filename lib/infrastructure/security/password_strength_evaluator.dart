/// Qualitative strength levels for user passwords.
enum PasswordStrength {
  weak,
  medium,
  strong,
}

/// Evaluates the qualitative strength of a password based on length and
/// character-set diversity (uppercase, lowercase, digits, and symbols).
abstract final class PasswordStrengthEvaluator {
  /// Evaluates [password] and returns its [PasswordStrength].
  static PasswordStrength evaluate(String password) {
    if (password.isEmpty) {
      return PasswordStrength.weak;
    }

    bool hasUpper = false;
    bool hasLower = false;
    bool hasDigit = false;
    bool hasSymbol = false;

    for (final int rune in password.runes) {
      if (rune >= 0x41 && rune <= 0x5A) {
        hasUpper = true;
      } else if (rune >= 0x61 && rune <= 0x7A) {
        hasLower = true;
      } else if (rune >= 0x30 && rune <= 0x39) {
        hasDigit = true;
      } else if (rune != 0x20 && rune != 0x09 && rune != 0x0A && rune != 0x0D) {
        hasSymbol = true;
      }
    }

    int categories = 0;
    if (hasUpper) categories++;
    if (hasLower) categories++;
    if (hasDigit) categories++;
    if (hasSymbol) categories++;

    final bool hasEdgeWhitespace =
        password.trim().length != password.length;

    if (password.length >= 16 && categories == 4 && !hasEdgeWhitespace) {
      return PasswordStrength.strong;
    }

    if (password.length >= 10 && categories >= 3) {
      return PasswordStrength.medium;
    }

    if (password.length >= 12 && categories >= 2) {
      return PasswordStrength.medium;
    }

    return PasswordStrength.weak;
  }
}
