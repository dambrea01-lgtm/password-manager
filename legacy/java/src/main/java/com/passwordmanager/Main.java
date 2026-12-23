package com.passwordmanager;

// External libraries: JSON serialization and date/time support.
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

// Application layer: services used by the console application.
import com.passwordmanager.application.service.CreateCredentialService;
import com.passwordmanager.application.service.DeleteCredentialService;
import com.passwordmanager.application.service.FindAllCredentialsService;
import com.passwordmanager.application.service.FindCredentialByIdService;
import com.passwordmanager.application.service.MasterPasswordService;
import com.passwordmanager.application.service.UpdateCredentialService;
import com.passwordmanager.application.service.VaultService;
import com.passwordmanager.application.service.VaultSession;

// Domain layer: core models shared across the application.
import com.passwordmanager.domain.model.Credential;
import com.passwordmanager.domain.model.Language;

// Infrastructure layer: persistence implementations.
import com.passwordmanager.infrastructure.persistence.EncryptedCredentialRepository;
import com.passwordmanager.infrastructure.persistence.VaultFileStorage;
import com.passwordmanager.infrastructure.persistence.VaultJsonMapper;
import com.passwordmanager.infrastructure.persistence.VaultMetadataFileStorage;

// Infrastructure layer: security implementations.
import com.passwordmanager.infrastructure.security.CredentialEncryptor;
import com.passwordmanager.infrastructure.security.MasterKeyDeriver;
import com.passwordmanager.infrastructure.security.MasterPasswordValidator;
import com.passwordmanager.infrastructure.security.PasswordGenerator;
import com.passwordmanager.infrastructure.security.PasswordVerifier;

// Presentation layer: console interface components.
import com.passwordmanager.presentation.console.ConsoleMenu;
import com.passwordmanager.presentation.console.CredentialConsole;
import com.passwordmanager.presentation.console.LanguageSelector;
import com.passwordmanager.presentation.console.MasterPasswordConsole;
import com.passwordmanager.presentation.console.MessageProvider;
import com.passwordmanager.presentation.console.PasswordGeneratorConsole;
import com.passwordmanager.presentation.console.PasswordSpaceMenu;

