
package com.passwordmanager.presentation.console;

import java.util.Scanner;

/**
 * Displays the menu used to choose how the master password
 * will be created.
 *
 * <p>The user can choose to generate a master password
 * automatically, create one manually, or return to the
 * main menu.</p>
 *
 * <p>This class is only responsible for displaying the menu
 * and reading the user's selection. Password generation
 * and validation are handled by other components.</p>
 */
public class MasterPasswordMenu {

    private final Scanner scanner;
    private final MessageProvider messageProvider;

    /**
     * Creates a master password menu.
     *
     * @param scanner the scanner used to read user input
     * @param messageProvider the provider used to retrieve translated messages
     * @throws IllegalArgumentException if either dependency is null
     */
    public MasterPasswordMenu(
            Scanner scanner,
            MessageProvider messageProvider
    ) {

        // Validate the scanner dependency.
        if (scanner == null) {
            throw new IllegalArgumentException(
                    "Scanner must not be null."
            );
        }

        // Validate the message provider dependency.
        if (messageProvider == null) {
            throw new IllegalArgumentException(
                    "MessageProvider must not be null."
            );
        }

        this.scanner = scanner;
        this.messageProvider = messageProvider;
    }

    /**
     * Displays the master password menu and reads the user's selection.
     *
     * <p>The menu is displayed again whenever the user enters
     * an unsupported option.</p>
     *
     * @return the selected option: "1", "2", or "0"
     */
    public String displayMenu() {

        while (true) {

            // Display the menu title.
            System.out.println();
            System.out.println("========================================");
            System.out.println(
                    "       " +
                            messageProvider.getMessage("master_password_menu_title")
            );
            System.out.println("========================================");

            // Display the available options.
            System.out.println(
                    "[1] " +
                            messageProvider.getMessage("generate_master_password")
            );

            System.out.println(
                    "[2] " +
                            messageProvider.getMessage("create_master_password")
            );

            System.out.println(
                    "[0] " +
                            messageProvider.getMessage("return_to_main_menu")
            );

            // Ask the user to select an option.
            System.out.println(
                    messageProvider.getMessage("master_password_menu_option")
            );

            // Read the input and remove surrounding whitespace.
            String option = scanner.nextLine().trim();

            // Return only supported options.
            if (option.equals("1")
                    || option.equals("2")
                    || option.equals("0")) {

                return option;
            }

            // Display an error message for unsupported options.
            System.out.println(
                    messageProvider.getMessage("invalid_option")
            );
        }
    }
}
