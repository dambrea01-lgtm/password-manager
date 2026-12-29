/// Defines the application-level contract for validating master passwords.
///
/// Implementations are responsible for checking whether a password
/// satisfies the application's security requirements.
abstract interface class MasterPasswordValidation {
  /// Validates a master password against the security requirements.
  ///
  /// Parameters:
  /// - [password]: Master password to validate.
  ///
  /// Throws [ArgumentError] if the password does not meet
  /// the security requirements.
  void validate(String password);

  /// Returns all validation errors found in the supplied password.
  ///
  /// An empty list indicates that the password satisfies
  /// all security requirements.
  ///
  /// Parameters:
  /// - [password]: Master password to inspect.
  ///
  /// Returns a list containing the validation errors.
  List<String> getValidationErrors(String password);
}