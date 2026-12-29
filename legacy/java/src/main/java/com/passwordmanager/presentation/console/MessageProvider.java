
package com.passwordmanager.presentation.console;

import com.passwordmanager.domain.model.Language;

/**
 * Provides translated messages for the console application.
 *
 * <p>This class centralizes all user-facing messages and returns
 * the appropriate translation according to the language selected
 * by the user.</p>
 *
 * <p>Keeping translations in a single class avoids duplicating
 * language-dependent text throughout the presentation layer.</p>
 *
 * <p>The class is immutable because the selected language is
 * assigned during construction and cannot be changed afterwards.
 * To switch languages, a new instance must be created with the
 * desired language.</p>
 */
public class MessageProvider {

    /**
     * Stores the language used to retrieve translated messages.
     */
    private final Language language;

    /**
     * Creates a message provider for the specified language.
     *
     * @param language the language used to retrieve translated messages
     * @throws IllegalArgumentException if the language is null
     */
    public MessageProvider(Language language) {

        // Validate the dependency before assigning it to the field.
        if (language == null) {
            throw new IllegalArgumentException(
                    "Language must not be null."
            );
        }

        // Store the selected language for future message retrieval.
        this.language = language;
    }

    /**
     * Returns the translated message associated with the given key.
     *
     * @param key the identifier of the message to retrieve
     * @return the translated message associated with the given key
     * @throws IllegalArgumentException if the key is unknown
     */
    public String getMessage(String key) {

        // Select the requested message using its unique identifier.
        return switch (key) {

            case "welcome" -> switch (language) {
                case ENGLISH -> "Welcome to Password Manager!";
                case SPANISH -> "¡Bienvenido a Password Manager!";
            };

            case "select_language" -> switch (language) {
                case ENGLISH -> "Select your language:";
                case SPANISH -> "Selecciona tu idioma:";
            };

            case "english" -> "English";

            case "spanish" -> "Español";

            case "invalid_option" -> switch (language) {
                case ENGLISH -> "Invalid option. Please try again.";
                case SPANISH -> "Opción no válida. Inténtalo de nuevo.";
            };

            case "exit" -> switch (language) {
                case ENGLISH -> "Goodbye!";
                case SPANISH -> "¡Hasta pronto!";
            };

            // Main menu messages.
            case "main_menu_title" -> switch (language) {
                case ENGLISH -> "MAIN MENU";
                case SPANISH -> "MENÚ PRINCIPAL";
            };

            case "create_vault" -> switch (language) {
                case ENGLISH -> "Create my password space";
                case SPANISH -> "Crear mi espacio de contraseñas";
            };

            case "unlock_vault" -> switch (language) {
                case ENGLISH -> "Open my password space";
                case SPANISH -> "Abrir mi espacio de contraseñas";
            };

            case "delete_vault" -> switch (language) {
                case ENGLISH -> "Delete my password space";
                case SPANISH -> "Eliminar mi espacio de contraseñas";
            };

            case "generate_password" -> switch (language) {
                case ENGLISH -> "Generate password";
                case SPANISH -> "Generar contraseña";
            };

            // Password space menu messages.
            case "password_space_menu_title" -> switch (language) {
                case ENGLISH -> "PASSWORD SPACE MENU";
                case SPANISH -> "MENÚ DEL ESPACIO DE CONTRASEÑAS";
            };

            case "view_saved_passwords" -> switch (language) {
                case ENGLISH -> "View saved passwords";
                case SPANISH -> "Ver contraseñas guardadas";
            };

            case "add_new_password" -> switch (language) {
                case ENGLISH -> "Add a new password";
                case SPANISH -> "Añadir una contraseña";
            };

            case "edit_saved_password" -> switch (language) {
                case ENGLISH -> "Edit a saved password";
                case SPANISH -> "Modificar una contraseña";
            };

            case "delete_saved_password" -> switch (language) {
                case ENGLISH -> "Delete a saved password";
                case SPANISH -> "Eliminar una contraseña";
            };

            case "back_to_main_menu" -> switch (language) {
                case ENGLISH -> "Back to main menu";
                case SPANISH -> "Volver al menú principal";
            };

            // Password generator messages.
            case "password_length" -> switch (language) {
                case ENGLISH -> "Enter password length:";
                case SPANISH -> "Introduce la longitud de la contraseña:";
            };

            case "include_uppercase" -> switch (language) {
                case ENGLISH -> "Include uppercase letters? (y/n):";
                case SPANISH -> "¿Incluir letras mayúsculas? (s/n):";
            };

            case "include_lowercase" -> switch (language) {
                case ENGLISH -> "Include lowercase letters? (y/n):";
                case SPANISH -> "¿Incluir letras minúsculas? (s/n):";
            };

            case "include_digits" -> switch (language) {
                case ENGLISH -> "Include digits? (y/n):";
                case SPANISH -> "¿Incluir números? (s/n):";
            };

            case "include_symbols" -> switch (language) {
                case ENGLISH -> "Include symbols? (y/n):";
                case SPANISH -> "¿Incluir símbolos? (s/n):";
            };

            case "generated_password" -> switch (language) {
                case ENGLISH -> "Generated password:";
                case SPANISH -> "Contraseña generada:";
            };

            case "password_generation_error" -> switch (language) {
                case ENGLISH -> "Password generation failed.";
                case SPANISH -> "No se pudo generar la contraseña.";
            };

            case "invalid_password_length" -> switch (language) {
                case ENGLISH ->
                        "Invalid length. Enter a number greater than or equal to 16.";
                case SPANISH ->
                        "Longitud no válida. Introduce un número igual o superior a 16.";
            };

            case "invalid_yes_no" -> switch (language) {
                case ENGLISH -> "Invalid answer. Enter y or n.";
                case SPANISH -> "Respuesta no válida. Introduce s o n.";
            };

            case "no_character_categories" -> switch (language) {
                case ENGLISH ->
                        "Select at least one character category.";
                case SPANISH ->
                        "Selecciona al menos una categoría de caracteres.";
            };

            // Master password requirements.
            case "master_password_min_length" -> switch (language) {
                case ENGLISH ->
                        "Master password must contain at least 16 characters.";
                case SPANISH ->
                        "La contraseña maestra debe tener al menos 16 caracteres.";
            };

            case "master_password_uppercase" -> switch (language) {
                case ENGLISH ->
                        "Master password must contain at least one uppercase letter (A-Z).";
                case SPANISH ->
                        "Debe contener al menos una letra mayúscula (A-Z).";
            };

            case "master_password_lowercase" -> switch (language) {
                case ENGLISH ->
                        "Master password must contain at least one lowercase letter (a-z).";
                case SPANISH ->
                        "Debe contener al menos una letra minúscula (a-z).";
            };

            case "master_password_digit" -> switch (language) {
                case ENGLISH ->
                        "Master password must contain at least one digit (0-9).";
                case SPANISH ->
                        "Debe contener al menos un número (0-9).";
            };

            case "master_password_symbol" -> switch (language) {
                case ENGLISH ->
                        "Master password must contain at least one symbol (e.g. @, _, !, #, $, %, &, *).";
                case SPANISH ->
                        "Debe contener al menos un símbolo (por ejemplo: @, _, !, #, $, %, &, *).";
            };

            case "master_password_no_edge_whitespace" -> switch (language) {
                case ENGLISH ->
                        "Master password must not start or end with whitespace.";
                case SPANISH ->
                        "La contraseña maestra no debe comenzar ni terminar con espacios.";
            };

            // Master password menu.
            case "master_password_menu_title" -> switch (language) {
                case ENGLISH -> "CREATE YOUR MASTER PASSWORD";
                case SPANISH -> "CREA TU CONTRASEÑA MAESTRA";
            };

            case "generate_master_password" -> switch (language) {
                case ENGLISH -> "Generate a master password automatically";
                case SPANISH -> "Generar una contraseña maestra automáticamente";
            };

            case "create_master_password" -> switch (language) {
                case ENGLISH -> "Create my own master password";
                case SPANISH -> "Crear mi propia contraseña maestra";
            };

            case "return_to_main_menu" -> switch (language) {
                case ENGLISH -> "Return to main menu";
                case SPANISH -> "Volver al menú principal";
            };

            case "master_password_menu_option" -> switch (language) {
                case ENGLISH -> "Select an option:";
                case SPANISH -> "Selecciona una opción:";
            };

            // Manual master password creation.
            case "enter_master_password" -> switch (language) {
                case ENGLISH -> "Enter your master password:";
                case SPANISH -> "Introduce tu contraseña maestra:";
            };

            case "confirm_master_password" -> switch (language) {
                case ENGLISH -> "Confirm your master password:";
                case SPANISH -> "Confirma tu contraseña maestra:";
            };

            case "master_password_mismatch" -> switch (language) {
                case ENGLISH ->
                        "The passwords do not match. Please try again.";
                case SPANISH ->
                        "Las contraseñas no coinciden. Inténtalo de nuevo.";
            };

            case "master_password_requirements" -> switch (language) {
                case ENGLISH -> "Master password requirements:";
                case SPANISH -> "Requisitos de la contraseña maestra:";
            };

            case "master_password_invalid" -> switch (language) {
                case ENGLISH -> "The master password does not meet the requirements:";
                case SPANISH -> "La contraseña maestra no cumple los requisitos:";
            };

            case "master_password_validation_success" -> switch (language) {
                case ENGLISH -> "Master password accepted.";
                case SPANISH -> "Contraseña maestra aceptada.";
            };

            case "master_password_created" -> switch (language) {
                case ENGLISH ->
                        "Master password created. Press Enter to continue.";
                case SPANISH ->
                        "Contraseña maestra creada. Pulsa Enter para continuar.";
            };

            case "master_password_generated" -> switch (language) {
                case ENGLISH ->
                        "Automatic password generated. Copy it to a safe place and press Enter to continue.";
                case SPANISH ->
                        "Contraseña automática generada. Cópiala en algún lugar seguro y pulsa Enter para continuar.";
            };

            // Password space unlocking.
            case "enter_master_password_to_unlock" -> switch (language) {
                case ENGLISH ->
                        "Enter your master password to open your password space:";
                case SPANISH ->
                        "Introduce tu contraseña maestra para abrir tu espacio de contraseñas:";
            };

            case "vault_unlocked" -> switch (language) {
                case ENGLISH -> "Password space opened successfully.";
                case SPANISH -> "Espacio de contraseñas abierto correctamente.";
            };

            case "incorrect_master_password" -> switch (language) {
                case ENGLISH ->
                        "Incorrect master password. Please try again.";
                case SPANISH ->
                        "Contraseña maestra incorrecta. Inténtalo de nuevo.";
            };

            case "vault_not_found" -> switch (language) {
                case ENGLISH -> "No password space was found.";
                case SPANISH -> "No se encontró ningún espacio de contraseñas.";
            };

            // Language selection.
            case "change_language" -> switch (language) {
                case ENGLISH -> "Change language";
                case SPANISH -> "Cambiar idioma";
            };

            case "select_option" -> switch (language) {
                case ENGLISH -> "Select an option:";
                case SPANISH -> "Selecciona una opción:";
            };

            case "press_enter_to_continue" -> switch (language) {
                case ENGLISH -> "Press Enter to return to the main menu.";
                case SPANISH -> "Pulsa Enter para volver al menú principal.";
            };

            // Saved credentials display messages.
            case "saved_credentials_title" -> switch (language) {
                case ENGLISH -> "SAVED PASSWORDS";
                case SPANISH -> "CONTRASEÑAS GUARDADAS";
            };

            case "no_saved_credentials" -> switch (language) {
                case ENGLISH -> "No saved passwords found.";
                case SPANISH -> "No hay contraseñas guardadas.";
            };

            case "credential_service" -> switch (language) {
                case ENGLISH -> "Service";
                case SPANISH -> "Servicio";
            };

            case "credential_username" -> switch (language) {
                case ENGLISH -> "Username";
                case SPANISH -> "Usuario";
            };

            case "credential_notes" -> switch (language) {
                case ENGLISH -> "Notes";
                case SPANISH -> "Notas";
            };

            case "hidden_password" -> switch (language) {
                case ENGLISH -> "Hidden";
                case SPANISH -> "Oculta";
            };

            // New credential input messages.
            case "credential_enter_service" -> switch (language) {
                case ENGLISH -> "Enter service name:";
                case SPANISH -> "Introduce el nombre del servicio:";
            };

            case "credential_enter_username" -> switch (language) {
                case ENGLISH -> "Enter username:";
                case SPANISH -> "Introduce el nombre de usuario:";
            };

            case "credential_enter_password" -> switch (language) {
                case ENGLISH -> "Enter password:";
                case SPANISH -> "Introduce la contraseña:";
            };

            case "credential_enter_notes" -> switch (language) {
                case ENGLISH -> "Enter notes (optional):";
                case SPANISH -> "Introduce notas (opcional):";
            };

            // Credential creation result messages.
            case "credential_created" -> switch (language) {
                case ENGLISH -> "Credential saved successfully.";
                case SPANISH -> "Credencial guardada correctamente.";
            };

            case "credential_creation_error" -> switch (language) {
                case ENGLISH -> "Could not save the credential.";
                case SPANISH -> "No se pudo guardar la credencial.";
            };

            // Individual password viewing messages.
            case "view_password_option" -> switch (language) {
                case ENGLISH -> "View a password";
                case SPANISH -> "Ver una contraseña";
            };

            case "back_to_credentials" -> switch (language) {
                case ENGLISH -> "Back to password space menu";
                case SPANISH -> "Volver al menú de espacio de contraseñas";
            };

            case "enter_credential_number" -> switch (language) {
                case ENGLISH -> "Enter the credential number:";
                case SPANISH -> "Introduce el número de la credencial:";
            };

            case "credential_not_found" -> switch (language) {
                case ENGLISH -> "Credential not found.";
                case SPANISH -> "No se encontró la credencial.";
            };

            case "revealed_password" -> switch (language) {
                case ENGLISH -> "Password";
                case SPANISH -> "Contraseña";
            };

            case "press_enter_to_return" -> switch (language) {
                case ENGLISH -> "Press Enter to return.";
                case SPANISH -> "Pulsa Enter para volver.";
            };

            // Credential editing messages.
            case "edit_password_prompt" -> switch (language) {
                case ENGLISH -> "Do you want to change the password? (Y/N)";
                case SPANISH -> "¿Quieres cambiar la contraseña? (S/N)";
            };

            case "edit_notes_prompt" -> switch (language) {
                case ENGLISH -> "Do you want to change the description? (Y/N)";
                case SPANISH -> "¿Quieres cambiar la descripción? (S/N)";
            };

            case "credential_enter_new_password" -> switch (language) {
                case ENGLISH -> "Enter the new password:";
                case SPANISH -> "Introduce la nueva contraseña:";
            };

            case "credential_enter_new_notes" -> switch (language) {
                case ENGLISH -> "Enter the new description:";
                case SPANISH -> "Introduce la nueva descripción:";
            };

            case "credential_updated" -> switch (language) {
                case ENGLISH -> "Credential updated successfully.";
                case SPANISH -> "Credencial actualizada correctamente.";
            };

            case "credential_update_error" -> switch (language) {
                case ENGLISH -> "Could not update the credential.";
                case SPANISH -> "No se pudo actualizar la credencial.";
            };

            // Credential deletion messages.
            case "confirm_credential_deletion" -> switch (language) {
                case ENGLISH -> "Are you sure you want to delete this credential? (Y/N)";
                case SPANISH -> "¿Estás seguro de que quieres eliminar esta credencial? (S/N)";
            };

            case "credential_deleted" -> switch (language) {
                case ENGLISH -> "Credential deleted successfully.";
                case SPANISH -> "Credencial eliminada correctamente.";
            };

            case "credential_deletion_cancelled" -> switch (language) {
                case ENGLISH -> "Credential deletion cancelled.";
                case SPANISH -> "Eliminación de credencial cancelada.";
            };

            case "credential_deletion_error" -> switch (language) {
                case ENGLISH -> "Could not delete the credential.";
                case SPANISH -> "No se pudo eliminar la credencial.";
            };

            // Password space deletion messages.
            case "confirm_vault_deletion" -> switch (language) {
                case ENGLISH ->
                        "Are you sure you want to permanently delete your entire password space and all your saved passwords? (Y/N)";
                case SPANISH ->
                        "¿Estás seguro de que quieres eliminar permanentemente tu espacio de contraseñas y todas las contraseñas guardadas? (S/N)";
            };

            case "vault_deletion_cancelled" -> switch (language) {
                case ENGLISH -> "Password space deletion cancelled.";
                case SPANISH -> "Eliminación del espacio de contraseñas cancelada.";
            };

            case "vault_deleted" -> switch (language) {
                case ENGLISH ->
                        "Your password space has been deleted successfully. You can create a new one whenever you want.";
                case SPANISH ->
                        "Tu espacio de contraseñas se ha eliminado correctamente. Ya puedes crear otro cuando quieras.";
            };

            default -> throw new IllegalArgumentException(
                    "Unknown message key: " + key
            );
        };
    }
}
