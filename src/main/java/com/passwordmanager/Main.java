
package com.passwordmanager;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.passwordmanager.application.service.CreateCredentialService;
import com.passwordmanager.application.service.FindAllCredentialsService;
import com.passwordmanager.application.service.MasterPasswordService;
import com.passwordmanager.application.service.VaultService;
import com.passwordmanager.application.service.VaultSession;
import com.passwordmanager.domain.model.Credential;
import com.passwordmanager.infrastructure.persistence.EncryptedCredentialRepository;
import com.passwordmanager.infrastructure.persistence.VaultFileStorage;
import com.passwordmanager.infrastructure.persistence.VaultJsonMapper;
import com.passwordmanager.infrastructure.persistence.VaultMetadataFileStorage;
import com.passwordmanager.infrastructure.security.CredentialEncryptor;
import com.passwordmanager.infrastructure.security.MasterKeyDeriver;
import com.passwordmanager.infrastructure.security.MasterPasswordValidator;
import com.passwordmanager.infrastructure.security.PasswordGenerator;
import com.passwordmanager.infrastructure.security.PasswordVerifier;
import com.passwordmanager.presentation.console.ConsoleMenu;
import com.passwordmanager.presentation.console.CredentialConsole;
import com.passwordmanager.presentation.console.Language;
import com.passwordmanager.presentation.console.LanguageSelector;
import com.passwordmanager.presentation.console.MasterPasswordConsole;
import com.passwordmanager.presentation.console.MessageProvider;
import com.passwordmanager.presentation.console.PasswordGeneratorConsole;
import com.passwordmanager.presentation.console.PasswordSpaceMenu;

