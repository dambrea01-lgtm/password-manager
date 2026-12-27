import '../ports/master_password_generator.dart';
import '../ports/master_password_validation.dart';

/// Application service responsible for master password operations.
///
/// This service coordinates password generation and validation
/// by delegating these responsibilities to their respective
/// application-level contracts.
class MasterPasswordService {
  /// Contract used to generate master passwords.
  final MasterPasswordGenerator _generator;

  /// Contract used to validate master passwords.
  final MasterPasswordValidation _validation;

  /// Creates a master password service.
  ///
  /// Both dependencies are required to perform password operations.
  ///
  /// Parameters:
  /// - [generator]: Implementation responsible for password generation.
  /// - [validation]: Implementation responsible for password validation.
  MasterPasswordService({
    required MasterPasswordGenerator generator,
    required MasterPasswordValidation validation,
  })  : _generator = generator,
        _validation = validation;

  /// Generates a master password using the selected character categories.
  ///
  /// Parameters:
  /// - [length]: Requested password length.
  /// - [includeUppercase]: Whether uppercase letters should be included.
  /// - [includeLowercase]: Whether lowercase letters should be included.
  /// - [includeDigits]: Whether decimal digits should be included.
  /// - [includeSymbols]: Whether symbols should be included.
  ///
  /// Returns the generated master password.
  String generateMasterPassword({
    required int length,
    required bool includeUppercase,
    required bool includeLowercase,
    required bool includeDigits,
    required bool includeSymbols,
  }) {
    // Delegate password generation to the configured implementation.
    return _generator.generate(
      length: length,
      includeUppercase: includeUppercase,
      includeLowercase: includeLowercase,
      includeDigits: includeDigits,
      includeSymbols: includeSymbols,
    );
  }

  /// Validates a master password.
  ///
  /// Parameters:
  /// - [password]: Master password to validate.
  ///
  /// Throws [ArgumentError] if the password does not meet
  /// the security requirements.
  void validateMasterPassword(String password) {
    // Delegate password validation to the configured implementation.
    _validation.validate(password);
  }

  /// Retrieves all validation errors found in a master password.
  ///
  /// Parameters:
  /// - [password]: Master password to inspect.
  ///
  /// Returns a list containing the validation errors.
  List<String> getMasterPasswordValidationErrors(String password) {
    // Delegate error retrieval to the configured implementation.
    return _validation.getValidationErrors(password);
  }
}