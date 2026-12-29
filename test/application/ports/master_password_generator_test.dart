import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/application/ports/master_password_generator.dart';

/// Tests for the MasterPasswordGenerator application contract.
void main() {
  /// Verifies that a generator implementation can receive
  /// all requested password generation parameters.
  test('should generate a password using the requested parameters', () {
    // Arrange: Create a fake generator implementation.
    final generator = FakeMasterPasswordGenerator();

    // Act: Request a password using all available character categories.
    final password = generator.generate(
      length: 20,
      includeUppercase: true,
      includeLowercase: true,
      includeDigits: true,
      includeSymbols: true,
    );

    // Assert: Verify the generated result and received parameters.
    expect(password, 'GeneratedPassword123!');
    expect(generator.receivedLength, 20);
    expect(generator.receivedUppercase, isTrue);
    expect(generator.receivedLowercase, isTrue);
    expect(generator.receivedDigits, isTrue);
    expect(generator.receivedSymbols, isTrue);
  });

  /// Verifies that disabled character categories are passed correctly.
  test('should preserve disabled character categories', () {
    // Arrange: Create a fake generator implementation.
    final generator = FakeMasterPasswordGenerator();

    // Act: Request a password using only lowercase letters and digits.
    generator.generate(
      length: 16,
      includeUppercase: false,
      includeLowercase: true,
      includeDigits: true,
      includeSymbols: false,
    );

    // Assert: Verify the requested character categories.
    expect(generator.receivedUppercase, isFalse);
    expect(generator.receivedLowercase, isTrue);
    expect(generator.receivedDigits, isTrue);
    expect(generator.receivedSymbols, isFalse);
  });
}

/// Fake implementation used to test the generator contract.
///
/// This class does not generate cryptographically secure passwords.
/// It only records the parameters received by the contract.
class FakeMasterPasswordGenerator implements MasterPasswordGenerator {
  /// Stores the last requested password length.
  int? receivedLength;

  /// Stores whether uppercase letters were requested.
  bool? receivedUppercase;

  /// Stores whether lowercase letters were requested.
  bool? receivedLowercase;

  /// Stores whether digits were requested.
  bool? receivedDigits;

  /// Stores whether symbols were requested.
  bool? receivedSymbols;

  /// Returns a fixed value after recording the requested parameters.
  @override
  String generate({
    required int length,
    required bool includeUppercase,
    required bool includeLowercase,
    required bool includeDigits,
    required bool includeSymbols,
  }) {
    receivedLength = length;
    receivedUppercase = includeUppercase;
    receivedLowercase = includeLowercase;
    receivedDigits = includeDigits;
    receivedSymbols = includeSymbols;

    return 'GeneratedPassword123!';
  }
}