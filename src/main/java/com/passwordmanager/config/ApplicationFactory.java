
package com.passwordmanager.config;

// Jackson imports.
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

// Application layer imports.
import com.passwordmanager.application.service.CreateCredentialService;
import com.passwordmanager.application.service.DeleteCredentialService;
import com.passwordmanager.application.service.FindAllCredentialsService;
import com.passwordmanager.application.service.FindCredentialByIdService;
import com.passwordmanager.application.service.UpdateCredentialService;
import com.passwordmanager.application.service.VaultService;
import com.passwordmanager.application.service.VaultSession;

// Infrastructure persistence imports.
import com.passwordmanager.infrastructure.persistence.EncryptedCredentialRepository;
import com.passwordmanager.infrastructure.persistence.VaultFileStorage;
import com.passwordmanager.infrastructure.persistence.VaultJsonMapper;
import com.passwordmanager.infrastructure.persistence.VaultMetadataFileStorage;

// Infrastructure security imports.
import com.passwordmanager.infrastructure.security.CredentialEncryptor;
import com.passwordmanager.infrastructure.security.MasterKeyDeriver;
import com.passwordmanager.infrastructure.security.MasterPasswordValidator;
import com.passwordmanager.infrastructure.security.PasswordVerifier;

// Java standard library imports.
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Factory responsible for creating and configuring the application's
 * main dependencies.
 *
 * <p>This class centralizes the construction of infrastructure components
 * and application services.</p>
 *
 * <p>It ensures that components requiring access to the master encryption
 * key share the same VaultSession instance.</p>
 */
public final class ApplicationFactory {

    /**
     * Application data directory.
     *
     * <p>On Windows, application files are stored in the user's
     * Local AppData directory.</p>
     */
    private static final String APPLICATION_DIRECTORY_NAME =
            "PasswordManager";

    /**
     * Default location of the encrypted vault file.
     */
    private static final String VAULT_FILE_NAME = "vault.json";

    /**
     * Default location of the vault authentication metadata file.
     */
    private static final String VAULT_METADATA_FILE_NAME =
            "vault-metadata.json";

    /**
     * Private constructor to prevent instantiation.
     */
    private ApplicationFactory() {
        throw new UnsupportedOperationException(
                "ApplicationFactory must not be instantiated."
        );
    }

    /**
     * Resolves the directory where application data is stored.
     *
     * <p>Uses LOCALAPPDATA on Windows and falls back to the user's
     * home directory when the environment variable is unavailable.</p>
     *
     * @return the application data directory
     * @throws IllegalStateException if the directory cannot be created
     */
    private static Path getApplicationDataDirectory() {

        String localAppData = System.getenv("LOCALAPPDATA");

        Path baseDirectory;

        if (localAppData != null && !localAppData.isBlank()) {
            baseDirectory = Paths.get(localAppData);
        } else {
            baseDirectory = Paths.get(
                    System.getProperty("user.home")
            );
        }

        Path applicationDataDirectory =
                baseDirectory.resolve(APPLICATION_DIRECTORY_NAME);

        try {
            Files.createDirectories(applicationDataDirectory);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not create the application data directory.",
                    exception
            );
        }

        return applicationDataDirectory;
    }

    /**
     * Creates and configures all application dependencies.
     *
     * <p>A single VaultSession instance is shared between VaultService
     * and EncryptedCredentialRepository.</p>
     *
     * @return the configured application dependencies
     */
    public static ApplicationDependencies createApplicationDependencies() {

        // Resolve the directory used to store application data.
        Path applicationDataDirectory =
                getApplicationDataDirectory();

        // Resolve the encrypted vault and metadata file paths.
        Path vaultFilePath =
                applicationDataDirectory.resolve(VAULT_FILE_NAME);

        Path vaultMetadataFilePath =
                applicationDataDirectory.resolve(
                        VAULT_METADATA_FILE_NAME
                );

        // Configure Jackson to support Java date and time types.
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        // Create the JSON mapper shared by persistence components.
        VaultJsonMapper vaultJsonMapper =
                new VaultJsonMapper(objectMapper);

        // Create the encrypted vault file storage.
        VaultFileStorage vaultFileStorage =
                new VaultFileStorage(
                        vaultFilePath,
                        vaultJsonMapper
                );

        // Create the vault metadata storage.
        VaultMetadataFileStorage vaultMetadataFileStorage =
                new VaultMetadataFileStorage(
                        vaultMetadataFilePath,
                        objectMapper
                );

        // Create one master key deriver.
        // It implements both MasterKeyDerivation and SaltGenerator.
        MasterKeyDeriver masterKeyDeriver =
                new MasterKeyDeriver();

        // Create one password verifier.
        // It implements both PasswordVerifierGenerator
        // and PasswordVerification.
        PasswordVerifier passwordVerifier =
                new PasswordVerifier();

        // Create the master password validator.
        MasterPasswordValidator masterPasswordValidator =
                new MasterPasswordValidator();

        // Create the shared vault session.
        // This exact instance will be injected into both components.
        VaultSession vaultSession =
                new VaultSession(masterKeyDeriver);

        // Create the vault application service.
        VaultService vaultService =
                new VaultService(
                        vaultFileStorage,
                        masterKeyDeriver,
                        vaultMetadataFileStorage,
                        passwordVerifier,
                        masterKeyDeriver,
                        passwordVerifier,
                        masterPasswordValidator,
                        vaultSession
                );

        // Create the credential encryption component.
        CredentialEncryptor credentialEncryptor =
                new CredentialEncryptor();

        // Create the encrypted credential repository.
        // It receives the same VaultSession used by VaultService.
        EncryptedCredentialRepository credentialRepository =
                new EncryptedCredentialRepository(
                        vaultFileStorage,
                        vaultJsonMapper,
                        credentialEncryptor,
                        vaultSession
                );

        // Create the credential application services.
        CreateCredentialService createCredentialService =
                new CreateCredentialService(credentialRepository);

        DeleteCredentialService deleteCredentialService =
                new DeleteCredentialService(credentialRepository);

        FindAllCredentialsService findAllCredentialsService =
                new FindAllCredentialsService(credentialRepository);

        FindCredentialByIdService findCredentialByIdService =
                new FindCredentialByIdService(credentialRepository);

        UpdateCredentialService updateCredentialService =
                new UpdateCredentialService(credentialRepository);

        // Return all application dependencies in one container.
        return new ApplicationDependencies(
                vaultService,
                vaultSession,
                createCredentialService,
                deleteCredentialService,
                findAllCredentialsService,
                findCredentialByIdService,
                updateCredentialService
        );
    }

    /**
     * Creates and configures the application's VaultService.
     *
     * <p>This method is retained for compatibility with existing
     * application code and tests.</p>
     *
     * @return a configured VaultService
     */
    public static VaultService createVaultService() {

        return createApplicationDependencies().vaultService();
    }
}
