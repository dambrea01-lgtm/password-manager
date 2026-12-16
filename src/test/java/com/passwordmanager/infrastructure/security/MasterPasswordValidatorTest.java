
package com.passwordmanager.infrastructure.security;

// JUnit 5 annotation used to identify test methods.
import org.junit.jupiter.api.Test;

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
 * <p>Each test follows the Arrange, Act, Assert (AAA) pattern:</p>
 *
 * <ul>
 *     <li>Arrange: prepare the validator and test data.</li>
 *     <li>Act: execute the method being tested.</li>
 *     <li>Assert: verify the expected result.</li>
 * </ul>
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

        // Arrange: create a password containing lowercase letters,
        // digits and symbols, but no uppercase letters.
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

        // Arrange: create a password containing letters and symbols,
        // but no decimal digits.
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

        // Arrange: create a password containing uppercase letters,
        // lowercase letters and digits, but no symbols.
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

        // Arrange: create a password containing an internal space
        // and all required character categories.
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
                "Master password does not meet the security requirements.",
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
                "Master password does not meet the security requirements.",
                exception.getMessage()
        );
    }
}