import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.List;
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

                                            // Option 1 retrieves and displays all saved credentials.
                                            case "1" -> displaySavedCredentials(
                                                    vaultFileStorage,
                                                    vaultJsonMapper,
                                                    vaultSession,
                                                    messageProvider
                                            );

                                            // Option 2 creates and saves a new encrypted credential.
                                            case "2" -> addNewCredential(
                                                    scanner,
                                                    messageProvider,
                                                    vaultFileStorage,
                                                    vaultJsonMapper,
                                                    vaultSession
                                            );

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

    /**
     * Opens an existing password space after authenticating the user.
     *
     * <p>This method requests the existing master password and delegates
     * authentication and master key derivation to {@link VaultService}.</p>
     *
     * <p>If authentication succeeds, the method creates and displays
     * the password space menu. The vault session remains unlocked while
     * the user is interacting with that menu.</p>
     *
     * <p>When the user chooses to return to the main menu, the session
     * is locked and the entered master password array is cleared.</p>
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
        // The existing-password workflow does not generate a new password,
        // but MasterPasswordConsole requires this service in its constructor.
        PasswordGenerator passwordGenerator =
                new PasswordGenerator(new SecureRandom());

        // Create the service responsible for master password operations.
        MasterPasswordService masterPasswordService =
                new MasterPasswordService(
                        passwordGenerator,
                        new MasterPasswordValidator()
                );

        // Create the console component responsible for reading
        // the existing master password from the user.
        MasterPasswordConsole masterPasswordConsole =
                new MasterPasswordConsole(
                        scanner,
                        messageProvider,
                        masterPasswordService
                );

        // Request the master password associated with the existing vault.
        char[] masterPassword =
                masterPasswordConsole.requestExistingMasterPassword();

        try {

            // Delegate password verification and key derivation to VaultService.
            // The service verifies the password before unlocking the vault.
            VaultSession vaultSession =
                    vaultService.unlockVault(masterPassword);

            // Create the password space menu after successful authentication.
            PasswordSpaceMenu passwordSpaceMenu =
                    new PasswordSpaceMenu(
                            scanner,
                            messageProvider
                    );

            // Keep the password space menu active while the session is unlocked.
            boolean passwordSpaceRunning = true;

            while (passwordSpaceRunning && vaultSession.isUnlocked()) {

                // Display the menu and read the user's selected option.
                String passwordSpaceOption =
                        passwordSpaceMenu.displayMenu();

                // Process the selected password space operation.
                switch (passwordSpaceOption) {

                    // Option 0 locks the session and returns to the main menu.
                    case "0" -> {
                        vaultSession.lock();
                        passwordSpaceRunning = false;
                    }

                    // Option 1 retrieves and displays all saved credentials.
                    case "1" -> displaySavedCredentials(
                            vaultFileStorage,
                            vaultJsonMapper,
                            vaultSession,
                            messageProvider
                    );

                    // Option 2 creates and saves a new encrypted credential.
                    case "2" -> addNewCredential(
                            scanner,
                            messageProvider,
                            vaultFileStorage,
                            vaultJsonMapper,
                            vaultSession
                    );

                    // Handle invalid menu selections.
                    default -> System.out.println(
                            messageProvider.getMessage("invalid_option")
                    );
                }
            }

        } catch (IllegalStateException exception) {

            // Distinguish an incorrect password from other application errors.
            // VaultService can also throw IllegalStateException for missing
            // or invalid vault data, so those errors must not be misreported.
            if ("Incorrect master password.".equals(exception.getMessage())) {

                // Display a translated message when the supplied password is incorrect.
                System.out.println(
                        messageProvider.getMessage("incorrect_master_password")
                );

            } else {

                // Propagate unexpected errors instead of hiding storage
                // or vault integrity problems.
                throw exception;
            }

        } finally {

            // Clear the entered password after the authentication attempt.
            // This reduces the time the password remains in this mutable array.
            Arrays.fill(masterPassword, '\0');
        }
    }

    /**
     * Retrieves and displays all credentials stored in the unlocked vault.
     *
     * <p>This method creates the encrypted credential repository using
     * the current unlocked vault session and delegates credential
     * retrieval to {@link FindAllCredentialsService}.</p>
     *
     * <p>If no credentials are available, an appropriate translated
     * message is displayed. Otherwise, the service name, username
     * and notes are displayed. Password values are never exposed
     * in the credential list.</p>
     *
     * @param vaultFileStorage storage component used to access the vault file
     * @param vaultJsonMapper mapper used to convert vault data from JSON
     * @param vaultSession unlocked session providing access to the master key
     * @param messageProvider provider used to retrieve translated messages
     */
    private static void displaySavedCredentials(
            VaultFileStorage vaultFileStorage,
            VaultJsonMapper vaultJsonMapper,
            VaultSession vaultSession,
            MessageProvider messageProvider
    ) {

        // Create the encryption component responsible for decrypting
        // credential data using the master key from the current session.
        CredentialEncryptor credentialEncryptor =
                new CredentialEncryptor();

        // Create the repository responsible for retrieving encrypted
        // credentials and converting them into domain objects.
        EncryptedCredentialRepository credentialRepository =
                new EncryptedCredentialRepository(
                        vaultFileStorage,
                        vaultJsonMapper,
                        credentialEncryptor,
                        vaultSession
                );

        // Create the application service responsible for retrieving
        // all credentials without exposing persistence details.
        FindAllCredentialsService findAllCredentialsService =
                new FindAllCredentialsService(credentialRepository);

        // Retrieve all credentials from the encrypted vault.
        List<Credential> credentials =
                findAllCredentialsService.execute();

        // Display the translated title of the credentials section.
        System.out.println();
        System.out.println("==============================");
        System.out.println(
                messageProvider.getMessage("saved_credentials_title")
        );
        System.out.println("==============================");

        // Check whether the vault contains any saved credentials.
        if (credentials.isEmpty()) {

            // Inform the user that no credentials have been saved yet.
            System.out.println(
                    messageProvider.getMessage("no_saved_credentials")
            );

            return;
        }

        // Display every credential retrieved from the repository.
        for (Credential credential : credentials) {

            System.out.println();

            // Display the service associated with this credential.
            System.out.println(
                    messageProvider.getMessage("credential_service")
                            + ": " + credential.getService()
            );

            // Display the username associated with this credential.
            System.out.println(
                    messageProvider.getMessage("credential_username")
                            + ": " + credential.getUsername()
            );

            // Display the notes when available.
            // If no notes exist, display a dash instead of null.
            String notes = credential.getNotes();

            System.out.println(
                    messageProvider.getMessage("credential_notes")
                            + ": "
                            + (notes == null || notes.isBlank() ? "-" : notes)
            );

            // Never display the actual password in the credentials list.
            System.out.println(
                    messageProvider.getMessage("hidden_password")
                            + ": ********"
            );

            System.out.println("------------------------------");
        }
    }

    /**
     * Requests, creates and saves a new credential in the encrypted vault.
     *
     * <p>The method uses the current unlocked vault session to create
     * an encrypted credential repository. Credential creation is
     * delegated to {@link CreateCredentialService}.</p>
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

            // Display the translated success message.
            System.out.println(
                    messageProvider.getMessage("credential_created")
            );

        } catch (RuntimeException exception) {

            // Display a translated error message if credential creation fails.
            System.out.println(
                    messageProvider.getMessage("credential_creation_error")
            );

        } finally {

            // Clear references to the collected values when the operation ends.
            // This does not erase immutable String objects from memory.
            Arrays.fill(credentialData, null);
        }
    }
}
