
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


    /**
     * Verifies that password generation validation error messages
     * are correctly translated into English.
     *
     * <p>The test checks the messages displayed when the user enters
     * an invalid password length, provides an unsupported yes/no answer
     * or fails to select at least one character category.</p>
     */
    @Test
    void shouldReturnPasswordGenerationValidationMessagesInEnglish() {

        // Arrange: create a message provider configured for English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert: verify the English validation messages.
        assertEquals(
                "Invalid length. Enter a number greater than or equal to 16.",
                messageProvider.getMessage("invalid_password_length")
        );

        assertEquals(
                "Invalid answer. Enter y or n.",
                messageProvider.getMessage("invalid_yes_no")
        );

        assertEquals(
                "Select at least one character category.",
                messageProvider.getMessage("no_character_categories")
        );
    }

    /**
     * Verifies that password generation validation error messages
     * are correctly translated into Spanish.
     *
     * <p>The test checks the messages displayed when the user enters
     * an invalid password length, provides an unsupported yes/no answer
     * or fails to select at least one character category.</p>
     */
    @Test
    void shouldReturnPasswordGenerationValidationMessagesInSpanish() {

        // Arrange: create a message provider configured for Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act and Assert: verify the Spanish validation messages.
        assertEquals(
                "Longitud no válida. Introduce un número igual o superior a 16.",
                messageProvider.getMessage("invalid_password_length")
        );

        assertEquals(
                "Respuesta no válida. Introduce s o n.",
                messageProvider.getMessage("invalid_yes_no")
        );

        assertEquals(
                "Selecciona al menos una categoría de caracteres.",
                messageProvider.getMessage("no_character_categories")
        );
    }


    /**
     * Verifies that the press-enter message is correctly translated into English.
     *
     * <p>Arrange: Create a MessageProvider configured for English.</p>
     * <p>Act: Retrieve the press-enter message.</p>
     * <p>Assert: Verify that the returned message matches the expected English text.</p>
     */
    @Test
    void shouldReturnPressEnterMessageInEnglish() {

        // Arrange
        MessageProvider messageProvider = new MessageProvider(Language.ENGLISH);

        // Act
        String message = messageProvider.getMessage("press_enter_to_continue");

        // Assert
        assertEquals(
                "Press Enter to return to the main menu.",
                message
        );
    }

    /**
     * Verifies that the press-enter message is correctly translated into Spanish.
     *
     * <p>Arrange: Create a MessageProvider configured for Spanish.</p>
     * <p>Act: Retrieve the press-enter message.</p>
     * <p>Assert: Verify that the returned message matches the expected Spanish text.</p>
     */
    @Test
    void shouldReturnPressEnterMessageInSpanish() {

        // Arrange
        MessageProvider messageProvider = new MessageProvider(Language.SPANISH);

        // Act
        String message = messageProvider.getMessage("press_enter_to_continue");

        // Assert
        assertEquals(
                "Pulsa Enter para volver al menú principal.",
                message
        );
    }


}