// Java standard library: file paths, security, collections and input.
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Main entry point of the Password Manager application.
 *
 * <p>This class initializes the application's infrastructure,
 * security components and console interface.</p>
 *
 * <p>It coordinates master password operations, vault creation,
 * vault authentication and access to the password space menu.</p>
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
     */
    private static final Path VAULT_FILE_PATH =
            Path.of("data", "vault.json");

    /**
     * Relative path used to store the vault authentication metadata.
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
        run(
                VAULT_FILE_PATH,
                VAULT_METADATA_FILE_PATH
        );
    }

    /**
     * Initializes and runs the Password Manager application using
     * the supplied storage locations.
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
        Scanner scanner = new Scanner(System.in);

        // Configure Jackson for JSON serialization and deserialization.
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        // Create the mapper responsible for converting vault data to JSON.
        VaultJsonMapper vaultJsonMapper =
                new VaultJsonMapper(objectMapper);

        // Create the storage component for the encrypted vault.
        VaultFileStorage vaultFileStorage =
                new VaultFileStorage(
                        vaultFilePath,
                        vaultJsonMapper
                );

        // Create the storage component for authentication metadata.
        VaultMetadataFileStorage vaultMetadataFileStorage =
                new VaultMetadataFileStorage(
                        vaultMetadataFilePath,
                        objectMapper
                );

        // Create the component responsible for generating salts
        // and deriving the master encryption key using PBKDF2.
        MasterKeyDeriver masterKeyDeriver =
                new MasterKeyDeriver();

        // Create the component responsible for master password verification.
        PasswordVerifier passwordVerifier =
                new PasswordVerifier();

        // Create the component responsible for validating master passwords.
        MasterPasswordValidator masterPasswordValidator =
                new MasterPasswordValidator();

        // Create the application service responsible for vault management.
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

            // Create the main menu.
            ConsoleMenu consoleMenu =
                    new ConsoleMenu(scanner, messageProvider);

            // Keep displaying the menu until the user chooses to exit.
            boolean running = true;

            while (running) {

                // Check whether either vault-related file already exists.
                boolean vaultFilesExist =
                        vaultFileStorage.exists()
                                || vaultMetadataFileStorage.exists();

                // Display the menu according to the current vault state.
                String selectedOption =
                        consoleMenu.displayMenu(vaultFilesExist);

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

                        // Create the service responsible for master password operations.
                        MasterPasswordService masterPasswordService =
                                new MasterPasswordService(
                                        passwordGenerator,
                                        masterPasswordValidator
                                );

                        // Create the console component responsible for obtaining
                        // a valid master password.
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

                                // Create the password vault using the selected password.
                                vaultService.createVault(masterPassword);

                                // Authenticate with the newly created password.
                                VaultSession vaultSession =
                                        vaultService.unlockVault(masterPassword);

                                if (vaultSession.isUnlocked()) {

                                    // Create the password space menu.
                                    PasswordSpaceMenu passwordSpaceMenu =
                                            new PasswordSpaceMenu(
                                                    scanner,
                                                    messageProvider
                                            );

                                    // Keep the password space menu active
                                    // until the user chooses to return.
                                    boolean passwordSpaceRunning = true;

                                    while (passwordSpaceRunning
                                            && vaultSession.isUnlocked()) {

                                        String passwordSpaceOption =
                                                passwordSpaceMenu.displayMenu();

                                        switch (passwordSpaceOption) {

                                            // Lock the session and return to the main menu.
                                            case "0" -> {
                                                vaultSession.lock();
                                                passwordSpaceRunning = false;
                                            }

                                            // Display saved credentials and their viewing options.
                                            case "1" -> displaySavedCredentials(
                                                    scanner,
                                                    vaultFileStorage,
                                                    vaultJsonMapper,
                                                    vaultSession,
                                                    messageProvider
                                            );

                                            // Create and save a new encrypted credential.
                                            case "2" -> addNewCredential(
                                                    scanner,
                                                    messageProvider,
                                                    vaultFileStorage,
                                                    vaultJsonMapper,
                                                    vaultSession
                                            );

                                            // Edit an existing saved credential.
                                            case "3" -> editSavedCredential(
                                                    scanner,
                                                    messageProvider,
                                                    vaultFileStorage,
                                                    vaultJsonMapper,
                                                    vaultSession
                                            );

                                            // Delete an existing saved credential.
                                            case "4" -> deleteSavedCredential(
                                                    scanner,
                                                    messageProvider,
                                                    vaultFileStorage,
                                                    vaultJsonMapper,
                                                    vaultSession
                                            );

                                            // Handle invalid selections.
                                            default -> System.out.println(
                                                    messageProvider.getMessage("invalid_option")
                                            );
                                        }
                                    }
                                }

                            } finally {

                                // Clear the password array after its use.
                                Arrays.fill(masterPassword, '\0');
                            }
                        }
                    }

                    // Option 2 opens an existing password space.
                    case "2" -> openPasswordSpace(
                            scanner,
                            messageProvider,
                            vaultService,
                            vaultFileStorage,
                            vaultJsonMapper
                    );

                    // Option 3 allows the user to generate a password.
                    case "3" -> {

                        // Create the password generator using SecureRandom.
                        PasswordGenerator passwordGenerator =
                                new PasswordGenerator(new SecureRandom());

                        // Create the service responsible for password operations.
                        MasterPasswordService masterPasswordService =
                                new MasterPasswordService(
                                        passwordGenerator,
                                        masterPasswordValidator
                                );

                        // Create the console component for password generation.
                        PasswordGeneratorConsole passwordGeneratorConsole =
                                new PasswordGeneratorConsole(
                                        scanner,
                                        messageProvider,
                                        masterPasswordService
                                );

                        // Start the password generation interaction.
                        passwordGeneratorConsole.run();
                    }

                    // Option 4 allows the user to change the application language.
                    case "4" -> {

                        // Ask the user to select another language.
                        selectedLanguage =
                                languageSelector.selectLanguage();

                        // Recreate the message provider with the selected language.
                        messageProvider =
                                new MessageProvider(selectedLanguage);

                        // Recreate the menu using the updated translations.
                        consoleMenu =
                                new ConsoleMenu(scanner, messageProvider);
                    }

                    // Option 5 allows the user to permanently delete the password space.
                    case "5" -> deletePasswordSpace(
                            scanner,
                            messageProvider,
                            vaultService
                    );

                    // Handle invalid menu selections.
                    default -> System.out.println(
                            messageProvider.getMessage("invalid_option")
                    );
                }
            }

        } finally {

            // Close the scanner when the application finishes.
            scanner.close();
        }
    }

    /**
     * Opens an existing password space after authenticating the user.
     *
     * <p>Authentication and master key derivation are delegated
     * to {@link VaultService}.</p>
     *
     * <p>The vault session remains unlocked while the user interacts
     * with the password space menu.</p>
     *
     * @param scanner shared scanner used to read console input
     * @param messageProvider provider of translated console messages
     * @param vaultService application service responsible for vault operations
     * @param vaultFileStorage storage component used to access the vault file
     * @param vaultJsonMapper mapper used to convert vault data from JSON
     */
    private static void openPasswordSpace(
            Scanner scanner,
            MessageProvider messageProvider,
            VaultService vaultService,
            VaultFileStorage vaultFileStorage,
            VaultJsonMapper vaultJsonMapper
    ) {

        // Create the password generator required by MasterPasswordService.
        PasswordGenerator passwordGenerator =
                new PasswordGenerator(new SecureRandom());

        // Create the service responsible for master password operations.
        MasterPasswordService masterPasswordService =
                new MasterPasswordService(
                        passwordGenerator,
                        new MasterPasswordValidator()
                );

        // Create the console component responsible for reading
        // the existing master password.
        MasterPasswordConsole masterPasswordConsole =
                new MasterPasswordConsole(
                        scanner,
                        messageProvider,
                        masterPasswordService
                );

        // Request the existing master password.
        char[] masterPassword =
                masterPasswordConsole.requestExistingMasterPassword();

        try {

            // Verify the password and unlock the vault.
            VaultSession vaultSession =
                    vaultService.unlockVault(masterPassword);

            // Create the password space menu after authentication.
            PasswordSpaceMenu passwordSpaceMenu =
                    new PasswordSpaceMenu(
                            scanner,
                            messageProvider
                    );

            boolean passwordSpaceRunning = true;

            while (passwordSpaceRunning && vaultSession.isUnlocked()) {

                String passwordSpaceOption =
                        passwordSpaceMenu.displayMenu();

                switch (passwordSpaceOption) {

                    // Lock the session and return to the main menu.
                    case "0" -> {
                        vaultSession.lock();
                        passwordSpaceRunning = false;
                    }

                    // Display saved credentials and their viewing options.
                    case "1" -> displaySavedCredentials(
                            scanner,
                            vaultFileStorage,
                            vaultJsonMapper,
                            vaultSession,
                            messageProvider
                    );

                    // Create and save a new encrypted credential.
                    case "2" -> addNewCredential(
                            scanner,
                            messageProvider,
                            vaultFileStorage,
                            vaultJsonMapper,
                            vaultSession
                    );

                    // Edit an existing saved credential.
                    case "3" -> editSavedCredential(
                            scanner,
                            messageProvider,
                            vaultFileStorage,
                            vaultJsonMapper,
                            vaultSession
                    );

                    // Delete an existing saved credential.
                    case "4" -> deleteSavedCredential(
                            scanner,
                            messageProvider,
                            vaultFileStorage,
                            vaultJsonMapper,
                            vaultSession
                    );

                    // Handle invalid selections.
                    default -> System.out.println(
                            messageProvider.getMessage("invalid_option")
                    );
                }
            }

        } catch (IllegalStateException exception) {

            // Distinguish an incorrect password from other application errors.
            if ("Incorrect master password.".equals(exception.getMessage())) {

                System.out.println(
                        messageProvider.getMessage("incorrect_master_password")
                );

            } else {

                // Propagate unexpected errors instead of hiding them.
                throw exception;
            }

        } finally {

            // Clear the entered password after authentication.
            Arrays.fill(masterPassword, '\0');
        }
    }

    /**
     * Displays the saved credentials and allows the user to reveal
     * an individual credential password.
     *
     * <p>The credential list never displays actual passwords.
     * Passwords are retrieved individually using
     * {@link FindCredentialByIdService}.</p>
     *
     * <p>After a password is displayed, the user must press Enter
     * before returning to the credential list.</p>
     *
     * @param scanner shared scanner used to read console input
     * @param vaultFileStorage storage component used to access the vault
     * @param vaultJsonMapper mapper used to convert vault data from JSON
     * @param vaultSession unlocked session providing access to the master key
     * @param messageProvider provider of translated console messages
     */
    private static void displaySavedCredentials(
            Scanner scanner,
            VaultFileStorage vaultFileStorage,
            VaultJsonMapper vaultJsonMapper,
            VaultSession vaultSession,
            MessageProvider messageProvider
    ) {

        // Create the encryption component used by the repository.
        CredentialEncryptor credentialEncryptor =
                new CredentialEncryptor();

        // Create the repository responsible for encrypted credential persistence.
        EncryptedCredentialRepository credentialRepository =
                new EncryptedCredentialRepository(
                        vaultFileStorage,
                        vaultJsonMapper,
                        credentialEncryptor,
                        vaultSession
                );

        // Create the service responsible for retrieving all credentials.
        FindAllCredentialsService findAllCredentialsService =
                new FindAllCredentialsService(credentialRepository);

        // Create the service responsible for retrieving one credential by UUID.
        FindCredentialByIdService findCredentialByIdService =
                new FindCredentialByIdService(credentialRepository);

        // Keep the credential viewing interaction active until the user returns.
        boolean viewingCredentials = true;

        while (viewingCredentials) {

            // Retrieve the current credentials from the repository.
            List<Credential> credentials =
                    findAllCredentialsService.execute();

            // Display the translated credentials section.
            System.out.println();
            System.out.println("==============================");
            System.out.println(
                    messageProvider.getMessage("saved_credentials_title")
            );
            System.out.println("==============================");

            // Check whether the vault contains any saved credentials.
            if (credentials.isEmpty()) {

                System.out.println(
                        messageProvider.getMessage("no_saved_credentials")
                );

                // There is nothing to display or select.
                return;
            }

            // Display every credential with a sequential number.
            for (int i = 0; i < credentials.size(); i++) {

                Credential credential = credentials.get(i);

                System.out.println();

                // Display the credential number and service name.
                System.out.println(
                        "[" + (i + 1) + "] " + credential.getService()
                );

                // Display the associated username.
                System.out.println(
                        messageProvider.getMessage("credential_username")
                                + ": " + credential.getUsername()
                );

                // Display notes or a dash when no notes are available.
                String notes = credential.getNotes();

                System.out.println(
                        messageProvider.getMessage("credential_notes")
                                + ": "
                                + (notes == null || notes.isBlank() ? "-" : notes)
                );

                // Keep the actual password hidden in the credential list.
                System.out.println(
                        messageProvider.getMessage("hidden_password")
                                + ": ********"
                );

                System.out.println("------------------------------");
            }

            // Display the available credential viewing options.
            PasswordSpaceMenu passwordSpaceMenu =
                    new PasswordSpaceMenu(scanner, messageProvider);

            String selectedOption =
                    passwordSpaceMenu.displayCredentialOptions();

            switch (selectedOption) {

                // Return to the password space menu.
                case "0" -> viewingCredentials = false;

                // Ask the user which credential password should be displayed.
                case "1" -> {

                    String credentialNumber =
                            passwordSpaceMenu.requestCredentialNumber();

                    try {

                        // Convert the selected number into a zero-based list index.
                        int selectedIndex =
                                Integer.parseInt(credentialNumber) - 1;

                        // Check that the selected number identifies an existing credential.
                        if (selectedIndex < 0
                                || selectedIndex >= credentials.size()) {

                            System.out.println(
                                    messageProvider.getMessage("credential_not_found")
                            );

                            break;
                        }

                        // Obtain the UUID of the selected credential.
                        Credential selectedCredential =
                                credentials.get(selectedIndex);

                        // Retrieve the credential through the application service.
                        Optional<Credential> credentialResult =
                                findCredentialByIdService.execute(
                                        selectedCredential.getId()
                                );

                        if (credentialResult.isEmpty()) {

                            System.out.println(
                                    messageProvider.getMessage("credential_not_found")
                            );

                            break;
                        }

                        // Display only the password belonging to the selected credential.
                        System.out.println();
                        System.out.println(
                                messageProvider.getMessage("revealed_password")
                                        + ": "
                                        + credentialResult.get().getPassword()
                        );

                        // Ask the user to press Enter before returning to the list.
                        System.out.println(
                                messageProvider.getMessage("press_enter_to_return")
                        );

                        scanner.nextLine();

                        // The loop starts again and refreshes the credential list.
                    } catch (NumberFormatException exception) {

                        // Handle input that is not a valid integer.
                        System.out.println(
                                messageProvider.getMessage("credential_not_found")
                        );
                    }
                }

                // Handle invalid viewing menu selections.
                default -> System.out.println(
                        messageProvider.getMessage("invalid_option")
                );
            }
        }
    }

    /**
     * Requests, creates and saves a new credential in the encrypted vault.
     *
     * <p>Credential creation is delegated to
     * {@link CreateCredentialService}.</p>
     *
     * @param scanner shared scanner used to read console input
     * @param messageProvider provider of translated console messages
     * @param vaultFileStorage storage component used to access the vault
     * @param vaultJsonMapper mapper used to convert vault data from JSON
     * @param vaultSession unlocked session providing access to the master key
     */
    private static void addNewCredential(
            Scanner scanner,
            MessageProvider messageProvider,
            VaultFileStorage vaultFileStorage,
            VaultJsonMapper vaultJsonMapper,
            VaultSession vaultSession
    ) {

        // Create the encryption component used by the repository.
        CredentialEncryptor credentialEncryptor =
                new CredentialEncryptor();

        // Create the repository responsible for encrypted persistence.
        EncryptedCredentialRepository credentialRepository =
                new EncryptedCredentialRepository(
                        vaultFileStorage,
                        vaultJsonMapper,
                        credentialEncryptor,
                        vaultSession
                );

        // Create the application service responsible for credential creation.
        CreateCredentialService createCredentialService =
                new CreateCredentialService(credentialRepository);

        // Create the console component responsible for collecting user input.
        CredentialConsole credentialConsole =
                new CredentialConsole(scanner, messageProvider);

        // Request the credential information from the user.
        String[] credentialData =
                credentialConsole.requestCredentialData();

        try {

            // Delegate validation, domain object creation and persistence
            // to the application service and encrypted repository.
            createCredentialService.execute(
                    credentialData[0],
                    credentialData[1],
                    credentialData[2],
                    credentialData[3]
            );

            System.out.println(
                    messageProvider.getMessage("credential_created")
            );

        } catch (RuntimeException exception) {

            // Display a translated error message if credential creation fails.
            System.out.println(
                    messageProvider.getMessage("credential_creation_error")
            );

        } finally {

            // Clear references to the collected values.
            // This does not erase immutable String objects from memory.
            Arrays.fill(credentialData, null);
        }
    }


    /**
     * Displays saved credentials and allows the user to edit
     * an individual credential.
     *
     * <p>The user selects a credential by its displayed number.
     * The selected credential is retrieved and passed to
     * {@link CredentialConsole} to collect the requested changes.</p>
     *
     * <p>The actual update operation is delegated to
     * {@link UpdateCredentialService}, while encrypted persistence
     * is handled by {@link EncryptedCredentialRepository}.</p>
     *
     * @param scanner shared scanner used to read console input
     * @param messageProvider provider of translated console messages
     * @param vaultFileStorage storage component used to access the vault
     * @param vaultJsonMapper mapper used to convert vault data from JSON
     * @param vaultSession unlocked session providing access to the master key
     */
    private static void editSavedCredential(
            Scanner scanner,
            MessageProvider messageProvider,
            VaultFileStorage vaultFileStorage,
            VaultJsonMapper vaultJsonMapper,
            VaultSession vaultSession
    ) {

        // Create the encryption component used by the repository.
        CredentialEncryptor credentialEncryptor =
                new CredentialEncryptor();

        // Create the repository responsible for encrypted persistence.
        EncryptedCredentialRepository credentialRepository =
                new EncryptedCredentialRepository(
                        vaultFileStorage,
                        vaultJsonMapper,
                        credentialEncryptor,
                        vaultSession
                );

        // Create the application services required to retrieve and update credentials.
        FindAllCredentialsService findAllCredentialsService =
                new FindAllCredentialsService(credentialRepository);

        FindCredentialByIdService findCredentialByIdService =
                new FindCredentialByIdService(credentialRepository);

        UpdateCredentialService updateCredentialService =
                new UpdateCredentialService(credentialRepository);

        // Retrieve all saved credentials.
        List<Credential> credentials =
                findAllCredentialsService.execute();

        // Check whether there are credentials available for editing.
        if (credentials.isEmpty()) {

            System.out.println(
                    messageProvider.getMessage("no_saved_credentials")
            );

            return;
        }

        // Display the available credentials with their sequential numbers.
        System.out.println();
        System.out.println("==============================");
        System.out.println(
                messageProvider.getMessage("saved_credentials_title")
        );
        System.out.println("==============================");

        for (int i = 0; i < credentials.size(); i++) {

            Credential credential = credentials.get(i);

            // Display only the service and username.
            // Passwords must remain hidden in this list.
            System.out.println(
                    "[" + (i + 1) + "] " + credential.getService()
            );

            System.out.println(
                    messageProvider.getMessage("credential_username")
                            + ": " + credential.getUsername()
            );

            System.out.println("------------------------------");
        }

        // Ask the user to select the credential to edit.
        PasswordSpaceMenu passwordSpaceMenu =
                new PasswordSpaceMenu(scanner, messageProvider);

        String credentialNumber =
                passwordSpaceMenu.requestCredentialNumber();

        try {

            // Convert the selected number into a zero-based list index.
            int selectedIndex =
                    Integer.parseInt(credentialNumber.trim()) - 1;

            // Check whether the selected number identifies an existing credential.
            if (selectedIndex < 0 || selectedIndex >= credentials.size()) {

                System.out.println(
                        messageProvider.getMessage("credential_not_found")
                );

                return;
            }

            // Obtain the selected credential from the displayed list.
            Credential selectedCredential =
                    credentials.get(selectedIndex);

            // Retrieve the selected credential through the application service.
            Optional<Credential> credentialResult =
                    findCredentialByIdService.execute(
                            selectedCredential.getId()
                    );

            // Check that the selected credential still exists.
            if (credentialResult.isEmpty()) {

                System.out.println(
                        messageProvider.getMessage("credential_not_found")
                );

                return;
            }

            // Create the console component responsible for collecting
            // the information that the user wants to update.
            CredentialConsole credentialConsole =
                    new CredentialConsole(scanner, messageProvider);

            // Request the updated values while preserving fields
            // that the user chooses not to modify.
            String[] updatedCredentialData =
                    credentialConsole.requestUpdatedCredentialData(
                            credentialResult.get()
                    );

            try {

                // Delegate the update operation to the application service.
                // The original UUID is preserved by UpdateCredentialService.
                updateCredentialService.execute(
                        credentialResult.get().getId(),
                        updatedCredentialData[0],
                        updatedCredentialData[1],
                        updatedCredentialData[2],
                        updatedCredentialData[3]
                );

                // Inform the user that the update was successful.
                System.out.println(
                        messageProvider.getMessage("credential_updated")
                );

            } catch (RuntimeException exception) {

                // Display a translated message if the update fails.
                System.out.println(
                        messageProvider.getMessage("credential_update_error")
                );

            } finally {

                // Clear references to the collected values.
                // This does not erase immutable String objects from memory.
                Arrays.fill(updatedCredentialData, null);
            }

        } catch (NumberFormatException exception) {

            // Handle input that cannot be converted into a credential number.
            System.out.println(
                    messageProvider.getMessage("credential_not_found")
            );
        }
    }

    /**
     * Displays saved credentials and allows the user to delete
     * an individual credential after explicit confirmation.
     *
     * <p>The user selects a credential using its displayed number.
     * The selected credential is retrieved by its UUID before
     * the deletion operation is performed.</p>
     *
     * <p>Deletion is delegated to {@link DeleteCredentialService},
     * while encrypted persistence is handled by
     * {@link EncryptedCredentialRepository}.</p>
     *
     * <p>The application requests explicit confirmation before
     * deleting the selected credential. The user can confirm
     * using {@code "Y"} in English or {@code "S"} in Spanish.
     * Any other response cancels the operation.</p>
     *
     * @param scanner shared scanner used to read console input
     * @param messageProvider provider of translated console messages
     * @param vaultFileStorage storage component used to access the vault
     * @param vaultJsonMapper mapper used to convert vault data from JSON
     * @param vaultSession unlocked session providing access to the master key
     */
    private static void deleteSavedCredential(
            Scanner scanner,
            MessageProvider messageProvider,
            VaultFileStorage vaultFileStorage,
            VaultJsonMapper vaultJsonMapper,
            VaultSession vaultSession
    ) {

        // Create the encryption component used by the repository.
        CredentialEncryptor credentialEncryptor =
                new CredentialEncryptor();

        // Create the repository responsible for encrypted persistence.
        EncryptedCredentialRepository credentialRepository =
                new EncryptedCredentialRepository(
                        vaultFileStorage,
                        vaultJsonMapper,
                        credentialEncryptor,
                        vaultSession
                );

        // Create the application services required to retrieve
        // and delete saved credentials.
        FindAllCredentialsService findAllCredentialsService =
                new FindAllCredentialsService(credentialRepository);

        FindCredentialByIdService findCredentialByIdService =
                new FindCredentialByIdService(credentialRepository);

        DeleteCredentialService deleteCredentialService =
                new DeleteCredentialService(credentialRepository);

        // Retrieve all currently saved credentials.
        List<Credential> credentials =
                findAllCredentialsService.execute();

        // Check whether there are credentials available for deletion.
        if (credentials.isEmpty()) {

            System.out.println(
                    messageProvider.getMessage("no_saved_credentials")
            );

            return;
        }

        // Display the available credentials with their sequential numbers.
        System.out.println();
        System.out.println("==============================");
        System.out.println(
                messageProvider.getMessage("saved_credentials_title")
        );
        System.out.println("==============================");

        for (int i = 0; i < credentials.size(); i++) {

            Credential credential = credentials.get(i);

            // Display the credential number and service name.
            System.out.println(
                    "[" + (i + 1) + "] " + credential.getService()
            );

            // Display the associated username.
            System.out.println(
                    messageProvider.getMessage("credential_username")
                            + ": " + credential.getUsername()
            );

            System.out.println("------------------------------");
        }

        // Ask the user to select the credential to delete.
        PasswordSpaceMenu passwordSpaceMenu =
                new PasswordSpaceMenu(scanner, messageProvider);

        String credentialNumber =
                passwordSpaceMenu.requestCredentialNumber();

        try {

            // Convert the selected number into a zero-based list index.
            int selectedIndex =
                    Integer.parseInt(credentialNumber.trim()) - 1;

            // Check whether the selected number identifies
            // an existing credential in the displayed list.
            if (selectedIndex < 0 || selectedIndex >= credentials.size()) {

                System.out.println(
                        messageProvider.getMessage("credential_not_found")
                );

                return;
            }

            // Obtain the selected credential from the displayed list.
            Credential selectedCredential =
                    credentials.get(selectedIndex);

            // Retrieve the selected credential using its UUID.
            Optional<Credential> credentialResult =
                    findCredentialByIdService.execute(
                            selectedCredential.getId()
                    );

            // Check that the selected credential still exists.
            if (credentialResult.isEmpty()) {

                System.out.println(
                        messageProvider.getMessage("credential_not_found")
                );

                return;
            }

            // Ask the user to confirm the deletion.
            System.out.println(
                    messageProvider.getMessage("confirm_credential_deletion")
            );

            // Read the confirmation and normalize the input.
            String confirmation =
                    scanner.nextLine().trim();

            // Accept Y in English and S in Spanish.
            boolean deletionConfirmed =
                    confirmation.equalsIgnoreCase("Y")
                            || confirmation.equalsIgnoreCase("S");

            // Cancel the operation when the user does not explicitly confirm.
            if (!deletionConfirmed) {

                System.out.println(
                        messageProvider.getMessage("credential_deletion_cancelled")
                );

                return;
            }

            try {

                // Delegate the deletion to the application service.
                // The repository handles the encrypted persistence.
                deleteCredentialService.execute(
                        credentialResult.get().getId()
                );

                // Inform the user that the credential was deleted successfully.
                System.out.println(
                        messageProvider.getMessage("credential_deleted")
                );

            } catch (RuntimeException exception) {

                // Display a translated message if the deletion fails.
                System.out.println(
                        messageProvider.getMessage("credential_deletion_error")
                );
            }

        } catch (NumberFormatException exception) {

            // Handle input that cannot be converted into a credential number.
            System.out.println(
                    messageProvider.getMessage("credential_not_found")
            );
        }
    }

    /**
     * Deletes the entire password space after explicit user confirmation
     * and successful master password authentication.
     *
     * <p>The user must first confirm the permanent deletion.
     * If the operation is confirmed, the existing master password
     * is requested and verified by {@link VaultService}.</p>
     *
     * <p>If authentication succeeds, the vault and its metadata
     * are deleted. The operation cannot be undone.</p>
     *
     * @param scanner shared scanner used to read console input
     * @param messageProvider provider of translated console messages
     * @param vaultService application service responsible for vault operations
     */
    private static void deletePasswordSpace(
            Scanner scanner,
            MessageProvider messageProvider,
            VaultService vaultService
    ) {

        // Display the permanent deletion warning.
        System.out.println(
                messageProvider.getMessage("confirm_vault_deletion")
        );

        // Read and normalize the user's confirmation.
        String confirmation = scanner.nextLine().trim();

        // Accept Y in English and S in Spanish.
        boolean deletionConfirmed =
                confirmation.equalsIgnoreCase("Y")
                        || confirmation.equalsIgnoreCase("S");

        // Cancel the operation unless the user explicitly confirms.
        if (!deletionConfirmed) {

            System.out.println(
                    messageProvider.getMessage("vault_deletion_cancelled")
            );

            return;
        }

        // Create the password generator required by MasterPasswordService.
        PasswordGenerator passwordGenerator =
                new PasswordGenerator(new SecureRandom());

        // Create the service responsible for master password operations.
        MasterPasswordService masterPasswordService =
                new MasterPasswordService(
                        passwordGenerator,
                        new MasterPasswordValidator()
                );

        // Create the console component responsible for reading
        // the existing master password.
        MasterPasswordConsole masterPasswordConsole =
                new MasterPasswordConsole(
                        scanner,
                        messageProvider,
                        masterPasswordService
                );

        // Request the existing master password.
        char[] masterPassword =
                masterPasswordConsole.requestExistingMasterPassword();

        try {

            // Authenticate the user and permanently delete the password space.
            vaultService.deleteVault(masterPassword);

            // Display the successful deletion message.
            System.out.println(
                    messageProvider.getMessage("vault_deleted")
            );

        } catch (IllegalStateException exception) {

            // Handle an incorrect master password.
            if ("Incorrect master password.".equals(exception.getMessage())) {

                System.out.println(
                        messageProvider.getMessage("incorrect_master_password")
                );

            } else {

                // Propagate unexpected application errors.
                throw exception;
            }

        } finally {

            // Clear the password array after its use.
            Arrays.fill(masterPassword, '\0');
        }
    }

}
