
package com.passwordmanager.presentation.localization;

import com.passwordmanager.domain.model.Language;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;

import java.util.Objects;

/**
 * Manages the language currently selected in the application.
 *
 * <p>The language manager provides a central point for changing
 * and retrieving the application's current language.</p>
 *
 * <p>It also exposes an observable language property so that
 * presentation components can react automatically when the
 * selected language changes.</p>
 */
public class LanguageManager {

    /**
     * Stores the currently selected application language.
     *
     * <p>The property is writable internally but exposed as
     * read-only to external components.</p>
     */
    private final ReadOnlyObjectWrapper<Language> currentLanguage;

    /**
     * Creates a language manager with the specified initial language.
     *
     * @param initialLanguage initial language of the application
     * @throws NullPointerException if the initial language is null
     */
    public LanguageManager(Language initialLanguage) {

        // Initialize the observable property with a valid language.
        this.currentLanguage = new ReadOnlyObjectWrapper<>(
                Objects.requireNonNull(
                        initialLanguage,
                        "Initial language cannot be null."
                )
        );
    }

    /**
     * Returns the currently selected language.
     *
     * @return currently selected language
     */
    public Language getCurrentLanguage() {
        return currentLanguage.get();
    }

    /**
     * Returns the observable current language property.
     *
     * <p>Presentation components can register listeners on this
     * property to react to language changes.</p>
     *
     * @return read-only observable language property
     */
    public ReadOnlyObjectProperty<Language> currentLanguageProperty() {
        return currentLanguage.getReadOnlyProperty();
    }

    /**
     * Changes the currently selected language.
     *
     * <p>Registered listeners are notified automatically when
     * the selected language changes.</p>
     *
     * @param language new language to select
     * @throws NullPointerException if the language is null
     */
    public void setLanguage(Language language) {

        // Reject null values to preserve a valid application language.
        currentLanguage.set(
                Objects.requireNonNull(
                        language,
                        "Language cannot be null."
                )
        );
    }
}
