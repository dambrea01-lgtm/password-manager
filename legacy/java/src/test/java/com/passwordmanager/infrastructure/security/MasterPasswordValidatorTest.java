
package com.passwordmanager.infrastructure.security;

// JUnit 5 annotation used to identify test methods.
import org.junit.jupiter.api.Test;

// Import used to verify that validation error lists cannot be modified.
import java.util.List;

// Static imports provide readable assertions.
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for {@link MasterPasswordValidator}.
 *
 * <p>These tests verify that manually entered master passwords
 * satisfy the security requirements defined by the application.</p>
 *
 * <p>Each test follows the Arrange, Act, Assert (AAA) pattern.</p>
 */
class MasterPasswordValidatorTest {

    /**
     * Verifies that a password containing all required character
     * categories and the minimum length is considered valid.
     */
    @Test
    void shouldReturnTrueWhenPasswordMeetsAllRequirements() {

        // Arrange: create the validator and a valid test password.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = "StrongPassword123!".toCharArray();

        // Act: check whether the password satisfies all requirements.
        boolean result = validator.isValid(password);

        // Assert: verify that the password is considered valid.
        assertTrue(result);
    }

    /**
     * Verifies that passwords shorter than 16 characters are rejected.
     */
    @Test
    void shouldReturnFalseWhenPasswordIsTooShort() {

        // Arrange: create the validator and a password shorter than the minimum.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = "Short123!".toCharArray();

        // Act: validate the password.
        boolean result = validator.isValid(password);

        // Assert: verify that the password is rejected.
        assertFalse(result);
    }

    /**
     * Verifies that passwords without uppercase letters are rejected.
     */
    @Test
    void shouldReturnFalseWhenPasswordHasNoUppercaseLetters() {

        // Arrange: create a password without uppercase letters.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = "strongpassword123!".toCharArray();

        // Act: validate the password.
        boolean result = validator.isValid(password);

        // Assert: verify that the missing uppercase category is detected.
        assertFalse(result);
    }

    /**
     * Verifies that passwords without lowercase letters are rejected.
     */
    @Test
    void shouldReturnFalseWhenPasswordHasNoLowercaseLetters() {

        // Arrange: create a password without lowercase letters.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = "STRONGPASSWORD123!".toCharArray();

        // Act: validate the password.
        boolean result = validator.isValid(password);

        // Assert: verify that the password is rejected.
        assertFalse(result);
    }

    /**
     * Verifies that passwords without digits are rejected.
     */
    @Test
    void shouldReturnFalseWhenPasswordHasNoDigits() {

        // Arrange: create a password without digits.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = "StrongPasswordABC!".toCharArray();

        // Act: validate the password.
        boolean result = validator.isValid(password);

        // Assert: verify that the missing digit category is detected.
        assertFalse(result);
    }

    /**
     * Verifies that passwords without symbols are rejected.
     */
    @Test
    void shouldReturnFalseWhenPasswordHasNoSymbols() {

        // Arrange: create a password containing letters and digits,
        // but no symbols.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = "StrongPassword123456".toCharArray();

        // Act: validate the password.
        boolean result = validator.isValid(password);

        // Assert: verify that the missing symbol category is detected.
        assertFalse(result);
    }

    /**
     * Verifies that a null password is rejected.
     */
    @Test
    void shouldReturnFalseWhenPasswordIsNull() {

        // Arrange: create the validator.
        MasterPasswordValidator validator = new MasterPasswordValidator();

        // Act: validate a null password.
        boolean result = validator.isValid(null);

        // Assert: verify that null is considered invalid.
        assertFalse(result);
    }

    /**
     * Verifies that passwords starting with whitespace are rejected.
     */
    @Test
    void shouldReturnFalseWhenPasswordStartsWithWhitespace() {

        // Arrange: create a password with a leading space.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = " StrongPassword123!".toCharArray();

        // Act: validate the password.
        boolean result = validator.isValid(password);

        // Assert: verify that leading whitespace is rejected.
        assertFalse(result);
    }

