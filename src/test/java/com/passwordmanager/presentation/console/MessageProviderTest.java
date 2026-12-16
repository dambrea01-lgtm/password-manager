
package com.passwordmanager.presentation.console;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for the MessageProvider class.
 *
 * <p>These tests verify that messages are correctly translated
 * according to the selected language.</p>
 */
class MessageProviderTest {

    /**
     * Verifies that the English welcome message is returned.
     */
    @Test
    void shouldReturnEnglishWelcomeMessage() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act
        String message = messageProvider.getMessage("welcome");

        // Assert
        assertEquals("Welcome to Password Manager!", message);
    }

    /**
     * Verifies that the Spanish welcome message is returned.
     */
    @Test
    void shouldReturnSpanishWelcomeMessage() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String message = messageProvider.getMessage("welcome");

        // Assert
        assertEquals("¡Bienvenido a Password Manager!", message);
    }

    /**
     * Verifies that the English language selection message is returned.
     */
    @Test
    void shouldReturnEnglishLanguageSelectionMessage() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act
        String message = messageProvider.getMessage("select_language");

        // Assert
        assertEquals("Select your language:", message);
    }

    /**
     * Verifies that the Spanish language selection message is returned.
     */
    @Test
    void shouldReturnSpanishLanguageSelectionMessage() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String message = messageProvider.getMessage("select_language");

        // Assert
        assertEquals("Selecciona tu idioma:", message);
    }

    /**
     * Verifies that an invalid message key is rejected.
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenMessageKeyIsUnknown() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> messageProvider.getMessage("unknown_key")
        );
    }

    /**
     * Verifies that a null language is rejected.
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenLanguageIsNull() {

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new MessageProvider(null)
        );
    }
}
