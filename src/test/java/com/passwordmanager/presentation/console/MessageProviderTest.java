
package com.passwordmanager.presentation.console;

import com.passwordmanager.domain.model.Language;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for the MessageProvider class.
 *
 * <p>These tests verify that MessageProvider correctly returns
 * the expected messages according to the language selected
 * during its construction.</p>
 *
 * <p>The tests cover English and Spanish translations,
 * password generation messages, master password messages,
 * password space menu messages, password space unlocking
 * messages, and invalid input handling.</p>
 *
 * <p>Each test follows the Arrange, Act, Assert (AAA) pattern
 * to keep the test structure clear and easy to understand.</p>
 */
class MessageProviderTest {

    /**
     * Verifies that the welcome message is returned in English
     * when the provider is configured with the English language.
     */
    @Test
    void shouldReturnEnglishWelcomeMessage() {

        // Arrange:
        // Create a MessageProvider configured to use English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act:
        // Retrieve the welcome message using its translation key.
        String message = messageProvider.getMessage("welcome");

        // Assert:
        // Verify that the returned message matches the expected English text.
        assertEquals("Welcome to Password Manager!", message);
    }

    /**
     * Verifies that the welcome message is returned in Spanish
     * when the provider is configured with the Spanish language.
     */
    @Test
    void shouldReturnSpanishWelcomeMessage() {

        // Arrange:
        // Create a MessageProvider configured to use Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act:
        // Retrieve the welcome message using its translation key.
        String message = messageProvider.getMessage("welcome");

        // Assert:
        // Verify that the returned message matches the expected Spanish text.
        assertEquals("¡Bienvenido a Password Manager!", message);
    }

    /**
     * Verifies that the language selection message is returned in English.
     */
    @Test
    void shouldReturnEnglishLanguageSelectionMessage() {

        // Arrange:
        // Configure the message provider to use English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act:
        // Retrieve the language selection message.
        String message = messageProvider.getMessage("select_language");

        // Assert:
        // Verify the exact English translation.
        assertEquals("Select your language:", message);
    }

    /**
     * Verifies that the language selection message is returned in Spanish.
     */
    @Test
    void shouldReturnSpanishLanguageSelectionMessage() {

        // Arrange:
        // Configure the message provider to use Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act:
        // Retrieve the language selection message.
        String message = messageProvider.getMessage("select_language");

        // Assert:
        // Verify the exact Spanish translation.
        assertEquals("Selecciona tu idioma:", message);
    }