    /**
     * Verifies that passwords ending with whitespace are rejected.
     */
    @Test
    void shouldReturnFalseWhenPasswordEndsWithWhitespace() {

        // Arrange: create a password with a trailing space.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = "StrongPassword123! ".toCharArray();

        // Act: validate the password.
        boolean result = validator.isValid(password);

        // Assert: verify that trailing whitespace is rejected.
        assertFalse(result);
    }

    /**
     * Verifies that internal spaces are allowed when all other
     * password requirements are satisfied.
     */
    @Test
    void shouldReturnTrueWhenPasswordContainsInternalSpaces() {

        // Arrange: create a password containing an internal space.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = "Strong Password 123!".toCharArray();

        // Act: validate the password.
        boolean result = validator.isValid(password);

        // Assert: verify that internal whitespace is permitted.
        assertTrue(result);
    }

    /**
     * Verifies that validation does not modify the original password array.
     */
    @Test
    void shouldNotModifyOriginalPasswordArray() {

        // Arrange: create the validator and the original password.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = "StrongPassword123!".toCharArray();

        // Create a copy to compare the original contents after validation.
        char[] originalPassword = password.clone();

        // Act: validate the password.
        validator.isValid(password);

        // Assert: verify that the original array remains unchanged.
        assertArrayEquals(originalPassword, password);
    }

    /**
     * Verifies that validate() does not throw an exception
     * when the supplied password is valid.
     */
    @Test
    void shouldNotThrowExceptionWhenPasswordIsValid() {

        // Arrange: create the validator and a valid password.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = "StrongPassword123!".toCharArray();

        // Act and Assert: verify that valid input does not cause an exception.
        validator.validate(password);
    }

    /**
     * Verifies that validate() throws an exception when the password
     * does not satisfy the required security rules.
     */
    @Test
    void shouldThrowExceptionWhenPasswordIsInvalid() {

        // Arrange: create the validator and an invalid password.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = "weakpassword".toCharArray();

        // Act: attempt to validate the invalid password.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate(password)
        );

