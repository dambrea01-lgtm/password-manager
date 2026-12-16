
package com.passwordmanager.presentation.console;

import java.util.Scanner;

/**
 * Displays the main menu of the Password Manager console application.
 *
 * <p>This class is responsible for presenting the available options
 * and reading the option selected by the user.</p>
 *
 * <p>All menu messages are obtained through {@link MessageProvider}
 * so that the menu can be displayed in the language selected by
 * the user.</p>
 *
 * <p>This class does not execute the selected operations.
 * It only displays the available options and returns the user's choice.</p>
 */
public class ConsoleMenu {

    /**
     * Reads user input from the console.
     *
     * <p>The scanner is shared with the rest of the console application
     * and must not be closed by this class.</p>
     */
    private final Scanner scanner;

    /**
     * Provides translated messages for the selected language.
     */
    private final MessageProvider messageProvider;

    /**
     * Creates a console menu with the required dependencies.
     *
     * @param scanner scanner used to read user input
     * @param messageProvider provider used to retrieve translated messages
     * @throws IllegalArgumentException if either dependency is null
     */
    public ConsoleMenu(Scanner scanner, MessageProvider messageProvider) {

        // Validate the scanner because the menu cannot read user input
        // without a valid input source.
        if (scanner == null) {
            throw new IllegalArgumentException(
                    "Scanner must not be null."
            );
        }

        // Validate the message provider because all menu text
        // must be retrieved using the selected application language.
        if (messageProvider == null) {
            throw new IllegalArgumentException(
                    "MessageProvider must not be null."
            );
        }

        // Store the dependencies for use when displaying the menu.
        this.scanner = scanner;
        this.messageProvider = messageProvider;
    }

    /**
     * Displays the main menu according to the current vault state.
     *
     * <p>If no vault-related files exist, the user is offered the option
     * to create a password space.</p>
     *
     * <p>If at least one vault-related file exists, the creation option
     * is hidden and the options to open or delete the password space
     * are displayed.</p>
     *
     * @param vaultFilesExist true if at least one vault-related file exists;
     *                        false otherwise
     * @return the user's selected option as a trimmed string
     */
    public String displayMenu(boolean vaultFilesExist) {

        // Display a visual separator to make the menu easier to read.
        System.out.println();
        System.out.println("==============================");

        // Display the translated main menu title.
        System.out.println(messageProvider.getMessage("main_menu_title"));

        System.out.println("==============================");

        // Display the appropriate vault options according to its current state.
        if (vaultFilesExist) {

            // A vault-related file already exists.
            // Prevent the user from selecting the creation option.
            System.out.println(
                    "[2] " + messageProvider.getMessage("unlock_vault")
            );

            // Allow the user to delete the existing password space.
            System.out.println(
                    "[5] " + messageProvider.getMessage("delete_vault")
            );

        } else {

            // No vault-related files exist.
            // Allow the user to create the password space.
            System.out.println(
                    "[1] " + messageProvider.getMessage("create_vault")
            );
        }

        // Display the options that are always available.
        System.out.println(
                "[3] " + messageProvider.getMessage("generate_password")
        );

        System.out.println(
                "[4] " + messageProvider.getMessage("change_language")
        );

        System.out.println(
                "[0] " + messageProvider.getMessage("exit")
        );

        System.out.println("==============================");

        // Ask the user to select one of the displayed options.
        System.out.println(messageProvider.getMessage("select_option"));

        // Read the complete input line and remove surrounding whitespace.
        return scanner.nextLine().trim();
    }
}
