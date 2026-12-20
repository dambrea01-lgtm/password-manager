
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
import java.nio.file.Path;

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
     * Default location of the encrypted vault file.
     */
    private static final Path VAULT_FILE_PATH =
            Path.of("data", "vault.json");

    /**
     * Default location of the vault authentication metadata file.
     */
    private static final Path VAULT_METADATA_FILE_PATH =
            Path.of("data", "vault-metadata.json");

    /**
     * Private constructor to prevent instantiation.
     */
    private ApplicationFactory() {
        throw new UnsupportedOperationException(
                "ApplicationFactory must not be instantiated."
        );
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

        // Configure Jackson to support Java date and time types.
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        // Create the JSON mapper shared by persistence components.
        VaultJsonMapper vaultJsonMapper =
                new VaultJsonMapper(objectMapper);

        // Create the encrypted vault file storage.
        VaultFileStorage vaultFileStorage =
                new VaultFileStorage(
                        VAULT_FILE_PATH,
                        vaultJsonMapper
                );

        // Create the vault metadata storage.
        VaultMetadataFileStorage vaultMetadataFileStorage =
                new VaultMetadataFileStorage(
                        VAULT_METADATA_FILE_PATH,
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
