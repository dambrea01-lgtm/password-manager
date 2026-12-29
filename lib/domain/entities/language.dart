/// Represents the languages supported by the application.
///
/// This enumeration defines the languages available
/// across the application's presentation interfaces.
///
/// Each value represents a language that can be selected
/// to display the application in the corresponding language.
///
/// The supported languages are:
/// - English.
/// - Spanish.
///
/// This enumeration belongs to the domain layer because
/// supported languages are part of the application's
/// business concepts.
enum Language {
  /// Represents the English language.
  ///
  /// This value identifies English as one of the
  /// languages supported by the application.
  english,

  /// Represents the Spanish language.
  ///
  /// This value identifies Spanish as one of the
  /// languages supported by the application.
  spanish,
}