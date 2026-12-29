/// Defines the application-level contract for generating master passwords.
///
/// Implementations are responsible for generating passwords according
/// to the requested length and selected character categories.
///
/// The generated password must contain at least one character
/// from every selected category.
abstract interface class MasterPasswordGenerator {
  /// Generates a master password using the requested character categories.
  ///
  /// Parameters:
  /// - [length]: Requested password length.
  /// - [includeUppercase]: Whether uppercase letters should be included.
  /// - [includeLowercase]: Whether lowercase letters should be included.
  /// - [includeDigits]: Whether decimal digits should be included.
  /// - [includeSymbols]: Whether symbols should be included.
  ///
  /// Returns the generated master password.
  ///
  /// Throws [ArgumentError] if the requested length is below
  /// the minimum or no character category is selected.
  String generate({
    required int length,
    required bool includeUppercase,
    required bool includeLowercase,
    required bool includeDigits,
    required bool includeSymbols,
  });
}