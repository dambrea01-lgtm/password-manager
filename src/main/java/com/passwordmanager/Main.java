package com.passwordmanager;

// Imports the application service responsible for master password operations.
import com.passwordmanager.application.service.MasterPasswordService;

// Imports the concrete master password validator.
import com.passwordmanager.infrastructure.security.MasterPasswordValidator;

// Imports the secure password generator.
import com.passwordmanager.infrastructure.security.PasswordGenerator;

// Imports console components.
import com.passwordmanager.presentation.console.ConsoleMenu;
import com.passwordmanager.presentation.console.Language;
import com.passwordmanager.presentation.console.LanguageSelector;
import com.passwordmanager.presentation.console.MasterPasswordConsole;
import com.passwordmanager.presentation.console.MessageProvider;
import com.passwordmanager.presentation.console.PasswordGeneratorConsole;

// Imports Java utilities.
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Scanner;

/**
 * Main entry point of the Password Manager application.
 *
 * <p>This class initializes the console components, asks the user
 * to select a language and displays the main application menu.</p>
 *
 * <p>It also coordinates master password creation and provides
 * access to the password generation functionality.</p>
 */
public class Main {

    /**
     * Starts the Password Manager application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        // Create one shared scanner for the entire console application.
        // Sharing the scanner avoids creating multiple readers for System.in.
        Scanner scanner = new Scanner(System.in);

        try {

            // Create the language selector using the shared scanner.
            LanguageSelector languageSelector =
                    new LanguageSelector(scanner);

            // Ask the user to select the initial application language.
            Language selectedLanguage =
                    languageSelector.selectLanguage();

            // Create the message provider using the selected language.
            MessageProvider messageProvider =
                    new MessageProvider(selectedLanguage);

            // Create the main menu with the shared scanner and translations.
            ConsoleMenu consoleMenu =
                    new ConsoleMenu(scanner, messageProvider);

            // Keep displaying the menu until the user chooses to exit.
            boolean running = true;

            while (running) {

                // Display the menu and retrieve the user's selection.
                String selectedOption = consoleMenu.displayMenu();

                // Process the selected menu option.
                switch (selectedOption) {

                    // Option 0 terminates the application.
                    case "0" -> {
                        System.out.println(
                                messageProvider.getMessage("exit")
                        );

                        running = false;
                    }

                    // Option 1 starts the master password selection process.
                    case "1" -> {

                        // Create the password generator using SecureRandom.
                        PasswordGenerator passwordGenerator =
                                new PasswordGenerator(new SecureRandom());

                        // Create the master password validator.
                        MasterPasswordValidator masterPasswordValidator =
                                new MasterPasswordValidator();

                        // Create the application service responsible for
                        // generating and validating master passwords.
                        MasterPasswordService masterPasswordService =
                                new MasterPasswordService(
                                        passwordGenerator,
                                        masterPasswordValidator
                                );

                        // Create the console component responsible for
                        // obtaining a valid master password.
                        MasterPasswordConsole masterPasswordConsole =
                                new MasterPasswordConsole(
                                        scanner,
                                        messageProvider,
                                        masterPasswordService
                                );

                        // Start the master password selection process.
                        char[] masterPassword =
                                masterPasswordConsole.obtainMasterPassword();

                        // Check whether the user cancelled the operation.
                        if (masterPassword != null) {

                            try {

                                // The master password has been obtained.
                                // The next implementation step will use it
                                // to create and persist the password space.

                            } finally {

                                // Clear the password array after its use.
                                // This reduces the time the password remains
                                // available in this mutable character array.
                                Arrays.fill(masterPassword, '\0');
                            }
                        }
                    }

                    // Option 3 allows the user to generate a password.
                    case "3" -> {

                        // Create the password generator using SecureRandom.
                        PasswordGenerator passwordGenerator =
                                new PasswordGenerator(new SecureRandom());

                        // Create the master password validator.
                        MasterPasswordValidator masterPasswordValidator =
                                new MasterPasswordValidator();

                        // Create the application service that coordinates
                        // password generation and validation.
                        MasterPasswordService masterPasswordService =
                                new MasterPasswordService(
                                        passwordGenerator,
                                        masterPasswordValidator
                                );

                        // Create the console component using the existing
                        // scanner and message provider.
                        PasswordGeneratorConsole passwordGeneratorConsole =
                                new PasswordGeneratorConsole(
                                        scanner,
                                        messageProvider,
                                        masterPasswordService
                                );

                        // Start the password generation interaction.
                        // When it finishes, execution returns to the main menu.
                        passwordGeneratorConsole.run();
                    }

                    // Option 4 allows the user to change the application language.
                    case "4" -> {

                        // Display the language selector again.
                        selectedLanguage =
                                languageSelector.selectLanguage();

                        // Create a new message provider with the selected language.
                        messageProvider =
                                new MessageProvider(selectedLanguage);

                        // Recreate the menu so it uses the updated translations.
                        consoleMenu =
                                new ConsoleMenu(scanner, messageProvider);
                    }

                    // Other options will be implemented in later steps.
                    default -> System.out.println(
                            messageProvider.getMessage("invalid_option")
                    );
                }
            }

        } finally {

            // Close the scanner when the application finishes.
            // This also releases the underlying System.in resource.
            scanner.close();
        }
    }
}