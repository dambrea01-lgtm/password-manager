
package com.passwordmanager.infrastructure.persistence;

import com.passwordmanager.infrastructure.persistence.VaultFile;
import com.passwordmanager.infrastructure.persistence.EncryptedCredentialData;

// Import Jackson's ObjectMapper to serialize and deserialize Java objects as JSON.
import com.fasterxml.jackson.databind.ObjectMapper;

// Import SerializationFeature to configure date and time serialization.
import com.fasterxml.jackson.databind.SerializationFeature;

// Import JavaTimeModule to support Java date and time classes.
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

// Import the Credential domain model used as test data.
import com.passwordmanager.domain.model.Credential;

// Import the encryption component.
import com.passwordmanager.infrastructure.security.CredentialEncryptor;

// Import the master key derivation component.
import com.passwordmanager.infrastructure.security.MasterKeyDeriver;

// Import the vault session component.
import com.passwordmanager.infrastructure.security.VaultSession;

// Import JUnit 5's Test annotation.
import org.junit.jupiter.api.Test;

// Import TempDir to create an isolated temporary directory for each test.
import org.junit.jupiter.api.io.TempDir;

// Import SecretKey to represent the AES encryption key.
import javax.crypto.SecretKey;

// Import SecretKeySpec to create a predictable AES key for testing.
import javax.crypto.spec.SecretKeySpec;

// Import IOException and UncheckedIOException for file-related tests.
import java.io.IOException;
import java.io.UncheckedIOException;

// Import Path to represent temporary vault file locations.
import java.nio.file.Path;

// Import static JUnit assertions.
import static org.junit.jupiter.api.Assertions.*;


import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import javax.crypto.SecretKey;
import java.util.Arrays;

/**
 * Unit tests for the {@link EncryptedCredentialRepository} class.
 *
 * <p>This test class verifies that credentials are correctly persisted
 * by the repository without storing their sensitive information in
 * plaintext in the vault file.</p>
 *
 * <p>The repository coordinates several infrastructure components:
 * {@link VaultFileStorage} handles file persistence,
 * {@link VaultJsonMapper} handles JSON serialization,
 * {@link CredentialEncryptor} encrypts and decrypts credential data,
 * and {@link VaultSession} provides access to the master encryption key.</p>
 *
 * <p>A temporary directory is used for file-related tests. This prevents
 * test execution from modifying the application's actual vault files
 * and allows each test to operate with an isolated storage location.</p>
 *
 * <p>The Jackson {@link ObjectMapper} is configured with
 * {@link JavaTimeModule} because credential data contains
 * {@link java.time.LocalDateTime} values. Timestamp serialization is
 * disabled so that date and time values use a readable ISO-8601 format.</p>
 *
 * <p>Each test follows the Arrange-Act-Assert (AAA) pattern:</p>
 *
 * <ul>
 *     <li><strong>Arrange:</strong> Prepare the repository, dependencies,
 *     vault file and test data.</li>
 *     <li><strong>Act:</strong> Execute the repository operation being tested.</li>
 *     <li><strong>Assert:</strong> Verify the expected result.</li>
 * </ul>
 *
 * <p>The tests use fictional credentials and encryption keys.
 * No real passwords or personal information should be used in test data.</p>
 *
 * @see EncryptedCredentialRepository
 * @see CredentialEncryptor
 * @see VaultFileStorage
 * @see VaultJsonMapper
 * @see VaultSession
 */
class EncryptedCredentialRepositoryTest {

    /**
     * Temporary directory managed by JUnit 5.
     *
     * <p>JUnit creates this directory before each test and makes it available
     * through this field. It can be used to create temporary vault files
     * without affecting files belonging to the actual application.</p>
     */
    @TempDir
    Path temporaryDirectory;


    /**
     * Fake implementation of MasterKeyDeriver used to provide a predictable
     * AES encryption key during repository tests.
     *
     * <p>This implementation avoids executing the real PBKDF2 key derivation
     * algorithm, which performs 600,000 iterations. Instead, it returns a
     * predefined AES key suitable for testing encryption operations.</p>
     *
     * <p>This allows repository tests to focus on persistence and encryption
     * without unnecessarily repeating the key derivation process.</p>
     */
    private static class FakeMasterKeyDeriver extends MasterKeyDeriver {

        /**
         * Predefined AES-256 key used exclusively for testing.
         *
         * <p>The key contains 32 bytes, corresponding to the AES-256
         * key size required by CredentialEncryptor.</p>
         */
        private final SecretKey testKey =
                new SecretKeySpec(new byte[32], "AES");

        /**
         * Returns the predefined test key instead of performing
         * an actual PBKDF2 key derivation.
         *
         * @param masterPassword the fictional master password
         * @param salt the salt associated with the test vault
         * @return the predefined AES-256 test key
         */
        @Override
        public SecretKey deriveKey(char[] masterPassword, byte[] salt) {
            return testKey;
        }
    }


    /**
     * Holds the dependencies needed by repository tests.
     *
     * <p>This class provides access to the repository and its
     * underlying infrastructure dependencies. Tests can use these
     * references to execute operations and inspect the persisted vault.</p>
     */
    private static class RepositoryTestContext {

        private final EncryptedCredentialRepository repository;
        private final VaultFileStorage vaultFileStorage;
        private final VaultJsonMapper vaultJsonMapper;
        private final VaultSession vaultSession;

        /**
         * Creates a test context with all required dependencies.
         *
         * @param repository the repository being tested
         * @param vaultFileStorage the storage used to persist the vault
         * @param vaultJsonMapper the mapper used for JSON serialization
         * @param vaultSession the session managing access to the master key
         */
        private RepositoryTestContext(
                EncryptedCredentialRepository repository,
                VaultFileStorage vaultFileStorage,
                VaultJsonMapper vaultJsonMapper,
                VaultSession vaultSession
        ) {
            this.repository = repository;
            this.vaultFileStorage = vaultFileStorage;
            this.vaultJsonMapper = vaultJsonMapper;
            this.vaultSession = vaultSession;
        }
    }


    /**
     * Verifies that saving a credential stores its encrypted representation
     * in the vault file.
     *
     * <p>The test verifies the collaboration between the repository,
     * file storage, JSON mapper, encryption component and vault session.</p>
     *
     * @throws Exception if an unexpected error occurs during file operations
     */
    @Test
    void shouldSaveCredentialAsEncryptedData() {

        // Arrange: prepare the dependencies and the initial vault state.

        // Create an ObjectMapper for JSON serialization and deserialization.
        ObjectMapper objectMapper = new ObjectMapper();

        // Register JavaTimeModule to support LocalDateTime serialization.
        objectMapper.registerModule(new JavaTimeModule());

        // Use ISO-8601 formatting instead of numeric timestamps.
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Create the JSON mapper used by the repository.
        VaultJsonMapper vaultJsonMapper = new VaultJsonMapper(objectMapper);

        // Define the vault file path inside the temporary directory.
        Path vaultFilePath = temporaryDirectory.resolve("test-vault.json");

        // Create the file storage component.
        VaultFileStorage vaultFileStorage =
                new VaultFileStorage(vaultFilePath, vaultJsonMapper);

        // Generate a fictional 16-byte salt.
        byte[] salt = new byte[16];

        // Create an initial vault with an empty credential collection.
        VaultFile initialVault = new VaultFile(
                1,
                salt,
                java.util.List.of()
        );

        // Persist the initial vault.
        assertDoesNotThrow(() -> vaultFileStorage.save(initialVault));

        // Create the fake key deriver.
        FakeMasterKeyDeriver fakeMasterKeyDeriver =
                new FakeMasterKeyDeriver();

        // Create the vault session.
        VaultSession vaultSession = new VaultSession(fakeMasterKeyDeriver);

        // Prepare a fictional master password.
        char[] masterPassword = "TestMasterPassword123!".toCharArray();

        // Unlock the vault session.
        vaultSession.unlock(masterPassword, salt);

        // Create the real AES-GCM encryption component.
        CredentialEncryptor credentialEncryptor = new CredentialEncryptor();

        // Create the repository with its required dependencies.
        EncryptedCredentialRepository repository =
                new EncryptedCredentialRepository(
                        vaultFileStorage,
                        vaultJsonMapper,
                        credentialEncryptor,
                        vaultSession
                );

        // Create a fictional credential.
        Credential credential = new Credential(
                "Example Service",
                "test.user",
                "FictionalPassword123!",
                "Credential created for repository testing."
        );


        // Act: save the fictional credential.
        repository.save(credential);


        // Assert: load the updated vault from disk.
        VaultFile savedVault = assertDoesNotThrow(vaultFileStorage::load);

        // Verify that the vault contains exactly one credential.
        assertEquals(1, savedVault.credentials().size());

        // Retrieve the encrypted credential record.
        EncryptedCredentialData encryptedCredential =
                savedVault.credentials().get(0);

        // Verify that the stored credential has the original UUID.
        assertEquals(credential.getId(), encryptedCredential.id());

        // Verify that the encrypted data is not null.
        assertNotNull(encryptedCredential.encryptedData());

        // Verify that the encrypted representation is not empty.
        assertTrue(encryptedCredential.encryptedData().length > 0);

        // Verify that the encrypted bytes are not equal to the original password.
        assertFalse(
                java.util.Arrays.equals(
                        credential.getPassword().getBytes(
                                java.nio.charset.StandardCharsets.UTF_8
                        ),
                        encryptedCredential.encryptedData()
                )
        );
    }


    /**
     * Verifies that saving a null credential is rejected.
     *
     * <p>A credential is mandatory because the repository needs its
     * information to create an encrypted representation.</p>
     */
    @Test
    void shouldRejectNullCredentialWhenSaving() throws IOException {

        // Arrange: create a fully initialized repository.
        RepositoryTestContext context = createRepository();
        EncryptedCredentialRepository repository = context.repository;

        // Act: attempt to save a null credential.
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> repository.save(null)
        );

