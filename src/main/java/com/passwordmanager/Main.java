
package com.passwordmanager;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.passwordmanager.application.service.MasterPasswordService;
import com.passwordmanager.application.service.VaultService;
import com.passwordmanager.application.service.VaultSession;
import com.passwordmanager.infrastructure.persistence.VaultFileStorage;
import com.passwordmanager.infrastructure.persistence.VaultJsonMapper;
import com.passwordmanager.infrastructure.persistence.VaultMetadataFileStorage;
import com.passwordmanager.infrastructure.security.MasterKeyDeriver;
import com.passwordmanager.infrastructure.security.MasterPasswordValidator;
import com.passwordmanager.infrastructure.security.PasswordGenerator;
import com.passwordmanager.infrastructure.security.PasswordVerifier;
import com.passwordmanager.presentation.console.ConsoleMenu;
import com.passwordmanager.presentation.console.Language;
import com.passwordmanager.presentation.console.LanguageSelector;
import com.passwordmanager.presentation.console.MasterPasswordConsole;
import com.passwordmanager.presentation.console.MessageProvider;
import com.passwordmanager.presentation.console.PasswordGeneratorConsole;
import com.passwordmanager.presentation.console.PasswordSpaceMenu;

import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Scanner;

/**
 * Main entry point of the Password Manager application.
 *
 * <p>This class initializes the application's infrastructure,
 * security components and console interface.</p>
 *
 * <p>It also coordinates master password operations and initializes
 * the application service responsible for vault management.</p>
 *
 * <p>The encrypted vault and its authentication metadata are stored
 * in separate JSON files.</p>
 *
 * <p>The application supports configurable storage paths so that
 * automated tests can use isolated temporary files without
 * interacting with the real application data.</p>
 */
public class Main {

    /**
     * Relative path used to store the encrypted vault file.
     *
     * <p>The file contains the vault format version, cryptographic
     * salt and encrypted credential data.</p>
     */
    private static final Path VAULT_FILE_PATH =
            Path.of("data", "vault.json");

    /**
     * Relative path used to store the vault authentication metadata.
     *
     * <p>This file contains the salt and password verifier required
     * to authenticate the master password.</p>
     */
    private static final Path VAULT_METADATA_FILE_PATH =
            Path.of("data", "vault-metadata.json");

    /**
     * Prevents instantiation of this utility-style entry-point class.
     */
    private Main() {
        // Main only exposes static application entry points.
    }

    /**
     * Starts the Password Manager application using the default
     * production storage paths.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        // Delegate application startup to the configurable run method.
        // Normal application execution continues to use the data directory.
        run(
                VAULT_FILE_PATH,
                VAULT_METADATA_FILE_PATH
        );
    }

    /**
     * Initializes and runs the Password Manager application using
     * the supplied storage locations.
     *
     * <p>This method separates application initialization from the
     * default entry point. It allows automated tests to provide
     * temporary storage paths and prevents tests from modifying
     * real application data.</p>
     *
     * @param vaultFilePath location of the encrypted vault file;
     *                      must not be null
     * @param vaultMetadataFilePath location of the authentication
     *                              metadata file; must not be null
     */
    static void run(
            Path vaultFilePath,
            Path vaultMetadataFilePath
    ) {

        // Validate the supplied paths before initializing the application.
        if (vaultFilePath == null) {
            throw new IllegalArgumentException(
                    "Vault file path must not be null."
            );
        }

        if (vaultMetadataFilePath == null) {
            throw new IllegalArgumentException(
                    "Vault metadata file path must not be null."
            );
        }

        // Create one shared scanner for the entire console application.
        // Sharing the scanner avoids creating multiple readers for System.in.
        Scanner scanner = new Scanner(System.in);

        // Create the Jackson ObjectMapper responsible for JSON conversion.
        ObjectMapper objectMapper = new ObjectMapper();

        // Register JavaTimeModule to support LocalDateTime serialization.
        objectMapper.registerModule(new JavaTimeModule());

        // Create the mapper responsible for converting vault data
        // to and from JSON.
        VaultJsonMapper vaultJsonMapper =
                new VaultJsonMapper(objectMapper);

        // Create the storage component responsible for the encrypted vault file.
        // The path is injected instead of being hard-coded in this method.
        VaultFileStorage vaultFileStorage =
                new VaultFileStorage(
                        vaultFilePath,
                        vaultJsonMapper
                );

        // Create the storage component responsible for authentication metadata.
        // Both storage components receive their paths independently.
        VaultMetadataFileStorage vaultMetadataFileStorage =
                new VaultMetadataFileStorage(
                        vaultMetadataFilePath,
                        objectMapper
                );

        // Create the component responsible for generating random salts
        // and deriving the master encryption key using PBKDF2.
        MasterKeyDeriver masterKeyDeriver =
                new MasterKeyDeriver();

        // Create the component responsible for generating password verifiers
        // and verifying master passwords during vault authentication.
        PasswordVerifier passwordVerifier =
                new PasswordVerifier();

        // Create the component responsible for validating master passwords
        // against the security requirements defined by the application.
        MasterPasswordValidator masterPasswordValidator =
                new MasterPasswordValidator();

        // Create the application service responsible for vault management.
        // Each dependency is supplied through constructor injection.
        VaultService vaultService =
                new VaultService(
                        vaultFileStorage,
                        masterKeyDeriver,
                        vaultMetadataFileStorage,
                        passwordVerifier,
                        masterKeyDeriver,
                        passwordVerifier,
                        masterPasswordValidator
                );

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

                // Check whether at least one vault-related file already exists.
                // If either file exists, the application must not offer vault creation.
                boolean vaultFilesExist =
                        vaultFileStorage.exists()
                                || vaultMetadataFileStorage.exists();

                // Display the menu according to the current vault state.
                String selectedOption =
                        consoleMenu.displayMenu(vaultFilesExist);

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

                                // Create the password vault using the selected master password.
                                // This operation generates the authentication metadata
                                // and creates the encrypted vault file.
                                vaultService.createVault(masterPassword);

                                // Authenticate with the newly created master password
                                // and obtain an unlocked vault session.
                                VaultSession vaultSession =
                                        vaultService.unlockVault(masterPassword);

                                // Check that the vault session was successfully unlocked.
                                if (vaultSession.isUnlocked()) {

                                    // Create the password space menu using the shared scanner
                                    // and the current message provider.
                                    PasswordSpaceMenu passwordSpaceMenu =
                                            new PasswordSpaceMenu(
                                                    scanner,
                                                    messageProvider
                                            );

                                    // Keep displaying the password space menu until
                                    // the user chooses to return to the main menu.
                                    boolean passwordSpaceRunning = true;

                                    while (passwordSpaceRunning
                                            && vaultSession.isUnlocked()) {

                                        // Display the password space menu and read the selected option.
                                        String passwordSpaceOption =
                                                passwordSpaceMenu.displayMenu();

                                        // Process the selected password space menu option.
                                        switch (passwordSpaceOption) {

                                            // Option 0 returns to the main menu and locks the vault session.
                                            case "0" -> {
                                                vaultSession.lock();
                                                passwordSpaceRunning = false;
                                            }

                                            // Other operations will be implemented in subsequent steps.
                                            default -> System.out.println(
                                                    messageProvider.getMessage("invalid_option")
                                            );
                                        }
                                    }
                                }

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

                    // Handle invalid menu selections.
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
