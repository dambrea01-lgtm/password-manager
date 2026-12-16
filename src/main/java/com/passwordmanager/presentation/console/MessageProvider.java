
package com.passwordmanager.presentation.console;

/**
 * Provides translated messages for the console application.
 *
 * <p>This class centralizes all user-facing messages and returns
 * the appropriate translation according to the language selected
 * by the user.</p>
 *
 * <p>Keeping translations in a single class avoids duplicating
 * language-dependent text throughout the presentation layer.
 * It also makes the application easier to maintain when new
 * languages or messages are introduced.</p>
 *
 * <p>The class is immutable because the selected language is
 * assigned during construction and cannot be changed afterwards.
 * To switch languages, a new instance must be created with the
 * desired language.</p>
 */
public class MessageProvider {

    /**
     * Stores the language used to retrieve translated messages.
     *
     * <p>This field is final because a MessageProvider instance
     * must always represent one specific language.</p>
     */
    private final Language language;

    /**
     * Creates a message provider for the specified language.
     *
     * <p>The selected language determines which translation
     * will be returned by {@link #getMessage(String)}.</p>
     *
     * @param language the language used to retrieve translated messages
     * @throws IllegalArgumentException if the language is null
     */
    public MessageProvider(Language language) {

        // Validate the dependency before assigning it to the field.
        // A null language would make it impossible to determine
        // which translation should be returned.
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
     * <p>Each key identifies a specific message used by the console
     * application. The selected language determines the text returned.</p>
     *
     * <p>The switch expression provides an explicit translation for
     * every supported language. This makes missing translations easier
     * to identify during development.</p>
     *
     * <p>Messages that are identical in both languages, such as the
     * language names, are returned directly without an additional
     * language-dependent switch.</p>
     *
     * @param key the identifier of the message to retrieve
     * @return the translated message associated with the given key
     * @throws IllegalArgumentException if the key is unknown
     */
    public String getMessage(String key) {

        // Select the requested message using its unique identifier.
        // The outer switch determines which message is required.
        return switch (key) {

            // Welcome message displayed after the language selection.
            case "welcome" -> switch (language) {
                case ENGLISH -> "Welcome to Password Manager!";
                case SPANISH -> "¡Bienvenido a Password Manager!";
            };

            // Instruction displayed when asking the user to select a language.
            case "select_language" -> switch (language) {
                case ENGLISH -> "Select your language:";
                case SPANISH -> "Selecciona tu idioma:";
            };

            // Language names are identical regardless of the selected language.
            case "english" -> "English";

            case "spanish" -> "Español";

            // Message displayed whenever the user enters an invalid option.
            case "invalid_option" -> switch (language) {
                case ENGLISH -> "Invalid option. Please try again.";
                case SPANISH -> "Opción no válida. Inténtalo de nuevo.";
            };

            // Final message displayed when the application is closed.
            case "exit" -> switch (language) {
                case ENGLISH -> "Goodbye!";
                case SPANISH -> "¡Hasta pronto!";
            };

            // Title displayed at the top of the main application menu.
            case "main_menu_title" -> switch (language) {
                case ENGLISH -> "MAIN MENU";
                case SPANISH -> "MENÚ PRINCIPAL";
            };

            // Option for creating a new password vault.
            case "create_vault" -> switch (language) {
                case ENGLISH -> "Create a new vault";
                case SPANISH -> "Crear una bóveda nueva";
            };

            // Option for unlocking an existing password vault.
            case "unlock_vault" -> switch (language) {
                case ENGLISH -> "Unlock vault";
                case SPANISH -> "Desbloquear bóveda";
            };

            // Option for generating a new random password.
            case "generate_password" -> switch (language) {
                case ENGLISH -> "Generate password";
                case SPANISH -> "Generar contraseña";
            };


            // Instruction requesting the desired generated password length.
            case "password_length" -> switch (language) {
                case ENGLISH -> "Enter password length:";
                case SPANISH -> "Introduce la longitud de la contraseña:";
            };

            // Question asking whether uppercase letters should be included.
            case "include_uppercase" -> switch (language) {
                case ENGLISH -> "Include uppercase letters? (y/n):";
                case SPANISH -> "¿Incluir letras mayúsculas? (s/n):";
            };

            // Question asking whether lowercase letters should be included.
            case "include_lowercase" -> switch (language) {
                case ENGLISH -> "Include lowercase letters? (y/n):";
                case SPANISH -> "¿Incluir letras minúsculas? (s/n):";
            };

            // Question asking whether digits should be included.
            case "include_digits" -> switch (language) {
                case ENGLISH -> "Include digits? (y/n):";
                case SPANISH -> "¿Incluir números? (s/n):";
            };

            // Question asking whether symbols should be included.
            case "include_symbols" -> switch (language) {
                case ENGLISH -> "Include symbols? (y/n):";
                case SPANISH -> "¿Incluir símbolos? (s/n):";
            };

            // Label displayed before showing the generated password.
            case "generated_password" -> switch (language) {
                case ENGLISH -> "Generated password:";
                case SPANISH -> "Contraseña generada:";
            };

            // Message displayed when password generation cannot be completed.
            case "password_generation_error" -> switch (language) {
                case ENGLISH -> "Password generation failed.";
                case SPANISH -> "No se pudo generar la contraseña.";
            };


            // Error displayed when the requested password length is invalid.
            case "invalid_password_length" -> switch (language) {
                case ENGLISH ->
                        "Invalid length. Enter a number greater than or equal to 16.";
                case SPANISH ->
                        "Longitud no válida. Introduce un número igual o superior a 16.";
            };

            // Error displayed when the user enters an unsupported yes/no answer.
            case "invalid_yes_no" -> switch (language) {
                case ENGLISH -> "Invalid answer. Enter y or n.";
                case SPANISH -> "Respuesta no válida. Introduce s o n.";
            };

            // Error displayed when no character category has been selected.
            case "no_character_categories" -> switch (language) {
                case ENGLISH ->
                        "Select at least one character category.";
                case SPANISH ->
                        "Selecciona al menos una categoría de caracteres.";
            };


            // Option that allows the user to select another language.
            case "change_language" -> switch (language) {
                case ENGLISH -> "Change language";
                case SPANISH -> "Cambiar idioma";
            };

            // Instruction displayed before reading the user's menu selection.
            case "select_option" -> switch (language) {
                case ENGLISH -> "Select an option:";
                case SPANISH -> "Selecciona una opción:";
            };

            // Message displayed when the user must press Enter to return to the main menu.
            case "press_enter_to_continue" -> switch (language) {
                case ENGLISH -> "Press Enter to return to the main menu.";
                case SPANISH -> "Pulsa Enter para volver al menú principal.";
            };

            // Reject unknown keys instead of silently returning an
            // incorrect or empty message. This helps detect programming
            // errors when requesting translations.
            default -> throw new IllegalArgumentException(
                    "Unknown message key: " + key
            );
        };
    }
}
