
package com.passwordmanager.presentation.localization;

import com.passwordmanager.domain.model.Language;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for the {@link LanguageManager} class.
 *
 * <p>These tests verify that the language manager correctly stores,
 * retrieves and updates the application's selected language.</p>
 *
 * <p>They also verify that null values are rejected when creating
 * or updating the language manager.</p>
 */
class LanguageManagerTest {

    /**
     * Language manager instance shared by the test methods.
     */
    private LanguageManager languageManager;

    /**
     * Initializes a new language manager before each test.
     *
     * <p>English is used as the default language so that tests
     * involving language changes can verify the expected behavior.</p>
     */
    @BeforeEach
    void setUp() {

        // Create a fresh language manager for each test.
        languageManager = new LanguageManager(Language.ENGLISH);
    }

    /**
     * Verifies that the constructor stores the initial language.
     *
     * <p>The language manager should use the language provided
     * during its creation as its current language.</p>
     */
    @Test
    void constructorShouldSetInitialLanguage() {

        // Arrange: define the language expected after construction.
        Language expectedLanguage = Language.ENGLISH;

        // Act: create a new manager using the expected language.
        LanguageManager manager = new LanguageManager(expectedLanguage);

        // Assert: verify that the initial language was stored correctly.
        assertEquals(
                expectedLanguage,
                manager.getCurrentLanguage(),
                "The manager should store the initial language."
        );
    }

    /**
     * Verifies that the constructor rejects a null language.
     *
     * <p>A language manager must always have a valid language.
     * Therefore, passing null during construction should result
     * in a NullPointerException.</p>
     */
    @Test
    void constructorShouldRejectNullLanguage() {

        // Arrange: define a null language to simulate invalid input.
        Language initialLanguage = null;

        // Act & Assert: verify that construction rejects the null value.
        assertThrows(
                NullPointerException.class,
                () -> new LanguageManager(initialLanguage),
                "The constructor should reject a null language."
        );
    }

    /**
     * Verifies that setLanguage updates the current language.
     *
     * <p>After changing the language, getCurrentLanguage should
     * return the newly selected language.</p>
     */
    @Test
    void setLanguageShouldUpdateCurrentLanguage() {

        // Arrange: define the language that should replace English.
        Language expectedLanguage = Language.SPANISH;

        // Act: change the current language to Spanish.
        languageManager.setLanguage(expectedLanguage);

        // Assert: verify that the new language is stored correctly.
        assertEquals(
                expectedLanguage,
                languageManager.getCurrentLanguage(),
                "The current language should be updated to Spanish."
        );
    }

    /**
     * Verifies that setLanguage rejects a null value.
     *
     * <p>Passing null must throw a NullPointerException.
     * The previously selected language must remain unchanged.</p>
     */
    @Test
    void setLanguageShouldRejectNullLanguage() {

        // Arrange: define null as an invalid replacement language.
        Language newLanguage = null;

        // Act & Assert: verify that the manager rejects the null value.
        assertThrows(
                NullPointerException.class,
                () -> languageManager.setLanguage(newLanguage),
                "The manager should reject a null replacement language."
        );

        // Assert: verify that the failed update did not change the language.
        assertEquals(
                Language.ENGLISH,
                languageManager.getCurrentLanguage(),
                "The current language should remain English after a failed update."
        );
    }
}

