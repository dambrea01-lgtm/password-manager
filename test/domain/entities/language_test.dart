import 'package:flutter_test/flutter_test.dart';

import 'package:password_manager/domain/entities/language.dart';

/// Unit tests for the [Language] enumeration.
void main() {
  /// Verifies that the enumeration contains exactly two languages.
  test('should contain exactly two supported languages', () {
    // Arrange: Define the expected number of supported languages.
    const expectedLanguageCount = 2;

    // Act: Retrieve all values declared in the Language enumeration.
    final actualLanguageCount = Language.values.length;

    // Assert: Verify that the enumeration contains two languages.
    expect(actualLanguageCount, expectedLanguageCount);
  });

  /// Verifies that English is a supported language.
  test('should contain English as a supported language', () {
    // Arrange: Define the expected language.
    const expectedLanguage = Language.english;

    // Act: Retrieve the first value from the enumeration.
    final actualLanguage = Language.values[0];

    // Assert: Verify that the first value represents English.
    expect(actualLanguage, expectedLanguage);
  });

  /// Verifies that Spanish is a supported language.
  test('should contain Spanish as a supported language', () {
    // Arrange: Define the expected language.
    const expectedLanguage = Language.spanish;

    // Act: Retrieve the second value from the enumeration.
    final actualLanguage = Language.values[1];

    // Assert: Verify that the second value represents Spanish.
    expect(actualLanguage, expectedLanguage);
  });

  /// Verifies that each language has its expected name.
  test('should have the expected language names', () {
    // Arrange: Define the expected names of the supported languages.
    const expectedNames = [
      'english',
      'spanish',
    ];

    // Act: Retrieve the names of all enumeration values.
    final actualNames = Language.values
        .map((language) => language.name)
        .toList();

    // Assert: Verify that the names match the expected values.
    expect(actualNames, expectedNames);
  });

  /// Verifies that each language has a unique enumeration value.
  test('should contain unique language values', () {
    // Arrange: Retrieve all supported languages.
    final languages = Language.values;

    // Act: Convert the language values into a set.
    final uniqueLanguages = languages.toSet();

    // Assert: Verify that no duplicate values exist.
    expect(uniqueLanguages.length, languages.length);
  });
}