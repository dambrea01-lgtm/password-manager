
package com.passwordmanager.presentation.console;

/**
 * Provides translated messages for the console application.
 *
 * <p>This class centralizes all user-facing messages and returns
 * the appropriate translation according to the selected language.</p>
 */
public class MessageProvider {

    /**
     * The language currently selected by the user.
     */
    private final Language language;

    /**
     * Creates a message provider for the specified language.
     *
     * @param language the language used to retrieve translated messages
     */
    public MessageProvider(Language language) {

        if (language == null) {
            throw new IllegalArgumentException(
                    "Language must not be null."
            );
        }

        this.language = language;
    }

    /**
     * Returns the translated message associated with the given key.
     *
     * @param key the identifier of the message
     * @return the translated message
     * @throws IllegalArgumentException if the key is unknown
     */
    public String getMessage(String key) {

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

            default -> throw new IllegalArgumentException(
                    "Unknown message key: " + key
            );
        };
    }
}
