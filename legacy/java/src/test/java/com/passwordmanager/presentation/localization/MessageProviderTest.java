
package com.passwordmanager.presentation.localization;

import com.passwordmanager.domain.model.Language;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link MessageProvider}.
 *
 * <p>These tests verify that translated messages are loaded
 * correctly and that the provider handles language changes
 * and invalid message keys.</p>
 */
class MessageProviderTest {

    /**
     * Verifies that the provider loads the English translation
     * when it is initialized with the English language.
     */
    @Test
    void getMessageShouldReturnEnglishTranslation() {
        // Arrange: create a provider configured for English.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act: retrieve a message from the English resource bundle.
        String message = messageProvider.getMessage("select_language");

        // Assert: verify that the translated message is available.
        assertNotNull(message, "The English message should not be null.");
        assertFalse(message.isBlank(), "The English message should not be blank.");
    }

    /**
     * Verifies that the provider loads the Spanish translation
     * when it is initialized with the Spanish language.
     */
    @Test
    void getMessageShouldReturnSpanishTranslation() {
        // Arrange: create a provider configured for Spanish.
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        // Act: retrieve a message from the Spanish resource bundle.
        String message = messageProvider.getMessage("select_language");

        // Assert: verify that the translated message is available.
        assertNotNull(message, "The Spanish message should not be null.");
        assertFalse(message.isBlank(), "The Spanish message should not be blank.");
    }

    /**
     * Verifies that English and Spanish resource bundles
     * return different translations for the same message key.
     */
    @Test
    void getMessageShouldReturnDifferentTranslationsForEachLanguage() {
        // Arrange: create providers for both supported languages.
        MessageProvider englishProvider =
                new MessageProvider(Language.ENGLISH);

        MessageProvider spanishProvider =
                new MessageProvider(Language.SPANISH);

        // Act: retrieve the same message using both languages.
        String englishMessage =
                englishProvider.getMessage("select_language");

        String spanishMessage =
                spanishProvider.getMessage("select_language");

        // Assert: verify that the translations are different.
        assertNotEquals(
                englishMessage,
                spanishMessage,
                "English and Spanish translations should be different."
        );
    }

    /**
     * Verifies that a shared provider uses the language
     * currently configured in the LanguageManager.
     */
    @Test
    void getMessageShouldReflectLanguageChanges() {
        // Arrange: initialize the language manager with English.
        LanguageManager languageManager =
                new LanguageManager(Language.ENGLISH);

        MessageProvider messageProvider =
                new MessageProvider(languageManager);

        // Act: retrieve the message before changing the language.
        String englishMessage =
                messageProvider.getMessage("select_language");

        // Change the application language to Spanish.
        languageManager.setLanguage(Language.SPANISH);

        // Retrieve the same message after changing the language.
        String spanishMessage =
                messageProvider.getMessage("select_language");

        // Assert: verify that the provider reflects the language change.
        assertNotEquals(
                englishMessage,
                spanishMessage,
                "The provider should reflect the current application language."
        );
    }

    /**
     * Verifies that the provider rejects a null language
     * when using the fixed-language constructor.
     */
    @Test
    void constructorShouldRejectNullLanguage() {
        // Arrange: define a null language.
        Language language = null;

        // Act and Assert: verify that construction is rejected.
        assertThrows(
                IllegalArgumentException.class,
                () -> new MessageProvider(language),
                "The provider should reject a null language."
        );
    }

    /**
     * Verifies that the provider rejects a null language manager.
     */
    @Test
    void constructorShouldRejectNullLanguageManager() {
        // Arrange: define a null language manager.
        LanguageManager languageManager = null;

        // Act and Assert: verify that construction is rejected.
        assertThrows(
                NullPointerException.class,
                () -> new MessageProvider(languageManager),
                "The provider should reject a null language manager."
        );
    }

    /**
     * Verifies that the provider rejects a null message key.
     */
    @Test
    void getMessageShouldRejectNullKey() {
        // Arrange: create a provider with a valid language.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert: verify that a null key is rejected.
        assertThrows(
                IllegalArgumentException.class,
                () -> messageProvider.getMessage(null),
                "The provider should reject a null message key."
        );
    }

    /**
     * Verifies that the provider rejects an empty message key.
     */
    @Test
    void getMessageShouldRejectBlankKey() {
        // Arrange: create a provider with a valid language.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert: verify that a blank key is rejected.
        assertThrows(
                IllegalArgumentException.class,
                () -> messageProvider.getMessage(" "),
                "The provider should reject a blank message key."
        );
    }

    /**
     * Verifies that the provider rejects a key that does not
     * exist in the resource bundle.
     */
    @Test
    void getMessageShouldRejectUnknownKey() {
        // Arrange: create a provider with a valid language.
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert: verify that an unknown key is rejected.
        assertThrows(
                IllegalArgumentException.class,
                () -> messageProvider.getMessage("unknown_message_key"),
                "The provider should reject unknown message keys."
        );
    }
}
