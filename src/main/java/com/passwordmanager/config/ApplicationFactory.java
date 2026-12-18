
package com.passwordmanager.config;

// Jackson imports.
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

// Application layer imports.
import com.passwordmanager.application.service.VaultService;

// Infrastructure persistence imports.
import com.passwordmanager.infrastructure.persistence.VaultFileStorage;
import com.passwordmanager.infrastructure.persistence.VaultJsonMapper;
import com.passwordmanager.infrastructure.persistence.VaultMetadataFileStorage;

// Infrastructure security imports.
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
 * and application services. It prevents the presentation layer from
 * having to know how individual dependencies are instantiated.</p>
 *
 * <p>The factory follows the Dependency Injection principle by creating
 * the required objects and explicitly passing them to the components
 * that depend on them.</p>
 *
 * <p>It also ensures that components implementing multiple application
 * ports share the same instance where appropriate.</p>
 *
 * <h2>Responsibilities</h2>
 *
 * <ul>
 *     <li>Configure the Jackson ObjectMapper.</li>
 *     <li>Create the vault persistence components.</li>
 *     <li>Create the security components.</li>
 *     <li>Assemble the VaultService dependencies.</li>
 * </ul>
 *
 * <p>This class does not contain presentation logic or business rules.</p>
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
     *
     * <p>ApplicationFactory only provides a static factory method.
     * Creating instances of this class is therefore unnecessary.</p>
     */
    private ApplicationFactory() {
        throw new UnsupportedOperationException(
                "ApplicationFactory must not be instantiated."
        );
    }

    /**
     * Creates and configures the application's VaultService.
     *
     * <p>This method constructs all dependencies required by VaultService
     * and injects them through its constructor.</p>
     *
     * <p>A single ObjectMapper instance is shared between the persistence
     * components to ensure consistent JSON configuration.</p>
     *
     * <p>Likewise, MasterKeyDeriver and PasswordVerifier are each
     * instantiated once and reused for the application ports they
     * implement.</p>
     *
     * @return a fully configured VaultService
     */
    public static VaultService createVaultService() {

        // Create the Jackson ObjectMapper.
        // This object is responsible for converting Java objects into JSON
        // and reconstructing Java objects from JSON.
        ObjectMapper objectMapper = new ObjectMapper();

        // Register JavaTimeModule to support Java date and time types.
        // This is required for objects containing types such as LocalDateTime.
        objectMapper.registerModule(new JavaTimeModule());

        // Create the component responsible for converting vault objects
        // into JSON and JSON back into vault objects.
        VaultJsonMapper vaultJsonMapper =
                new VaultJsonMapper(objectMapper);

        // Create the component responsible for reading and writing
        // the encrypted vault file.
        VaultFileStorage vaultFileStorage =
                new VaultFileStorage(
                        VAULT_FILE_PATH,
                        vaultJsonMapper
                );

        // Create the component responsible for persisting authentication
        // metadata associated with the vault.
        // It shares the same ObjectMapper configuration.
        VaultMetadataFileStorage vaultMetadataFileStorage =
                new VaultMetadataFileStorage(
                        VAULT_METADATA_FILE_PATH,
                        objectMapper
                );

        // Create one MasterKeyDeriver instance.
        // This class implements both MasterKeyDerivation and SaltGenerator,
        // so the same instance can be injected into both constructor ports.
        MasterKeyDeriver masterKeyDeriver =
                new MasterKeyDeriver();

        // Create one PasswordVerifier instance.
        // This class implements both PasswordVerifierGenerator
        // and PasswordVerification.
        PasswordVerifier passwordVerifier =
                new PasswordVerifier();

        // Create the component responsible for validating
        // the master password according to the application's rules.
        MasterPasswordValidator masterPasswordValidator =
                new MasterPasswordValidator();

        // Assemble the application service using constructor injection.
        // Every dependency is explicitly provided here.
        return new VaultService(
                vaultFileStorage,
                masterKeyDeriver,
                vaultMetadataFileStorage,
                passwordVerifier,
                masterKeyDeriver,
                passwordVerifier,
                masterPasswordValidator
        );
    }
}
