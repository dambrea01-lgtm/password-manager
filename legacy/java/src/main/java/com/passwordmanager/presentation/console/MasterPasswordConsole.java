
package com.passwordmanager.presentation.console;

// Provides the application service for generating and validating master passwords.
import com.passwordmanager.application.service.MasterPasswordService;

// Reads user input from the console.
import java.util.Scanner;

// Compares password character arrays and clears temporary arrays.
import java.util.Arrays;

// Represents the list of validation errors returned by the service.
import java.util.List;

/**
 * Coordinates the console interaction required to obtain a valid master password.
 *
 * <p>The user can either generate a master password automatically or create
 * one manually. The resulting password is returned as a character array so
 * that the application layer can use it when creating the password space.</p>
 *
 * <p>This class is responsible only for user interaction. It does not create
 * the password space or persist any information.</p>
 */
public class MasterPasswordConsole {

    /**
     * Minimum permitted length for a master password.
     */
    private static final int MIN_PASSWORD_LENGTH = 16;

    /**
     * Scanner used to read user input.
     */
    private final Scanner scanner;

    /**
     * Provides translated console messages.
     */
    private final MessageProvider messageProvider;

    /**
     * Service responsible for generating and validating master passwords.
     */
    private final MasterPasswordService masterPasswordService;

    /**
     * Menu used to display the available master password options.
     */
    private final MasterPasswordMenu masterPasswordMenu;

    /**
     * Creates a new console component for master password operations.
     *
     * @param scanner scanner used to read user input
     * @param messageProvider provider used to retrieve translated messages
     * @param masterPasswordService service used to generate and validate passwords
     * @throws IllegalArgumentException if any dependency is null
     */
    public MasterPasswordConsole(
            Scanner scanner,
            MessageProvider messageProvider,
            MasterPasswordService masterPasswordService
    ) {
        if (scanner == null) {
            throw new IllegalArgumentException("Scanner must not be null.");
        }

        if (messageProvider == null) {
            throw new IllegalArgumentException("MessageProvider must not be null.");
        }

        if (masterPasswordService == null) {
            throw new IllegalArgumentException("MasterPasswordService must not be null.");
        }

        this.scanner = scanner;
        this.messageProvider = messageProvider;
        this.masterPasswordService = masterPasswordService;
        this.masterPasswordMenu = new MasterPasswordMenu(scanner, messageProvider);
    }

    /**
     * Displays the master password menu and processes the selected option.
     *
     * @return the valid master password as a character array, or null if the
     * user chooses to return to the main menu
     */
    public char[] obtainMasterPassword() {

        while (true) {

            // Display the menu and read the selected option.
            String option = masterPasswordMenu.displayMenu();

            switch (option) {

                case "1":
                    // Generate a master password automatically.
                    return generateMasterPassword();

                case "2":
                    // Allow the user to create a master password manually.
                    return createMasterPasswordManually();

                case "0":
                    // Return control to the main menu.
                    return null;

                default:
                    // The menu normally handles invalid options itself.
                    System.out.println(messageProvider.getMessage("invalid_option"));
            }
        }
    }

    /**
     * Generates a master password using all required character categories.
     *
     * <p>The generated password includes uppercase letters, lowercase letters,
     * digits and symbols. The user chooses its length, which must be at least
     * the minimum required length.</p>
     *
     * @return the generated master password as a character array
     */
    private char[] generateMasterPassword() {

        int length = readPasswordLength();

        // All four character categories are enabled to satisfy the
        // master password requirements.
        String generatedPassword = masterPasswordService.generateMasterPassword(
                length,
                true,
                true,
                true,
                true
        );

        // Display the generated password so the user can save it securely.
        System.out.println(messageProvider.getMessage("generated_password"));
        System.out.println(generatedPassword);

        // Convert the generated String into a character array for the caller.
        char[] password = generatedPassword.toCharArray();

        // Inform the user that the password has been generated automatically.
        // The user should copy it to a safe place before continuing.
        System.out.println(
                messageProvider.getMessage("master_password_generated")
        );

        // Wait for the user before returning to the calling component.
        scanner.nextLine();

        return password;
    }

    /**
     * Requests a password length until the user enters a valid integer.
     *
     * @return a valid password length
     */
    private int readPasswordLength() {

        while (true) {

            System.out.println(messageProvider.getMessage("password_length"));

            String input = scanner.nextLine().trim();

            try {
                int length = Integer.parseInt(input);

                if (length < MIN_PASSWORD_LENGTH) {
                    System.out.println(
                            messageProvider.getMessage("invalid_password_length")
                    );
                    continue;
                }

                return length;

            } catch (NumberFormatException exception) {

                // Ask again when the input is not a valid integer.
                System.out.println(
                        messageProvider.getMessage("invalid_password_length")
                );
            }
        }
    }

