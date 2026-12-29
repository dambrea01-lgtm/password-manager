import 'dart:math';

import '../../application/ports/master_password_generator.dart';

/// Infrastructure implementation of the master password generator.
///
/// This class provides a concrete implementation of the
/// [MasterPasswordGenerator] contract.
///
/// It uses a cryptographically secure random number generator
/// to create master passwords according to the requested
/// character categories.
///
/// The generated password guarantees at least one character
/// from every selected category. The remaining characters
/// are selected from the combined character pool.
///
/// All generated characters are randomly shuffled before
/// the password is returned.
class PasswordGenerator implements MasterPasswordGenerator {
  /// Minimum permitted master password length.
  ///
  /// Passwords shorter than this value are rejected to ensure
  /// compliance with the application's security requirements.
  static const int minimumLength = 16;

  /// Available uppercase English letters.
  ///
  /// Contains all uppercase ASCII letters from A to Z.
  static const String _uppercaseCharacters =
      'ABCDEFGHIJKLMNOPQRSTUVWXYZ';

  /// Available lowercase English letters.
  ///
  /// Contains all lowercase ASCII letters from a to z.
  static const String _lowercaseCharacters =
      'abcdefghijklmnopqrstuvwxyz';

  /// Available decimal digits.
  ///
  /// Contains all decimal digits from 0 to 9.
  static const String _digitCharacters = '0123456789';

  /// Available special characters.
  ///
  /// Defines the symbols that can be included in generated passwords.
  static const String _symbolCharacters =  '!@#\$' '\u0025' '^&*()-_=+[]{};:,.?';

  /// Random number generator used to generate password characters.
  ///
  /// This dependency is injected to allow deterministic testing.
  /// In normal application usage, [Random.secure] is used to provide
  /// cryptographically secure random number generation.
  final Random _random;

  /// Creates a new password generator.
  ///
  /// Uses [Random.secure] by default to ensure that generated
  /// passwords rely on a cryptographically secure source of randomness.
  ///
  /// An optional [random] dependency can be supplied for testing.
  ///
  /// Parameters:
  /// - [random]: Optional random number generator.
  ///   When omitted, a secure random generator is created.
  PasswordGenerator({
    Random? random,
  }) : _random = random ?? Random.secure();

  /// Generates a master password using the selected character categories.
  ///
  /// The generated password follows these rules:
  /// - Its length must be at least [minimumLength].
  /// - At least one character from every selected category is included.
  /// - Characters from unselected categories are excluded.
  /// - Remaining positions are filled using the combined selected
  ///   character pool.
  /// - All generated characters are shuffled before returning the result.
  ///
  /// Parameters:
  /// - [length]: Requested password length.
  /// - [includeUppercase]: Whether uppercase letters should be included.
  /// - [includeLowercase]: Whether lowercase letters should be included.
  /// - [includeDigits]: Whether decimal digits should be included.
  /// - [includeSymbols]: Whether special characters should be included.
  ///
  /// Returns a randomly generated master password satisfying
  /// the requested length and character category requirements.
  ///
  /// Throws [ArgumentError] if:
  /// - The requested length is below [minimumLength].
  /// - No character category is selected.
  /// - The requested length cannot accommodate all selected categories.
  @override
  String generate({
    required int length,
    required bool includeUppercase,
    required bool includeLowercase,
    required bool includeDigits,
    required bool includeSymbols,
  }) {
    // Validate the requested password length before generating characters.
    if (length < minimumLength) {
      throw ArgumentError.value(
        length,
        'length',
        'Password length must be at least $minimumLength characters.',
      );
    }

    // Create a collection containing only the character categories
    // selected by the caller.
    final selectedCharacterSets = <String>[];

    if (includeUppercase) {
      selectedCharacterSets.add(_uppercaseCharacters);
    }

    if (includeLowercase) {
      selectedCharacterSets.add(_lowercaseCharacters);
    }

    if (includeDigits) {
      selectedCharacterSets.add(_digitCharacters);
    }

    if (includeSymbols) {
      selectedCharacterSets.add(_symbolCharacters);
    }

    // A password cannot be generated without at least one
    // selected character category.
    if (selectedCharacterSets.isEmpty) {
      throw ArgumentError(
        'At least one character category must be selected.',
      );
    }

    // Verify that the requested length can accommodate at least
    // one character from every selected category.
    if (length < selectedCharacterSets.length) {
      throw ArgumentError(
        'Password length is too short for the selected categories.',
      );
    }

    // Temporarily store the characters that will form the password.
    final passwordCharacters = <String>[];

    // Select one random character from each selected category.
    // This guarantees that every requested category is represented
    // in the final password.
    for (final characterSet in selectedCharacterSets) {
      // Generate a valid random index for the current character set.
      final randomIndex = _random.nextInt(characterSet.length);

      // Add the randomly selected character to the password.
      passwordCharacters.add(characterSet[randomIndex]);
    }

    // Combine all selected character sets into a single character pool.
    // This pool contains only characters permitted by the caller.
    final availableCharacters = selectedCharacterSets.join();

    // Fill the remaining password positions by randomly selecting
    // characters from the combined character pool.
    while (passwordCharacters.length < length) {
      // Generate a random index within the available character pool.
      final randomIndex = _random.nextInt(availableCharacters.length);

      // Add the randomly selected character to the password.
      passwordCharacters.add(availableCharacters[randomIndex]);
    }

    // Shuffle the generated characters to avoid predictable category
    // positions, such as always placing the guaranteed characters first.
    passwordCharacters.shuffle(_random);

    // Combine all characters into a single string and return the password.
    return passwordCharacters.join();
  }
}