
package com.passwordmanager.presentation.console;

import com.passwordmanager.domain.model.Language;
import org.junit.jupiter.api.Test;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for the LanguageSelector class.
 *
 * <p>These tests verify that users can select the supported languages
 * and that invalid input is handled correctly.</p>
 */
class LanguageSelectorTest {

    /**
     * Verifies that selecting option 1 returns English.
     */
    @Test
    void shouldReturnEnglishWhenUserSelectsOptionOne() {

        // Arrange
        Scanner scanner = new Scanner("1\n");
        LanguageSelector languageSelector = new LanguageSelector(scanner);

        // Act
        Language selectedLanguage = languageSelector.selectLanguage();

        // Assert
        assertEquals(Language.ENGLISH, selectedLanguage);
    }

    /**
     * Verifies that selecting option 2 returns Spanish.
     */
    @Test
    void shouldReturnSpanishWhenUserSelectsOptionTwo() {

        // Arrange
        Scanner scanner = new Scanner("2\n");
        LanguageSelector languageSelector = new LanguageSelector(scanner);

        // Act
        Language selectedLanguage = languageSelector.selectLanguage();

        // Assert
        assertEquals(Language.SPANISH, selectedLanguage);
    }

    /**
     * Verifies that the selector keeps asking for input
     * until the user enters a valid option.
     */
    @Test
    void shouldAskAgainWhenUserEntersInvalidOption() {

        // Arrange
        Scanner scanner = new Scanner("invalid\n3\n2\n");
        LanguageSelector languageSelector = new LanguageSelector(scanner);

        // Act
        Language selectedLanguage = languageSelector.selectLanguage();

        // Assert
        assertEquals(Language.SPANISH, selectedLanguage);
    }

    /**
     * Verifies that a null scanner is rejected.
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenScannerIsNull() {

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new LanguageSelector(null)
        );
    }
}
