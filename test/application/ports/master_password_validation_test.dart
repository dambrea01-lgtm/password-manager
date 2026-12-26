import 'package:flutter_test/flutter_test.dart';
import 'package:password_manager/application/ports/master_password_validation.dart';

/// Tests for the MasterPasswordValidation application contract.
void main() {
  /// Verifies that a valid password can be validated successfully.
  test('should validate a password without throwing an exception', () {
    // Arrange: Create a fake validation implementation.
    final validator = FakeMasterPasswordValidation();

    // Act: Validate a password accepted by the fake implementation.
    expect(
          () => validator.validate('ValidPassword123!'),
      returnsNormally,
    );

    // Assert: Verify that the validation method was called.
    expect(validator.validateCallCount, 1);
  });

  /// Verifies that invalid passwords are rejected.
  test('should throw an ArgumentError for an invalid password', () {
    // Arrange: Create a fake validation implementation.
    final validator = FakeMasterPasswordValidation(
      validationErrors: ['Password does not meet the requirements.'],
    );

    // Act and Assert: Verify that invalid passwords are rejected.
    expect(
          () => validator.validate('invalid'),
      throwsArgumentError,
    );

    expect(validator.validateCallCount, 1);
  });

  /// Verifies that validation errors are returned.
  test('should return all password validation errors', () {
    // Arrange: Define the expected validation errors.
    final expectedErrors = [
      'Password must contain uppercase letters.',
      'Password must contain symbols.',
    ];

    final validator = FakeMasterPasswordValidation(
      validationErrors: expectedErrors,
    );

    // Act: Retrieve the validation errors.
    final errors = validator.getValidationErrors('invalid');

    // Assert: Verify that all expected errors are returned.
    expect(errors, expectedErrors);
    expect(validator.getErrorsCallCount, 1);
  });

  /// Verifies that a valid password produces an empty error list.
  test('should return an empty list when the password is valid', () {
    // Arrange: Create a fake validation implementation.
    final validator = FakeMasterPasswordValidation();

    // Act: Retrieve the validation errors.
    final errors = validator.getValidationErrors('ValidPassword123!');

    // Assert: Verify that no validation errors were found.
    expect(errors, isEmpty);
  });
}

/// Fake implementation used to test the validation contract.
///
/// This class simulates password validation without implementing
/// the actual security rules.
class FakeMasterPasswordValidation implements MasterPasswordValidation {
  /// Defines the validation errors returned by this fake implementation.
  final List<String> validationErrors;

  /// Tracks the number of validation method calls.
  int validateCallCount = 0;

  /// Tracks the number of validation error retrieval calls.
  int getErrorsCallCount = 0;

  /// Creates a fake validator with optional predefined errors.
  FakeMasterPasswordValidation({
    this.validationErrors = const [],
  });

  /// Simulates password validation.
  ///
  /// Throws [ArgumentError] when predefined validation errors exist.
  @override
  void validate(String password) {
    validateCallCount++;

    if (validationErrors.isNotEmpty) {
      throw ArgumentError(validationErrors.join(' '));
    }
  }

  /// Returns the predefined validation errors.
  @override
  List<String> getValidationErrors(String password) {
    getErrorsCallCount++;

    return List.unmodifiable(validationErrors);
  }
}