    /**
     * Verifies that an IllegalArgumentException is thrown
     * when an unknown message key is requested.
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenMessageKeyIsUnknown() {

        // Arrange:
        // Create a valid message provider.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert:
        // Request a key that does not exist and verify that
        // the provider rejects the unsupported key.
        assertThrows(
                IllegalArgumentException.class,
                () -> messageProvider.getMessage("unknown_key")
        );
    }

    /**
     * Verifies that the constructor rejects a null language.
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenLanguageIsNull() {

        // Act and Assert:
        // Attempt to create a MessageProvider without a valid language.
        // The constructor must reject the null dependency.
        assertThrows(
                IllegalArgumentException.class,
                () -> new MessageProvider(null)
        );
    }

    /**
     * Verifies that password generation validation messages
     * are correctly returned in English.
     */
    @Test
    void shouldReturnPasswordGenerationValidationMessagesInEnglish() {

        // Arrange:
        // Configure the provider to return English translations.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert:
        // Verify the messages displayed when the password length,
        // yes/no answer, or selected character categories are invalid.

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
     * Verifies that password generation validation messages
     * are correctly returned in Spanish.
     */
    @Test
    void shouldReturnPasswordGenerationValidationMessagesInSpanish() {

        // Arrange:
        // Configure the provider to return Spanish translations.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act and Assert:
        // Verify the Spanish messages for invalid password length,
        // invalid yes/no answers, and missing character categories.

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
     * Verifies that the instruction to press Enter
     * is correctly returned in English.
     */
    @Test
    void shouldReturnPressEnterMessageInEnglish() {

        // Arrange:
        // Configure the provider to use English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act:
        // Retrieve the instruction displayed before returning
        // to the main menu.
        String message =
                messageProvider.getMessage("press_enter_to_continue");

        // Assert:
        // Verify the expected English instruction.
        assertEquals(
                "Press Enter to return to the main menu.",
                message
        );
    }

    /**
     * Verifies that the instruction to press Enter
     * is correctly returned in Spanish.
     */
    @Test
    void shouldReturnPressEnterMessageInSpanish() {

        // Arrange:
        // Configure the provider to use Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act:
        // Retrieve the instruction displayed before returning
        // to the main menu.
        String message =
                messageProvider.getMessage("press_enter_to_continue");

        // Assert:
        // Verify the expected Spanish instruction.
        assertEquals(
                "Pulsa Enter para volver al menú principal.",
                message
        );
    }

    /**
     * Verifies that master password validation messages
     * are correctly returned in English.
     */
    @Test
    void shouldReturnMasterPasswordValidationMessagesInEnglish() {

        // Arrange:
        // Configure the provider to use English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert:
        // Verify all master password validation requirement messages.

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

    /**
     * Verifies that master password validation messages
     * are correctly returned in Spanish.
     */
    @Test
    void shouldReturnMasterPasswordValidationMessagesInSpanish() {

        // Arrange:
        // Configure the provider to use Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act and Assert:
        // Verify all Spanish master password validation messages.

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

    /**
     * Verifies that master password menu messages
     * are correctly returned in English.
     */
    @Test
    void shouldReturnMasterPasswordMenuMessagesInEnglish() {

        // Arrange:
        // Configure the provider to use English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert:
        // Verify the title, available options, and selection prompt
        // of the master password menu.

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

    /**
     * Verifies that master password menu messages
     * are correctly returned in Spanish.
     */
    @Test
    void shouldReturnMasterPasswordMenuMessagesInSpanish() {

        // Arrange:
        // Configure the provider to use Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act and Assert:
        // Verify the Spanish title, available options,
        // and selection prompt of the master password menu.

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

    /**
     * Verifies that manual master password creation messages
     * are correctly returned in English.
     */
    @Test
    void shouldReturnManualMasterPasswordMessagesInEnglish() {

        // Arrange:
        // Configure the provider to use English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert:
        // Verify all messages required during manual master password creation.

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

    /**
     * Verifies that manual master password creation messages
     * are correctly returned in Spanish.
     */
    @Test
    void shouldReturnManualMasterPasswordMessagesInSpanish() {

        // Arrange:
        // Configure the provider to use Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act and Assert:
        // Verify all Spanish messages required during manual
        // master password creation.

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

    /**
     * Verifies that the automatic master password generation
     * message is correctly returned in English.
     */
    @Test
    void shouldReturnAutomaticMasterPasswordMessagesInEnglish() {

        // Arrange:
        // Configure the provider to use English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act:
        // Retrieve the automatic master password generation message.
        String message =
                messageProvider.getMessage("master_password_generated");

        // Assert:
        // Verify the exact English message.
        assertEquals(
                "Automatic password generated. Copy it to a safe place and press Enter to continue.",
                message
        );
    }

    /**
     * Verifies that the automatic master password generation
     * message is correctly returned in Spanish.
     */
    @Test
    void shouldReturnAutomaticMasterPasswordMessagesInSpanish() {

        // Arrange:
        // Configure the provider to use Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act:
        // Retrieve the automatic master password generation message.
        String message =
                messageProvider.getMessage("master_password_generated");

        // Assert:
        // Verify the exact Spanish message.
        assertEquals(
                "Contraseña automática generada. Cópiala en algún lugar seguro y pulsa Enter para continuar.",
                message
        );
    }

    /**
     * Verifies that all password space menu messages
     * are correctly returned in English.
     *
     * <p>This test covers the menu title, the four password
     * management options, and the option to return to the main menu.</p>
     */
    @Test
    void shouldReturnPasswordSpaceMenuMessagesInEnglish() {

        // Arrange:
        // Configure the provider to use English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert:
        // Retrieve and verify every translation used by PasswordSpaceMenu.

        assertEquals(
                "PASSWORD SPACE MENU",
                messageProvider.getMessage("password_space_menu_title")
        );

        assertEquals(
                "View saved passwords",
                messageProvider.getMessage("view_saved_passwords")
        );

        assertEquals(
                "Add a new password",
                messageProvider.getMessage("add_new_password")
        );

        assertEquals(
                "Edit a saved password",
                messageProvider.getMessage("edit_saved_password")
        );

        assertEquals(
                "Delete a saved password",
                messageProvider.getMessage("delete_saved_password")
        );

        assertEquals(
                "Back to main menu",
                messageProvider.getMessage("back_to_main_menu")
        );
    }

    /**
     * Verifies that all password space menu messages
     * are correctly returned in Spanish.
     *
     * <p>This test covers the Spanish menu title, the four password
     * management options, and the option to return to the main menu.</p>
     */
    @Test
    void shouldReturnPasswordSpaceMenuMessagesInSpanish() {

        // Arrange:
        // Configure the provider to use Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act and Assert:
        // Retrieve and verify every Spanish translation used
        // by PasswordSpaceMenu.

        assertEquals(
                "MENÚ DEL ESPACIO DE CONTRASEÑAS",
                messageProvider.getMessage("password_space_menu_title")
        );

        assertEquals(
                "Ver contraseñas guardadas",
                messageProvider.getMessage("view_saved_passwords")
        );

        assertEquals(
                "Añadir una contraseña",
                messageProvider.getMessage("add_new_password")
        );

        assertEquals(
                "Modificar una contraseña",
                messageProvider.getMessage("edit_saved_password")
        );

        assertEquals(
                "Eliminar una contraseña",
                messageProvider.getMessage("delete_saved_password")
        );

        assertEquals(
                "Volver al menú principal",
                messageProvider.getMessage("back_to_main_menu")
        );
    }

    // ---------------------------------------------------------
    // Password space unlocking tests
    // ---------------------------------------------------------

    /**
     * Verifies that the password space unlocking prompt
     * is correctly returned in English.
     */
    @Test
    void shouldReturnVaultUnlockPromptInEnglish() {

        // Arrange:
        // Configure the provider to use English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act:
        // Retrieve the prompt displayed when opening an existing vault.
        String message = messageProvider.getMessage(
                "enter_master_password_to_unlock"
        );

        // Assert:
        // Verify the exact English unlocking prompt.
        assertEquals(
                "Enter your master password to open your password space:",
                message
        );
    }

    /**
     * Verifies that the password space unlocking prompt
     * is correctly returned in Spanish.
     */
    @Test
    void shouldReturnVaultUnlockPromptInSpanish() {

        // Arrange:
        // Configure the provider to use Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act:
        // Retrieve the prompt displayed when opening an existing vault.
        String message = messageProvider.getMessage(
                "enter_master_password_to_unlock"
        );

        // Assert:
        // Verify the exact Spanish unlocking prompt.
        assertEquals(
                "Introduce tu contraseña maestra para abrir tu espacio de contraseñas:",
                message
        );
    }

    /**
     * Verifies that the successful vault unlocking message
     * is correctly returned in English.
     */
    @Test
    void shouldReturnVaultUnlockedMessageInEnglish() {

        // Arrange:
        // Configure the provider to use English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act:
        // Retrieve the message displayed after successful authentication.
        String message = messageProvider.getMessage("vault_unlocked");

        // Assert:
        // Verify the exact English success message.
        assertEquals(
                "Password space opened successfully.",
                message
        );
    }

    /**
     * Verifies that the successful vault unlocking message
     * is correctly returned in Spanish.
     */
    @Test
    void shouldReturnVaultUnlockedMessageInSpanish() {

        // Arrange:
        // Configure the provider to use Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act:
        // Retrieve the message displayed after successful authentication.
        String message = messageProvider.getMessage("vault_unlocked");

        // Assert:
        // Verify the exact Spanish success message.
        assertEquals(
                "Espacio de contraseñas abierto correctamente.",
                message
        );
    }

    /**
     * Verifies that the incorrect master password message
     * is correctly returned in English.
     */
    @Test
    void shouldReturnIncorrectMasterPasswordMessageInEnglish() {

        // Arrange:
        // Configure the provider to use English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act:
        // Retrieve the message displayed after failed authentication.
        String message = messageProvider.getMessage(
                "incorrect_master_password"
        );

        // Assert:
        // Verify the exact English authentication error message.
        assertEquals(
                "Incorrect master password. Please try again.",
                message
        );
    }

    /**
     * Verifies that the incorrect master password message
     * is correctly returned in Spanish.
     */
    @Test
    void shouldReturnIncorrectMasterPasswordMessageInSpanish() {

        // Arrange:
        // Configure the provider to use Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act:
        // Retrieve the message displayed after failed authentication.
        String message = messageProvider.getMessage(
                "incorrect_master_password"
        );

        // Assert:
        // Verify the exact Spanish authentication error message.
        assertEquals(
                "Contraseña maestra incorrecta. Inténtalo de nuevo.",
                message
        );
    }

    /**
     * Verifies that the missing password space message
     * is correctly returned in English.
     */
    @Test
    void shouldReturnVaultNotFoundMessageInEnglish() {

        // Arrange:
        // Configure the provider to use English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act:
        // Retrieve the message displayed when no vault exists.
        String message = messageProvider.getMessage("vault_not_found");

        // Assert:
        // Verify the exact English message.
        assertEquals(
                "No password space was found.",
                message
        );
    }

    /**
     * Verifies that the missing password space message
     * is correctly returned in Spanish.
     */
    @Test
    void shouldReturnVaultNotFoundMessageInSpanish() {

        // Arrange:
        // Configure the provider to use Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act:
        // Retrieve the message displayed when no vault exists.
        String message = messageProvider.getMessage("vault_not_found");

        // Assert:
        // Verify the exact Spanish message.
        assertEquals(
                "No se encontró ningún espacio de contraseñas.",
                message
        );
    }


    /**
     * Verifies that the saved credentials title is returned in English.
     *
     * <p>This test ensures that the message provider returns the correct
     * English translation when the selected language is ENGLISH.</p>
     */
    @Test
    void shouldReturnSavedCredentialsTitleInEnglish() {

        // Arrange: create a message provider configured for English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act: retrieve the saved credentials title.
        String message =
                messageProvider.getMessage("saved_credentials_title");

        // Assert: verify that the expected English title is returned.
        assertEquals("SAVED PASSWORDS", message);
    }

    /**
     * Verifies that the saved credentials title is returned in Spanish.
     *
     * <p>This test ensures that the message provider returns the correct
     * Spanish translation when the selected language is SPANISH.</p>
     */
    @Test
    void shouldReturnSavedCredentialsTitleInSpanish() {

        // Arrange: create a message provider configured for Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act: retrieve the saved credentials title.
        String message =
                messageProvider.getMessage("saved_credentials_title");

        // Assert: verify that the expected Spanish title is returned.
        assertEquals("CONTRASEÑAS GUARDADAS", message);
    }

    /**
     * Verifies that the empty credentials message is returned in English.
     *
     * <p>This test ensures that users receive an informative message
     * when no saved credentials are available.</p>
     */
    @Test
    void shouldReturnNoSavedCredentialsMessageInEnglish() {

        // Arrange: create a message provider configured for English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act: retrieve the empty credentials message.
        String message =
                messageProvider.getMessage("no_saved_credentials");

        // Assert: verify that the expected English message is returned.
        assertEquals("No saved passwords found.", message);
    }

    /**
     * Verifies that the empty credentials message is returned in Spanish.
     *
     * <p>This test ensures that Spanish-speaking users receive an
     * informative message when no saved credentials are available.</p>
     */
    @Test
    void shouldReturnNoSavedCredentialsMessageInSpanish() {

        // Arrange: create a message provider configured for Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act: retrieve the empty credentials message.
        String message =
                messageProvider.getMessage("no_saved_credentials");

        // Assert: verify that the expected Spanish message is returned.
        assertEquals("No hay contraseñas guardadas.", message);
    }

    /**
     * Verifies that all credential display labels are returned in English.
     *
     * <p>This test checks the translations used when displaying saved
     * credential information in the console.</p>
     */
    @Test
    void shouldReturnCredentialLabelsInEnglish() {

        // Arrange: create a message provider configured for English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act: retrieve all labels used to display credential information.
        String service =
                messageProvider.getMessage("credential_service");

        String username =
                messageProvider.getMessage("credential_username");

        String notes =
                messageProvider.getMessage("credential_notes");

        String hidden =
                messageProvider.getMessage("hidden_password");

        // Assert: verify that every label has the expected English translation.
        assertEquals("Service", service);
        assertEquals("Username", username);
        assertEquals("Notes", notes);
        assertEquals("Hidden", hidden);
    }

    /**
     * Verifies that all credential display labels are returned in Spanish.
     *
     * <p>This test checks the Spanish translations used when displaying
     * saved credential information in the console.</p>
     */
    @Test
    void shouldReturnCredentialLabelsInSpanish() {

        // Arrange: create a message provider configured for Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act: retrieve all labels used to display credential information.
        String service =
                messageProvider.getMessage("credential_service");

        String username =
                messageProvider.getMessage("credential_username");

        String notes =
                messageProvider.getMessage("credential_notes");

        String hidden =
                messageProvider.getMessage("hidden_password");

        // Assert: verify that every label has the expected Spanish translation.
        assertEquals("Servicio", service);
        assertEquals("Usuario", username);
        assertEquals("Notas", notes);
        assertEquals("Oculta", hidden);
    }


    /**
     * Verifies that the service input message is returned in English.
     */
    @Test
    void shouldReturnCredentialEnterServiceMessageInEnglish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act
        String message =
                messageProvider.getMessage("credential_enter_service");

        // Assert
        assertEquals("Enter service name:", message);
    }

    /**
     * Verifies that the service input message is returned in Spanish.
     */
    @Test
    void shouldReturnCredentialEnterServiceMessageInSpanish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String message =
                messageProvider.getMessage("credential_enter_service");

        // Assert
        assertEquals("Introduce el nombre del servicio:", message);
    }

    /**
     * Verifies that the username input message is returned in English.
     */
    @Test
    void shouldReturnCredentialEnterUsernameMessageInEnglish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act
        String message =
                messageProvider.getMessage("credential_enter_username");

        // Assert
        assertEquals("Enter username:", message);
    }

    /**
     * Verifies that the username input message is returned in Spanish.
     */
    @Test
    void shouldReturnCredentialEnterUsernameMessageInSpanish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String message =
                messageProvider.getMessage("credential_enter_username");

        // Assert
        assertEquals("Introduce el nombre de usuario:", message);
    }

    /**
     * Verifies that the password input message is returned in English.
     */
    @Test
    void shouldReturnCredentialEnterPasswordMessageInEnglish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act
        String message =
                messageProvider.getMessage("credential_enter_password");

        // Assert
        assertEquals("Enter password:", message);
    }

    /**
     * Verifies that the password input message is returned in Spanish.
     */
    @Test
    void shouldReturnCredentialEnterPasswordMessageInSpanish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String message =
                messageProvider.getMessage("credential_enter_password");

        // Assert
        assertEquals("Introduce la contraseña:", message);
    }

    /**
     * Verifies that the optional notes input message is returned in English.
     */
    @Test
    void shouldReturnCredentialEnterNotesMessageInEnglish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act
        String message =
                messageProvider.getMessage("credential_enter_notes");

        // Assert
        assertEquals("Enter notes (optional):", message);
    }

    /**
     * Verifies that the optional notes input message is returned in Spanish.
     */
    @Test
    void shouldReturnCredentialEnterNotesMessageInSpanish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String message =
                messageProvider.getMessage("credential_enter_notes");

        // Assert
        assertEquals("Introduce notas (opcional):", message);
    }


