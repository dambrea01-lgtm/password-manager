
package com.passwordmanager.presentation.javafx;

/**
 * Entry point used to launch the JavaFX application.
 *
 * <p>This class separates the executable entry point from the
 * JavaFX Application subclass.</p>
 */
public final class PasswordManagerLauncher {

    /**
     * Private constructor to prevent instantiation.
     */
    private PasswordManagerLauncher() {
        throw new UnsupportedOperationException(
                "PasswordManagerLauncher must not be instantiated."
        );
    }

    /**
     * Starts the Password Manager application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        PasswordManagerApplication.main(args);
    }
}
