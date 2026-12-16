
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

    @Test
    void shouldThrowIllegalArgumentExceptionWhenLanguageIsNull() {
        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new MessageProvider(null)
        );
    }

    @Test
    void shouldReturnPasswordGenerationValidationMessagesInEnglish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert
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

    @Test
    void shouldReturnPasswordGenerationValidationMessagesInSpanish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act and Assert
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

    @Test
    void shouldReturnPressEnterMessageInEnglish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act
        String message =
                messageProvider.getMessage("press_enter_to_continue");

        // Assert
        assertEquals(
                "Press Enter to return to the main menu.",
                message
        );
    }

    @Test
    void shouldReturnPressEnterMessageInSpanish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String message =
                messageProvider.getMessage("press_enter_to_continue");

        // Assert
        assertEquals(
                "Pulsa Enter para volver al menú principal.",
                message
        );
    }

    @Test
    void shouldReturnMasterPasswordValidationMessagesInEnglish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert
        assertEquals(
                "Master password must contain at least 16 characters.",
                messageProvider.getMessage("master_password_min_length")
        );

        assertEquals(
                "Master password must contain at least one uppercase letter (A-Z).",
                messageProvider.getMessage("master_password_uppercase")
        );

        assertEquals(
                "Master password must contain at least one lowercase letter (a-z).",
                messageProvider.getMessage("master_password_lowercase")
        );

        assertEquals(
                "Master password must contain at least one digit (0-9).",
                messageProvider.getMessage("master_password_digit")
        );

        assertEquals(
                "Master password must contain at least one symbol (e.g. @, _, !, #, $, %, &, *).",
                messageProvider.getMessage("master_password_symbol")
        );

        assertEquals(
                "Master password must not start or end with whitespace.",
                messageProvider.getMessage("master_password_no_edge_whitespace")
        );
    }

    @Test
    void shouldReturnMasterPasswordValidationMessagesInSpanish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act and Assert
        assertEquals(
                "La contraseña maestra debe tener al menos 16 caracteres.",
                messageProvider.getMessage("master_password_min_length")
        );

        assertEquals(
                "Debe contener al menos una letra mayúscula (A-Z).",
                messageProvider.getMessage("master_password_uppercase")
        );

        assertEquals(
                "Debe contener al menos una letra minúscula (a-z).",
                messageProvider.getMessage("master_password_lowercase")
        );

        assertEquals(
                "Debe contener al menos un número (0-9).",
                messageProvider.getMessage("master_password_digit")
        );

        assertEquals(
                "Debe contener al menos un símbolo (por ejemplo: @, _, !, #, $, %, &, *).",
                messageProvider.getMessage("master_password_symbol")
        );

        assertEquals(
                "La contraseña maestra no debe comenzar ni terminar con espacios.",
                messageProvider.getMessage("master_password_no_edge_whitespace")
        );
    }

    @Test
    void shouldReturnMasterPasswordMenuMessagesInEnglish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert
        assertEquals(
                "CREATE YOUR MASTER PASSWORD",
                messageProvider.getMessage("master_password_menu_title")
        );

        assertEquals(
                "Generate a master password automatically",
                messageProvider.getMessage("generate_master_password")
        );

        assertEquals(
                "Create my own master password",
                messageProvider.getMessage("create_master_password")
        );

        assertEquals(
                "Return to main menu",
                messageProvider.getMessage("return_to_main_menu")
        );

        assertEquals(
                "Select an option:",
                messageProvider.getMessage("master_password_menu_option")
        );
    }

    @Test
    void shouldReturnMasterPasswordMenuMessagesInSpanish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act and Assert
        assertEquals(
                "CREA TU CONTRASEÑA MAESTRA",
                messageProvider.getMessage("master_password_menu_title")
        );

        assertEquals(
                "Generar una contraseña maestra automáticamente",
                messageProvider.getMessage("generate_master_password")
        );

        assertEquals(
                "Crear mi propia contraseña maestra",
                messageProvider.getMessage("create_master_password")
        );

        assertEquals(
                "Volver al menú principal",
                messageProvider.getMessage("return_to_main_menu")
        );

        assertEquals(
                "Selecciona una opción:",
                messageProvider.getMessage("master_password_menu_option")
        );
    }

    @Test
    void shouldReturnManualMasterPasswordMessagesInEnglish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert
        assertEquals(
                "Enter your master password:",
                messageProvider.getMessage("enter_master_password")
        );

        assertEquals(
                "Confirm your master password:",
                messageProvider.getMessage("confirm_master_password")
        );

        assertEquals(
                "The passwords do not match. Please try again.",
                messageProvider.getMessage("master_password_mismatch")
        );

        assertEquals(
                "Master password requirements:",
                messageProvider.getMessage("master_password_requirements")
        );

        assertEquals(
                "The master password does not meet the requirements:",
                messageProvider.getMessage("master_password_invalid")
        );

        assertEquals(
                "Master password accepted.",
                messageProvider.getMessage("master_password_validation_success")
        );

        assertEquals(
                "Master password created. Press Enter to continue.",
                messageProvider.getMessage("master_password_created")
        );
    }

    @Test
    void shouldReturnManualMasterPasswordMessagesInSpanish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act and Assert
        assertEquals(
                "Introduce tu contraseña maestra:",
                messageProvider.getMessage("enter_master_password")
        );

        assertEquals(
                "Confirma tu contraseña maestra:",
                messageProvider.getMessage("confirm_master_password")
        );

        assertEquals(
                "Las contraseñas no coinciden. Inténtalo de nuevo.",
                messageProvider.getMessage("master_password_mismatch")
        );

        assertEquals(
                "Requisitos de la contraseña maestra:",
                messageProvider.getMessage("master_password_requirements")
        );

        assertEquals(
                "La contraseña maestra no cumple los requisitos:",
                messageProvider.getMessage("master_password_invalid")
        );

        assertEquals(
                "Contraseña maestra aceptada.",
                messageProvider.getMessage("master_password_validation_success")
        );

        assertEquals(
                "Contraseña maestra creada. Pulsa Enter para continuar.",
                messageProvider.getMessage("master_password_created")
        );
    }

    @Test
    void shouldReturnAutomaticMasterPasswordMessagesInEnglish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act
        String message =
                messageProvider.getMessage("master_password_generated");

        // Assert
        assertEquals(
                "Automatic password generated. Copy it to a safe place and press Enter to continue.",
                message
        );
    }

    @Test
    void shouldReturnAutomaticMasterPasswordMessagesInSpanish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String message =
                messageProvider.getMessage("master_password_generated");

        // Assert
        assertEquals(
                "Contraseña automática generada. Cópiala en algún lugar seguro y pulsa Enter para continuar.",
                message
        );
    }
}
