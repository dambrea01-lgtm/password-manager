package com.passwordmanager.presentation.console;

// Provides access to the master password generation functionality.
import com.passwordmanager.application.service.MasterPasswordService;

// Allows reading user input from the console.
import java.util.Scanner;

// Provides locale-independent text normalization.
import java.util.Locale;

/**
 * Handles the console interaction required to generate a password.
 *
 * <p>This class is responsible for collecting the password generation
 * preferences from the user, validating the console input, invoking
 * the master password service and displaying the generated password.</p>
 *
 * <p>It supports both English and Spanish prompts through the
 * MessageProvider dependency.</p>
 *
 * <p>Password generation logic is delegated to MasterPasswordService.
 * This class only handles user interaction.</p>
 */
public class PasswordGeneratorConsole {

    /**
     * Scanner used to read input entered by the user.
     *
     * <p>The Scanner is injected so that the application can share
     * the same console input stream across its components.</p>
     */
    private final Scanner scanner;

    /**
     * Provides translated messages according to the selected language.
     */
    private final MessageProvider messageProvider;

    /**
     * Application service responsible for generating passwords.
     */
    private final MasterPasswordService masterPasswordService;

    /**
     * Creates a new console password generator.
     *
     * @param scanner the Scanner used to read console input
     * @param messageProvider the provider of translated messages
     * @param masterPasswordService the service responsible for password generation
     * @throws IllegalArgumentException if any dependency is null
     */
    public PasswordGeneratorConsole(
            Scanner scanner,
            MessageProvider messageProvider,
            MasterPasswordService masterPasswordService
    ) {

        // Validate the Scanner dependency before storing it.
        if (scanner == null) {
            throw new IllegalArgumentException("Scanner must not be null.");
        }

        // Validate the message provider dependency.
        if (messageProvider == null) {
            throw new IllegalArgumentException("MessageProvider must not be null.");
        }

        // Validate the password generation service dependency.
        if (masterPasswordService == null) {
            throw new IllegalArgumentException("MasterPasswordService must not be null.");
        }

        this.scanner = scanner;
        this.messageProvider = messageProvider;
        this.masterPasswordService = masterPasswordService;
    }

    /**
     * Starts the password generation interaction.
     *
     * <p>The method collects the desired password length and character
     * categories, generates the password and displays the result.</p>
     *
     * <p>After displaying the generated password, the user must press
     * Enter to return to the main menu.</p>
     */
    public void run() {

        // Ask the user for a valid password length.
        int length = readPasswordLength();

        // Ask which character categories should be included.
        boolean includeUppercase;
        boolean includeLowercase;
        boolean includeDigits;
        boolean includeSymbols;

        // Repeat the category selection until at least one category is selected.
        while (true) {

            includeUppercase = askYesNo("include_uppercase");
            includeLowercase = askYesNo("include_lowercase");
            includeDigits = askYesNo("include_digits");
            includeSymbols = askYesNo("include_symbols");

            // At least one character category must be selected.
            if (includeUppercase || includeLowercase || includeDigits || includeSymbols) {
                break;
            }

            // Inform the user that at least one category is required.
            System.out.println(messageProvider.getMessage("no_character_categories"));
            System.out.println();
        }

        try {

            // Delegate password generation to the application service.
            String generatedPassword = masterPasswordService.generateMasterPassword(
                    length,
                    includeUppercase,
                    includeLowercase,
                    includeDigits,
                    includeSymbols
            );

            // Display the generated password.
            System.out.println();
            System.out.println(messageProvider.getMessage("generated_password"));
            System.out.println(generatedPassword);

        } catch (IllegalArgumentException exception) {

            // Display a translated error if password generation fails.
            System.out.println(messageProvider.getMessage("password_generation_error"));
        }

        // Wait for Enter before returning to the main menu.
        System.out.println();
        System.out.println(messageProvider.getMessage("press_enter_to_continue"));
        scanner.nextLine();
    }

    /**
     * Requests a password length until the user enters a valid value.
     *
     * <p>The minimum accepted length is 16 characters.</p>
     *
     * <p>Invalid numeric input and lengths below the minimum requirement
     * cause the question to be displayed again.</p>
     *
     * @return the validated password length
     */
    private int readPasswordLength() {

        while (true) {

            // Display the translated password length prompt.
            System.out.println(messageProvider.getMessage("password_length"));

            // Read the complete input line and remove surrounding whitespace.
            String input = scanner.nextLine().trim();

            try {

                // Convert the input into an integer.
                int length = Integer.parseInt(input);

                // Reject lengths below the minimum password length.
                if (length < 16) {
                    System.out.println(messageProvider.getMessage("invalid_password_length"));
                    continue;
                }

                // Return the valid password length.
                return length;

            } catch (NumberFormatException exception) {

                // Inform the user that the entered value is not a valid number.
                System.out.println(messageProvider.getMessage("invalid_password_length"));
            }
        }
    }

    /**
     * Asks the user whether a particular character category should be included.
     *
     * <p>English accepts "y" and "n". Spanish accepts "s" and "n".
     * Answers are case-insensitive.</p>
     *
     * @param messageKey the translation key for the question
     * @return true if the user answers affirmatively, otherwise false
     */
    private boolean askYesNo(String messageKey) {

        while (true) {

            // Display the translated question.
            System.out.println(messageProvider.getMessage(messageKey));

            // Read and normalize the user's answer.
            String answer = scanner.nextLine()
                    .trim()
                    .toLowerCase(Locale.ROOT);

            // Accept English and Spanish affirmative answers.
            if (answer.equals("y") || answer.equals("s")) {
                return true;
            }

            // Accept the negative answer in both languages.
            if (answer.equals("n")) {
                return false;
            }

            // Ask again if the answer is not recognized.
            System.out.println(messageProvider.getMessage("invalid_yes_no"));
        }
    }
}