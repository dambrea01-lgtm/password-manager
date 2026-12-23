
package com.passwordmanager.presentation.console;

import com.passwordmanager.domain.model.Credential;

import java.io.Console;
import java.util.Arrays;
import java.util.Scanner;

/**
 * Handles console input when creating or editing a credential.
 *
 * <p>This class is responsible for requesting the information
 * required to create a credential, including the service name,
 * username, password and optional notes.</p>
 *
 * <p>It also allows users to select which fields of an existing
 * credential they want to update.</p>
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
        char[] passwordCharacters = readPassword(
                "credential_enter_password"
        );

        // Convert the password to String because the current
        // CreateCredentialService API accepts String values.
        String password = new String(passwordCharacters);

        // Clear the temporary character array after conversion.
        Arrays.fill(passwordCharacters, '\0');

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
     * Requests the information that the user wants to change
     * in an existing credential.
     *
     * <p>The service name and username remain unchanged.
     * The user can independently choose whether to update
     * the password and the description.</p>
     *
     * <p>If the user chooses not to update a field, its original
     * value is preserved.</p>
     *
     * @param credential existing credential to update
     * @return an array containing service, username, password
     *         and notes, in that order
     * @throws IllegalArgumentException if the credential is null
     */
    public String[] requestUpdatedCredentialData(Credential credential) {

        // Validate the credential before accessing its information.
        if (credential == null) {
            throw new IllegalArgumentException(
                    "Credential must not be null."
            );
        }

        // Preserve the original service name and username.
        String service = credential.getService();
        String username = credential.getUsername();

        // Preserve the existing password unless the user
        // explicitly chooses to replace it.
        String password = credential.getPassword();

        // Ask whether the user wants to change the password.
        if (requestYesNoAnswer("edit_password_prompt")) {

            // Request the replacement password.
            char[] passwordCharacters = readPassword(
                    "credential_enter_new_password"
            );

            // Convert the new password to String because the
            // UpdateCredentialService API accepts String values.
            password = new String(passwordCharacters);

            // Clear the temporary character array.
            Arrays.fill(passwordCharacters, '\0');
        }

        // Preserve the existing notes unless the user
        // explicitly chooses to replace them.
        String notes = credential.getNotes();

        // Ask whether the user wants to change the description.
        if (requestYesNoAnswer("edit_notes_prompt")) {

            // Request the replacement description.
            System.out.println(
                    messageProvider.getMessage("credential_enter_new_notes")
            );

            notes = scanner.nextLine().trim();
        }

        // Return all values in the order expected by
        // UpdateCredentialService.
        return new String[]{
                service,
                username,
                password,
                notes
        };
    }

    /**
     * Requests and validates a yes-or-no answer.
     *
     * <p>Both Spanish answers (S/N) and English answers (Y/N)
     * are accepted. Answers are case-insensitive and surrounding
     * whitespace is ignored.</p>
     *
     * <p>If the answer is invalid, the question is repeated
     * until a valid answer is received.</p>
     *
     * @param messageKey translated message key for the question
     * @return true for an affirmative answer, false for a negative answer
     */
    private boolean requestYesNoAnswer(String messageKey) {

        // Continue asking until the user provides a valid answer.
        while (true) {

            // Display the translated question.
            System.out.println(
                    messageProvider.getMessage(messageKey)
            );

            // Normalize the answer to simplify validation.
            String answer = scanner.nextLine()
                    .trim()
                    .toUpperCase();

            // Accept affirmative answers in both supported languages.
            if (answer.equals("S") || answer.equals("Y")) {
                return true;
            }

            // Accept the negative answer in both supported languages.
            if (answer.equals("N")) {
                return false;
            }

            // Explain that the answer was invalid before repeating
            // the question.
            System.out.println(
                    messageProvider.getMessage("invalid_yes_no")
            );
        }
    }

    /**
     * Reads a password without displaying its characters whenever
     * a system console is available.
     *
     * <p>Some IDEs and redirected input environments do not provide
     * a system console. In those situations, scanner input is used
     * as a fallback.</p>
     *
     * @param promptKey translated message key for the password prompt
     * @return the password as a character array
     */
    private char[] readPassword(String promptKey) {

        // Obtain the system console, if one is available.
        Console console = System.console();

        // Use the system console to hide password input.
        if (console != null) {
            return console.readPassword(
                    "%s",
                    messageProvider.getMessage(promptKey)
            );
        }

        // Fall back to Scanner when running without a system console.
        // Note that this fallback cannot hide the entered password.
        System.out.println(
                messageProvider.getMessage(promptKey)
        );

        return scanner.nextLine().toCharArray();
    }
}
