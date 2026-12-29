
package com.passwordmanager.presentation.console;

import java.util.Scanner;

/**
 * Displays the password space menu of the Password Manager console application.
 *
 * <p>This class is responsible for presenting the available password
 * management options and reading the option selected by the user.</p>
 *
 * <p>All menu messages are obtained through {@link MessageProvider}
 * so that the menu can be displayed in the language selected by
 * the user.</p>
 *
 * <p>This class does not execute the selected operations.
 * It only displays menus and returns the user's choices.</p>
 */
public class PasswordSpaceMenu {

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
     * Creates a password space menu with the required dependencies.
     *
     * @param scanner scanner used to read user input
     * @param messageProvider provider used to retrieve translated messages
     * @throws IllegalArgumentException if either dependency is null
     */
    public PasswordSpaceMenu(
            Scanner scanner,
            MessageProvider messageProvider
    ) {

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

        // Store the dependencies for use when displaying the menus.
        this.scanner = scanner;
        this.messageProvider = messageProvider;
    }

    /**
     * Displays the password space menu and returns the user's selected option.
     *
     * <p>The method displays all available password management options,
     * then reads one line from the console and removes surrounding
     * whitespace.</p>
     *
     * <p>Input validation and execution of menu operations will be
     * handled by other application components.</p>
     *
     * @return the user's selected option as a trimmed string
     */
    public String displayMenu() {

        // Display a visual separator to make the menu easier to read.
        System.out.println();
        System.out.println("==============================");

        // Display the translated password space menu title.
        System.out.println(
                messageProvider.getMessage("password_space_menu_title")
        );

        System.out.println("==============================");

        // Display each available password management option.
        System.out.println(
                "[1] " + messageProvider.getMessage("view_saved_passwords")
        );
        System.out.println(
                "[2] " + messageProvider.getMessage("add_new_password")
        );
        System.out.println(
                "[3] " + messageProvider.getMessage("edit_saved_password")
        );
        System.out.println(
                "[4] " + messageProvider.getMessage("delete_saved_password")
        );
        System.out.println(
                "[0] " + messageProvider.getMessage("back_to_main_menu")
        );

        System.out.println("==============================");

        // Ask the user to select one of the displayed options.
        System.out.println(
                messageProvider.getMessage("select_option")
        );

        // Read the complete input line and remove surrounding whitespace.
        return scanner.nextLine().trim();
    }

    /**
     * Displays the options available after listing saved credentials.
     *
     * <p>The user can choose to view an individual password
     * or return to the saved credentials list.</p>
     *
     * <p>This method only displays the options and reads the selection.
     * The execution of the selected operation is handled by the
     * application layer.</p>
     *
     * @return the selected option as a trimmed string:
     *         {@code "1"} to view a password or {@code "0"} to return
     */
    public String displayCredentialOptions() {

        // Display a separator to distinguish this menu from the credential list.
        System.out.println();
        System.out.println("==============================");

        // Display the option to reveal an individual saved password.
        System.out.println(
                "[1] " + messageProvider.getMessage("view_password_option")
        );

        // Display the option to return to the saved credentials list.
        System.out.println(
                "[0] " + messageProvider.getMessage("back_to_credentials")
        );

        System.out.println("==============================");

        // Ask the user to select one of the available options.
        System.out.println(
                messageProvider.getMessage("select_option")
        );

        // Read the selection and remove unnecessary surrounding whitespace.
        return scanner.nextLine().trim();
    }

    /**
     * Requests the number of a credential from the user.
     *
     * <p>The method displays a translated prompt and reads the complete
     * input line. It removes surrounding whitespace but does not validate
     * whether the input represents a valid number or an existing credential.</p>
     *
     * <p>Credential number validation and lookup are handled by the
     * application layer.</p>
     *
     * @return the entered credential number as a trimmed string
     */
    public String requestCredentialNumber() {

        // Display the translated prompt asking for the credential number.
        System.out.println(
                messageProvider.getMessage("enter_credential_number")
        );

        // Read the user's input and remove surrounding whitespace.
        return scanner.nextLine().trim();
    }
}
