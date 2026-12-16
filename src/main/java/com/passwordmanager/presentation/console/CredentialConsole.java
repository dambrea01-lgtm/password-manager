
package com.passwordmanager.presentation.console;

import java.io.Console;
import java.util.Scanner;

/**
 * Handles console input when creating a new credential.
 *
 * <p>This class is responsible for requesting the information
 * required to create a credential, including the service name,
 * username, password and optional notes.</p>
 *
 * <p>All displayed messages are obtained through {@link MessageProvider}
 * to support the languages available in the application.</p>
 *
 * <p>This class belongs to the presentation layer and does not
 * create or persist domain objects. Those operations are delegated
 * to the application layer.</p>
 */
public class CredentialConsole {

    /**
     * Scanner used to read ordinary console input.
     *
     * <p>The scanner is shared with the rest of the application
     * and must not be closed by this class.</p>
     */
    private final Scanner scanner;

    /**
     * Provider responsible for displaying translated messages.
     */
    private final MessageProvider messageProvider;

    /**
     * Creates the credential console with its required dependencies.
     *
     * @param scanner scanner used to read console input
     * @param messageProvider provider used to retrieve translated messages
     * @throws IllegalArgumentException if either dependency is null
     */
    public CredentialConsole(
            Scanner scanner,
            MessageProvider messageProvider
    ) {

        // Validate the scanner because credential information
        // must be read from a valid input source.
        if (scanner == null) {
            throw new IllegalArgumentException(
                    "Scanner must not be null."
            );
        }

        // Validate the message provider because all console
        // messages must support the selected application language.
        if (messageProvider == null) {
            throw new IllegalArgumentException(
                    "MessageProvider must not be null."
            );
        }

        // Store the dependencies for use by the console methods.
        this.scanner = scanner;
        this.messageProvider = messageProvider;
    }

    /**
     * Requests all information required to create a credential.
     *
     * <p>The service name, username and password are required.
     * Notes are optional and may be left empty.</p>
     *
     * <p>The password is read using {@link Console#readPassword()}
     * when a system console is available. If the application is
     * running in an environment without a system console, the
     * scanner is used as a fallback.</p>
     *
     * @return an array containing the service, username, password
     *         and notes, in that order
     */
    public String[] requestCredentialData() {

        // Request the service associated with the account.
        System.out.println(
                messageProvider.getMessage("credential_enter_service")
        );

        String service = scanner.nextLine().trim();

        // Request the account username.
        System.out.println(
                messageProvider.getMessage("credential_enter_username")
        );

        String username = scanner.nextLine().trim();

        // Request the account password.
        // The password must not be displayed when a system console
        // is available.
        char[] passwordCharacters = readPassword();

        // Convert the password to String because the current
        // CreateCredentialService API accepts String values.
        String password = new String(passwordCharacters);

        // Clear the temporary character array after conversion.
        java.util.Arrays.fill(passwordCharacters, '\0');

        // Request optional additional information.
        System.out.println(
                messageProvider.getMessage("credential_enter_notes")
        );

        String notes = scanner.nextLine().trim();

        // Return the collected values in the order expected
        // by the application service.
        return new String[]{
                service,
                username,
                password,
                notes
        };
    }

    /**
     * Reads a password without displaying its characters whenever
     * a system console is available.
     *
     * <p>Some IDEs and redirected input environments do not provide
     * a system console. In those situations, scanner input is used
     * as a fallback.</p>
     *
     * @return the password as a character array
     */
    private char[] readPassword() {

        // Obtain the system console, if one is available.
        Console console = System.console();

        // Use the system console to hide password input.
        if (console != null) {
            return console.readPassword(
                    "%s",
                    messageProvider.getMessage("credential_enter_password")
            );
        }

        // Fall back to Scanner when running without a system console.
        // Note that this fallback cannot hide the entered password.
        System.out.println(
                messageProvider.getMessage("credential_enter_password")
        );

        return scanner.nextLine().toCharArray();
    }
}
