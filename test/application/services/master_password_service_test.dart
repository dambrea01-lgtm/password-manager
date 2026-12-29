import 'package:flutter_test/flutter_test.dart';

import 'package:password_manager/application/ports/master_password_generator.dart';
import 'package:password_manager/application/ports/master_password_validation.dart';
import 'package:password_manager/application/services/master_password_service.dart';

/// Tests for the MasterPasswordService application service.
void main() {
  late FakeMasterPasswordGenerator generator;
  late FakeMasterPasswordValidation validation;
  late MasterPasswordService service;

  /// Creates the service and its fake dependencies before each test.
  setUp(() {
    generator = FakeMasterPasswordGenerator();
    validation = FakeMasterPasswordValidation();

    service = MasterPasswordService(
      generator: generator,
      validation: validation,
    );
  });

  /// Verifies that password generation delegates to the generator.
  test('should delegate password generation to the generator', () {
    // Arrange: Define the requested password configuration.
    const expectedPassword = 'GeneratedPassword123!';

    // Act: Generate a master password.
    final result = service.generateMasterPassword(
      length: 24,
      includeUppercase: true,
      includeLowercase: true,
      includeDigits: true,
      includeSymbols: true,
    );

    // Assert: Verify the generated password and delegated parameters.
    expect(result, expectedPassword);
    expect(generator.generateCallCount, 1);
    expect(generator.receivedLength, 24);
    expect(generator.receivedUppercase, isTrue);
    expect(generator.receivedLowercase, isTrue);
    expect(generator.receivedDigits, isTrue);
    expect(generator.receivedSymbols, isTrue);
  });

  /// Verifies that disabled character categories are forwarded correctly.
  test('should forward disabled character categories', () {
    // Arrange: Configure a request without symbols.
    // Act: Generate a master password.
    service.generateMasterPassword(
      length: 20,
      includeUppercase: true,
      includeLowercase: true,
      includeDigits: true,
      includeSymbols: false,
    );

    // Assert: Verify that the generator receives the correct options.
    expect(generator.receivedUppercase, isTrue);
    expect(generator.receivedLowercase, isTrue);
    expect(generator.receivedDigits, isTrue);
    expect(generator.receivedSymbols, isFalse);
  });

  /// Verifies that password validation delegates to the validator.
  test('should delegate password validation to the validator', () {
    // Arrange: Define a sample password.
    const password = 'ValidPassword123!';

    // Act: Validate the password.
    service.validateMasterPassword(password);

    // Assert: Verify that the validator receives the password.
    expect(validation.validateCallCount, 1);
    expect(validation.receivedPassword, password);
  });

  /// Verifies that validation errors are returned by the validator.
  test('should return password validation errors', () {
    // Arrange: Configure the expected validation errors.
    final expectedErrors = [
      'Password must contain uppercase letters.',
      'Password must contain symbols.',
    ];

    validation.validationErrors = expectedErrors;

    // Act: Retrieve the validation errors.
    final result = service.getMasterPasswordValidationErrors('invalid');

    // Assert: Verify that the validator's errors are returned.
    expect(result, expectedErrors);
    expect(validation.getErrorsCallCount, 1);
    expect(validation.receivedPassword, 'invalid');
  });

  /// Verifies that an empty error list is returned for valid passwords.
  test('should return an empty list when there are no validation errors', () {
    // Arrange: Configure the validator without errors.

    // Act: Retrieve the validation errors.
    final result = service.getMasterPasswordValidationErrors(
      'ValidPassword123!',
    );

    // Assert: Verify that the result contains no errors.
    expect(result, isEmpty);
  });
}

/// Fake generator used to test service delegation.
class FakeMasterPasswordGenerator implements MasterPasswordGenerator {
  /// Fixed password returned by the fake generator.
  static const String generatedPassword = 'GeneratedPassword123!';

  /// Number of times the generation method was called.
  int generateCallCount = 0;

  /// Last requested password length.
  int? receivedLength;

  /// Last uppercase configuration.
  bool? receivedUppercase;

  /// Last lowercase configuration.
  bool? receivedLowercase;

  /// Last digits configuration.
  bool? receivedDigits;

  /// Last symbols configuration.
  bool? receivedSymbols;

  /// Simulates master password generation.
  @override
  String generate({
    required int length,
    required bool includeUppercase,
    required bool includeLowercase,
    required bool includeDigits,
    required bool includeSymbols,
  }) {
    generateCallCount++;

    receivedLength = length;
    receivedUppercase = includeUppercase;
    receivedLowercase = includeLowercase;
    receivedDigits = includeDigits;
    receivedSymbols = includeSymbols;

    return generatedPassword;
  }
}

/// Fake validator used to test service delegation.
class FakeMasterPasswordValidation implements MasterPasswordValidation {
  /// Validation errors returned by the fake validator.
  List<String> validationErrors = [];

  /// Number of validation calls.
  int validateCallCount = 0;

  /// Number of validation error retrieval calls.
  int getErrorsCallCount = 0;

  /// Last password received by the validator.
  String? receivedPassword;

  /// Simulates master password validation.
  @override
  void validate(String password) {
    validateCallCount++;
    receivedPassword = password;

    if (validationErrors.isNotEmpty) {
      throw ArgumentError(validationErrors.join(' '));
    }
  }

  /// Returns the configured validation errors.
  @override
  List<String> getValidationErrors(String password) {
    getErrorsCallCount++;
    receivedPassword = password;

    return List.unmodifiable(validationErrors);
  }
}