        // Assert: verify the expected validation message.
        assertEquals(
                "Credential must not be null.",
                exception.getMessage()
        );
    }


    /**
     * Verifies that saving a credential is rejected when the vault is locked.
     *
     * <p>The repository requires access to the master key before it can
     * encrypt and store a credential. A locked vault does not provide
     * access to that key.</p>
     */
    @Test
    void shouldRejectSavingCredentialWhenVaultIsLocked() throws IOException {

        // Arrange: create an ObjectMapper.
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Create the JSON mapper.
        VaultJsonMapper vaultJsonMapper = new VaultJsonMapper(objectMapper);

        // Define a separate vault file path.
        Path vaultFilePath = temporaryDirectory.resolve("locked-vault.json");

        // Create the file storage component.
        VaultFileStorage vaultFileStorage =
                new VaultFileStorage(vaultFilePath, vaultJsonMapper);

        // Create a fictional salt.
        byte[] salt = new byte[16];

        // Create an initial empty vault.
        VaultFile initialVault = new VaultFile(
                1,
                salt,
                java.util.List.of()
        );

        // Save the initial vault.
        vaultFileStorage.save(initialVault);

        // Create a session but do not unlock it.
        FakeMasterKeyDeriver fakeMasterKeyDeriver =
                new FakeMasterKeyDeriver();

        VaultSession vaultSession = new VaultSession(fakeMasterKeyDeriver);

        // Create the encryption component.
        CredentialEncryptor credentialEncryptor = new CredentialEncryptor();

        // Create the repository.
        EncryptedCredentialRepository repository =
                new EncryptedCredentialRepository(
                        vaultFileStorage,
                        vaultJsonMapper,
                        credentialEncryptor,
                        vaultSession
                );

        // Create a fictional credential.
        Credential credential = new Credential(
                "Example Service",
                "test.user",
                "FictionalPassword123!",
                "Credential created for repository testing."
        );

        // Act: attempt to save while the vault is locked.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> repository.save(credential)
        );

        // Assert: verify that access to the master key was rejected.
        assertEquals("Vault is locked.", exception.getMessage());
    }


    /**
     * Verifies that saving a new credential preserves credentials
     * that are already stored in the vault.
     *
     * <p>The repository must append the new encrypted credential
     * to the existing collection instead of replacing it.</p>
     */
    @Test
    void shouldPreserveExistingCredentialsWhenSavingAnotherCredential()
            throws IOException {

        // Arrange: create an initialized and unlocked repository.
        RepositoryTestContext context = createRepository();
        EncryptedCredentialRepository repository = context.repository;

        // Create the first fictional credential.
        Credential firstCredential = new Credential(
                "Example Service One",
                "first.user",
                "FictionalPassword123!",
                "First credential used for repository testing."
        );

        // Create the second fictional credential.
        Credential secondCredential = new Credential(
                "Example Service Two",
                "second.user",
                "AnotherFictionalPassword456!",
                "Second credential used for repository testing."
        );

        // Act: save both credentials sequentially.
        repository.save(firstCredential);
        repository.save(secondCredential);

        // Load the updated vault from persistent storage.
        VaultFile savedVault = context.vaultFileStorage.load();

        // Assert: verify that both credentials are present.
        assertEquals(2, savedVault.credentials().size());

        // Verify that the first credential was preserved.
        assertEquals(
                firstCredential.getId(),
                savedVault.credentials().get(0).id()
        );

        // Verify that the second credential was added.
        assertEquals(
                secondCredential.getId(),
                savedVault.credentials().get(1).id()
        );
    }



    /**
     * Verifies that saving the same credential twice does not create duplicate
     * entries in the vault.
     *
     * <p>The repository identifies credentials by their UUID. When a credential
     * with an existing UUID is saved again, its stored entry must be updated
     * instead of appending a second entry.</p>
     */
    @Test
    void shouldNotStoreDuplicateEntriesWhenSavingSameCredentialTwice()
            throws IOException {

        // Arrange: create an initialized and unlocked repository.
        RepositoryTestContext context = createRepository();
        EncryptedCredentialRepository repository = context.repository;

        // Create a fictional credential.
        Credential credential = new Credential(
                "Example Service",
                "test.user",
                "FictionalPassword123!",
                "Credential used to test repeated saves."
        );

        // Act: save the same credential twice.
        repository.save(credential);
        repository.save(credential);

        // Load the updated vault from persistent storage.
        VaultFile savedVault = context.vaultFileStorage.load();

        // Assert: verify that only one entry has been stored.
        assertEquals(1, savedVault.credentials().size());

        // Verify that the stored entry retains the original credential UUID.
        assertEquals(
                credential.getId(),
                savedVault.credentials().get(0).id()
        );
    }



    /**
     * Verifies that an I/O error occurring while loading the vault
     * is converted into an UncheckedIOException.
     *
     * <p>The repository wraps checked I/O exceptions because the
     * CredentialRepository interface does not declare IOException.</p>
     *
     * <p>This test uses a path that does not exist, simulating a vault
     * file that cannot be loaded.</p>
     */
    @Test
    void shouldThrowUncheckedIOExceptionWhenVaultFileDoesNotExist()
            throws IOException {

        // Arrange: create a valid repository context.
        RepositoryTestContext context = createRepository();

        // Define a path for a vault file that does not exist.
        Path missingVaultPath =
                temporaryDirectory.resolve("missing-vault.json");

        // Create a storage component pointing to the missing file.
        VaultFileStorage missingVaultStorage = new VaultFileStorage(
                missingVaultPath,
                context.vaultJsonMapper
        );

        // Create a repository using the missing file storage.
        // Reuse the already unlocked session from the test context.
        EncryptedCredentialRepository repository =
                new EncryptedCredentialRepository(
                        missingVaultStorage,
                        context.vaultJsonMapper,
                        new CredentialEncryptor(),
                        context.vaultSession
                );

        // Create a fictional credential.
        Credential credential = new Credential(
                "Example Service",
                "test.user",
                "FictionalPassword123!",
                "Credential used to test a missing vault file."
        );

        // Act: attempt to save the credential and capture the exception.
        UncheckedIOException exception = assertThrows(
                UncheckedIOException.class,
                () -> repository.save(credential)
        );

        // Assert: verify that the wrapped exception contains an I/O cause.
        assertNotNull(exception.getCause());
        assertInstanceOf(IOException.class, exception.getCause());
    }


    /**
     * Creates and initializes an EncryptedCredentialRepository for testing.
     *
     * <p>This helper method centralizes the creation and configuration
     * of the repository dependencies. It also creates an initial empty
     * vault file and unlocks the vault session.</p>
     *
     * <p>The returned context provides access to the repository and
     * its dependencies, allowing tests to inspect the vault and reuse
     * the configured session.</p>
     *
     * @return a fully initialized repository test context
     * @throws IOException if the initial vault file cannot be created
     */
    private RepositoryTestContext createRepository() throws IOException {

        // Create an ObjectMapper for JSON serialization and deserialization.
        ObjectMapper objectMapper = new ObjectMapper();

        // Register JavaTimeModule to support LocalDateTime serialization.
        objectMapper.registerModule(new JavaTimeModule());

        // Use ISO-8601 formatting instead of numeric timestamps.
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Create the JSON mapper used by the repository.
        VaultJsonMapper vaultJsonMapper = new VaultJsonMapper(objectMapper);

        // Define the vault file path inside the temporary directory.
        Path vaultFilePath = temporaryDirectory.resolve("test-vault.json");

        // Create the component responsible for vault file persistence.
        VaultFileStorage vaultFileStorage =
                new VaultFileStorage(vaultFilePath, vaultJsonMapper);

        // Generate a fictional salt containing exactly 16 bytes.
        byte[] salt = new byte[16];

        // Create an initial vault with no stored credentials.
        VaultFile initialVault = new VaultFile(
                1,
                salt,
                java.util.List.of()
        );

        // Save the initial vault because repository operations require
        // an existing vault file.
        vaultFileStorage.save(initialVault);

        // Create a fake key deriver to avoid executing PBKDF2 in this test.
        FakeMasterKeyDeriver fakeMasterKeyDeriver =
                new FakeMasterKeyDeriver();

        // Create the session responsible for managing the master key.
        VaultSession vaultSession = new VaultSession(fakeMasterKeyDeriver);

        // Unlock the session using fictional test data.
        vaultSession.unlock(
                "TestMasterPassword123!".toCharArray(),
                salt
        );

        // Create the real AES-GCM encryption component.
        CredentialEncryptor credentialEncryptor = new CredentialEncryptor();

        // Create the repository using the initialized dependencies.
        EncryptedCredentialRepository repository =
                new EncryptedCredentialRepository(
                        vaultFileStorage,
                        vaultJsonMapper,
                        credentialEncryptor,
                        vaultSession
                );

        // Return the repository and its dependencies in a test context.
        return new RepositoryTestContext(
                repository,
                vaultFileStorage,
                vaultJsonMapper,
                vaultSession
        );
    }

    /**
     * Verifies that findAll() returns an empty list when the vault
     * does not contain any stored credentials.
     *
     * Arrange: Create an unlocked repository with an empty vault.
     * Act: Retrieve all credentials from the repository.
     * Assert: Verify that the returned list is not null and is empty.
     */
    @Test
    void shouldReturnEmptyListWhenVaultContainsNoCredentials() throws IOException {
        // Arrange
        RepositoryTestContext context = createRepository();

        // Act
        var credentials = context.repository.findAll();

        // Assert
        assertNotNull(credentials);
        assertTrue(credentials.isEmpty());
    }

    /**
     * Verifies that the findAll() method correctly retrieves credentials
     * previously saved in the vault and reconstructs them as complete
     * Credential domain objects.
     *
     * This test checks not only that the credential is successfully retrieved,
     * but also that all its original information is preserved during the
     * serialization, encryption, storage, loading, decryption and
     * deserialization process.
     *
     * In particular, it verifies that the following fields remain unchanged:
     *
     * - The credential UUID.
     * - The service name.
     * - The username.
     * - The password.
     * - The additional notes.
     * - The original creation timestamp.
     *
     * The UUID and creation timestamp are especially important because
     * they must be preserved when a Credential object is converted into
     * CredentialData and later reconstructed from the stored data.
     *
     * Arrange: Create an unlocked repository and save a credential
     *          containing known test data.
     *
     * Act: Retrieve all credentials from the vault using findAll().
     *
     * Assert: Verify that exactly one credential is returned and that
     *         every field matches the original credential.
     *
     * @throws IOException if an I/O error occurs while accessing the
     *                     temporary vault file.
     */
    @Test
    void shouldReturnAllCredentialsWhenVaultContainsStoredCredentials() throws IOException {

        // Arrange

        // Create a test context containing the repository and its required
        // dependencies. The helper also creates an empty vault and unlocks
        // the session so that credentials can be saved and retrieved.
        RepositoryTestContext context = createRepository();

        // Create a credential with predictable test data.
        // These values will be used later to verify that the complete
        // credential information survives the persistence process.
        Credential originalCredential = new Credential(
                "GitHub",
                "test-user",
                "TestPassword123!",
                "Test credential notes"
        );

        // Save the credential through the repository.
        // The repository converts the domain object into a persistence DTO,
        // serializes it, encrypts the resulting data and stores it in the vault.
        context.repository.save(originalCredential);


        // Act

        // Retrieve all credentials stored in the vault.
        // The repository must load the vault, decrypt the stored data,
        // deserialize it and reconstruct the original domain objects.
        var credentials = context.repository.findAll();


        // Assert

        // Verify that the returned collection is not null.
        // According to the repository contract, findAll() must always
        // return a valid list, even when the vault contains no credentials.
        assertNotNull(credentials);

        // Verify that exactly one credential was retrieved.
        // This confirms that the saved credential was successfully recovered
        // without introducing additional entries.
        assertEquals(1, credentials.size());

        // Obtain the retrieved credential so that its individual fields
        // can be compared with the original object.
        Credential retrievedCredential = credentials.get(0);

        // Verify that the original UUID has been preserved.
        // The repository must not generate a new identifier when rebuilding
        // a credential from its persisted representation.
        assertEquals(originalCredential.getId(), retrievedCredential.getId());

        // Verify that the service name remains unchanged after persistence.
        assertEquals(originalCredential.getService(), retrievedCredential.getService());

        // Verify that the username remains unchanged after persistence.
        assertEquals(originalCredential.getUsername(), retrievedCredential.getUsername());

        // Verify that the password remains unchanged after encryption,
        // storage, loading and decryption.
        assertEquals(originalCredential.getPassword(), retrievedCredential.getPassword());

        // Verify that the additional notes are also preserved.
        assertEquals(originalCredential.getNotes(), retrievedCredential.getNotes());

        // Verify that the original creation timestamp is preserved.
        // Retrieving a credential must not replace its creation date
        // with a new timestamp.
        assertEquals(originalCredential.getCreatedAt(), retrievedCredential.getCreatedAt());
    }

    /**
     * Verifies that findAll() retrieves multiple credentials in the same
     * order in which they were originally saved in the vault.
     *
     * This test ensures that the repository preserves the insertion order
     * when adding new encrypted credentials to the existing vault.
     *
     * It also verifies that each retrieved credential retains its original
     * UUID and service name, allowing the test to identify each credential
     * and confirm that the order has not changed.
     *
     * Arrange: Create an unlocked repository and save three credentials
     *          with different service names.
     *
     * Act: Retrieve all credentials from the vault using findAll().
     *
     * Assert: Verify that all three credentials are returned in their
     *         original insertion order and retain their identifiers.
     *
     * @throws IOException if an I/O error occurs while accessing the
     *                     temporary vault file.
     */
    @Test
    void shouldReturnAllCredentialsInInsertionOrder() throws IOException {

        // Arrange

        // Create an unlocked repository with an empty vault.
        RepositoryTestContext context = createRepository();

        // Create three credentials with different service names.
        // Using distinct values makes it possible to identify each
        // credential after it has been retrieved from the vault.
        Credential firstCredential = new Credential(
                "GitHub",
                "first-user",
                "FirstPassword123!",
                "First credential notes"
        );

        Credential secondCredential = new Credential(
                "Google",
                "second-user",
                "SecondPassword123!",
                "Second credential notes"
        );

        Credential thirdCredential = new Credential(
                "Amazon",
                "third-user",
                "ThirdPassword123!",
                "Third credential notes"
        );

        // Save the credentials one after another.
        // Their insertion order should be preserved by the repository.
        context.repository.save(firstCredential);
        context.repository.save(secondCredential);
        context.repository.save(thirdCredential);


        // Act

        // Retrieve all credentials stored in the vault.
        var credentials = context.repository.findAll();


        // Assert

        // Verify that the returned collection is not null.
        assertNotNull(credentials);

        // Verify that all three saved credentials were retrieved.
        assertEquals(3, credentials.size());

        // Verify that the first retrieved credential corresponds
        // to the first credential that was originally saved.
        assertEquals(firstCredential.getId(), credentials.get(0).getId());
        assertEquals("GitHub", credentials.get(0).getService());

        // Verify that the second retrieved credential maintains
        // its original position in the collection.
        assertEquals(secondCredential.getId(), credentials.get(1).getId());
        assertEquals("Google", credentials.get(1).getService());

        // Verify that the third retrieved credential maintains
        // its original position in the collection.
        assertEquals(thirdCredential.getId(), credentials.get(2).getId());
        assertEquals("Amazon", credentials.get(2).getService());
    }

    /**
     * Verifies that the list returned by findAll() cannot be modified.
     *
     * The repository must protect its internal collection from external
     * modifications. Returning an unmodifiable list prevents callers
     * from adding, removing or replacing elements in the retrieved
     * collection.
     *
     * This test specifically verifies that attempting to add another
     * credential to the returned list results in an
     * UnsupportedOperationException.
     *
     * Arrange: Create an unlocked repository and save one credential.
     *
     * Act: Retrieve the credentials and attempt to add another credential
     *      to the returned list.
     *
     * Assert: Verify that the operation throws UnsupportedOperationException
     *         and that the repository still contains only the original
     *         credential.
     *
     * @throws IOException if an I/O error occurs while accessing the
     *                     temporary vault file.
     */
    @Test
    void shouldReturnUnmodifiableListWhenRetrievingCredentials() throws IOException {

        // Arrange

        // Create an unlocked repository with an empty vault.
        RepositoryTestContext context = createRepository();

        // Create and save an initial credential.
        // This credential will be the only entry stored in the vault.
        Credential originalCredential = new Credential(
                "GitHub",
                "test-user",
                "TestPassword123!",
                "Test credential notes"
        );

        context.repository.save(originalCredential);

        // Retrieve the credentials stored in the vault.
        // The returned list should be unmodifiable.
        var credentials = context.repository.findAll();

        // Create another credential that will be used to test
        // whether the returned list accepts external modifications.
        Credential additionalCredential = new Credential(
                "Google",
                "another-user",
                "AnotherPassword123!",
                "Another credential notes"
        );


        // Act and Assert

        // Attempt to add another credential to the returned list.
        // An unmodifiable list must reject this operation by throwing
        // UnsupportedOperationException.
        assertThrows(
                UnsupportedOperationException.class,
                () -> credentials.add(additionalCredential)
        );

        // Retrieve the credentials again from the repository.
        // This verifies that the original stored data has not been affected
        // by the unsuccessful modification attempt.
        var credentialsAfterAttempt = context.repository.findAll();

        // Verify that the vault still contains exactly one credential.
        assertEquals(1, credentialsAfterAttempt.size());

        // Verify that the original credential is still present.
        assertEquals(
                originalCredential.getId(),
                credentialsAfterAttempt.get(0).getId()
        );
    }

    /**
     * Verifies that findAll() prevents credential retrieval when the vault
     * is locked.
     *
     * Access to encrypted credentials must only be allowed while the vault
     * session is unlocked and the master encryption key is available.
     *
     * This test ensures that the repository checks the session state before
     * attempting to retrieve and decrypt stored credentials.
     *
     * Arrange: Create an unlocked repository, save a credential and then
     *          lock the vault session.
     *
     * Act: Attempt to retrieve all credentials using findAll().
     *
     * Assert: Verify that an IllegalStateException is thrown because
     *         the vault is locked.
     *
     * @throws IOException if an I/O error occurs while accessing the
     *                     temporary vault file.
     */
    @Test
    void shouldRejectRetrievingCredentialsWhenVaultIsLocked() throws IOException {

        // Arrange

        // Create a repository with an initialized vault and an unlocked session.
        RepositoryTestContext context = createRepository();

        // Create a credential that will be stored before locking the vault.
        Credential credential = new Credential(
                "GitHub",
                "test-user",
                "TestPassword123!",
                "Test credential notes"
        );

        // Save the credential while the vault is unlocked.
        context.repository.save(credential);

        // Lock the vault session.
        // After this operation, the master key must no longer be accessible
        // through the VaultSession.
        context.vaultSession.lock();


        // Act and Assert

        // Attempt to retrieve credentials while the vault is locked.
        // The repository must reject the operation instead of trying
        // to decrypt the stored credential data.
        assertThrows(
                IllegalStateException.class,
                () -> context.repository.findAll()
        );
    }

    /**
     * Verifies that findAll() throws an UncheckedIOException when the
     * vault file does not exist.
     *
     * The repository must handle file access errors consistently.
     * Since the CredentialRepository interface does not declare checked
     * I/O exceptions, the repository wraps IOException in UncheckedIOException.
     *
     * This test ensures that a missing vault file does not result in an
     * empty credential list or an unexpected null value.
     * Instead, the repository must report the underlying persistence error.
     *
     * Arrange: Create a valid unlocked repository context, then configure
     *          another repository instance to use a file path that does
     *          not exist.
     *
     * Act: Attempt to retrieve credentials from the repository.
     *
     * Assert: Verify that an UncheckedIOException is thrown and that its
     *         cause is an IOException.
     *
     * @throws IOException if an I/O error occurs while initializing
     *                     the temporary test vault.
     */
    @Test
    void shouldThrowUncheckedIOExceptionWhenVaultFileDoesNotExistWhenRetrievingCredentials() throws IOException {

        // Arrange

        // Create a valid repository context.
        // This provides a configured JSON mapper and an unlocked vault session.
        RepositoryTestContext context = createRepository();

        // Define a path for a vault file that does not exist.
        // The file is deliberately not created because the purpose of this
        // test is to simulate a missing vault during a retrieval operation.
        Path missingVaultPath = temporaryDirectory.resolve("missing-vault.json");

        // Create a VaultFileStorage instance pointing to the missing file.
        VaultFileStorage missingVaultStorage = new VaultFileStorage(
                missingVaultPath,
                context.vaultJsonMapper
        );

        // Create a repository using the storage instance that points
        // to the missing vault file.
        EncryptedCredentialRepository repositoryWithMissingVault =
                new EncryptedCredentialRepository(
                        missingVaultStorage,
                        context.vaultJsonMapper,
                        new CredentialEncryptor(),
                        context.vaultSession
                );


        // Act and Assert

        // Attempt to retrieve credentials from the missing vault.
        // Files.readString() should throw IOException, which the repository
        // must wrap in UncheckedIOException.
        UncheckedIOException exception = assertThrows(
                UncheckedIOException.class,
                () -> repositoryWithMissingVault.findAll()
        );

        // Verify that the original cause of the exception is an IOException.
        // This confirms that the repository preserves the underlying
        // file access error when wrapping it.
        assertInstanceOf(IOException.class, exception.getCause());
    }

    /**
     * Verifies that findAll() throws an IllegalStateException when
     * an encrypted credential cannot be decrypted successfully.
     *
     * AES-GCM provides authenticated encryption. If the encrypted data
     * is modified after encryption, the authentication check must fail
     * during decryption.
     *
     * The repository is responsible for converting the resulting
     * GeneralSecurityException into an IllegalStateException while
     * preserving the original exception as its cause.
     *
     * Arrange: Create an unlocked repository, save a credential and
     *          modify its encrypted data directly in the vault file.
     *
     * Act: Attempt to retrieve all credentials using findAll().
     *
     * Assert: Verify that an IllegalStateException is thrown with
     *         the expected message and a GeneralSecurityException
     *         as its underlying cause.
     *
     * @throws IOException if an I/O error occurs while accessing
     *                     the temporary vault file.
     */
    @Test
    void shouldThrowIllegalStateExceptionWhenDecryptionFails() throws IOException {

        // Arrange

        // Create an unlocked repository with an initialized vault.
        RepositoryTestContext context = createRepository();

        // Create and save a credential so that the vault contains
        // valid encrypted credential data.
        Credential credential = new Credential(
                "GitHub",
                "test-user",
                "TestPassword123!",
                "Test credential notes"
        );

        context.repository.save(credential);

        // Load the vault directly from storage.
        // This allows the test to inspect and modify the encrypted data
        // without going through the repository's normal save operation.
        VaultFile originalVault = context.vaultFileStorage.load();

        // Obtain the encrypted credential record.
        EncryptedCredentialData originalEncryptedCredential =
                originalVault.credentials().get(0);

        // Obtain a defensive copy of the encrypted byte array.
        byte[] modifiedEncryptedData =
                originalEncryptedCredential.encryptedData();

        // Modify one byte of the encrypted data.
        // This deliberately invalidates the AES-GCM authentication tag
        // or the encrypted content, causing decryption to fail.
        modifiedEncryptedData[modifiedEncryptedData.length - 1] ^= 0x01;

        // Create a new encrypted credential record containing
        // the modified encrypted data.
        EncryptedCredentialData modifiedEncryptedCredential =
                new EncryptedCredentialData(
                        originalEncryptedCredential.id(),
                        modifiedEncryptedData
                );

        // Create a new vault containing the modified credential record.
        VaultFile modifiedVault = new VaultFile(
                originalVault.formatVersion(),
                originalVault.salt(),
                List.of(modifiedEncryptedCredential)
        );

        // Persist the modified vault.
        // The file remains structurally valid, but its encrypted
        // credential data is no longer authentic.
        context.vaultFileStorage.save(modifiedVault);


        // Act and Assert

        // Attempt to retrieve the credential.
        // AES-GCM must reject the modified encrypted data, and the
        // repository must wrap the resulting security exception.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> context.repository.findAll()
        );

        // Verify that the repository provides the expected error message.
        assertEquals(
                "Failed to decrypt credential data.",
                exception.getMessage()
        );

        // Verify that the original security exception is preserved.
        assertInstanceOf(
                java.security.GeneralSecurityException.class,
                exception.getCause()
        );
    }

    /**
     * Verifies that findAll() rejects invalid credential data after
     * successfully decrypting and deserializing it.
     *
     * The persistence layer may contain structurally valid JSON that
     * does not represent a valid domain credential.
     *
     * The repository must therefore rely on the domain model validation
     * when reconstructing Credential objects from CredentialData.
     *
     * This test specifically verifies that a null UUID is rejected
     * by the Credential restoration constructor.
     *
     * Arrange: Create an unlocked repository, serialize a CredentialData
     *          object with a null UUID, encrypt its JSON representation
     *          and store it in the vault.
     *
     * Act: Attempt to retrieve all credentials using findAll().
     *
     * Assert: Verify that an IllegalArgumentException is thrown during
     *         domain object reconstruction.
     *
     * @throws IOException if an I/O error occurs while accessing
     *                     the temporary vault file.
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenDeserializedCredentialDataIsInvalid()
            throws IOException, java.security.GeneralSecurityException  {

        // Arrange

        // Create an unlocked repository with an initialized empty vault.
        RepositoryTestContext context = createRepository();

        // Create CredentialData containing invalid domain information.
        // The null UUID is intentional: Jackson can deserialize this value,
        // but the Credential restoration constructor must reject it.
        CredentialData invalidCredentialData = new CredentialData();

        invalidCredentialData.setId(null);
        invalidCredentialData.setService("GitHub");
        invalidCredentialData.setUsername("test-user");
        invalidCredentialData.setPassword("TestPassword123!");
        invalidCredentialData.setNotes("Test credential notes");
        invalidCredentialData.setCreatedAt(java.time.LocalDateTime.now());

        // Serialize the invalid persistence object into JSON.
        // The JSON itself is valid even though its data cannot be used
        // to reconstruct a valid domain Credential.
        String credentialJson =
                context.vaultJsonMapper.credentialDataToJson(invalidCredentialData);

        // Convert the JSON string into UTF-8 bytes before encryption.
        byte[] credentialBytes =
                credentialJson.getBytes(java.nio.charset.StandardCharsets.UTF_8);

        // Encrypt the JSON using the master key from the unlocked session.
        // Encryption succeeds because the test data is valid input
        // for the encryption algorithm.
        byte[] encryptedBytes = new CredentialEncryptor().encrypt(
                credentialBytes,
                context.vaultSession.getMasterKey()
        );

        // Create an encrypted credential record.
        // A separate UUID is used here because EncryptedCredentialData
        // requires a non-null identifier, independently of the UUID
        // contained inside CredentialData.
        EncryptedCredentialData encryptedCredential =
                new EncryptedCredentialData(
                        java.util.UUID.randomUUID(),
                        encryptedBytes
                );

        // Load the current vault to preserve its format version and salt.
        VaultFile currentVault = context.vaultFileStorage.load();

        // Create a new vault containing the encrypted invalid credential.
        VaultFile vaultWithInvalidCredential = new VaultFile(
                currentVault.formatVersion(),
                currentVault.salt(),
                List.of(encryptedCredential)
        );

        // Store the modified vault.
        context.vaultFileStorage.save(vaultWithInvalidCredential);


        // Act and Assert

        // Attempt to retrieve the credential.
        // Decryption and JSON deserialization should succeed.
        // The failure must occur when toCredential() invokes the
        // Credential restoration constructor with a null UUID.
        assertThrows(
                IllegalArgumentException.class,
                () -> context.repository.findAll()
        );
    }


    /**
     * Verifies that findAll() correctly retrieves multiple credentials
     * while preserving the independent data associated with each one.
     *
     * Each credential must retain its own identifier, service name,
     * username, password, notes and creation timestamp.
     *
     * This test helps detect potential problems in the serialization,
     * encryption, persistence, decryption and reconstruction processes
     * that could cause data from different credentials to become mixed.
     *
     * Arrange: Create an unlocked repository and save two credentials
     *          containing different information.
     *
     * Act: Retrieve all credentials from the vault using findAll().
     *
     * Assert: Verify that both credentials are returned and that every
     *         field corresponds to the correct original credential.
     *
     * @throws IOException if an I/O error occurs while accessing
     *                     the temporary vault file.
     */
    @Test
    void shouldReturnCredentialsWithIndependentData() throws IOException {

        // Arrange

        // Create an unlocked repository with an initialized empty vault.
        RepositoryTestContext context = createRepository();

        // Create the first credential with its own independent information.
        Credential firstCredential = new Credential(
                "GitHub",
                "first-user",
                "FirstPassword123!",
                "First credential notes"
        );

        // Create the second credential with completely different information.
        Credential secondCredential = new Credential(
                "Google",
                "second-user",
                "SecondPassword456!",
                "Second credential notes"
        );

        // Save both credentials independently.
        // The repository must preserve each credential's individual data
        // when converting, encrypting and storing them.
        context.repository.save(firstCredential);
        context.repository.save(secondCredential);


        // Act

        // Retrieve all credentials stored in the vault.
        // Each encrypted record must be decrypted and reconstructed
        // into its corresponding domain Credential object.
        var credentials = context.repository.findAll();


        // Assert

        // Verify that the returned collection is not null.
        assertNotNull(credentials);

        // Verify that both saved credentials have been retrieved.
        assertEquals(2, credentials.size());

        // Obtain both reconstructed credentials.
        Credential retrievedFirstCredential = credentials.get(0);
        Credential retrievedSecondCredential = credentials.get(1);

        // Verify that the first credential retains its original information.
        assertEquals(firstCredential.getId(), retrievedFirstCredential.getId());
        assertEquals(firstCredential.getService(), retrievedFirstCredential.getService());
        assertEquals(firstCredential.getUsername(), retrievedFirstCredential.getUsername());
        assertEquals(firstCredential.getPassword(), retrievedFirstCredential.getPassword());
        assertEquals(firstCredential.getNotes(), retrievedFirstCredential.getNotes());
        assertEquals(firstCredential.getCreatedAt(), retrievedFirstCredential.getCreatedAt());

        // Verify that the second credential retains its original information.
        assertEquals(secondCredential.getId(), retrievedSecondCredential.getId());
        assertEquals(secondCredential.getService(), retrievedSecondCredential.getService());
        assertEquals(secondCredential.getUsername(), retrievedSecondCredential.getUsername());
        assertEquals(secondCredential.getPassword(), retrievedSecondCredential.getPassword());
        assertEquals(secondCredential.getNotes(), retrievedSecondCredential.getNotes());
        assertEquals(secondCredential.getCreatedAt(), retrievedSecondCredential.getCreatedAt());
    }

    /**
     * Verifies that findAll() throws an IllegalArgumentException when
     * the decrypted credential data contains malformed JSON.
     *
     * The repository must distinguish between successful decryption
     * and successful deserialization. Even when AES-GCM decrypts the
     * data correctly, the resulting JSON may still be invalid.
     *
     * VaultJsonMapper is responsible for converting JSON processing
     * failures into IllegalArgumentException. The repository must
     * propagate that exception without silently ignoring the invalid
     * credential or returning an incomplete collection.
     *
     * Arrange: Create an unlocked repository, encrypt a malformed JSON
     *          string and store it as an encrypted credential record.
     *
     * Act: Attempt to retrieve all credentials using findAll().
     *
     * Assert: Verify that an IllegalArgumentException is thrown and
     *         that its cause is a Jackson processing exception.
     *
     * @throws IOException if an I/O error occurs while accessing
     *                     the temporary vault file.
     * @throws java.security.GeneralSecurityException if encryption fails
     *                     while preparing the test data.
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenCredentialJsonIsInvalid()
            throws IOException, java.security.GeneralSecurityException {

        // Arrange

        // Create an unlocked repository with an initialized empty vault.
        RepositoryTestContext context = createRepository();

        // Define deliberately malformed JSON.
        // The string is not a valid JSON document and cannot be converted
        // into a CredentialData object by Jackson.
        String invalidJson = "{ invalid-json ";

        // Convert the malformed JSON string into UTF-8 bytes.
        // These bytes represent the exact data that will be encrypted.
        byte[] invalidJsonBytes =
                invalidJson.getBytes(java.nio.charset.StandardCharsets.UTF_8);

        // Encrypt the malformed JSON using the master key from the
        // unlocked vault session.
        // Encryption succeeds because the encryption algorithm does not
        // validate whether the plaintext represents valid JSON.
        byte[] encryptedBytes = new CredentialEncryptor().encrypt(
                invalidJsonBytes,
                context.vaultSession.getMasterKey()
        );

        // Create an encrypted credential record with a valid identifier.
        // The record itself is structurally valid, but its decrypted
        // content will contain malformed JSON.
        EncryptedCredentialData encryptedCredential =
                new EncryptedCredentialData(
                        java.util.UUID.randomUUID(),
                        encryptedBytes
                );

        // Load the current vault to preserve its format version and salt.
        VaultFile currentVault = context.vaultFileStorage.load();

        // Create a vault containing the encrypted malformed JSON.
        VaultFile vaultWithInvalidJson = new VaultFile(
                currentVault.formatVersion(),
                currentVault.salt(),
                List.of(encryptedCredential)
        );

        // Persist the modified vault.
        context.vaultFileStorage.save(vaultWithInvalidJson);


        // Act and Assert

        // Attempt to retrieve the credentials.
        // Decryption should succeed, but JSON deserialization must fail.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> context.repository.findAll()
        );

        // Verify that the exception contains the expected message
        // defined by VaultJsonMapper. This confirms that the failure
        // originated during JSON deserialization.
        assertEquals(
                "Failed to deserialize JSON into credential data.",
                exception.getMessage()
        );

        // Verify that the original Jackson processing exception
        // has been preserved as the cause.
        assertInstanceOf(
                com.fasterxml.jackson.core.JsonProcessingException.class,
                exception.getCause()
        );
    }

    @Test
    void shouldPropagateIllegalArgumentExceptionWhenCredentialDataIsInvalid()
            throws IOException, java.security.GeneralSecurityException {

        // Arrange

        // Create the repository test context, including an initialized vault
        // and an unlocked session with a valid AES master key.
        RepositoryTestContext context = createRepository();

        // Create credential data with an invalid service name.
        // The empty service value is accepted by the data-transfer object,
        // but it must be rejected when converting the data into a domain
        // Credential object.
        CredentialData invalidCredentialData = new CredentialData();
        invalidCredentialData.setId(UUID.randomUUID());
        invalidCredentialData.setService("");
        invalidCredentialData.setUsername("test-user");
        invalidCredentialData.setPassword("test-password");
        invalidCredentialData.setNotes("Test notes");
        invalidCredentialData.setCreatedAt(LocalDateTime.now());

        // Serialize the invalid credential data into JSON.
        String credentialJson =
                context.vaultJsonMapper.credentialDataToJson(invalidCredentialData);

        // Convert the JSON string into UTF-8 bytes before encryption.
        byte[] credentialBytes = credentialJson.getBytes(StandardCharsets.UTF_8);

        // Encrypt the credential data using the active vault master key.
        byte[] encryptedBytes = new CredentialEncryptor().encrypt(
                credentialBytes,
                context.vaultSession.getMasterKey()
        );

        // Create an encrypted record containing the invalid credential data.
        EncryptedCredentialData encryptedCredentialData =
                new EncryptedCredentialData(UUID.randomUUID(), encryptedBytes);

        // Load the current vault so its format version and salt are preserved.
        VaultFile currentVault = context.vaultFileStorage.load();

        // Replace the vault contents with the encrypted invalid record.
        VaultFile vaultWithInvalidCredential = new VaultFile(
                currentVault.formatVersion(),
                currentVault.salt(),
                List.of(encryptedCredentialData)
        );

        // Persist the modified vault.
        context.vaultFileStorage.save(vaultWithInvalidCredential);


        // Act

        // Attempt to retrieve the credential.
        // Decryption and JSON deserialization should succeed, but converting
        // the invalid data into a domain Credential should fail.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> context.repository.findAll()
        );


        // Assert

        // Verify that the repository propagates the domain validation
        // exception instead of silently accepting invalid credential data.
        assertNotNull(exception);
    }



    /**
     * Verifies that {@link EncryptedCredentialRepository#findAll()} detects
     * inconsistencies between the identifier stored in an
     * {@link EncryptedCredentialData} record and the identifier recovered
     * from the decrypted {@link CredentialData}.
     *
     * <p>Each encrypted record contains an identifier in its metadata,
     * independently of the identifier included in its encrypted payload.
     * Both identifiers must represent the same credential.</p>
     *
     * <p>This test deliberately creates an encrypted record whose metadata
     * identifier differs from the identifier inside the decrypted credential
     * data. The repository must detect this inconsistency and throw an
     * {@link IllegalStateException} instead of returning potentially
     * inconsistent data.</p>
     *
     * <p>The test uses a valid credential payload and valid encryption so
     * that the failure occurs specifically during the identifier consistency
     * check, rather than during decryption, JSON deserialization or domain
     * validation.</p>
     *
     * @throws IOException if an error occurs while accessing the temporary
     *                     vault file.
     * @throws java.security.GeneralSecurityException if credential encryption
     *                                                 fails during test setup.
     */
    @Test
    void shouldThrowIllegalStateExceptionWhenCredentialIdsDoNotMatch()
            throws IOException, java.security.GeneralSecurityException {

        // Arrange

        // Create a repository test context.
        // This helper initializes a temporary vault, configures the required
        // persistence and security dependencies, and unlocks the vault session.
        RepositoryTestContext context = createRepository();

        // Create a valid CredentialData object.
        // Its identifier will be embedded inside the encrypted JSON payload.
        // All required fields contain valid values so domain validation
        // succeeds when the credential is reconstructed.
        CredentialData credentialData = new CredentialData();
        credentialData.setId(UUID.randomUUID());
        credentialData.setService("GitHub");
        credentialData.setUsername("test-user");
        credentialData.setPassword("test-password");
        credentialData.setNotes("Test notes");
        credentialData.setCreatedAt(LocalDateTime.now());

        // Serialize the credential data into JSON.
        // The resulting JSON represents the actual credential information
        // that will be stored inside the encrypted record.
        String credentialJson =
                context.vaultJsonMapper.credentialDataToJson(credentialData);

        // Convert the JSON string into UTF-8 bytes.
        // Encryption operates on byte arrays rather than directly on strings.
        byte[] credentialBytes = credentialJson.getBytes(StandardCharsets.UTF_8);

        // Encrypt the credential data using the active vault master key.
        // The encryption operation produces ciphertext containing the
        // encrypted JSON payload and the authentication information.
        byte[] encryptedBytes = new CredentialEncryptor().encrypt(
                credentialBytes,
                context.vaultSession.getMasterKey()
        );

        // Generate a second identifier for the encrypted record metadata.
        // This identifier intentionally differs from the identifier inside
        // CredentialData, creating the inconsistency that the test verifies.
        UUID differentId = UUID.randomUUID();

        // Explicitly verify that the two identifiers are different.
        // This prevents the test from passing accidentally because both
        // randomly generated identifiers happen to be equal.
        assertNotEquals(credentialData.getId(), differentId);

        // Create an encrypted credential record.
        // Notice that the record receives differentId as its metadata
        // identifier, while its encrypted payload contains credentialData.getId().
        EncryptedCredentialData encryptedRecord =
                new EncryptedCredentialData(differentId, encryptedBytes);

        // Load the current vault to preserve its existing metadata.
        // The format version and salt must remain unchanged because this test
        // focuses exclusively on credential identifier consistency.
        VaultFile currentVault = context.vaultFileStorage.load();

        // Create a new vault containing the inconsistent encrypted record.
        // List.of() provides an immutable list containing exactly one record.
        VaultFile updatedVault = new VaultFile(
                currentVault.formatVersion(),
                currentVault.salt(),
                List.of(encryptedRecord)
        );

        // Persist the modified vault.
        // The repository will load this file when findAll() is executed.
        context.vaultFileStorage.save(updatedVault);


        // Act

        // Attempt to retrieve credentials from the vault.
        // Decryption, JSON deserialization and domain reconstruction should
        // succeed, but the repository must reject the mismatched identifiers.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> context.repository.findAll()
        );


        // Assert

        // Verify that the exception contains the expected message.
        // This confirms that the failure comes from the identifier consistency
        // validation rather than from an unrelated operation.
        assertEquals(
                "Encrypted credential ID does not match decrypted credential ID.",
                exception.getMessage()
        );
    }

    /**
     * Verifies that {@link EncryptedCredentialRepository#save(Credential)}
     * converts an {@link IOException} thrown while saving the updated vault
     * into an {@link java.io.UncheckedIOException}.
     *
     * <p>The repository must first load the existing vault, encrypt the
     * credential data and prepare the updated vault. If persistence fails,
     * the repository must propagate an unchecked exception while preserving
     * the original IOException as its cause.</p>
     *
     * <p>This test uses a specialized {@link VaultFileStorage} instance
     * that allows normal file loading but deliberately fails when saving.
     * This isolates the persistence failure and ensures that the test
     * verifies the repository's exception-handling behavior.</p>
     *
     * @throws IOException if an error occurs while initializing the test vault.
     */
    @Test
    void shouldThrowUncheckedIOExceptionWhenSavingUpdatedVaultFails()
            throws IOException {

        // Arrange

        // Create a fully initialized repository test context.
        // The helper creates the temporary vault, configures the JSON mapper
        // and unlocks the vault session.
        RepositoryTestContext context = createRepository();

        // Define the path of the already initialized vault file.
        // The failing storage component will use this same path so that
        // loading the existing vault continues to work normally.
        Path vaultFilePath = temporaryDirectory.resolve("test-vault.json");

        // Create a specialized VaultFileStorage implementation.
        // Its load() method remains unchanged and can read the existing vault.
        // Only save() is overridden to simulate a filesystem failure.
        VaultFileStorage failingStorage = new VaultFileStorage(
                vaultFilePath,
                context.vaultJsonMapper
        ) {

            /**
             * Simulates a persistence failure when the repository attempts
             * to save the updated vault.
             *
             * @param vaultFile the vault that would normally be persisted
             * @throws IOException always, to simulate a filesystem failure
             */
            @Override
            public void save(VaultFile vaultFile) throws IOException {

                // Simulate a filesystem error.
                // This exception represents the failure of the persistence layer.
                throw new IOException("Simulated vault persistence failure.");
            }
        };

        // Create a repository using the failing storage component.
        // The remaining dependencies are reused from the initialized context.
        EncryptedCredentialRepository repository = new EncryptedCredentialRepository(
                failingStorage,
                context.vaultJsonMapper,
                new CredentialEncryptor(),
                context.vaultSession
        );

        // Create a valid fictional credential to be saved.
        // Its data must be valid so that the test reaches the persistence step.
        Credential credential = new Credential(
                "GitHub",
                "test-user",
                "test-password",
                "Test notes"
        );


        // Act

        // Attempt to save the credential.
        // The repository should successfully load the vault and prepare
        // the encrypted record, but fail when it tries to persist the update.
        java.io.UncheckedIOException exception = assertThrows(
                java.io.UncheckedIOException.class,
                () -> repository.save(credential)
        );


        // Assert

        // Verify that the original IOException is preserved as the cause.
        // This allows callers to inspect the underlying persistence failure.
        assertInstanceOf(IOException.class, exception.getCause());

        // Verify that the original filesystem error message is preserved.
        assertEquals(
                "Simulated vault persistence failure.",
                exception.getCause().getMessage()
        );
    }

    /**
     * Verifies that {@link EncryptedCredentialRepository#save(Credential)}
     * converts a {@link java.security.GeneralSecurityException} thrown
     * during credential encryption into an {@link IllegalStateException}.
     *
     * <p>The repository is responsible for coordinating the encryption
     * process before persisting credential data. If the encryption component
     * fails, the repository must report the failure through an unchecked
     * exception while preserving the original security exception as its cause.</p>
     *
     * <p>This test uses a specialized {@link CredentialEncryptor} instance
     * that deliberately throws a {@link java.security.GeneralSecurityException}
     * whenever its encrypt() method is invoked.</p>
     *
     * <p>The vault session and storage dependencies remain valid so that
     * the test isolates the encryption failure rather than testing an
     * unrelated initialization or persistence error.</p>
     *
     * @throws IOException if an error occurs while initializing the test vault.
     */
    @Test
    void shouldThrowIllegalStateExceptionWhenEncryptionFails() throws IOException {

        // Arrange

        // Create a fully initialized repository test context.
        // This helper creates the temporary vault, configures the JSON mapper
        // and unlocks the vault session with a valid test master key.
        RepositoryTestContext context = createRepository();

        // Create a specialized encryption component that simulates
        // a cryptographic failure.
        //
        // The overridden encrypt() method always throws a
        // GeneralSecurityException, allowing us to verify how the repository
        // handles encryption failures.
        CredentialEncryptor failingEncryptor = new CredentialEncryptor() {

            /**
             * Simulates a failure during credential encryption.
             *
             * @param plaintext the original credential data to encrypt
             * @param key the master key that would normally be used
             * @return never returns because encryption always fails
             * @throws java.security.GeneralSecurityException always,
             *         to simulate a cryptographic operation failure
             */
            @Override
            public byte[] encrypt(byte[] plaintext, SecretKey key)
                    throws java.security.GeneralSecurityException {

                // Simulate a cryptographic failure.
                // This exception represents a failure inside the encryption
                // component, rather than a validation error in the repository.
                throw new java.security.GeneralSecurityException(
                        "Simulated encryption failure."
                );
            }
        };

        // Create a repository using the failing encryption component.
        // All other dependencies are reused from the valid test context.
        EncryptedCredentialRepository repository = new EncryptedCredentialRepository(
                context.vaultFileStorage,
                context.vaultJsonMapper,
                failingEncryptor,
                context.vaultSession
        );

        // Create a valid fictional credential.
        // Its fields must pass domain validation so execution reaches
        // the encryption operation.
        Credential credential = new Credential(
                "GitHub",
                "test-user",
                "test-password",
                "Test notes"
        );


        // Act

        // Attempt to save the credential.
        // The repository should successfully validate the credential,
        // access the unlocked session and load the vault.
        // The operation must fail when the encryption component is invoked.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> repository.save(credential)
        );


        // Assert

        // Verify that the repository provides the expected error message.
        // This confirms that the encryption failure was handled by the
        // corresponding exception-handling block in save().
        assertEquals(
                "Failed to encrypt credential data.",
                exception.getMessage()
        );

        // Verify that the original GeneralSecurityException is preserved.
        // Keeping the original cause allows the underlying cryptographic
        // failure to be inspected when diagnosing the problem.
        assertInstanceOf(
                java.security.GeneralSecurityException.class,
                exception.getCause()
        );

        // Verify that the original exception message is preserved.
        assertEquals(
                "Simulated encryption failure.",
                exception.getCause().getMessage()
        );
    }


    /**
     * Verifies that saving and subsequently retrieving a credential preserves
     * every field of the original domain object.
     *
     * <p>This test exercises the complete persistence round-trip performed by
     * {@link EncryptedCredentialRepository}. The credential is converted into
     * a persistence data object, serialized into JSON, encrypted, stored in the
     * vault file, loaded again, decrypted, deserialized, and reconstructed as
     * a domain object.</p>
     *
     * <p>Preserving all fields is important because some values, such as the
     * credential UUID and creation timestamp, must remain stable across
     * application restarts. Generating new values during reconstruction would
     * break credential identity and alter historical information.</p>
     *
     * <p>The test uses a temporary vault and fictitious credential information.
     * No real account credentials are required.</p>
     *
     * @throws IOException if an unexpected file operation fails
     * @throws java.security.GeneralSecurityException if an unexpected
     *         cryptographic operation fails
     */
    @Test
    void shouldPreserveAllCredentialDataWhenSavingAndRetrieving()
            throws IOException, java.security.GeneralSecurityException {

        // Arrange

        // Create a fully configured repository with a temporary vault,
        // a test master key, and all required persistence and security components.
        RepositoryTestContext context = createRepository();

        // Create a credential containing representative test data.
        // The original UUID and timestamp will be used to verify that
        // reconstruction preserves the identity and creation information.
        Credential originalCredential = new Credential(
                "Example Service",
                "test-user",
                "Example-Test-Password-123!",
                "Example test notes."
        );

        // Act

        // Save the credential through the repository.
        // This exercises serialization, encryption, and file persistence.
        context.repository.save(originalCredential);

        // Retrieve all credentials through the repository.
        // This exercises file loading, decryption, deserialization,
        // and reconstruction of the domain objects.
        List<Credential> retrievedCredentials = context.repository.findAll();

        // Assert

        // Exactly one credential should have been stored and retrieved.
        assertEquals(1, retrievedCredentials.size());

        // Obtain the reconstructed credential for field-by-field comparison.
        Credential retrievedCredential = retrievedCredentials.get(0);

        // Verify that the credential identity remains unchanged.
        assertEquals(originalCredential.getId(), retrievedCredential.getId());

        // Verify that the service name is preserved.
        assertEquals(originalCredential.getService(), retrievedCredential.getService());

        // Verify that the username is preserved.
        assertEquals(originalCredential.getUsername(), retrievedCredential.getUsername());

        // Verify that the password is preserved after encryption and decryption.
        assertEquals(originalCredential.getPassword(), retrievedCredential.getPassword());

        // Verify that optional notes are preserved.
        assertEquals(originalCredential.getNotes(), retrievedCredential.getNotes());

        // Verify that the original creation timestamp is preserved.
        assertEquals(originalCredential.getCreatedAt(), retrievedCredential.getCreatedAt());
    }



    /**
     * Verifies that a credential with null notes can be saved and retrieved
     * without changing the value of its optional notes field.
     *
     * <p>Notes are optional domain data. A null value must remain null throughout
     * the complete persistence process, including JSON serialization,
     * encryption, file storage, decryption, and domain object reconstruction.</p>
     *
     * <p>This test also ensures that the persistence layer does not replace
     * absent notes with an empty string or another default value.</p>
     *
     * @throws IOException if an unexpected file operation fails
     * @throws java.security.GeneralSecurityException if an unexpected
     *         cryptographic operation fails
     */
    @Test
    void shouldPreserveNullNotesWhenSavingAndRetrieving()
            throws IOException, java.security.GeneralSecurityException {

        // Arrange

        // Create a repository backed by a temporary vault.
        RepositoryTestContext context = createRepository();

        // Create a credential with null notes.
        // The remaining fields contain valid fictitious test data.
        Credential originalCredential = new Credential(
                "Example Service",
                "test-user",
                "Example-Test-Password-123!",
                null
        );

        // Act

        // Persist the credential using the repository.
        context.repository.save(originalCredential);

        // Retrieve the persisted credential.
        List<Credential> retrievedCredentials = context.repository.findAll();

        // Assert

        // Verify that exactly one credential was retrieved.
        assertEquals(1, retrievedCredentials.size());

        // Obtain the reconstructed credential.
        Credential retrievedCredential = retrievedCredentials.get(0);

        // Verify that the optional notes field remains null.
        assertNull(retrievedCredential.getNotes());

        // Verify that the other credential fields remain unchanged.
        assertEquals(originalCredential.getId(), retrievedCredential.getId());
        assertEquals(originalCredential.getService(), retrievedCredential.getService());
        assertEquals(originalCredential.getUsername(), retrievedCredential.getUsername());
        assertEquals(originalCredential.getPassword(), retrievedCredential.getPassword());
        assertEquals(originalCredential.getCreatedAt(), retrievedCredential.getCreatedAt());
    }


    /**
     * Verifies that a credential with an empty notes string can be saved and
     * retrieved without changing the value of its notes field.
     *
     * <p>An empty string and null represent different states:
     * an empty string means that the notes field contains no text, whereas
     * null means that no notes value is present.</p>
     *
     * <p>The persistence process must preserve this distinction through JSON
     * serialization, encryption, file storage, decryption, deserialization,
     * and domain object reconstruction.</p>
     *
     * @throws IOException if an unexpected file operation fails
     * @throws java.security.GeneralSecurityException if an unexpected
     *         cryptographic operation fails
     */
    @Test
    void shouldPreserveEmptyNotesWhenSavingAndRetrieving()
            throws IOException, java.security.GeneralSecurityException {

        // Arrange

        // Create a repository backed by a temporary vault.
        RepositoryTestContext context = createRepository();

        // Create a credential with an empty notes string.
        // The empty string is intentional and must not be replaced with null.
        Credential originalCredential = new Credential(
                "Example Service",
                "test-user",
                "Example-Test-Password-123!",
                ""
        );

        // Act

        // Save the credential through the repository.
        context.repository.save(originalCredential);

        // Retrieve the persisted credential.
        List<Credential> retrievedCredentials = context.repository.findAll();

        // Assert

        // Verify that exactly one credential was retrieved.
        assertEquals(1, retrievedCredentials.size());

        // Obtain the reconstructed credential.
        Credential retrievedCredential = retrievedCredentials.get(0);

        // Verify that the notes field remains an empty string.
        assertEquals("", retrievedCredential.getNotes());

        // Verify that the remaining credential fields are preserved.
        assertEquals(originalCredential.getId(), retrievedCredential.getId());
        assertEquals(originalCredential.getService(), retrievedCredential.getService());
        assertEquals(originalCredential.getUsername(), retrievedCredential.getUsername());
        assertEquals(originalCredential.getPassword(), retrievedCredential.getPassword());
        assertEquals(originalCredential.getCreatedAt(), retrievedCredential.getCreatedAt());
    }



    /**
     * Verifies that special characters and Unicode text are preserved when
     * a credential is saved and subsequently retrieved.
     *
     * <p>The test includes accented characters, punctuation, symbols,
     * non-Latin characters, and line breaks. These values exercise the
     * UTF-8 encoding, JSON serialization, encryption, decryption, and
     * deserialization stages of the persistence process.</p>
     *
     * <p>The retrieved credential must contain exactly the same text as
     * the original credential, without character replacement, truncation,
     * or unexpected formatting changes.</p>
     *
     * @throws IOException if an unexpected file operation fails
     * @throws java.security.GeneralSecurityException if an unexpected
     *         cryptographic operation fails
     */
    @Test
    void shouldPreserveSpecialCharactersWhenSavingAndRetrieving()
            throws IOException, java.security.GeneralSecurityException {

        // Arrange

        // Create a repository backed by a temporary vault.
        RepositoryTestContext context = createRepository();

        // Define fictitious credential data containing special characters.
        String service = "Aplicación ñandú – Café ☕";
        String username = "usuario_áéíóú_中文";
        String password = "Test-Pass!@#$%^&*()_+-=[]{}";
        String notes = "First line: áéíóú\nSecond line: € £ ¥ 🚀";

        // Create the original credential using the test data.
        Credential originalCredential = new Credential(
                service,
                username,
                password,
                notes
        );

        // Act

        // Save the credential through the complete encrypted persistence process.
        context.repository.save(originalCredential);

        // Retrieve the persisted credential.
        List<Credential> retrievedCredentials = context.repository.findAll();

        // Assert

        // Verify that exactly one credential was retrieved.
        assertEquals(1, retrievedCredentials.size());

        // Obtain the reconstructed credential.
        Credential retrievedCredential = retrievedCredentials.get(0);

        // Verify that the credential identity is preserved.
        assertEquals(originalCredential.getId(), retrievedCredential.getId());

        // Verify that Unicode and special characters in the service are preserved.
        assertEquals(service, retrievedCredential.getService());

        // Verify that Unicode characters in the username are preserved.
        assertEquals(username, retrievedCredential.getUsername());

        // Verify that punctuation and symbols in the password are preserved.
        assertEquals(password, retrievedCredential.getPassword());

        // Verify that notes, including the line break and Unicode symbols,
        // are preserved exactly as originally provided.
        assertEquals(notes, retrievedCredential.getNotes());

        // Verify that the original creation timestamp is preserved.
        assertEquals(originalCredential.getCreatedAt(), retrievedCredential.getCreatedAt());
    }


    /**
     * Verifies that credentials retain their insertion order after being
     * saved to and retrieved from the encrypted vault.
     *
     * <p>The repository must preserve the order in which credentials are
     * inserted. This behavior is important because retrieving credentials
     * in a predictable order makes the application easier to use and test.</p>
     *
     * <p>The test saves three different credentials and verifies that their
     * original order is maintained after the complete persistence round-trip.</p>
     *
     * @throws IOException if an unexpected file operation fails
     * @throws java.security.GeneralSecurityException if an unexpected
     *         cryptographic operation fails
     */
    @Test
    void shouldPreserveCredentialInsertionOrderAfterSavingAndRetrieving()
            throws IOException, java.security.GeneralSecurityException {

        // Arrange

        // Create a repository backed by a temporary encrypted vault.
        RepositoryTestContext context = createRepository();

        // Create three credentials with different fictitious service names.
        Credential firstCredential = new Credential(
                "First Service",
                "first-user",
                "First-Test-Password-123!",
                "First notes."
        );

        Credential secondCredential = new Credential(
                "Second Service",
                "second-user",
                "Second-Test-Password-123!",
                "Second notes."
        );

        Credential thirdCredential = new Credential(
                "Third Service",
                "third-user",
                "Third-Test-Password-123!",
                "Third notes."
        );

        // Act

        // Save the credentials in a specific order.
        context.repository.save(firstCredential);
        context.repository.save(secondCredential);
        context.repository.save(thirdCredential);

        // Retrieve all persisted credentials.
        List<Credential> retrievedCredentials = context.repository.findAll();

        // Assert

        // Verify that all three credentials were retrieved.
        assertEquals(3, retrievedCredentials.size());

        // Verify that the first saved credential remains in the first position.
        assertEquals(firstCredential.getId(), retrievedCredentials.get(0).getId());

        // Verify that the second saved credential remains in the second position.
        assertEquals(secondCredential.getId(), retrievedCredentials.get(1).getId());

        // Verify that the third saved credential remains in the third position.
        assertEquals(thirdCredential.getId(), retrievedCredentials.get(2).getId());
    }


    /**
     * Verifies that saving multiple credentials preserves the existing vault
     * metadata, including its format version and cryptographic salt.
     *
     * <p>The repository must update the credential collection without
     * accidentally replacing or modifying metadata belonging to the vault.</p>
     *
     * <p>The test captures the original vault metadata, saves two credentials,
     * loads the updated vault, and compares the original metadata with the
     * persisted values.</p>
     *
     * @throws IOException if an unexpected file operation fails
     */
    @Test
    void shouldPreserveVaultDataWhenSavingMultipleCredentials() throws IOException {

        // Arrange

        // Create a repository backed by a temporary encrypted vault.
        RepositoryTestContext context = createRepository();

        // Load the initial vault before modifying its credential collection.
        // Its metadata will be used as the reference for the assertions.
        VaultFile originalVault = context.vaultFileStorage.load();

        // Create two credentials containing fictitious test information.
        Credential firstCredential = new Credential(
                "First Service",
                "first-user",
                "First-Test-Password-123!",
                "First notes."
        );

        Credential secondCredential = new Credential(
                "Second Service",
                "second-user",
                "Second-Test-Password-123!",
                "Second notes."
        );

        // Act

        // Save both credentials through the encrypted repository.
        context.repository.save(firstCredential);
        context.repository.save(secondCredential);

        // Load the updated vault directly from file storage.
        // This allows the test to inspect the persisted metadata.
        VaultFile updatedVault = context.vaultFileStorage.load();

        // Assert

        // Verify that the vault format version has not changed.
        assertEquals(originalVault.formatVersion(), updatedVault.formatVersion());

        // Verify that the original cryptographic salt has been preserved.
        // A vault must retain its salt so that its master key can be derived
        // again when the user unlocks it in a future session.
        assertArrayEquals(originalVault.salt(), updatedVault.salt());

        // Verify that both credentials have been stored.
        assertEquals(2, updatedVault.credentials().size());

        // Verify that the first credential record is preserved.
        assertEquals(
                firstCredential.getId(),
                updatedVault.credentials().get(0).id()
        );

        // Verify that the second credential record is preserved.
        assertEquals(
                secondCredential.getId(),
                updatedVault.credentials().get(1).id()
        );
    }



    /**
     * Verifies that saving the same credential twice replaces its encrypted
     * representation with a newly generated one.
     *
     * <p>AES-GCM encryption uses a randomly generated initialization vector
     * for each encryption operation. Consequently, encrypting identical
     * plaintext with the same key should produce different encrypted
     * representations when fresh initialization vectors are generated.</p>
     *
     * <p>The repository must replace the existing entry rather than creating
     * a duplicate. The updated entry must retain the original credential UUID
     * while containing the newly generated encrypted representation.</p>
     *
     * @throws IOException if an unexpected file operation fails
     * @throws java.security.GeneralSecurityException if an unexpected
     *         cryptographic operation fails
     */
    @Test
    void shouldGenerateDifferentEncryptedDataWhenSavingSameCredentialTwice()
            throws IOException, java.security.GeneralSecurityException {

        // Arrange

        // Create a repository backed by a temporary encrypted vault.
        RepositoryTestContext context = createRepository();

        // Create one credential containing fictitious test information.
        Credential credential = new Credential(
                "Example Service",
                "test-user",
                "Example-Test-Password-123!",
                "Example notes."
        );

        // Act

        // Save the credential for the first time.
        context.repository.save(credential);

        // Retrieve the first encrypted representation.
        VaultFile firstVault = context.vaultFileStorage.load();
        byte[] firstEncryptedData =
                firstVault.credentials().get(0).encryptedData();

        // Save the same credential again.
        // The repository must replace the existing entry.
        context.repository.save(credential);

        // Retrieve the updated encrypted representation.
        VaultFile updatedVault = context.vaultFileStorage.load();
        byte[] secondEncryptedData =
                updatedVault.credentials().get(0).encryptedData();

        // Assert

        // Verify that only one entry exists after both save operations.
        assertEquals(1, updatedVault.credentials().size());

        // Verify that the entry retains the original credential UUID.
        assertEquals(
                credential.getId(),
                updatedVault.credentials().get(0).id()
        );

        // Verify that the second encryption produced different encrypted data.
        assertFalse(Arrays.equals(firstEncryptedData, secondEncryptedData));
    }





    /**
     * Verifies that a credential can be correctly decrypted and reconstructed
     * after being saved more than once.
     *
     * <p>Saving the same credential twice must replace its existing encrypted
     * entry instead of creating a duplicate. The repository must still be able
     * to decrypt the stored data and reconstruct the original domain object.</p>
     *
     * <p>This test verifies that the credential UUID and all relevant fields
     * remain unchanged after repeated save operations.</p>
     *
     * @throws IOException if an unexpected file operation fails
     */
    @Test
    void shouldDecryptCredentialAfterSavingSameCredentialTwice()
            throws IOException {

        // Arrange

        // Create a repository backed by a temporary encrypted vault.
        RepositoryTestContext context = createRepository();

        // Create a credential containing fictitious test information.
        Credential originalCredential = new Credential(
                "Example Service",
                "test-user",
                "Example-Test-Password-123!",
                "Example notes."
        );

        // Act

        // Save the same credential twice.
        context.repository.save(originalCredential);
        context.repository.save(originalCredential);

        // Retrieve the reconstructed credential through the repository.
        List<Credential> retrievedCredentials = context.repository.findAll();

        // Assert

        // Verify that only one credential was retrieved.
        assertEquals(1, retrievedCredentials.size());

        // Obtain the reconstructed credential.
        Credential retrievedCredential = retrievedCredentials.get(0);

        // Verify that the original UUID is preserved.
        assertEquals(
                originalCredential.getId(),
                retrievedCredential.getId()
        );

        // Verify that the service is preserved.
        assertEquals(
                originalCredential.getService(),
                retrievedCredential.getService()
        );

        // Verify that the username is preserved.
        assertEquals(
                originalCredential.getUsername(),
                retrievedCredential.getUsername()
        );

        // Verify that the password is preserved.
        assertEquals(
                originalCredential.getPassword(),
                retrievedCredential.getPassword()
        );

        // Verify that the notes are preserved.
        assertEquals(
                originalCredential.getNotes(),
                retrievedCredential.getNotes()
        );

        // Verify that the creation timestamp is preserved.
        assertEquals(
                originalCredential.getCreatedAt(),
                retrievedCredential.getCreatedAt()
        );
    }



    /**
     * Verifies that retrieving credentials does not modify their encrypted
     * representations stored in the vault.
     *
     * <p>The repository must treat persisted encrypted records as immutable
     * input during retrieval. Decryption and reconstruction must operate
     * without changing the original encrypted byte arrays.</p>
     *
     * <p>The test saves a credential, captures its encrypted representation,
     * retrieves the credential, and then compares the persisted encrypted
     * data with the original snapshot.</p>
     *
     * @throws IOException if an unexpected file operation fails
     * @throws java.security.GeneralSecurityException if an unexpected
     *         cryptographic operation fails
     */
    @Test
    void shouldNotModifyStoredEncryptedDataWhenRetrievingCredentials()
            throws IOException, java.security.GeneralSecurityException {

        // Arrange

        // Create a repository backed by a temporary encrypted vault.
        RepositoryTestContext context = createRepository();

        // Create a credential containing fictitious test information.
        Credential credential = new Credential(
                "Example Service",
                "test-user",
                "Example-Test-Password-123!",
                "Example notes."
        );

        // Save the credential to the encrypted vault.
        context.repository.save(credential);

        // Load the vault and capture a defensive copy of its encrypted data.
        byte[] originalEncryptedData =
                context.vaultFileStorage.load()
                        .credentials()
                        .get(0)
                        .encryptedData();

        // Act

        // Retrieve the credential through the repository.
        List<Credential> retrievedCredentials = context.repository.findAll();

        // Load the vault again after retrieval.
        VaultFile vaultAfterRetrieval = context.vaultFileStorage.load();

        // Assert

        // Verify that the credential was successfully retrieved.
        assertEquals(1, retrievedCredentials.size());

        // Verify that retrieval did not modify the stored encrypted bytes.
        assertArrayEquals(
                originalEncryptedData,
                vaultAfterRetrieval.credentials().get(0).encryptedData()
        );
    }



    /**
     * Verifies that retrieving credentials does not modify the vault's
     * cryptographic salt.
     *
     * <p>The salt is essential for deriving the same master key when the
     * vault is unlocked in a future session. Therefore, read operations
     * must never replace or modify the persisted salt.</p>
     *
     * <p>The test captures the original salt, retrieves the stored
     * credentials, and compares the salt with the value persisted
     * after retrieval.</p>
     *
     * @throws IOException if an unexpected file operation fails
     * @throws java.security.GeneralSecurityException if an unexpected
     *         cryptographic operation fails
     */
    @Test
    void shouldPreserveVaultSaltAfterRetrievingCredentials()
            throws IOException, java.security.GeneralSecurityException {

        // Arrange

        // Create a repository backed by a temporary encrypted vault.
        RepositoryTestContext context = createRepository();

        // Create and save a fictitious credential.
        Credential credential = new Credential(
                "Example Service",
                "test-user",
                "Example-Test-Password-123!",
                "Example notes."
        );

        context.repository.save(credential);

        // Capture the original salt before retrieving the credential.
        byte[] originalSalt = context.vaultFileStorage.load().salt();

        // Act

        // Retrieve all credentials from the encrypted vault.
        List<Credential> retrievedCredentials = context.repository.findAll();

        // Load the vault again to inspect its persisted salt.
        VaultFile vaultAfterRetrieval = context.vaultFileStorage.load();

        // Assert

        // Verify that the credential was successfully retrieved.
        assertEquals(1, retrievedCredentials.size());

        // Verify that the cryptographic salt remains unchanged.
        assertArrayEquals(originalSalt, vaultAfterRetrieval.salt());
    }


    /**
     * Verifies that credentials remain accessible after locking and
     * subsequently unlocking the vault.
     *
     * <p>The test simulates a new session by locking the current vault
     * session and unlocking it again with the same test password and
     * persisted salt.</p>
     *
     * <p>The credential must remain available because locking a session
     * must not delete or modify the encrypted data stored in the vault.</p>
     *
     * @throws IOException if an unexpected file operation fails
     * @throws java.security.GeneralSecurityException if key derivation
     *         or another cryptographic operation fails
     */
    @Test
    void shouldRetrieveCredentialsAfterLockingAndUnlockingVault()
            throws IOException, java.security.GeneralSecurityException {

        // Arrange

        // Create a repository backed by a temporary encrypted vault.
        RepositoryTestContext context = createRepository();

        // Create a credential containing fictitious test information.
        Credential originalCredential = new Credential(
                "Example Service",
                "test-user",
                "Example-Test-Password-123!",
                "Example notes."
        );

        // Save the credential while the vault session is unlocked.
        context.repository.save(originalCredential);

        // Load the persisted salt.
        // The same salt must be used when deriving the master key again.
        byte[] persistedSalt = context.vaultFileStorage.load().salt();

        // Act

        // Lock the current vault session.
        context.vaultSession.lock();

        // Verify that the session is now locked.
        assertFalse(context.vaultSession.isUnlocked());

        // Unlock the vault again using fictitious test password data
        // and the original persisted salt.
        // The test context uses FakeMasterKeyDeriver, which returns
        // the same deterministic test key for this operation.
        context.vaultSession.unlock(
                "Example-Test-Master-Password".toCharArray(),
                persistedSalt
        );

        // Retrieve the credential after unlocking the session.
        List<Credential> retrievedCredentials = context.repository.findAll();

        // Assert

        // Verify that the session is unlocked.
        assertTrue(context.vaultSession.isUnlocked());

        // Verify that exactly one credential was retrieved.
        assertEquals(1, retrievedCredentials.size());

        // Obtain the reconstructed credential.
        Credential retrievedCredential = retrievedCredentials.get(0);

        // Verify that the original credential identity is preserved.
        assertEquals(originalCredential.getId(), retrievedCredential.getId());

        // Verify that all original credential fields are preserved.
        assertEquals(originalCredential.getService(), retrievedCredential.getService());
        assertEquals(originalCredential.getUsername(), retrievedCredential.getUsername());
        assertEquals(originalCredential.getPassword(), retrievedCredential.getPassword());
        assertEquals(originalCredential.getNotes(), retrievedCredential.getNotes());
        assertEquals(originalCredential.getCreatedAt(), retrievedCredential.getCreatedAt());
    }


    /**
     * Verifies that retrieving credentials is rejected after the vault
     * session has been locked.
     *
     * <p>Credential data must only be accessible while the vault session
     * is unlocked. Locking the session must prevent subsequent retrieval
     * operations, even when encrypted credential data remains stored
     * in the vault file.</p>
     *
     * <p>The test saves a credential, locks the session, and verifies
     * that attempting to retrieve credentials throws an
     * IllegalStateException.</p>
     */
    @Test
    void shouldNotAllowRetrievingCredentialsAfterLockingVault()
            throws IOException{

        // Arrange

        // Create a repository backed by a temporary encrypted vault.
        RepositoryTestContext context = createRepository();

        // Create a credential containing fictitious test information.
        Credential credential = new Credential(
                "Example Service",
                "test-user",
                "Example-Test-Password-123!",
                "Example notes."
        );

        // Save the credential while the vault is unlocked.
        context.repository.save(credential);

        // Lock the vault session.
        context.vaultSession.lock();

        // Act and Assert

        // Verify that retrieving credentials is rejected while the vault
        // session is locked.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> context.repository.findAll()
        );

        // Verify that the exception contains the expected message.
        assertEquals("Vault is locked.", exception.getMessage());

        // Verify that the session remains locked after the rejected operation.
        assertFalse(context.vaultSession.isUnlocked());
    }

    /**
     * Verifies that decrypted plaintext bytes are cleared after credentials
     * have been successfully retrieved from the vault.
     *
     * <p>This test uses a custom CredentialEncryptor that captures the byte
     * array returned by the real decryption operation. After findAll()
     * completes, the captured array must contain only zero-valued bytes.
     *
     * <p>Capturing the original array reference allows the test to verify
     * that the repository overwrites the actual decrypted buffer rather
     * than simply replacing its local reference.
     *
     * @throws IOException if the test vault cannot be initialized
     */
    @Test
    void shouldClearDecryptedBytesAfterRetrievingCredentials() throws IOException {

        // Arrange

        // Create a fully initialized repository test context.
        RepositoryTestContext context = createRepository();

        // Create and save a fictional credential using the real encryptor.
        Credential credential = new Credential(
                "Example Service",
                "test-user",
                "FictionalPassword123!",
                "Fictional test credential"
        );

        context.repository.save(credential);

        // Create a reference that will hold the actual decrypted byte array.
        // AtomicReference allows the anonymous class to update the captured value.
        java.util.concurrent.atomic.AtomicReference<byte[]> decryptedBytesReference =
                new java.util.concurrent.atomic.AtomicReference<>();

        // Create an encryptor that performs real decryption while capturing
        // the plaintext byte array returned by the superclass implementation.
        CredentialEncryptor observingEncryptor = new CredentialEncryptor() {

            @Override
            public byte[] decrypt(
                    byte[] encryptedData,
                    javax.crypto.SecretKey masterKey
            ) throws java.security.GeneralSecurityException {

                // Perform the actual AES-GCM decryption.
                byte[] decryptedBytes = super.decrypt(encryptedData, masterKey);

                // Preserve a reference to the original plaintext array.
                decryptedBytesReference.set(decryptedBytes);

                // Return the same array to the repository.
                return decryptedBytes;
            }
        };

        // Create another repository using the observing encryptor.
        EncryptedCredentialRepository observingRepository =
                new EncryptedCredentialRepository(
                        context.vaultFileStorage,
                        context.vaultJsonMapper,
                        observingEncryptor,
                        context.vaultSession
                );

        // Act

        // Retrieve the credential, allowing the repository to decrypt
        // and subsequently clear the plaintext byte array.
        List<Credential> retrievedCredentials = observingRepository.findAll();

        // Assert

        // Verify that the credential was successfully retrieved.
        assertEquals(1, retrievedCredentials.size());

        // Verify that the decryption operation produced a byte array.
        byte[] capturedDecryptedBytes = decryptedBytesReference.get();

        assertNotNull(capturedDecryptedBytes);

        // Verify that every byte in the original decrypted array
        // was overwritten with zero by the repository's finally block.
        assertArrayEquals(
                new byte[capturedDecryptedBytes.length],
                capturedDecryptedBytes
        );
    }

    /**
     * Verifies that plaintext credential bytes are cleared after encryption.
     *
     * <p>This test uses a custom CredentialEncryptor that captures the actual
     * plaintext byte array received by the encryption operation.
     *
     * <p>After save() completes, the captured array must contain only zero-valued
     * bytes, demonstrating that the repository clears the temporary plaintext
     * buffer in its finally block.
     *
     * @throws IOException if the test vault cannot be initialized
     */
    @Test
    void shouldClearPlaintextBytesAfterSavingCredential() throws IOException {

        // Arrange

        // Create a fully initialized repository test context.
        RepositoryTestContext context = createRepository();

        // Create a reference that will hold the original plaintext byte array.
        java.util.concurrent.atomic.AtomicReference<byte[]> plaintextBytesReference =
                new java.util.concurrent.atomic.AtomicReference<>();

        // Create an encryptor that captures the plaintext array before
        // delegating the encryption operation to the real implementation.
        CredentialEncryptor observingEncryptor = new CredentialEncryptor() {

            @Override
            public byte[] encrypt(
                    byte[] plaintext,
                    javax.crypto.SecretKey masterKey
            ) throws java.security.GeneralSecurityException {

                // Preserve a reference to the original plaintext array.
                plaintextBytesReference.set(plaintext);

                // Perform the actual AES-GCM encryption.
                return super.encrypt(plaintext, masterKey);
            }
        };

        // Create a repository using the observing encryptor.
        EncryptedCredentialRepository observingRepository =
                new EncryptedCredentialRepository(
                        context.vaultFileStorage,
                        context.vaultJsonMapper,
                        observingEncryptor,
                        context.vaultSession
                );

        // Create a fictional credential for the test.
        Credential credential = new Credential(
                "Example Service",
                "test-user",
                "FictionalPassword123!",
                "Fictional test credential"
        );

        // Act

        // Save the credential, allowing the repository to encrypt
        // the plaintext data and clear its temporary byte array.
        observingRepository.save(credential);

        // Assert

        // Retrieve the original plaintext array captured by the encryptor.
        byte[] capturedPlaintextBytes = plaintextBytesReference.get();

        // Verify that the encryption operation received a byte array.
        assertNotNull(capturedPlaintextBytes);

        // Verify that every byte in the original array was overwritten.
        assertArrayEquals(
                new byte[capturedPlaintextBytes.length],
                capturedPlaintextBytes
        );

        // Verify that the encrypted credential was successfully persisted.
        assertEquals(1, context.vaultFileStorage.load().credentials().size());
    }

    /**
     * Verifies that saving a credential with an existing identifier
     * updates the previously stored entry instead of creating a duplicate.
     *
     * <p>The test creates two credentials with the same UUID but different
     * data. After saving both credentials, the repository must contain only
     * one entry, corresponding to the most recently saved credential.
     *
     * @throws IOException if the test vault cannot be initialized
     */
    @Test
    void shouldUpdateExistingCredentialWhenSavingSameId() throws IOException {

        // Arrange

        // Create a fully initialized repository test context.
        RepositoryTestContext context = createRepository();

        // Create the original credential.
        Credential originalCredential = new Credential(
                "Example Service",
                "original-user",
                "OriginalFictionalPassword123!",
                "Original notes"
        );

        // Create another credential with the same UUID but different data.
        Credential updatedCredential = new Credential(
                originalCredential.getId(),
                "Updated Service",
                "updated-user",
                "UpdatedFictionalPassword123!",
                "Updated notes",
                originalCredential.getCreatedAt()
        );

        // Save the original credential.
        context.repository.save(originalCredential);

        // Act

        // Save the updated credential using the same identifier.
        context.repository.save(updatedCredential);

        // Retrieve all stored credentials.
        List<Credential> retrievedCredentials = context.repository.findAll();

        // Assert

        // Verify that only one entry exists for the shared identifier.
        assertEquals(1, retrievedCredentials.size());

        // Verify that the stored entry contains the updated information.
        Credential actualCredential = retrievedCredentials.get(0);

        assertEquals(updatedCredential.getId(), actualCredential.getId());
        assertEquals(updatedCredential.getService(), actualCredential.getService());
        assertEquals(updatedCredential.getUsername(), actualCredential.getUsername());
        assertEquals(updatedCredential.getPassword(), actualCredential.getPassword());
        assertEquals(updatedCredential.getNotes(), actualCredential.getNotes());
        assertEquals(updatedCredential.getCreatedAt(), actualCredential.getCreatedAt());
    }


    /**
     * Verifies that updating an existing credential preserves its original
     * position in the vault.
     *
     * <p>This test ensures that replacing a credential with another credential
     * that has the same UUID does not move the entry to the end of the list.
     * Preserving insertion order makes retrieval behavior predictable.</p>
     */
    @Test
    void shouldPreserveInsertionOrderWhenUpdatingExistingCredential() throws IOException {
        // Arrange
        RepositoryTestContext context = createRepository();

        Credential firstCredential = new Credential(
                "First Service",
                "first-user",
                "FirstFictionalPassword123!",
                "First notes"
        );

        Credential secondCredential = new Credential(
                "Second Service",
                "second-user",
                "SecondFictionalPassword123!",
                "Second notes"
        );

        context.repository.save(firstCredential);
        context.repository.save(secondCredential);

        Credential updatedFirstCredential = new Credential(
                firstCredential.getId(),
                "Updated First Service",
                "updated-first-user",
                "UpdatedFictionalPassword123!",
                "Updated notes",
                firstCredential.getCreatedAt()
        );

        // Act
        context.repository.save(updatedFirstCredential);
        List<Credential> retrievedCredentials = context.repository.findAll();

        // Assert
        org.junit.jupiter.api.Assertions.assertEquals(2, retrievedCredentials.size());
        org.junit.jupiter.api.Assertions.assertEquals(
                "Updated First Service",
                retrievedCredentials.get(0).getService()
        );
        org.junit.jupiter.api.Assertions.assertEquals(
                "Second Service",
                retrievedCredentials.get(1).getService()
        );
    }


    /**
     * Verifies that saving a credential with a new UUID appends it to the end
     * of the existing vault entries.
     *
     * <p>This test ensures that the update behavior does not accidentally
     * replace an unrelated credential and that insertion order is preserved
     * when a genuinely new credential is saved.</p>
     */
    @Test
    void shouldAppendNewCredentialAfterExistingCredentials() throws IOException {
        // Arrange
        RepositoryTestContext context = createRepository();

        Credential firstCredential = new Credential(
                "First Service",
                "first-user",
                "FirstFictionalPassword123!",
                "First notes"
        );

        Credential secondCredential = new Credential(
                "Second Service",
                "second-user",
                "SecondFictionalPassword123!",
                "Second notes"
        );

        Credential thirdCredential = new Credential(
                "Third Service",
                "third-user",
                "ThirdFictionalPassword123!",
                "Third notes"
        );

        context.repository.save(firstCredential);
        context.repository.save(secondCredential);

        // Act
        context.repository.save(thirdCredential);
        List<Credential> retrievedCredentials = context.repository.findAll();

        // Assert
        org.junit.jupiter.api.Assertions.assertEquals(3, retrievedCredentials.size());
        org.junit.jupiter.api.Assertions.assertEquals(
                "First Service",
                retrievedCredentials.get(0).getService()
        );
        org.junit.jupiter.api.Assertions.assertEquals(
                "Second Service",
                retrievedCredentials.get(1).getService()
        );
        org.junit.jupiter.api.Assertions.assertEquals(
                "Third Service",
                retrievedCredentials.get(2).getService()
        );
    }


    /**
     * Verifies that saving a credential removes historical duplicate entries
     * with the same UUID from the vault.
     *
     * <p>This test simulates a vault containing multiple encrypted entries
     * with the same identifier. Such duplicates could exist in vault files
     * created by an older implementation that appended credentials instead
     * of replacing existing entries.</p>
     *
     * <p>The test also verifies that removing duplicates does not change
     * the relative insertion order of the remaining credentials.</p>
     *
     * <p>Arrange: Create three credentials, save them, and manually insert
     * a duplicate encrypted entry into the vault file.</p>
     *
     * <p>Act: Save an updated version of the credential that has duplicates.</p>
     *
     * <p>Assert: Verify that only one entry with the duplicated UUID remains,
     * that the total number of entries is correct, and that the original
     * insertion order is preserved.</p>
     *
     * @throws IOException if reading or writing the test vault fails
     */
    @Test
    void shouldRemoveHistoricalDuplicateEntriesWhenSavingCredential() throws IOException {

        // Arrange

        // Create a repository and its associated test dependencies.
        RepositoryTestContext context = createRepository();

        // Create three credentials with different identifiers.
        Credential firstCredential = new Credential(
                "First Service",
                "first-user",
                "first-password",
                "First notes"
        );

        Credential middleCredential = new Credential(
                "Middle Service",
                "middle-user",
                "middle-password",
                "Middle notes"
        );

        Credential lastCredential = new Credential(
                "Last Service",
                "last-user",
                "last-password",
                "Last notes"
        );

        // Save the three credentials in their original insertion order.
        context.repository.save(firstCredential);
        context.repository.save(middleCredential);
        context.repository.save(lastCredential);

        // Load the vault after the three credentials have been saved.
        VaultFile originalVault = context.vaultFileStorage.load();

        // Retrieve the encrypted entry belonging to the first credential.
        EncryptedCredentialData firstEntry = originalVault.credentials().get(0);

        // Create a mutable copy of the existing encrypted entries.
        java.util.List<EncryptedCredentialData> historicalEntries =
                new java.util.ArrayList<>(originalVault.credentials());

        // Insert a duplicate entry with the same UUID and encrypted data.
        // This simulates a duplicate left behind by an older implementation.
        historicalEntries.add(
                2,
                new EncryptedCredentialData(
                        firstEntry.id(),
                        firstEntry.encryptedData()
                )
        );

        // Persist the simulated vault containing the historical duplicate.
        VaultFile vaultWithDuplicates = new VaultFile(
                originalVault.formatVersion(),
                originalVault.salt(),
                historicalEntries
        );

        context.vaultFileStorage.save(vaultWithDuplicates);

        // Create an updated version of the first credential.
        // Its UUID and creation timestamp remain unchanged.
        Credential updatedCredential = new Credential(
                firstCredential.getId(),
                "Updated Service",
                "updated-user",
                "updated-password",
                "Updated notes",
                firstCredential.getCreatedAt()
        );

        // Act

        // Save the updated credential.
        // The repository should replace the first matching entry
        // and remove any additional entries with the same UUID.
        context.repository.save(updatedCredential);

        // Load the resulting vault from storage.
        VaultFile updatedVault = context.vaultFileStorage.load();

        // Assert

        // Verify that the duplicate entry has been removed.
        assertEquals(3, updatedVault.credentials().size());

        // Verify that the first credential retains its original position.
        assertEquals(
                firstCredential.getId(),
                updatedVault.credentials().get(0).id()
        );

        // Verify that the middle credential remains in its original position.
        assertEquals(
                middleCredential.getId(),
                updatedVault.credentials().get(1).id()
        );

        // Verify that the last credential remains in its original position.
        assertEquals(
                lastCredential.getId(),
                updatedVault.credentials().get(2).id()
        );

        // Count the entries that have the first credential's UUID.
        long matchingEntries = updatedVault.credentials()
                .stream()
                .filter(entry -> entry.id().equals(firstCredential.getId()))
                .count();

        // Verify that exactly one entry with that UUID remains.
        assertEquals(1L, matchingEntries);

        // Verify that the updated credential can still be decrypted
        // and reconstructed correctly.
        java.util.List<Credential> retrievedCredentials = context.repository.findAll();

        assertEquals(3, retrievedCredentials.size());
        assertEquals("Updated Service", retrievedCredentials.get(0).getService());
    }

    /**
     * Verifies that the repository propagates file-system errors
     * when saving an updated vault fails.
     *
     * <p>The test uses an anonymous VaultFileStorage subclass to simulate
     * an IOException during the save operation. This allows the repository's
     * error-handling behavior to be tested without relying on actual
     * file-system failures.</p>
     *
     * <p>Arrange: Create a repository using a storage implementation
     * whose save() method always throws IOException.</p>
     *
     * <p>Act: Attempt to save a credential.</p>
     *
     * <p>Assert: Verify that the repository throws UncheckedIOException
     * and preserves the original IOException as its cause.</p>
     */
    @Test
    void shouldThrowUncheckedIOExceptionWhenSavingVaultFails() throws IOException {

        // Arrange

        // Create the regular test context.
        RepositoryTestContext context = createRepository();

        // Create a simulated storage component that fails when saving.
        VaultFileStorage failingStorage = new VaultFileStorage(
                temporaryDirectory.resolve("test-vault.json"),
                context.vaultJsonMapper
        ) {
            @Override
            public void save(VaultFile vaultFile) throws IOException {

                // Simulate a file-system failure.
                throw new IOException("Simulated vault write failure.");
            }
        };

        // Create a repository using the simulated failing storage.
        EncryptedCredentialRepository failingRepository =
                new EncryptedCredentialRepository(
                        failingStorage,
                        context.vaultJsonMapper,
                        new CredentialEncryptor(),
                        context.vaultSession
                );

        // Create a test credential with fictional data.
        Credential credential = new Credential(
                "Test Service",
                "test-user",
                "test-password",
                "Test notes"
        );

        // Act and Assert

        // Verify that the repository converts the IOException
        // into an UncheckedIOException.
        java.io.UncheckedIOException exception = assertThrows(
                java.io.UncheckedIOException.class,
                () -> failingRepository.save(credential)
        );

        // Verify that the original IOException is preserved as the cause.
        assertInstanceOf(IOException.class, exception.getCause());

        // Verify the original error message.
        assertEquals(
                "Failed to save the updated vault.",
                exception.getMessage()
        );
    }


    /**
     * Verifies that an unsuccessful vault save does not modify
     * the previously persisted vault data.
     *
     * <p>The test simulates a storage failure by overriding the save()
     * method of VaultFileStorage. Its load() method remains unchanged,
     * allowing the repository to read the original vault successfully.</p>
     *
     * <p>Arrange: Create a repository, save an initial credential,
     * and record the original vault contents.</p>
     *
     * <p>Act: Attempt to save another credential using a storage
     * implementation that throws IOException during save().</p>
     *
     * <p>Assert: Verify that the original vault contents remain unchanged
     * and that the newly attempted credential was not persisted.</p>
     *
     * @throws IOException if reading the original or resulting vault fails
     */
    @Test
    void shouldPreserveOriginalVaultWhenSavingUpdatedVaultFails() throws IOException {

        // Arrange

        // Create a repository and its associated test dependencies.
        RepositoryTestContext context = createRepository();

        // Create and save an initial credential.
        Credential originalCredential = new Credential(
                "Original Service",
                "original-user",
                "original-password",
                "Original notes"
        );

        context.repository.save(originalCredential);

        // Load the vault and keep a copy of its original encrypted data.
        VaultFile originalVault = context.vaultFileStorage.load();

        byte[] originalEncryptedData =
                originalVault.credentials().get(0).encryptedData();

        // Create a storage implementation that allows loading
        // but deliberately fails whenever save() is called.
        VaultFileStorage failingStorage = new VaultFileStorage(
                temporaryDirectory.resolve("test-vault.json"),
                context.vaultJsonMapper
        ) {
            @Override
            public void save(VaultFile vaultFile) throws IOException {

                // Simulate a file-system failure during persistence.
                throw new IOException("Simulated vault write failure.");
            }
        };

        // Create a repository that uses the failing storage component.
        EncryptedCredentialRepository failingRepository =
                new EncryptedCredentialRepository(
                        failingStorage,
                        context.vaultJsonMapper,
                        new CredentialEncryptor(),
                        context.vaultSession
                );

        // Create another credential that will not be persisted.
        Credential newCredential = new Credential(
                "New Service",
                "new-user",
                "new-password",
                "New notes"
        );

        // Act

        // Verify that saving the new credential fails.
        assertThrows(
                java.io.UncheckedIOException.class,
                () -> failingRepository.save(newCredential)
        );

        // Load the vault using the original storage component.
        // This reads the actual file that existed before the failed save.
        VaultFile resultingVault = context.vaultFileStorage.load();

        // Assert

        // Verify that the number of stored credentials has not changed.
        assertEquals(1, resultingVault.credentials().size());

        // Verify that the original credential identifier remains unchanged.
        assertEquals(
                originalCredential.getId(),
                resultingVault.credentials().get(0).id()
        );

        // Verify that the original encrypted data remains unchanged.
        assertArrayEquals(
                originalEncryptedData,
                resultingVault.credentials().get(0).encryptedData()
        );

        // Verify that the new credential was not persisted.
        assertFalse(
                resultingVault.credentials()
                        .stream()
                        .anyMatch(entry -> entry.id().equals(newCredential.getId()))
        );
    }




}