        // Assert: verify the expected validation message.
        assertEquals(
                "Master password must contain at least 16 characters. "
                        + "Master password must contain at least one uppercase letter (A-Z). "
                        + "Master password must contain at least one digit (0-9). "
                        + "Master password must contain at least one symbol "
                        + "(e.g. @, _, !, #, $, %, &, *).",
                exception.getMessage()
        );
    }

    /**
     * Verifies that validate() rejects a null password.
     */
    @Test
    void shouldThrowExceptionWhenPasswordIsNull() {

        // Arrange: create the validator.
        MasterPasswordValidator validator = new MasterPasswordValidator();

        // Act: attempt to validate a null password.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> validator.validate(null)
        );

        // Assert: verify that null input produces the expected exception.
        assertEquals(
                "Master password must not be null.",
                exception.getMessage()
        );
    }

    /**
     * Verifies that no validation errors are returned for a valid password.
     */
    @Test
    void shouldReturnEmptyListWhenPasswordIsValid() {

        // Arrange: create the validator and a valid password.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = "StrongPassword123!".toCharArray();

        // Act: retrieve the validation errors.
        List<String> errors = validator.getValidationErrors(password);

        // Assert: verify that no errors were found.
        assertTrue(errors.isEmpty());
    }

    /**
     * Verifies that all missing character categories are reported.
     */
    @Test
    void shouldReturnAllMissingCharacterCategoryErrors() {

        // Arrange: create a password without uppercase letters,
        // digits or symbols.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = "abcdefghijklmnop".toCharArray();

        // Act: retrieve the validation errors.
        List<String> errors = validator.getValidationErrors(password);

        // Assert: verify that all missing categories are reported.
        assertTrue(errors.contains(
                "Master password must contain at least one uppercase letter (A-Z)."
        ));

        assertTrue(errors.contains(
                "Master password must contain at least one digit (0-9)."
        ));

        assertTrue(errors.contains(
                "Master password must contain at least one symbol "
                        + "(e.g. @, _, !, #, $, %, &, *)."
        ));

        // Verify that the existing lowercase category is not reported.
        assertFalse(errors.contains(
                "Master password must contain at least one lowercase letter (a-z)."
        ));
    }

    /**
     * Verifies that insufficient password length is reported.
     */
    @Test
    void shouldReturnLengthErrorWhenPasswordIsTooShort() {

        // Arrange: create a password shorter than the minimum length.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = "Short123!".toCharArray();

        // Act: retrieve the validation errors.
        List<String> errors = validator.getValidationErrors(password);

        // Assert: verify that the length requirement is reported.
        assertTrue(errors.contains(
                "Master password must contain at least 16 characters."
        ));
    }

    /**
     * Verifies that leading and trailing whitespace produce one error.
     */
    @Test
    void shouldReturnSingleWhitespaceErrorWhenPasswordStartsAndEndsWithWhitespace() {

        // Arrange: create a password with whitespace at both ends.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = " StrongPassword123! ".toCharArray();

        // Act: retrieve the validation errors.
        List<String> errors = validator.getValidationErrors(password);

        // Assert: verify that the combined whitespace requirement is reported once.
        assertEquals(
                1,
                errors.stream()
                        .filter(error -> error.equals(
                                "Master password must not start or end with whitespace."
                        ))
                        .count()
        );

        assertTrue(errors.contains(
                "Master password must not start or end with whitespace."
        ));
    }

    /**
     * Verifies that a password with only leading whitespace
     * receives the combined whitespace error.
     */
    @Test
    void shouldReturnCombinedWhitespaceErrorWhenPasswordStartsWithWhitespace() {

        // Arrange: create a password with leading whitespace.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = " StrongPassword123!".toCharArray();

        // Act: retrieve the validation errors.
        List<String> errors = validator.getValidationErrors(password);

        // Assert: verify the combined error is returned.
        assertTrue(errors.contains(
                "Master password must not start or end with whitespace."
        ));
    }

    /**
     * Verifies that a password with only trailing whitespace
     * receives the combined whitespace error.
     */
    @Test
    void shouldReturnCombinedWhitespaceErrorWhenPasswordEndsWithWhitespace() {

        // Arrange: create a password with trailing whitespace.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = "StrongPassword123! ".toCharArray();

        // Act: retrieve the validation errors.
        List<String> errors = validator.getValidationErrors(password);

        // Assert: verify the combined error is returned.
        assertTrue(errors.contains(
                "Master password must not start or end with whitespace."
        ));
    }

    /**
     * Verifies that the returned validation error list is immutable.
     */
    @Test
    void shouldReturnUnmodifiableValidationErrorsList() {

        // Arrange: create the validator and an invalid password.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = "weakpassword".toCharArray();

        // Act: retrieve the validation errors.
        List<String> errors = validator.getValidationErrors(password);

        // Assert: verify that modifying the returned list is not allowed.
        assertThrows(
                UnsupportedOperationException.class,
                () -> errors.add("Unexpected validation error.")
        );
    }

    /**
     * Verifies that retrieving validation errors does not modify
     * the original password array.
     */
    @Test
    void shouldNotModifyOriginalPasswordArrayWhenGettingValidationErrors() {

        // Arrange: create the validator and a password.
        MasterPasswordValidator validator = new MasterPasswordValidator();
        char[] password = "StrongPassword123!".toCharArray();

        // Keep a copy of the original password for comparison.
        char[] originalPassword = password.clone();

        // Act: retrieve the validation errors.
        validator.getValidationErrors(password);

        // Assert: verify that the original array remains unchanged.
        assertArrayEquals(originalPassword, password);
    }
}