    /**
     * Verifies that the credential creation success message
     * is returned in English.
     */
    @Test
    void shouldReturnCredentialCreatedMessageInEnglish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act
        String message =
                messageProvider.getMessage("credential_created");

        // Assert
        assertEquals("Credential saved successfully.", message);
    }

    /**
     * Verifies that the credential creation success message
     * is returned in Spanish.
     */
    @Test
    void shouldReturnCredentialCreatedMessageInSpanish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String message =
                messageProvider.getMessage("credential_created");

        // Assert
        assertEquals("Credencial guardada correctamente.", message);
    }

    /**
     * Verifies that the credential creation error message
     * is returned in English.
     */
    @Test
    void shouldReturnCredentialCreationErrorMessageInEnglish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act
        String message =
                messageProvider.getMessage("credential_creation_error");

        // Assert
        assertEquals("Could not save the credential.", message);
    }

    /**
     * Verifies that the credential creation error message
     * is returned in Spanish.
     */
    @Test
    void shouldReturnCredentialCreationErrorMessageInSpanish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String message =
                messageProvider.getMessage("credential_creation_error");

        // Assert
        assertEquals("No se pudo guardar la credencial.", message);
    }

    /**
     * Verifies that the view password option is displayed in English.
     */
    @Test
    void shouldReturnViewPasswordOptionInEnglish() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act
        String message =
                messageProvider.getMessage("view_password_option");

        // Assert
        assertEquals("View a password", message);
    }

    /**
     * Verifies that the view password option is displayed in Spanish.
     */
    @Test
    void shouldReturnViewPasswordOptionInSpanish() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String message =
                messageProvider.getMessage("view_password_option");

        // Assert
        assertEquals("Ver una contraseña", message);
    }

    /**
     * Verifies that the back to credentials message is displayed in English.
     */
    @Test
    void shouldReturnBackToCredentialsMessageInEnglish() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act
        String message =
                messageProvider.getMessage("back_to_credentials");

        // Assert
        assertEquals("Back to password space menu", message);
    }

    /**
     * Verifies that the back to credentials message is displayed in Spanish.
     */
    @Test
    void shouldReturnBackToCredentialsMessageInSpanish() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String message =
                messageProvider.getMessage("back_to_credentials");

        // Assert
        assertEquals("Volver al menú de espacio de contraseñas", message);
    }

    /**
     * Verifies that the credential number prompt is displayed in English.
     */
    @Test
    void shouldReturnEnterCredentialNumberMessageInEnglish() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act
        String message =
                messageProvider.getMessage("enter_credential_number");

        // Assert
        assertEquals("Enter the credential number:", message);
    }

    /**
     * Verifies that the credential number prompt is displayed in Spanish.
     */
    @Test
    void shouldReturnEnterCredentialNumberMessageInSpanish() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String message =
                messageProvider.getMessage("enter_credential_number");

        // Assert
        assertEquals("Introduce el número de la credencial:", message);
    }

    /**
     * Verifies that the credential not found message is displayed in English.
     */
    @Test
    void shouldReturnCredentialNotFoundMessageInEnglish() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act
        String message =
                messageProvider.getMessage("credential_not_found");

        // Assert
        assertEquals("Credential not found.", message);
    }

    /**
     * Verifies that the credential not found message is displayed in Spanish.
     */
    @Test
    void shouldReturnCredentialNotFoundMessageInSpanish() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String message =
                messageProvider.getMessage("credential_not_found");

        // Assert
        assertEquals("No se encontró la credencial.", message);
    }

    /**
     * Verifies that the revealed password label is displayed in English.
     */
    @Test
    void shouldReturnRevealedPasswordLabelInEnglish() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act
        String message =
                messageProvider.getMessage("revealed_password");

        // Assert
        assertEquals("Password", message);
    }

    /**
     * Verifies that the revealed password label is displayed in Spanish.
     */
    @Test
    void shouldReturnRevealedPasswordLabelInSpanish() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String message =
                messageProvider.getMessage("revealed_password");

        // Assert
        assertEquals("Contraseña", message);
    }

    /**
     * Verifies that the press Enter instruction is displayed in English.
     */
    @Test
    void shouldReturnPressEnterToReturnMessageInEnglish() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act
        String message =
                messageProvider.getMessage("press_enter_to_return");

        // Assert
        assertEquals("Press Enter to return.", message);
    }

    /**
     * Verifies that the press Enter instruction is displayed in Spanish.
     */
    @Test
    void shouldReturnPressEnterToReturnMessageInSpanish() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String message =
                messageProvider.getMessage("press_enter_to_return");

        // Assert
        assertEquals("Pulsa Enter para volver.", message);
    }


    /**
     * Verifies that the password editing prompt is returned in English.
     *
     * <p>This test ensures that users can confirm whether they want
     * to replace the password associated with a saved credential.</p>
     */
    @Test
    void shouldReturnPasswordEditingPromptInEnglish() {

        // Arrange: create a message provider configured for English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act: retrieve the password editing prompt.
        String message = messageProvider.getMessage("edit_password_prompt");

        // Assert: verify that the expected English message is returned.
        assertEquals(
                "Do you want to change the password? (Y/N)",
                message
        );
    }

    /**
     * Verifies that the password editing prompt is returned in Spanish.
     *
     * <p>This test ensures that Spanish-speaking users receive
     * the correct translated confirmation message.</p>
     */
    @Test
    void shouldReturnPasswordEditingPromptInSpanish() {

        // Arrange: create a message provider configured for Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act: retrieve the password editing prompt.
        String message = messageProvider.getMessage("edit_password_prompt");

        // Assert: verify that the expected Spanish message is returned.
        assertEquals(
                "¿Quieres cambiar la contraseña? (S/N)",
                message
        );
    }

    /**
     * Verifies that the notes editing prompt is returned in English.
     *
     * <p>This test ensures that users can choose whether to modify
     * the description associated with a saved credential.</p>
     */
    @Test
    void shouldReturnNotesEditingPromptInEnglish() {

        // Arrange: create a message provider configured for English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act: retrieve the notes editing prompt.
        String message = messageProvider.getMessage("edit_notes_prompt");

        // Assert: verify that the expected English message is returned.
        assertEquals(
                "Do you want to change the description? (Y/N)",
                message
        );
    }

    /**
     * Verifies that the notes editing prompt is returned in Spanish.
     *
     * <p>This test ensures that Spanish-speaking users receive
     * the correct translated description editing prompt.</p>
     */
    @Test
    void shouldReturnNotesEditingPromptInSpanish() {

        // Arrange: create a message provider configured for Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act: retrieve the notes editing prompt.
        String message = messageProvider.getMessage("edit_notes_prompt");

        // Assert: verify that the expected Spanish message is returned.
        assertEquals(
                "¿Quieres cambiar la descripción? (S/N)",
                message
        );
    }

    /**
     * Verifies that the new password input prompt is returned in English.
     *
     * <p>This test ensures that the application requests the replacement
     * password using the correct English message.</p>
     */
    @Test
    void shouldReturnNewPasswordPromptInEnglish() {

        // Arrange: create a message provider configured for English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act: retrieve the new password input prompt.
        String message =
                messageProvider.getMessage("credential_enter_new_password");

        // Assert: verify that the expected English message is returned.
        assertEquals(
                "Enter the new password:",
                message
        );
    }

    /**
     * Verifies that the new password input prompt is returned in Spanish.
     *
     * <p>This test ensures that the application requests the replacement
     * password using the correct Spanish message.</p>
     */
    @Test
    void shouldReturnNewPasswordPromptInSpanish() {

        // Arrange: create a message provider configured for Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act: retrieve the new password input prompt.
        String message =
                messageProvider.getMessage("credential_enter_new_password");

        // Assert: verify that the expected Spanish message is returned.
        assertEquals(
                "Introduce la nueva contraseña:",
                message
        );
    }

    /**
     * Verifies that the new description input prompt is returned in English.
     *
     * <p>This test ensures that users receive the correct message
     * when entering replacement notes for a credential.</p>
     */
    @Test
    void shouldReturnNewNotesPromptInEnglish() {

        // Arrange: create a message provider configured for English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act: retrieve the new description input prompt.
        String message =
                messageProvider.getMessage("credential_enter_new_notes");

        // Assert: verify that the expected English message is returned.
        assertEquals(
                "Enter the new description:",
                message
        );
    }

    /**
     * Verifies that the new description input prompt is returned in Spanish.
     *
     * <p>This test ensures that Spanish-speaking users receive
     * the correct message when entering replacement notes.</p>
     */
    @Test
    void shouldReturnNewNotesPromptInSpanish() {

        // Arrange: create a message provider configured for Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act: retrieve the new description input prompt.
        String message =
                messageProvider.getMessage("credential_enter_new_notes");

        // Assert: verify that the expected Spanish message is returned.
        assertEquals(
                "Introduce la nueva descripción:",
                message
        );
    }

    /**
     * Verifies that the credential update success message is returned in English.
     *
     * <p>Arrange: Create a MessageProvider configured for English.</p>
     * <p>Act: Request the credential update success message.</p>
     * <p>Assert: Verify that the expected English message is returned.</p>
     */
    @Test
    void shouldReturnCredentialUpdatedMessageInEnglish() {
        // Arrange
        MessageProvider messageProvider = new MessageProvider(Language.ENGLISH);

        // Act
        String result = messageProvider.getMessage("credential_updated");

        // Assert
        assertEquals("Credential updated successfully.", result);
    }

    /**
     * Verifies that the credential update success message is returned in Spanish.
     *
     * <p>Arrange: Create a MessageProvider configured for Spanish.</p>
     * <p>Act: Request the credential update success message.</p>
     * <p>Assert: Verify that the expected Spanish message is returned.</p>
     */
    @Test
    void shouldReturnCredentialUpdatedMessageInSpanish() {
        // Arrange
        MessageProvider messageProvider = new MessageProvider(Language.SPANISH);

        // Act
        String result = messageProvider.getMessage("credential_updated");

        // Assert
        assertEquals("Credencial actualizada correctamente.", result);
    }

    /**
     * Verifies that the credential update error message is returned in English.
     *
     * <p>Arrange: Create a MessageProvider configured for English.</p>
     * <p>Act: Request the credential update error message.</p>
     * <p>Assert: Verify that the expected English message is returned.</p>
     */
    @Test
    void shouldReturnCredentialUpdateErrorMessageInEnglish() {
        // Arrange
        MessageProvider messageProvider = new MessageProvider(Language.ENGLISH);

        // Act
        String result = messageProvider.getMessage("credential_update_error");

        // Assert
        assertEquals("Could not update the credential.", result);
    }

    /**
     * Verifies that the credential update error message is returned in Spanish.
     *
     * <p>Arrange: Create a MessageProvider configured for Spanish.</p>
     * <p>Act: Request the credential update error message.</p>
     * <p>Assert: Verify that the expected Spanish message is returned.</p>
     */
    @Test
    void shouldReturnCredentialUpdateErrorMessageInSpanish() {
        // Arrange
        MessageProvider messageProvider = new MessageProvider(Language.SPANISH);

        // Act
        String result = messageProvider.getMessage("credential_update_error");

        // Assert
        assertEquals("No se pudo actualizar la credencial.", result);
    }

    @Test
    void shouldReturnCredentialDeletionConfirmationInEnglish() {
        // Arrange
        MessageProvider messageProvider = new MessageProvider(Language.ENGLISH);

        // Act
        String message = messageProvider.getMessage("confirm_credential_deletion");

        // Assert
        assertEquals(
                "Are you sure you want to delete this credential? (Y/N)",
                message
        );
    }

    @Test
    void shouldReturnCredentialDeletionConfirmationInSpanish() {
        // Arrange
        MessageProvider messageProvider = new MessageProvider(Language.SPANISH);

        // Act
        String message = messageProvider.getMessage("confirm_credential_deletion");

        // Assert
        assertEquals(
                "¿Estás seguro de que quieres eliminar esta credencial? (S/N)",
                message
        );
    }

    @Test
    void shouldReturnCredentialDeletedMessageInEnglish() {
        // Arrange
        MessageProvider messageProvider = new MessageProvider(Language.ENGLISH);

        // Act
        String message = messageProvider.getMessage("credential_deleted");

        // Assert
        assertEquals("Credential deleted successfully.", message);
    }

    @Test
    void shouldReturnCredentialDeletedMessageInSpanish() {
        // Arrange
        MessageProvider messageProvider = new MessageProvider(Language.SPANISH);

        // Act
        String message = messageProvider.getMessage("credential_deleted");

        // Assert
        assertEquals("Credencial eliminada correctamente.", message);
    }

    @Test
    void shouldReturnCredentialDeletionCancelledMessageInEnglish() {
        // Arrange
        MessageProvider messageProvider = new MessageProvider(Language.ENGLISH);

        // Act
        String message = messageProvider.getMessage("credential_deletion_cancelled");

        // Assert
        assertEquals("Credential deletion cancelled.", message);
    }

    @Test
    void shouldReturnCredentialDeletionCancelledMessageInSpanish() {
        // Arrange
        MessageProvider messageProvider = new MessageProvider(Language.SPANISH);

        // Act
        String message = messageProvider.getMessage("credential_deletion_cancelled");

        // Assert
        assertEquals("Eliminación de credencial cancelada.", message);
    }

    @Test
    void shouldReturnCredentialDeletionErrorMessageInEnglish() {
        // Arrange
        MessageProvider messageProvider = new MessageProvider(Language.ENGLISH);

        // Act
        String message = messageProvider.getMessage("credential_deletion_error");

        // Assert
        assertEquals("Could not delete the credential.", message);
    }

    @Test
    void shouldReturnCredentialDeletionErrorMessageInSpanish() {
        // Arrange
        MessageProvider messageProvider = new MessageProvider(Language.SPANISH);

        // Act
        String message = messageProvider.getMessage("credential_deletion_error");

        // Assert
        assertEquals("No se pudo eliminar la credencial.", message);
    }

    @Test
    void shouldReturnVaultDeletionConfirmationMessageInEnglish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act
        String message =
                messageProvider.getMessage("confirm_vault_deletion");

        // Assert
        assertEquals(
                "Are you sure you want to permanently delete your entire password space and all your saved passwords? (Y/N)",
                message
        );
    }

    @Test
    void shouldReturnVaultDeletionConfirmationMessageInSpanish() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String message =
                messageProvider.getMessage("confirm_vault_deletion");

        // Assert
        assertEquals(
                "¿Estás seguro de que quieres eliminar permanentemente tu espacio de contraseñas y todas las contraseñas guardadas? (S/N)",
                message
        );
    }

    @Test
    void shouldReturnVaultDeletionCancelledMessageInEnglishAndSpanish() {
        // Arrange
        MessageProvider englishMessageProvider =
                new MessageProvider(Language.ENGLISH);
        MessageProvider spanishMessageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String englishMessage =
                englishMessageProvider.getMessage("vault_deletion_cancelled");
        String spanishMessage =
                spanishMessageProvider.getMessage("vault_deletion_cancelled");

        // Assert
        assertEquals(
                "Password space deletion cancelled.",
                englishMessage
        );
        assertEquals(
                "Eliminación del espacio de contraseñas cancelada.",
                spanishMessage
        );
    }

    @Test
    void shouldReturnVaultDeletedMessageInEnglishAndSpanish() {
        // Arrange
        MessageProvider englishMessageProvider =
                new MessageProvider(Language.ENGLISH);
        MessageProvider spanishMessageProvider =
                new MessageProvider(Language.SPANISH);

        // Act
        String englishMessage =
                englishMessageProvider.getMessage("vault_deleted");
        String spanishMessage =
                spanishMessageProvider.getMessage("vault_deleted");

        // Assert
        assertEquals(
                "Your password space has been deleted successfully. You can create a new one whenever you want.",
                englishMessage
        );
        assertEquals(
                "Tu espacio de contraseñas se ha eliminado correctamente. Ya puedes crear otro cuando quieras.",
                spanishMessage
        );
    }


}