    /**
     * Requests a master password twice and validates it.
     *
     * <p>The two entries must match before the password requirements are
     * checked. If they do not match, the user must enter both values again.</p>
     *
     * <p>If the password does not satisfy the requirements, each validation
     * error is displayed in the selected language and the user can try again.</p>
     *
     * @return a valid master password as a character array
     */
    private char[] createMasterPasswordManually() {

        while (true) {

            // Display the password requirements before requesting user input.
            displayMasterPasswordRequirements();

            // Request the password for the first time.
            System.out.println(
                    messageProvider.getMessage("enter_master_password")
            );

            char[] password = scanner.nextLine().toCharArray();

            // Request the same password a second time to prevent typing mistakes.
            System.out.println(
                    messageProvider.getMessage("confirm_master_password")
            );

            char[] confirmation = scanner.nextLine().toCharArray();

            // Compare both character arrays without converting them into Strings.
            boolean passwordsMatch = Arrays.equals(password, confirmation);

            // The confirmation is no longer needed after the comparison.
            Arrays.fill(confirmation, '\0');

            if (!passwordsMatch) {

                // Clear the first entry because the user must start again.
                Arrays.fill(password, '\0');

                System.out.println(
                        messageProvider.getMessage("master_password_mismatch")
                );

                // Restart the loop and request both entries again.
                continue;
            }

            // Retrieve all validation errors instead of stopping at the first one.
            List<String> validationErrors =
                    masterPasswordService.getMasterPasswordValidationErrors(password);

            if (validationErrors.isEmpty()) {

                // Inform the user that the master password has been created.
                System.out.println(
                        messageProvider.getMessage("master_password_created")
                );

                // Wait for the user before returning the password.
                scanner.nextLine();

                return password;
            }

            // Inform the user that the password does not satisfy the requirements.
            System.out.println(
                    messageProvider.getMessage("master_password_invalid")
            );

            // Display each unmet requirement in the selected language.
            displayValidationErrors(validationErrors);

            // The invalid password is no longer needed.
            Arrays.fill(password, '\0');

            // Restart the loop so the user can enter a new password.
        }
    }

    /**
     * Displays all master password requirements.
     */
    private void displayMasterPasswordRequirements() {

        System.out.println(
                messageProvider.getMessage("master_password_requirements")
        );

        System.out.println(
                "- " + messageProvider.getMessage("master_password_min_length")
        );

        System.out.println(
                "- " + messageProvider.getMessage("master_password_uppercase")
        );

        System.out.println(
                "- " + messageProvider.getMessage("master_password_lowercase")
        );

        System.out.println(
                "- " + messageProvider.getMessage("master_password_digit")
        );

        System.out.println(
                "- " + messageProvider.getMessage("master_password_symbol")
        );

        // Leading and trailing whitespace are covered by one combined requirement.
        System.out.println(
                "- " + messageProvider.getMessage("master_password_no_edge_whitespace")
        );
    }

    /**
     * Displays the translated messages corresponding to the validation errors.
     *
     * @param validationErrors list of validation errors returned by the service
     */
    private void displayValidationErrors(List<String> validationErrors) {

        for (String error : validationErrors) {

            String messageKey = switch (error) {

                case "Master password must contain at least 16 characters." ->
                        "master_password_min_length";

                case "Master password must contain at least one uppercase letter (A-Z)." ->
                        "master_password_uppercase";

                case "Master password must contain at least one lowercase letter (a-z)." ->
                        "master_password_lowercase";

                case "Master password must contain at least one digit (0-9)." ->
                        "master_password_digit";

                case "Master password must contain at least one symbol (e.g. @, _, !, #, $, %, &, *)." ->
                        "master_password_symbol";

                case "Master password must not start or end with whitespace." ->
                        "master_password_no_edge_whitespace";

                default -> null;
            };

            if (messageKey != null) {
                System.out.println("- " + messageProvider.getMessage(messageKey));
            } else {
                // Preserve unexpected validation messages instead of hiding them.
                System.out.println("- " + error);
            }
        }
    }


    /**
     * Requests the existing master password from the user.
     *
     * <p>This method is intended for unlocking an existing password space.
     * Unlike the password creation workflow, it does not generate or
     * validate a new password. Authentication is handled by VaultService.</p>
     *
     * @return the entered master password as a character array
     */
    public char[] requestExistingMasterPassword() {

        // Display the translated prompt for the existing master password.
        System.out.println(
                messageProvider.getMessage("enter_master_password")
        );

        // Read the password directly into a character array.
        // This avoids creating an additional immutable String copy.
        return scanner.nextLine().toCharArray();
    }


}
