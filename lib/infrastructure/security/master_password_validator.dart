import '../../application/ports/master_password_validation.dart';

/// Validates master passwords against the application's security requirements.
///
/// A valid master password must:
/// - Contain at least 16 characters.
/// - Include at least one uppercase ASCII letter (A-Z).
/// - Include at least one lowercase ASCII letter (a-z).
/// - Include at least one digit (0-9).
/// - Include at least one symbol.
/// - Not start or end with whitespace.
///
/// Internal whitespace is allowed.
class MasterPasswordValidator implements MasterPasswordValidation {
  /// Minimum number of characters required for a master password.
  static const int minimumPasswordLength = 16;

  /// Creates a master password validator.
  const MasterPasswordValidator();

  @override
  void validate(String password) {
    final errors = getValidationErrors(password);

    if (errors.isNotEmpty) {
      throw ArgumentError(errors.join(' '));
    }
  }

  @override
  List<String> getValidationErrors(String password) {
    final errors = <String>[];

    if (password.length < minimumPasswordLength) {
      errors.add(
        'Master password must contain at least '
            '$minimumPasswordLength characters.',
      );
    }

    if (password.isNotEmpty &&
        (_isWhitespace(password.runes.first) ||
            _isWhitespace(password.runes.last))) {
      errors.add(
        'Master password must not start or end with whitespace.',
      );
    }

    var hasUppercase = false;
    var hasLowercase = false;
    var hasDigit = false;
    var hasSymbol = false;

    for (final character in password.runes) {
      final isWhitespace = _isWhitespace(character);
      final isUppercase = character >= 0x41 && character <= 0x5A;
      final isLowercase = character >= 0x61 && character <= 0x7A;
      final isDigit = character >= 0x30 && character <= 0x39;

      if (isUppercase) {
        hasUppercase = true;
      } else if (isLowercase) {
        hasLowercase = true;
      } else if (isDigit) {
        hasDigit = true;
      } else if (!isWhitespace) {
        hasSymbol = true;
      }
    }

    if (!hasUppercase) {
      errors.add(
        'Master password must contain at least one uppercase letter (A-Z).',
      );
    }

    if (!hasLowercase) {
      errors.add(
        'Master password must contain at least one lowercase letter (a-z).',
      );
    }

    if (!hasDigit) {
      errors.add(
        'Master password must contain at least one digit (0-9).',
      );
    }

    if (!hasSymbol) {
      errors.add(
        'Master password must contain at least one symbol '
            '(e.g. @, _, !, #, \$, %, &, *).',
      );
    }

    return List.unmodifiable(errors);
  }

  /// Determines whether a Unicode code point represents whitespace.
  bool _isWhitespace(int character) {
    return character == 0x09 ||
        character == 0x0A ||
        character == 0x0B ||
        character == 0x0C ||
        character == 0x0D ||
        character == 0x20 ||
        character == 0x85 ||
        character == 0xA0 ||
        character == 0x1680 ||
        (character >= 0x2000 && character <= 0x200A) ||
        character == 0x2028 ||
        character == 0x2029 ||
        character == 0x202F ||
        character == 0x205F ||
        character == 0x3000;
  }
}