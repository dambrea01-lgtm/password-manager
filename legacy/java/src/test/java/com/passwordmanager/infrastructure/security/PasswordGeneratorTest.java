
package com.passwordmanager.infrastructure.security;

// Import used to generate secure random values in the tests.
import java.security.SecureRandom;

// Import used to verify that the generated password contains valid characters.
import java.util.regex.Pattern;

// JUnit 5 annotation used to identify test methods.
import org.junit.jupiter.api.Test;

// Static imports provide readable assertions.
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link PasswordGenerator}.
 *
 * <p>These tests verify password generation, selected character categories,
 * minimum length validation and invalid configurations.</p>
 *
 * <p>Each test follows the Arrange, Act, Assert (AAA) pattern:</p>
 *
 * <ul>
 *     <li>Arrange: prepare the generator and test data.</li>
 *     <li>Act: execute the method being tested.</li>
 *     <li>Assert: verify the expected result.</li>
 * </ul>
 */
class PasswordGeneratorTest {

    /**
     * Verifies that a generated password has the requested length.
     */
    @Test
    void shouldGeneratePasswordWithRequestedLength() {

        // Arrange: create a generator with a secure random source.
        PasswordGenerator passwordGenerator =
                new PasswordGenerator(new SecureRandom());

        int expectedLength = 20;

        // Act: generate a password using all available character categories.
        String password = passwordGenerator.generate(
                expectedLength,
                true,
                true,
                true,
                true
        );

        // Assert: verify that the generated password has the requested length.
        assertEquals(expectedLength, password.length());
    }

    /**
     * Verifies that generated passwords contain at least one character
     * from every selected category.
     */
    @Test
    void shouldIncludeAtLeastOneCharacterFromEverySelectedCategory() {

        // Arrange: create a generator and define patterns for each category.
        PasswordGenerator passwordGenerator =
                new PasswordGenerator(new SecureRandom());

        // Act: generate a password with all four categories enabled.
        String password = passwordGenerator.generate(
                24,
                true,
                true,
                true,
                true
        );

        // Assert: verify that every selected category is represented.
        assertTrue(Pattern.compile("[A-Z]").matcher(password).find());
        assertTrue(Pattern.compile("[a-z]").matcher(password).find());
        assertTrue(Pattern.compile("[0-9]").matcher(password).find());
        assertTrue(Pattern.compile("[!@#$%^&*()\\-_=+\\[\\]{};:,.?]")
                .matcher(password).find());
    }

    /**
     * Verifies that unselected character categories are not included
     * in the generated password.
     */
    @Test
    void shouldExcludeUnselectedCharacterCategories() {

        // Arrange: create a generator.
        PasswordGenerator passwordGenerator =
                new PasswordGenerator(new SecureRandom());

        // Act: generate a password using lowercase letters and digits only.
        String password = passwordGenerator.generate(
                20,
                false,
                true,
                true,
                false
        );

        // Assert: verify that uppercase letters and symbols are absent.
        assertFalse(Pattern.compile("[A-Z]").matcher(password).find());
        assertFalse(Pattern.compile("[!@#$%^&*()\\-_=+\\[\\]{};:,.?]")
                .matcher(password).find());

        // Verify that the selected categories are present.
        assertTrue(Pattern.compile("[a-z]").matcher(password).find());
        assertTrue(Pattern.compile("[0-9]").matcher(password).find());
    }

    /**
     * Verifies that a password can be generated when only one category
     * is selected.
     */
    @Test
    void shouldGeneratePasswordWhenOnlyOneCategoryIsSelected() {

        // Arrange: create a generator.
        PasswordGenerator passwordGenerator =
                new PasswordGenerator(new SecureRandom());

        // Act: generate a password using uppercase letters only.
        String password = passwordGenerator.generate(
                16,
                true,
                false,
                false,
                false
        );

        // Assert: verify that the password has the expected length
        // and contains only uppercase English letters.
        assertEquals(16, password.length());
        assertTrue(password.matches("[A-Z]+"));
    }

    /**
     * Verifies that the generator rejects passwords shorter
     * than the configured minimum length.
     */
    @Test
    void shouldThrowExceptionWhenPasswordLengthIsBelowMinimum() {

        // Arrange: create a generator.
        PasswordGenerator passwordGenerator =
                new PasswordGenerator(new SecureRandom());

        // Act: attempt to generate a password shorter than 16 characters.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> passwordGenerator.generate(
                        15,
                        true,
                        true,
                        true,
                        true
                )
        );

        // Assert: verify that the expected validation message is returned.
        assertEquals(
                "Password length must be at least 16 characters.",
                exception.getMessage()
        );
    }

    /**
     * Verifies that the generator rejects configurations
     * where no character category has been selected.
     */
    @Test
    void shouldThrowExceptionWhenNoCharacterCategoryIsSelected() {

        // Arrange: create a generator.
        PasswordGenerator passwordGenerator =
                new PasswordGenerator(new SecureRandom());

        // Act: attempt to generate a password without selecting any category.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> passwordGenerator.generate(
                        20,
                        false,
                        false,
                        false,
                        false
                )
        );

        // Assert: verify that the configuration is rejected.
        assertEquals(
                "At least one character category must be selected.",
                exception.getMessage()
        );
    }

    /**
     * Verifies that the generated password is not null or empty.
     */
    @Test
    void shouldReturnNonEmptyPassword() {

        // Arrange: create a generator.
        PasswordGenerator passwordGenerator =
                new PasswordGenerator(new SecureRandom());

        // Act: generate a password.
        String password = passwordGenerator.generate(
                16,
                true,
                true,
                true,
                true
        );

        // Assert: verify that the returned password is valid.
        assertNotNull(password);
        assertFalse(password.isEmpty());
    }

    /**
     * Verifies that the generator rejects a null SecureRandom dependency.
     */
    @Test
    void shouldThrowExceptionWhenSecureRandomIsNull() {

        // Act: attempt to create a generator without a random source.
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new PasswordGenerator(null)
        );

        // Assert: verify the expected validation message.
        assertEquals(
                "SecureRandom must not be null.",
                exception.getMessage()
        );
    }
}
