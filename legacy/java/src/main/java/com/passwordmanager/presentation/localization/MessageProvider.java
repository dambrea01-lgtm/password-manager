
package com.passwordmanager.presentation.localization;

import com.passwordmanager.domain.model.Language;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.Objects;
import java.util.ResourceBundle;

/**
 * Provides translated messages for the application.
 *
 * <p>This class centralizes user-facing messages and retrieves
 * their translations from ResourceBundle property files.</p>
 *
 * <p>The provider can use a shared {@link LanguageManager} to
 * support language changes at runtime. It also provides a
 * constructor that accepts a fixed language for compatibility
 * with the console application.</p>
 */
public class MessageProvider {

    /**
     * Base name used to locate the translation resource bundles.
     */
    private static final String RESOURCE_BUNDLE_BASE_NAME =
            "com.passwordmanager.presentation.localization.messages";

    /**
     * Shared language manager.
     *
     * <p>When this field is not null, the provider retrieves
     * the current language from the manager on every request.</p>
     */
    private final LanguageManager languageManager;

    /**
     * Fixed language used by the compatibility constructor.
     */
    private final Language fixedLanguage;

    /**
     * Creates a message provider connected to a shared language manager.
     *
     * <p>This constructor is intended for interfaces such as JavaFX,
     * where the user can change the language while the application
     * is running.</p>
     *
     * @param languageManager shared language manager
     * @throws NullPointerException if the manager is null
     */
    public MessageProvider(LanguageManager languageManager) {

        // Validate and store the shared language manager.
        this.languageManager = Objects.requireNonNull(
                languageManager,
                "Language manager cannot be null."
        );

        // No fixed language is needed when using a shared manager.
        this.fixedLanguage = null;
    }

    /**
     * Creates a message provider using a fixed language.
     *
     * <p>This constructor preserves compatibility with the
     * existing console application.</p>
     *
     * @param language language used for message retrieval
     * @throws IllegalArgumentException if the language is null
     */
    public MessageProvider(Language language) {

        // Preserve the original validation behavior.
        if (language == null) {
            throw new IllegalArgumentException(
                    "Language must not be null."
            );
        }

        // Store the fixed language for future message retrieval.
        this.fixedLanguage = language;

        // A shared manager is not required in fixed-language mode.
        this.languageManager = null;
    }

    /**
     * Returns the translated message associated with the given key.
     *
     * <p>The translation is loaded from the resource bundle
     * corresponding to the currently selected language.</p>
     *
     * @param key unique identifier of the message
     * @return translated message
     * @throws IllegalArgumentException if the key is null or unknown
     */
    public String getMessage(String key) {

        // Reject null or blank message identifiers.
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException(
                    "Message key must not be null or blank."
            );
        }

        // Determine the language that should be used for this request.
        Language language = getCurrentLanguage();

        // Convert the selected language into a resource bundle locale.
        Locale locale = switch (language) {
            case ENGLISH -> Locale.ENGLISH;
            case SPANISH -> Locale.forLanguageTag("es");
        };

        try {
            // Load the translation bundle for the selected language.
            ResourceBundle bundle = ResourceBundle.getBundle(
                    RESOURCE_BUNDLE_BASE_NAME,
                    locale
            );

            // Retrieve and return the translated message.
            if (!bundle.containsKey(key)) {
                throw new IllegalArgumentException(
                        "Unknown message key: " + key
                );
            }

            return bundle.getString(key);

        } catch (MissingResourceException exception) {

            // Report missing translation files or resources clearly.
            throw new IllegalStateException(
                    "Unable to load message resources for language: "
                            + language,
                    exception
            );
        }
    }

    /**
     * Returns the language currently used by this provider.
     *
     * @return current language
     */
    private Language getCurrentLanguage() {

        // Use the shared manager when runtime language changes are enabled.
        if (languageManager != null) {
            return languageManager.getCurrentLanguage();
        }

        // Otherwise, use the fixed language supplied to the constructor.
        return fixedLanguage;
    }
}
