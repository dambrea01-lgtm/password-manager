import 'dart:math';

import 'package:flutter_test/flutter_test.dart';

import 'package:password_manager/infrastructure/security/password_generator.dart';

/// Unit tests for the [PasswordGenerator] infrastructure implementation.
void main() {
  /// Verifies that the generator returns a password with the requested length.
  test('should generate a password with the requested length', () {
    // Arrange: Create a password generator with a seeded random source.
    final generator = PasswordGenerator(random: Random(42));

    // Act: Generate a password containing all character categories.
    final password = generator.generate(
      length: 20,
      includeUppercase: true,
      includeLowercase: true,
      includeDigits: true,
      includeSymbols: true,
    );

    // Assert: Verify that the generated password has the requested length.
    expect(password.length, 20);
  });

  /// Verifies that the generated password contains uppercase letters
  /// when the uppercase category is selected.
  test('should include uppercase letters when selected', () {
    // Arrange: Create a password generator.
    final generator = PasswordGenerator(random: Random(42));

    // Act: Generate a password using uppercase letters only.
    final password = generator.generate(
      length: 20,
      includeUppercase: true,
      includeLowercase: false,
      includeDigits: false,
      includeSymbols: false,
    );

    // Assert: Verify that the password contains uppercase letters only.
    expect(password, matches(RegExp(r'^[A-Z]+$')));
  });

  /// Verifies that the generated password contains lowercase letters
  /// when the lowercase category is selected.
  test('should include lowercase letters when selected', () {
    // Arrange: Create a password generator.
    final generator = PasswordGenerator(random: Random(42));

    // Act: Generate a password using lowercase letters only.
    final password = generator.generate(
      length: 20,
      includeUppercase: false,
      includeLowercase: true,
      includeDigits: false,
      includeSymbols: false,
    );

    // Assert: Verify that the password contains lowercase letters only.
    expect(password, matches(RegExp(r'^[a-z]+$')));
  });

  /// Verifies that the generated password contains decimal digits
  /// when the digits category is selected.
  test('should include digits when selected', () {
    // Arrange: Create a password generator.
    final generator = PasswordGenerator(random: Random(42));

    // Act: Generate a password using digits only.
    final password = generator.generate(
      length: 20,
      includeUppercase: false,
      includeLowercase: false,
      includeDigits: true,
      includeSymbols: false,
    );

    // Assert: Verify that the password contains decimal digits only.
    expect(password, matches(RegExp(r'^[0-9]+$')));
  });

  /// Verifies that the generated password contains special characters
  /// when the symbols category is selected.
  test('should include symbols when selected', () {
    // Arrange: Create a password generator.
    final generator = PasswordGenerator(random: Random(42));

    // Act: Generate a password using symbols only.
    final password = generator.generate(
      length: 20,
      includeUppercase: false,
      includeLowercase: false,
      includeDigits: false,
      includeSymbols: true,
    );

    // Assert: Verify that the password contains only permitted symbols.
    expect(password, matches(RegExp(r'^[!@#\$%\^&*()\-_=+\[\]{};:,.?]+$')));
  });

  /// Verifies that at least one character from every selected category
  /// is included in the generated password.
  test('should include at least one character from every selected category', () {
    // Arrange: Create a password generator.
    final generator = PasswordGenerator(random: Random(42));

    // Act: Generate a password using all available categories.
    final password = generator.generate(
      length: 24,
      includeUppercase: true,
      includeLowercase: true,
      includeDigits: true,
      includeSymbols: true,
    );

    // Assert: Verify that every selected category is represented.
    expect(password, matches(RegExp(r'[A-Z]')));
    expect(password, matches(RegExp(r'[a-z]')));
    expect(password, matches(RegExp(r'[0-9]')));
    expect(password, matches(RegExp(r'[!@#\$%\^&*()\-_=+\[\]{};:,.?]')));
  });

  /// Verifies that characters from unselected categories are excluded.
  test('should exclude unselected character categories', () {
    // Arrange: Create a password generator.
    final generator = PasswordGenerator(random: Random(42));

    // Act: Generate a password using lowercase letters and digits only.
    final password = generator.generate(
      length: 24,
      includeUppercase: false,
      includeLowercase: true,
      includeDigits: true,
      includeSymbols: false,
    );

    // Assert: Verify that uppercase letters and symbols are excluded.
    expect(password, matches(RegExp(r'^[a-z0-9]+$')));
  });

  /// Verifies that a password shorter than the minimum permitted length
  /// is rejected.
  test('should reject a password shorter than the minimum length', () {
    // Arrange: Create a password generator.
    final generator = PasswordGenerator(random: Random(42));

    // Act and Assert: Verify that an invalid length throws an ArgumentError.
    expect(
          () => generator.generate(
        length: 15,
        includeUppercase: true,
        includeLowercase: true,
        includeDigits: true,
        includeSymbols: true,
      ),
      throwsArgumentError,
    );
  });

  /// Verifies that password generation is rejected when no character
  /// category has been selected.
  test('should reject generation when no category is selected', () {
    // Arrange: Create a password generator.
    final generator = PasswordGenerator(random: Random(42));

    // Act and Assert: Verify that selecting no categories throws an error.
    expect(
          () => generator.generate(
        length: 20,
        includeUppercase: false,
        includeLowercase: false,
        includeDigits: false,
        includeSymbols: false,
      ),
      throwsArgumentError,
    );
  });
}