package com.passwordmanager.application.service;

import com.passwordmanager.application.port.MasterPasswordValidation;
import com.passwordmanager.application.port.PasswordVerifierGenerator;
import com.passwordmanager.application.port.SaltGenerator;
import com.passwordmanager.application.port.VaultMetadataStorage;
import com.passwordmanager.application.port.VaultStorage;
import com.passwordmanager.domain.model.VaultMetadata;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

import com.passwordmanager.application.port.MasterKeyDerivation;
import com.passwordmanager.application.port.PasswordVerification;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

/**
 * Unit tests for {@link VaultService}.
 *
 * <p>These tests verify the application-level coordination of vault
 * lifecycle operations, including dependency validation and vault creation.</p>
 *
 * <p>Fake implementations of application ports are used to isolate the
 * service from infrastructure details and external dependencies.</p>
 */
class VaultServiceTest {

    /**
     * Fake implementation of the vault storage application port.
     */
    private FakeVaultStorage fakeVaultStorage;

    /**
     * Fake implementation of the salt generation application port.
     */
    private FakeSaltGenerator fakeSaltGenerator;

    /**
     * Fake implementation of the vault metadata storage application port.
     *
     * <p>Allows tests to simulate metadata persistence operations
     * without accessing the actual file system.</p>
     */
    private FakeVaultMetadataStorage fakeVaultMetadataStorage;

    /**
     * Fake implementation of the password verifier generation application port.
     *
     * <p>Provides predictable verifier data so tests can isolate
     * the application service from cryptographic implementations.</p>
     */
    private FakePasswordVerifierGenerator fakePasswordVerifierGenerator;

    // Fake master key derivation component used by unlock tests.
    private FakeMasterKeyDerivation fakeMasterKeyDerivation;

    // Fake password verification component used by unlock tests.
    private FakePasswordVerification fakePasswordVerification;

    /**
     * Fake master password validation component used by vault creation tests.
     */
    private FakeMasterPasswordValidation fakeMasterPasswordValidation;


    /**
     * Service under test.
     */
    private VaultService vaultService;


    /**
     * Initializes the fake dependencies and the VaultService instance
     * before each test.
     *
     * <p>All dependencies are replaced with fake implementations so
     * tests can verify the service behavior without accessing the file
     * system or performing real cryptographic operations.</p>
     */
    @BeforeEach
    void setUp() {

        // Initialize the fake vault storage.
        fakeVaultStorage = new FakeVaultStorage();

        // Initialize the fake salt generator.
        fakeSaltGenerator = new FakeSaltGenerator();

        // Initialize the fake metadata storage.
        fakeVaultMetadataStorage = new FakeVaultMetadataStorage();

        // Initialize the fake password verifier generator.
        fakePasswordVerifierGenerator = new FakePasswordVerifierGenerator();

        // Initialize the fake master key derivation component.
        fakeMasterKeyDerivation = new FakeMasterKeyDerivation();

        // Initialize the fake password verification component.
        fakePasswordVerification = new FakePasswordVerification();

        // Initialize the fake master password validation component.
        fakeMasterPasswordValidation = new FakeMasterPasswordValidation();

        // Create the service with all seven application dependencies.
        vaultService = new VaultService(
                fakeVaultStorage,
                fakeSaltGenerator,
                fakeVaultMetadataStorage,
                fakePasswordVerifierGenerator,
                fakeMasterKeyDerivation,
                fakePasswordVerification,
                fakeMasterPasswordValidation
        );
    }

    /**
     * Fake storage implementation used to observe storage operations.
     */
    private static class FakeVaultStorage implements VaultStorage {

        private IOException creationException;

        private boolean created;

        private boolean vaultExists;

        private byte[] savedSalt;

        private byte[] receivedSalt;

        private int existsCallCount;

        private int createEmptyVaultCallCount;

        // Stores an optional exception to simulate a vault deletion failure.
        private IOException deletionException;

        // Counts how many times vault deletion is requested.
        private int deleteCallCount;

        @Override
        public boolean exists() {

            existsCallCount++;

            return vaultExists;
        }

        @Override
        public void createEmptyVault(byte[] salt) throws IOException {

            createEmptyVaultCallCount++;

            // Retain the original reference to inspect temporary-array clearing.
            receivedSalt = salt;

            if (creationException != null) {
                throw creationException;
            }

            created = true;

            // Preserve a copy of the original salt for test assertions.
            savedSalt = salt.clone();
        }

        /**
         * Simulates deleting the vault from persistent storage.
         *
         * <p>The method records each deletion request and can simulate
         * an I/O failure when a deletion exception has been configured.</p>
         *
         * <p>The vault state is modified only after the deletion
         * operation completes successfully.</p>
         *
         * @throws IOException if a simulated deletion error occurs
         */
        @Override
        public void delete() throws IOException {

            // Record the deletion request.
            deleteCallCount++;

            // Simulate a deletion failure when an exception is configured.
            if (deletionException != null) {
                throw deletionException;
            }

            // Mark the vault as deleted.
            vaultExists = false;
            created = false;
            savedSalt = null;
        }
    }

    /**
     * Fake salt generator used to provide a predictable salt.
     */
    private static class FakeSaltGenerator implements SaltGenerator {

        /**
         * Optional salt used to simulate salts with an invalid length.
         */
        private byte[] customSalt;

        /**
         * Keeps a reference to the last salt array returned by this fake.
         */
        private byte[] lastReturnedSalt;

        /**
         * Predictable salt returned by this fake generator.
         */
        private final byte[] generatedSalt = new byte[16];

        /**
         * Counts how many times salt generation is requested.
         */
        private int generateSaltCallCount;

        /**
         * Optional salt returned by the fake generator.
         */
        private byte[] saltToReturn;

        /**
         * Indicates whether the fake should return a null salt.
         */
        private boolean returnNullSalt;

        /**
         * Generates and returns a salt according to the configuration.
         *
         * @return the configured salt or null when null-result simulation is enabled
         */
        @Override
        public byte[] generateSalt() {

            // Record the invocation.
            generateSaltCallCount++;

            // Simulate a null result when requested.
            if (returnNullSalt) {
                lastReturnedSalt = null;
                return null;
            }

            // Use the explicitly configured salt when available.
            if (saltToReturn != null) {
                lastReturnedSalt = saltToReturn.clone();
                return lastReturnedSalt;
            }

            // Otherwise, use the custom salt when configured.
            if (customSalt != null) {
                lastReturnedSalt = customSalt.clone();
                return lastReturnedSalt;
            }

            // Return a defensive copy of the default 16-byte salt.
            lastReturnedSalt = generatedSalt.clone();
            return lastReturnedSalt;
        }
    }

    /**
     * Fake implementation of the vault metadata storage application port.
     *
     * <p>This implementation keeps metadata in memory instead of writing
     * it to a persistent file. It allows tests to observe and control
     * metadata storage operations.</p>
     *
     * <p>It also supports simulated I/O failures during metadata saving
     * and deletion. This allows application service tests to verify
     * exception handling and rollback behavior.</p>
     */
    private static class FakeVaultMetadataStorage implements VaultMetadataStorage {

        /**
         * Metadata currently stored by this fake implementation.
         */
        private VaultMetadata metadata;

        private boolean throwIOExceptionOnSave;

        /**
         * Stores the metadata received by the fake storage.
         * This allows tests to inspect the metadata after it has been saved.
         */
        private VaultMetadata savedMetadata;

        /**
         * Forces the metadata existence check to return true,
         * even when no metadata value is stored.
         *
         * <p>This allows tests to simulate an inconsistent storage state
         * where metadata is reported as existing but cannot be loaded.</p>
         */
        private boolean forceMetadataExists;

        /**
         * Counts how many times the metadata existence check is performed.
         */
        private int existsCallCount;

        /**
         * Counts how many times metadata persistence is requested.
         */
        private int saveCallCount;

        /**
         * Counts how many times metadata retrieval is requested.
         */
        private int loadCallCount;

        /**
         * Counts how many times metadata deletion is requested.
         */
        private int deleteCallCount;

        /**
         * Optional exception thrown when metadata saving is requested.
         *
         * <p>When this field is not null, the fake simulates a persistence
         * failure instead of storing the supplied metadata.</p>
         */
        private IOException saveException;

        // Stores an optional exception to simulate metadata loading failures.
        private IOException loadException;

        /**
         * Optional exception thrown when metadata deletion is requested.
         *
         * <p>This field allows tests to simulate a rollback failure.</p>
         */
        private IOException deleteException;

        /**
         * Checks whether metadata is currently stored.
         *
         * @return true if metadata exists, false otherwise
         */
        @Override
        public boolean exists() {

            // Record the invocation so tests can verify
            // how often the service checks metadata existence.
            existsCallCount++;

            // Metadata exists whenever a value has been stored.
            return forceMetadataExists || metadata != null;
        }

        /**
         * Stores the supplied metadata in memory.
         *
         * <p>If a simulated persistence exception is configured,
         * the method throws it before modifying the stored metadata.</p>
         *
         * @param metadata the metadata to store
         * @throws IOException if a simulated persistence error occurs
         */
        @Override
        public void save(VaultMetadata metadata) throws IOException {

            // Record the invocation so tests can verify
            // how many times metadata persistence was requested.
            saveCallCount++;

            // Simulate a persistence failure when an exception is configured.
            if (saveException != null) {
                throw saveException;
            }

            // Support the boolean failure configuration used by tests.
            if (throwIOExceptionOnSave) {
                throw new IOException("Simulated metadata storage failure.");
            }

            // Store the metadata only when no failure has occurred.
            this.metadata = metadata;
            this.savedMetadata = metadata;
        }

        /**
         * Simulates loading vault metadata from storage.
         *
         * @return the stored vault metadata
         * @throws IOException if a loading failure has been configured
         */
        @Override
        public VaultMetadata load() throws IOException {

            // Record that metadata loading was requested.
            loadCallCount++;

            // Simulate an I/O failure when one has been configured.
            if (loadException != null) {
                throw loadException;
            }

            // Return the metadata currently stored by this fake.
            return metadata;
        }

        /**
         * Deletes the metadata stored by this fake implementation.
         *
         * <p>If a simulated deletion exception is configured,
         * the method throws it without modifying the stored metadata.</p>
         *
         * @throws IOException if a simulated deletion error occurs
         */
        @Override
        public void delete() throws IOException {

            // Record the invocation so tests can verify
            // whether metadata deletion was requested.
            deleteCallCount++;

            // Simulate a deletion failure when configured.
            if (deleteException != null) {
                throw deleteException;
            }

            // Remove the stored metadata.
            metadata = null;
        }
    }


    /**
     * Fake implementation of the password verifier generation application port.
     *
     * <p>This fake provides predictable verifier data without executing
     * any cryptographic operations. It allows application service tests
     * to remain independent of the actual password verification algorithm.</p>
     *
     * <p>It supports configurable verifier generation, including null results
     * and custom verifier lengths, so tests can simulate invalid generation
     * results and verify the application service validation behavior.</p>
     *
     * <p>All recorded values are intended exclusively for test observation.
     * This fake must never be used with real user passwords.</p>
     */
    private static class FakePasswordVerifierGenerator
            implements PasswordVerifierGenerator {

        /**
         * Counts how many times verifier generation is requested.
         */
        private int generateVerifierCallCount;

        /**
         * Stores the exact verifier array returned by the fake generator.
         * This reference allows tests to verify whether the service clears it.
         */
        private byte[] generatedVerifier;

        /**
         * Stores the password reference received by the fake generator.
         *
         * <p>This field is intended exclusively for test observation.
         * It must only contain fictional test data.</p>
         */
        private char[] receivedPassword;

        /**
         * Stores the original salt reference received by the fake generator.
         *
         * <p>Keeping the original reference allows tests to verify whether
         * the service clears the temporary salt array.</p>
         */
        private byte[] receivedSalt;

        /**
         * Determines whether verifier generation should return null.
         */
        private boolean returnNullVerifier;

        /**
         * Defines the length of the generated verifier.
         *
         * <p>The default value is 32 bytes, matching the expected
         * password verifier length.</p>
         */
        private int generatedVerifierLength = 32;

        /**
         * Generates a predictable verifier for testing purposes.
         *
         * <p>The method records the received arguments and increments
         * the invocation counter. It does not execute any cryptographic
         * operation.</p>
         *
         * <p>If {@code returnNullVerifier} is enabled, the method returns
         * null. Otherwise, it returns a byte array filled with the value
         * {@code 1}, using the configured length. Non-zero values allow
         * tests to verify whether the service actually clears the array.</p>
         *
         * @param password the master password supplied by the service
         * @param salt the salt associated with the vault
         * @return null when configured to simulate failure, or a predictable
         *         verifier with the configured length
         */
        @Override
        public byte[] generateVerifier(char[] password, byte[] salt) {

            // Record the invocation so tests can verify
            // whether verifier generation was requested.
            generateVerifierCallCount++;

            // Retain the received values for test observation.
            // Keep the original salt reference so tests can verify
            // whether the service clears the temporary array.
            receivedPassword = password;
            receivedSalt = salt;

            // Simulate a failed verifier generation when configured.
            if (returnNullVerifier) {
                return null;
            }

            // Create a predictable verifier using the configured length.
            // No real cryptographic operation is performed by this fake.
            generatedVerifier = new byte[generatedVerifierLength];

            // Fill the array with non-zero values so tests can detect
            // whether VaultService actually clears the temporary verifier.
            Arrays.fill(generatedVerifier, (byte) 1);

            return generatedVerifier;
        }
    }

    /**
     * Fake implementation of the master key derivation application port.
     *
     * <p>This fake replaces the real master key derivation component
     * during unit tests. Instead of performing an actual cryptographic
     * operation, it returns a predictable AES key.</p>
     *
     * <p>It also records how many times the derivation method is called
     * and captures the arguments received. This allows tests to verify
     * that key derivation happens only after successful password
     * verification.</p>
     */
    private static class FakeMasterKeyDerivation implements MasterKeyDerivation {

        // Stores how many times the deriveKey method has been called.
        private int deriveKeyCallCount;

        // Stores the password reference received by the fake.
        private char[] receivedPassword;

        // Stores a copy of the salt received by the fake.
        // A copy is necessary because VaultService clears its temporary
        // salt array after the unlock operation finishes.
        private byte[] receivedSalt;

        // Provides a predictable 256-bit AES key for unit tests.
        // This avoids performing real key derivation during testing.
        private final SecretKey generatedKey = new SecretKeySpec(
                new byte[32],
                "AES"
        );

        /**
         * Simulates master key derivation using a predictable test key.
         *
         * @param masterPassword the master password received by the method
         * @param salt the salt used for key derivation
         * @return the predefined AES key used by this fake
         */
        @Override
        public SecretKey deriveKey(char[] masterPassword, byte[] salt) {

            // Record that the derivation method was invoked.
            deriveKeyCallCount++;

            // Keep the original password reference for identity assertions.
            receivedPassword = masterPassword;

            // Store a defensive copy because the original temporary array
            // may be cleared by VaultService after this method returns.
            receivedSalt = salt.clone();

            // Return the predefined key instead of performing PBKDF2.
            return generatedKey;
        }
    }

    /**
     * Fake implementation of the password verification application port.
     *
     * <p>This fake simulates password verification without performing
     * any real cryptographic operations. Tests can configure whether
     * the supplied password should be considered correct or incorrect.</p>
     *
     * <p>It also records the number of invocations and captures copies
     * of the verification arguments. This makes it possible to verify
     * that VaultService uses the expected metadata and performs password
     * verification before deriving the master key.</p>
     *
     * <p>Additionally, it supports simulated runtime exceptions during
     * password verification. This allows tests to verify how
     * VaultService handles unexpected authentication failures.</p>
     *
     * <p>References to the original salt and verifier arrays are also
     * retained so tests can inspect whether VaultService clears its
     * temporary cryptographic data after verification.</p>
     */
    private static class FakePasswordVerification implements PasswordVerification {

        // Stores how many times the verifyPassword method has been called.
        private int verifyPasswordCallCount;

        // Controls the simulated verification result.
        // The default value represents a successful password verification.
        private boolean passwordMatches = true;

        /**
         * Optional exception thrown during password verification.
         *
         * <p>This allows tests to simulate unexpected failures
         * in the password verification component.</p>
         */
        private RuntimeException verificationException;

        // Stores the password reference received by the fake.
        private char[] receivedPassword;

        // Stores a copy of the salt received during password verification.
        private byte[] receivedSalt;

        // Stores a copy of the expected verifier received by the fake.
        private byte[] receivedExpectedVerifier;

        // Keeps a reference to the original salt array received by the fake.
        // This allows tests to inspect whether VaultService clears it.
        private byte[] receivedSaltReference;

        // Keeps a reference to the original expected verifier array.
        // This allows tests to inspect whether VaultService clears it.
        private byte[] receivedExpectedVerifierReference;

        /**
         * Simulates password verification using the configured test result.
         *
         * <p>The method records the received arguments before checking
         * whether an exception has been configured. This ensures that
         * tests can inspect the original arrays even when verification
         * fails unexpectedly.</p>
         *
         * @param password the password to verify
         * @param salt the salt associated with the stored verifier
         * @param expectedVerifier the verifier stored in vault metadata
         * @return the configured verification result
         * @throws RuntimeException if a simulated verification failure occurs
         */
        @Override
        public boolean verifyPassword(
                char[] password,
                byte[] salt,
                byte[] expectedVerifier
        ) {

            // Record that password verification was requested.
            verifyPasswordCallCount++;

            // Keep the original password reference for identity assertions.
            receivedPassword = password;

            // Keep references to the original arrays so tests can inspect
            // whether VaultService clears them after verification.
            receivedSaltReference = salt;
            receivedExpectedVerifierReference = expectedVerifier;

            // Capture copies of the arrays because VaultService clears
            // its temporary verification data after the operation.
            receivedSalt = salt.clone();
            receivedExpectedVerifier = expectedVerifier.clone();

            // Simulate an unexpected verification failure when configured.
            if (verificationException != null) {
                throw verificationException;
            }

            // Return the result configured by the test.
            return passwordMatches;
        }
    }

    /**
     * Fake implementation of the master password validation application port.
     *
     * <p>This fake allows tests to verify that VaultService validates
     * master passwords before creating password-protected vaults.</p>
     *
     * <p>It records the number of validation requests and the password
     * reference received. It can also simulate validation failures and
     * reject invalid password inputs.</p>
     */
    private static class FakeMasterPasswordValidation
            implements MasterPasswordValidation {

        /**
         * Counts how many times password validation is requested.
         */
        private int validateCallCount;

        /**
         * Stores the password reference received by the validator.
         */
        private char[] receivedPassword;

        /**
         * Optional exception used to simulate validation failures.
         */
        private RuntimeException validationException;

        /**
         * Validates a password using the configured fake behavior.
         *
         * @param password the master password to validate
         * @throws RuntimeException if a simulated validation failure occurs
         * @throws IllegalArgumentException if the password is null, empty,
         *                                  or contains only whitespace
         */
        @Override
        public void validate(char[] password) {

            // Record the validation request.
            validateCallCount++;

            // Retain the original reference for test assertions.
            receivedPassword = password;

            // Simulate a validation failure when configured.
            if (validationException != null) {
                throw validationException;
            }

            // Reject null passwords.
            if (password == null) {
                throw new IllegalArgumentException(
                        "Master password cannot be null."
                );
            }

            // Reject empty passwords.
            if (password.length == 0) {
                throw new IllegalArgumentException(
                        "Master password cannot be empty."
                );
            }

            // Check whether the password contains at least one
            // character that is not whitespace.
            boolean containsNonWhitespaceCharacter = false;

            for (char character : password) {
                if (!Character.isWhitespace(character)) {
                    containsNonWhitespaceCharacter = true;
                    break;
                }
            }

            // Reject passwords containing only whitespace.
            if (!containsNonWhitespaceCharacter) {
                throw new IllegalArgumentException(
                        "Master password cannot contain only whitespace."
                );
            }
        }
    }

    /**
     * Verifies that the VaultService constructor rejects a null VaultStorage
     * dependency.
     *
     * <p>The vault storage port is mandatory because the service needs it
     * to check whether a vault exists and to persist newly created vaults.
     * Allowing this dependency to be null would leave the service in an
     * invalid state and could cause unexpected failures later.</p>
     *
     * <p>This test follows the Arrange-Act-Assert pattern:</p>
     * <ul>
     *     <li>Arrange: Prepare a valid salt generator.</li>
     *     <li>Act: Attempt to create the service with a null storage dependency.</li>
     *     <li>Assert: Verify that the constructor throws a NullPointerException
     *     with the expected message.</li>
     * </ul>
     */
    @Test
    void shouldRejectNullVaultStorageDependency() {

        // Arrange: Create a valid salt generator.
        // The test focuses exclusively on the storage dependency,
        // so the salt generator must be valid.
        SaltGenerator saltGenerator = new FakeSaltGenerator();

        // Act and Assert: Verify that the constructor rejects null storage.
        // assertThrows returns the exception so its message can also be checked.
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new VaultService(
                        null,
                        saltGenerator,
                        new FakeVaultMetadataStorage(),
                        new FakePasswordVerifierGenerator()
                )
        );

        // Assert: Verify that the exception explains which dependency is missing.
        assertEquals(
                "VaultStorage must not be null.",
                exception.getMessage()
        );
    }


    /**
     * Verifies that the VaultService constructor rejects a null SaltGenerator
     * dependency.
     *
     * <p>The salt generator is mandatory because creating a new vault requires
     * a cryptographically secure salt. Without this dependency, the service
     * cannot safely initialize a vault.</p>
     *
     * <p>This test follows the Arrange-Act-Assert pattern:</p>
     * <ul>
     *     <li>Arrange: Prepare a valid vault storage dependency.</li>
     *     <li>Act: Attempt to create the service with a null salt generator.</li>
     *     <li>Assert: Verify that the constructor throws a NullPointerException
     *     with the expected message.</li>
     * </ul>
     */
    @Test
    void shouldRejectNullSaltGeneratorDependency() {

        // Arrange: Create a valid vault storage dependency.
        // The test focuses exclusively on the salt generator,
        // so the storage dependency must be valid.
        VaultStorage vaultStorage = new FakeVaultStorage();

        // Act and Assert: Verify that the constructor rejects a null salt generator.
        // assertThrows captures the expected exception for further verification.
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> new VaultService(
                        vaultStorage,
                        null,
                        new FakeVaultMetadataStorage(),
                        new FakePasswordVerifierGenerator()
                )
        );

        // Assert: Verify that the exception identifies the missing dependency.
        assertEquals(
                "SaltGenerator must not be null.",
                exception.getMessage()
        );
    }

    /**
     * Verifies that a new empty vault is created when no vault currently exists.
     *
     * <p>The test ensures that the service checks for an existing vault,
     * generates a new salt and delegates vault creation to the storage port.</p>
     *
     * <p>It also verifies that the generated salt is passed unchanged to
     * the storage dependency and that each operation is performed exactly once.</p>
     *
     * <p>This test follows the Arrange-Act-Assert pattern:</p>
     * <ul>
     *     <li>Arrange: Configure the fake storage to report that no vault exists.</li>
     *     <li>Act: Invoke the createVault method.</li>
     *     <li>Assert: Verify the existence check, salt generation and vault creation.</li>
     * </ul>
     */
    @Test
    void shouldCreateVaultWhenVaultDoesNotExist() {

        // Arrange: Configure the fake storage to indicate that no vault exists.
        fakeVaultStorage.vaultExists = false;

        // Act: Request the creation of a new vault.
        vaultService.createVault();

        // Assert: Verify that the service checked whether a vault exists exactly once.
        assertEquals(1, fakeVaultStorage.existsCallCount);

        // Assert: Verify that a new salt was generated exactly once.
        assertEquals(1, fakeSaltGenerator.generateSaltCallCount);

        // Assert: Verify that the storage was asked to create an empty vault exactly once.
        assertEquals(1, fakeVaultStorage.createEmptyVaultCallCount);

        // Assert: Verify that the generated salt was passed to the storage unchanged.
        assertArrayEquals(
                fakeSaltGenerator.generatedSalt,
                fakeVaultStorage.savedSalt
        );
    }

    /**
     * Verifies that vault creation is rejected when a vault already exists.
     *
     * <p>The service must prevent the creation of a new vault if persistent
     * storage already contains one. This protects existing vault data from
     * accidental replacement.</p>
     *
     * <p>The test also verifies that salt generation and empty vault creation
     * are never requested when an existing vault is detected.</p>
     *
     * <p>This test follows the Arrange-Act-Assert pattern:</p>
     * <ul>
     *     <li>Arrange: Configure the fake storage to report that a vault exists.</li>
     *     <li>Act: Attempt to create another vault.</li>
     *     <li>Assert: Verify the exception and ensure no creation operations occur.</li>
     * </ul>
     */
    @Test
    void shouldRejectVaultCreationWhenVaultAlreadyExists() {

        // Arrange: Configure the fake storage to indicate that a vault already exists.
        fakeVaultStorage.vaultExists = true;

        // Act: Attempt to create another vault and capture the expected exception.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> vaultService.createVault()
        );

        // Assert: Verify that the exception contains the expected message.
        assertEquals(
                "A vault already exists.",
                exception.getMessage()
        );

        // Assert: Verify that the service checked for an existing vault exactly once.
        assertEquals(1, fakeVaultStorage.existsCallCount);

        // Assert: Verify that no salt was generated.
        assertEquals(0, fakeSaltGenerator.generateSaltCallCount);

        // Assert: Verify that no empty vault creation was requested.
        assertEquals(0, fakeVaultStorage.createEmptyVaultCallCount);

        // Assert: Verify that no salt was passed to the storage.
        assertNull(fakeVaultStorage.savedSalt);
    }


    /**
     * Verifies that an IOException raised during vault creation is wrapped
     * in an UncheckedIOException.
     *
     * <p>The application service converts checked I/O exceptions into
     * unchecked exceptions so callers do not need to handle storage-specific
     * checked exceptions directly.</p>
     *
     * <p>The original IOException must also be preserved as the cause
     * of the resulting UncheckedIOException.</p>
     *
     * <p>This test follows the Arrange-Act-Assert pattern:</p>
     * <ul>
     *     <li>Arrange: Configure the fake storage to throw an IOException.</li>
     *     <li>Act: Attempt to create a new vault.</li>
     *     <li>Assert: Verify the exception type, message and original cause.</li>
     * </ul>
     */
    @Test
    void shouldWrapIOExceptionWhenVaultCreationFails() {

        // Arrange: Configure storage to report that no vault exists.
        fakeVaultStorage.vaultExists = false;

        // Create a predictable IOException to simulate a persistence failure.
        IOException originalException = new IOException(
                "Simulated vault storage failure."
        );

        // Configure the fake storage to throw the prepared exception.
        fakeVaultStorage.creationException = originalException;

        // Act: Attempt to create the vault and capture the resulting exception.
        UncheckedIOException exception = assertThrows(
                UncheckedIOException.class,
                () -> vaultService.createVault()
        );

        // Assert: Verify the expected exception message.
        assertEquals(
                "Failed to create the vault.",
                exception.getMessage()
        );

        // Assert: Verify that the original IOException was preserved as the cause.
        assertSame(originalException, exception.getCause());

        // Assert: Verify that the existence check was performed exactly once.
        assertEquals(1, fakeVaultStorage.existsCallCount);

        // Assert: Verify that salt generation was performed exactly once.
        assertEquals(1, fakeSaltGenerator.generateSaltCallCount);

        // Assert: Verify that storage creation was attempted exactly once.
        assertEquals(1, fakeVaultStorage.createEmptyVaultCallCount);
    }

    /**
     * Verifies that vault creation is rejected when the salt generator
     * returns null.
     *
     * <p>A salt is mandatory for deriving the encryption key used by the vault.
     * Therefore, the application service must reject a null salt before
     * requesting vault creation from persistent storage.</p>
     *
     * <p>This test follows the Arrange-Act-Assert pattern:</p>
     * <ul>
     *     <li>Arrange: Configure the fake salt generator to return null.</li>
     *     <li>Act: Attempt to create a new vault.</li>
     *     <li>Assert: Verify that a NullPointerException is thrown and storage
     *     creation is never requested.</li>
     * </ul>
     */
    @Test
    void shouldRejectNullGeneratedSalt() {

        // Arrange: Configure storage to indicate that no vault exists.
        fakeVaultStorage.vaultExists = false;

        // Configure the fake generator to return an invalid null salt.
        fakeSaltGenerator.returnNullSalt = true;

        // Act and Assert: Verify that a null generated salt is rejected.
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> vaultService.createVault()
        );

        // Assert: Verify the exception message.
        assertEquals(
                "Generated salt must not be null.",
                exception.getMessage()
        );

        // Assert: Verify that the vault existence check was performed once.
        assertEquals(1, fakeVaultStorage.existsCallCount);

        // Assert: Verify that salt generation was requested once.
        assertEquals(1, fakeSaltGenerator.generateSaltCallCount);

        // Assert: Verify that storage creation was never requested.
        assertEquals(0, fakeVaultStorage.createEmptyVaultCallCount);

        // Assert: Verify that no salt was passed to storage.
        assertNull(fakeVaultStorage.savedSalt);
    }

    /**
     * Verifies that vault creation is rejected when the generated salt
     * does not contain exactly 16 bytes.
     *
     * <p>The application requires a 16-byte salt for the key derivation
     * process. Accepting a salt with an invalid length could result in
     * an incorrectly initialized vault.</p>
     *
     * <p>The test verifies that the application service validates the
     * generated salt before requesting persistent storage to create
     * the vault.</p>
     *
     * <p>This test follows the Arrange-Act-Assert pattern:</p>
     * <ul>
     *     <li>Arrange: Configure the fake salt generator to return an
     *     invalid 8-byte salt.</li>
     *     <li>Act: Attempt to create a new vault.</li>
     *     <li>Assert: Verify that an IllegalArgumentException is thrown
     *     and that storage creation is never requested.</li>
     * </ul>
     */
    @Test
    void shouldRejectGeneratedSaltWithInvalidLength() {

        // Arrange: Configure storage to indicate that no vault exists.
        fakeVaultStorage.vaultExists = false;

        // Configure the fake generator to return an invalid 8-byte salt.
        fakeSaltGenerator.customSalt = new byte[8];

        // Act and Assert: Verify that the invalid salt length is rejected.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vaultService.createVault()
        );

        // Assert: Verify the expected exception message.
        assertEquals(
                "Generated salt must contain exactly 16 bytes.",
                exception.getMessage()
        );

        // Assert: Verify that the existence check was performed once.
        assertEquals(1, fakeVaultStorage.existsCallCount);

        // Assert: Verify that salt generation was requested once.
        assertEquals(1, fakeSaltGenerator.generateSaltCallCount);

        // Assert: Verify that storage creation was never requested.
        assertEquals(0, fakeVaultStorage.createEmptyVaultCallCount);

        // Assert: Verify that no salt was passed to storage.
        assertNull(fakeVaultStorage.savedSalt);
    }

    /**
     * Verifies that VaultService passes a defensive copy of the generated salt
     * to the storage dependency.
     *
     * <p>The service must not share the original byte array returned by the
     * salt generator with the storage implementation. Creating a defensive
     * copy prevents the storage implementation from modifying the generator's
     * original array through a shared reference.</p>
     *
     * <p>The test verifies both reference independence and content equality.
     * The salt received by storage must be a different array containing
     * exactly the same bytes as the generated salt.</p>
     *
     * <p>This test follows the Arrange-Act-Assert pattern:</p>
     * <ul>
     *     <li>Arrange: Configure storage to report that no vault exists.</li>
     *     <li>Act: Request vault creation.</li>
     *     <li>Assert: Verify that the generated and stored salt arrays are
     *     different objects but contain identical bytes.</li>
     * </ul>
     */
    @Test
    void shouldPassDefensiveCopyOfSaltToStorage() {

        // Arrange: Configure storage to indicate that no vault exists.
        fakeVaultStorage.vaultExists = false;

        // Act: Request the creation of a new vault.
        vaultService.createVault();

        // Assert: Verify that the storage received a salt.
        assertNotNull(fakeVaultStorage.savedSalt);

        // Assert: Verify that the storage received a different array reference.
        assertNotSame(
                fakeSaltGenerator.generatedSalt,
                fakeVaultStorage.savedSalt
        );

        // Assert: Verify that both arrays contain identical salt bytes.
        assertArrayEquals(
                fakeSaltGenerator.generatedSalt,
                fakeVaultStorage.savedSalt
        );
    }

    /**
     * Verifies that a vault is successfully created when neither the vault
     * nor its metadata exists.
     *
     * <p>The test ensures that the service generates a salt, requests a
     * password verifier using the provided master password and salt,
     * persists the resulting metadata, and creates the vault using the
     * same salt.</p>
     *
     * <p>This test also verifies that each required dependency is invoked
     * the expected number of times.</p>
     */
    @Test
    void shouldCreateVaultWithMasterPassword() {

        // Arrange

        // Use a fictional password exclusively for this unit test.
        char[] masterPassword = "test-master-password".toCharArray();

        // Act

        // Create the vault using the provided master password.
        vaultService.createVault(masterPassword);

        // Assert

        // Verify that the service checked whether the vault already exists.
        assertEquals(1, fakeVaultStorage.existsCallCount);

        // Verify that the service checked whether metadata already exists.
        assertEquals(1, fakeVaultMetadataStorage.existsCallCount);

        // Verify that a salt was generated exactly once.
        assertEquals(1, fakeSaltGenerator.generateSaltCallCount);

        // Verify that the password verifier was generated exactly once.
        assertEquals(1, fakePasswordVerifierGenerator.generateVerifierCallCount);

        // Verify that the original password was forwarded to the verifier generator.
        assertSame(masterPassword, fakePasswordVerifierGenerator.receivedPassword);

        // Verify that the generated salt was forwarded to the verifier generator.
        assertArrayEquals(
                fakeSaltGenerator.generatedSalt,
                fakePasswordVerifierGenerator.receivedSalt
        );

        // Verify that metadata was saved exactly once.
        assertEquals(1, fakeVaultMetadataStorage.saveCallCount);

        // Verify that metadata contains the generated salt.
        assertArrayEquals(
                fakeSaltGenerator.generatedSalt,
                fakeVaultMetadataStorage.metadata.salt()
        );

        // Verify that metadata contains the generated password verifier.
        assertArrayEquals(
                createExpectedPasswordVerifier(),
                fakeVaultMetadataStorage.metadata.passwordVerifier()
        );

        // Verify that the vault was created exactly once.
        assertEquals(1, fakeVaultStorage.createEmptyVaultCallCount);

        // Verify that the vault received the same salt stored in metadata.
        assertArrayEquals(
                fakeVaultMetadataStorage.metadata.salt(),
                fakeVaultStorage.savedSalt
        );
    }

    /**
     * Creates the expected password verifier generated by the fake.
     *
     * The fake fills all 32 bytes with the value 1.
     *
     * @return a 32-byte array filled with the value 1
     */
    private byte[] createExpectedPasswordVerifier() {
        byte[] expectedVerifier = new byte[32];
        Arrays.fill(expectedVerifier, (byte) 1);
        return expectedVerifier;
    }

    /**
     * Verifies that vault creation is rejected when a vault already exists.
     *
     * <p>The service must prevent overwriting an existing vault. It must
     * reject the operation before generating a salt, creating a password
     * verifier, saving metadata or attempting to create another vault.</p>
     *
     * <p>This test also verifies that no unnecessary operations are
     * performed after the existing vault is detected.</p>
     */
    @Test
    void shouldRejectCreationWhenVaultAlreadyExists() {

        // Arrange

        // Simulate an existing vault in persistent storage.
        fakeVaultStorage.vaultExists = true;

        // Act

        // Attempt to create another vault and verify that the operation is rejected.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> vaultService.createVault(
                        "test-master-password".toCharArray()
                )
        );

        // Assert

        // Verify that the exception contains the expected message.
        assertEquals(
                "A vault already exists.",
                exception.getMessage()
        );

        // Verify that the vault existence check was performed once.
        assertEquals(1, fakeVaultStorage.existsCallCount);

        // Verify that metadata existence was not checked.
        assertEquals(0, fakeVaultMetadataStorage.existsCallCount);

        // Verify that no salt was generated.
        assertEquals(0, fakeSaltGenerator.generateSaltCallCount);

        // Verify that no password verifier was generated.
        assertEquals(0, fakePasswordVerifierGenerator.generateVerifierCallCount);

        // Verify that no metadata was saved.
        assertEquals(0, fakeVaultMetadataStorage.saveCallCount);

        // Verify that no vault creation was attempted.
        assertEquals(0, fakeVaultStorage.createEmptyVaultCallCount);
    }

    /**
     * Verifies that vault creation is rejected when metadata already exists,
     * even if the vault itself does not exist.
     *
     * <p>Existing metadata must never be overwritten accidentally because
     * it may contain cryptographic information associated with a previous
     * vault.</p>
     *
     * <p>The service must reject the operation before generating a salt,
     * creating a password verifier, saving metadata or creating a vault.</p>
     */
    @Test
    void shouldRejectCreationWhenMetadataAlreadyExists() {

        // Arrange

        // Simulate existing metadata without an existing vault.
        fakeVaultMetadataStorage.metadata = new VaultMetadata(
                new byte[16],
                new byte[32]
        );

        // Act

        // Attempt to create a vault and verify that the operation is rejected.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> vaultService.createVault(
                        "test-master-password".toCharArray()
                )
        );

        // Assert

        // Verify that the exception contains the expected message.
        assertEquals(
                "Vault metadata already exists.",
                exception.getMessage()
        );

        // Verify that the vault existence check was performed once.
        assertEquals(1, fakeVaultStorage.existsCallCount);

        // Verify that the metadata existence check was performed once.
        assertEquals(1, fakeVaultMetadataStorage.existsCallCount);

        // Verify that no salt was generated.
        assertEquals(0, fakeSaltGenerator.generateSaltCallCount);

        // Verify that no password verifier was generated.
        assertEquals(0, fakePasswordVerifierGenerator.generateVerifierCallCount);

        // Verify that no metadata was saved.
        assertEquals(0, fakeVaultMetadataStorage.saveCallCount);

        // Verify that no vault creation was attempted.
        assertEquals(0, fakeVaultStorage.createEmptyVaultCallCount);
    }

    /**
     * Verifies that vault creation is rejected when the salt generator
     * returns null.
     *
     * <p>A valid salt is required for password verifier generation
     * and vault creation. The service must therefore reject a null salt
     * immediately.</p>
     *
     * <p>No password verifier must be generated and no metadata or vault
     * must be persisted when the salt is invalid.</p>
     */
    @Test
    void shouldRejectNullGeneratedSaltWhenCreatingVaultWithMasterPassword() {

        // Arrange

        // Configure the fake salt generator to return null.
        fakeSaltGenerator.returnNullSalt = true;

        // Act

        // Attempt to create a vault and verify that a NullPointerException
        // is thrown when the generated salt is null.
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> vaultService.createVault(
                        "test-master-password".toCharArray()
                )
        );

        // Assert

        // Verify that the exception contains the expected message.
        assertEquals(
                "Generated salt must not be null.",
                exception.getMessage()
        );

        // Verify that the vault existence check was performed once.
        assertEquals(1, fakeVaultStorage.existsCallCount);

        // Verify that the metadata existence check was performed once.
        assertEquals(1, fakeVaultMetadataStorage.existsCallCount);

        // Verify that salt generation was attempted once.
        assertEquals(1, fakeSaltGenerator.generateSaltCallCount);

        // Verify that no password verifier was generated.
        assertEquals(0, fakePasswordVerifierGenerator.generateVerifierCallCount);

        // Verify that no metadata was saved.
        assertEquals(0, fakeVaultMetadataStorage.saveCallCount);

        // Verify that no vault creation was attempted.
        assertEquals(0, fakeVaultStorage.createEmptyVaultCallCount);
    }

    /**
     * Verifies that vault creation is rejected when the generated salt
     * does not contain exactly 16 bytes.
     *
     * <p>The salt length must be validated before generating the password
     * verifier or persisting any vault information.</p>
     *
     * <p>This test ensures that an invalid salt cannot reach the metadata
     * storage or vault storage components.</p>
     */
    @Test
    void shouldRejectInvalidGeneratedSaltWhenCreatingVaultWithMasterPassword() {

        // Arrange

        // Configure the fake salt generator to return an invalid 8-byte salt.
        fakeSaltGenerator.customSalt = new byte[8];

        // Act

        // Attempt to create a vault and verify that an IllegalArgumentException
        // is thrown because the generated salt has an invalid length.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vaultService.createVault(
                        "test-master-password".toCharArray()
                )
        );

        // Assert

        // Verify that the exception contains the expected message.
        assertEquals(
                "Generated salt must contain exactly 16 bytes.",
                exception.getMessage()
        );

        // Verify that the vault existence check was performed once.
        assertEquals(1, fakeVaultStorage.existsCallCount);

        // Verify that the metadata existence check was performed once.
        assertEquals(1, fakeVaultMetadataStorage.existsCallCount);

        // Verify that salt generation was attempted once.
        assertEquals(1, fakeSaltGenerator.generateSaltCallCount);

        // Verify that no password verifier was generated.
        assertEquals(0, fakePasswordVerifierGenerator.generateVerifierCallCount);

        // Verify that no metadata was saved.
        assertEquals(0, fakeVaultMetadataStorage.saveCallCount);

        // Verify that no vault creation was attempted.
        assertEquals(0, fakeVaultStorage.createEmptyVaultCallCount);
    }


    /**
     * Verifies that vault creation is rejected when the password verifier
     * generator returns null.
     *
     * <p>A valid password verifier is required to create vault metadata.
     * The service must therefore reject a null verifier before saving
     * metadata or creating the vault.</p>
     *
     * <p>This test also verifies that the salt is generated exactly once
     * and that no persistence operation is performed.</p>
     */
    @Test
    void shouldRejectNullGeneratedPasswordVerifier() {

        // Arrange

        // Configure the fake verifier generator to return null.
        fakePasswordVerifierGenerator.returnNullVerifier = true;

        // Act

        // Attempt to create a vault and verify that a NullPointerException
        // is thrown when the generated verifier is null.
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> vaultService.createVault(
                        "test-master-password".toCharArray()
                )
        );

        // Assert

        // Verify that the exception contains the expected message.
        assertEquals(
                "Generated password verifier must not be null.",
                exception.getMessage()
        );

        // Verify that the vault existence check was performed once.
        assertEquals(1, fakeVaultStorage.existsCallCount);

        // Verify that the metadata existence check was performed once.
        assertEquals(1, fakeVaultMetadataStorage.existsCallCount);

        // Verify that salt generation was attempted once.
        assertEquals(1, fakeSaltGenerator.generateSaltCallCount);

        // Verify that password verifier generation was attempted once.
        assertEquals(1, fakePasswordVerifierGenerator.generateVerifierCallCount);

        // Verify that no metadata was saved.
        assertEquals(0, fakeVaultMetadataStorage.saveCallCount);

        // Verify that no vault creation was attempted.
        assertEquals(0, fakeVaultStorage.createEmptyVaultCallCount);
    }


    /**
     * Verifies that vault creation is rejected when the generated password
     * verifier does not contain exactly 32 bytes.
     *
     * <p>The VaultMetadata model requires a verifier with a fixed length
     * of 32 bytes. An invalid verifier must therefore be rejected before
     * metadata is persisted or the vault is created.</p>
     *
     * <p>This test verifies that the application service does not allow
     * invalid cryptographic metadata to reach persistent storage.</p>
     */
    @Test
    void shouldRejectInvalidGeneratedPasswordVerifier() {

        // Arrange

        // Configure the fake verifier generator to return an invalid
        // 16-byte verifier instead of the expected 32-byte verifier.
        fakePasswordVerifierGenerator.generatedVerifierLength = 16;

        // Act

        // Attempt to create a vault and verify that an
        // IllegalArgumentException is thrown by VaultMetadata.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vaultService.createVault(
                        "test-master-password".toCharArray()
                )
        );

        // Assert

        // Verify that the exception contains the expected message.
        assertEquals(
                "Password verifier must contain exactly 32 bytes.",
                exception.getMessage()
        );

        // Verify that the vault existence check was performed once.
        assertEquals(1, fakeVaultStorage.existsCallCount);

        // Verify that the metadata existence check was performed once.
        assertEquals(1, fakeVaultMetadataStorage.existsCallCount);

        // Verify that salt generation was attempted once.
        assertEquals(1, fakeSaltGenerator.generateSaltCallCount);

        // Verify that password verifier generation was attempted once.
        assertEquals(1, fakePasswordVerifierGenerator.generateVerifierCallCount);

        // Verify that metadata was not saved.
        assertEquals(0, fakeVaultMetadataStorage.saveCallCount);

        // Verify that the vault was not created.
        assertEquals(0, fakeVaultStorage.createEmptyVaultCallCount);
    }

    /**
     * Verifies that an I/O exception during metadata persistence
     * is wrapped in an UncheckedIOException.
     *
     * <p>If metadata cannot be saved, vault creation must stop immediately.
     * The service must not attempt to create the vault or perform rollback,
     * because the metadata save operation did not complete successfully.</p>
     *
     * <p>The original IOException must be preserved as the cause
     * of the resulting UncheckedIOException.</p>
     */
    @Test
    void shouldWrapIOExceptionWhenMetadataSavingFails() {

        // Arrange

        // Configure the fake metadata storage to simulate a persistence failure.
        IOException expectedCause = new IOException("Simulated metadata save failure.");
        fakeVaultMetadataStorage.saveException = expectedCause;

        // Act

        // Attempt to create a vault and verify that the checked IOException
        // is converted into an UncheckedIOException.
        UncheckedIOException exception = assertThrows(
                UncheckedIOException.class,
                () -> vaultService.createVault(
                        "test-master-password".toCharArray()
                )
        );

        // Assert

        // Verify that the exception contains the expected message.
        assertEquals(
                "Failed to save vault metadata.",
                exception.getMessage()
        );

        // Verify that the original IOException is preserved as the cause.
        assertSame(expectedCause, exception.getCause());

        // Verify that the vault existence check was performed once.
        assertEquals(1, fakeVaultStorage.existsCallCount);

        // Verify that the metadata existence check was performed once.
        assertEquals(1, fakeVaultMetadataStorage.existsCallCount);

        // Verify that salt generation was attempted once.
        assertEquals(1, fakeSaltGenerator.generateSaltCallCount);

        // Verify that password verifier generation was attempted once.
        assertEquals(1, fakePasswordVerifierGenerator.generateVerifierCallCount);

        // Verify that metadata saving was attempted once.
        assertEquals(1, fakeVaultMetadataStorage.saveCallCount);

        // Verify that no metadata was stored.
        assertNull(fakeVaultMetadataStorage.metadata);

        // Verify that no rollback deletion was attempted.
        assertEquals(0, fakeVaultMetadataStorage.deleteCallCount);

        // Verify that vault creation was never attempted.
        assertEquals(0, fakeVaultStorage.createEmptyVaultCallCount);
    }

    /**
     * Verifies that metadata is deleted when vault file creation fails.
     *
     * <p>Metadata is saved before the vault file is created. If vault
     * creation fails, the service must attempt to remove the metadata
     * as a rollback operation.</p>
     *
     * <p>This test verifies that the original vault creation exception
     * is preserved and that the rollback successfully removes metadata.</p>
     */
    @Test
    void shouldRollbackMetadataWhenVaultCreationFails() {

        // Arrange

        // Configure the fake vault storage to simulate a creation failure.
        IOException expectedCause = new IOException("Simulated vault creation failure.");
        fakeVaultStorage.creationException = expectedCause;

        // Act

        // Attempt to create the vault and capture the resulting exception.
        UncheckedIOException exception = assertThrows(
                UncheckedIOException.class,
                () -> vaultService.createVault(
                        "test-master-password".toCharArray()
                )
        );

        // Assert

        // Verify that the exception contains the expected message.
        assertEquals("Failed to create the vault.", exception.getMessage());

        // Verify that the original creation exception is preserved.
        assertSame(expectedCause, exception.getCause());

        // Verify that metadata saving was attempted once.
        assertEquals(1, fakeVaultMetadataStorage.saveCallCount);

        // Verify that metadata deletion was attempted once as rollback.
        assertEquals(1, fakeVaultMetadataStorage.deleteCallCount);

        // Verify that the metadata was successfully removed.
        assertNull(fakeVaultMetadataStorage.metadata);

        // Verify that vault creation was attempted once.
        assertEquals(1, fakeVaultStorage.createEmptyVaultCallCount);
    }


    /**
     * Verifies that a rollback failure is preserved as a suppressed exception.
     *
     * <p>If vault creation fails and metadata deletion also fails,
     * the original vault creation exception must remain the primary cause.</p>
     *
     * <p>The rollback exception must be attached to the original exception
     * as a suppressed exception, so that both failures remain available
     * for diagnosis.</p>
     */
    @Test
    void shouldPreserveRollbackFailureAsSuppressedException() {

        // Arrange

        // Configure the fake vault storage to simulate a creation failure.
        IOException creationException =
                new IOException("Simulated vault creation failure.");

        fakeVaultStorage.creationException = creationException;

        // Configure the fake metadata storage to simulate a rollback failure.
        IOException rollbackException =
                new IOException("Simulated metadata rollback failure.");

        fakeVaultMetadataStorage.deleteException = rollbackException;

        // Act

        // Attempt to create the vault and capture the resulting exception.
        UncheckedIOException exception = assertThrows(
                UncheckedIOException.class,
                () -> vaultService.createVault(
                        "test-master-password".toCharArray()
                )
        );

        // Assert

        // Verify that the vault creation failure remains the primary cause.
        assertSame(creationException, exception.getCause());

        // Verify that the rollback failure is preserved as a suppressed exception.
        assertArrayEquals(
                new Throwable[]{rollbackException},
                creationException.getSuppressed()
        );

        // Verify that metadata saving was attempted once.
        assertEquals(1, fakeVaultMetadataStorage.saveCallCount);

        // Verify that metadata deletion was attempted once.
        assertEquals(1, fakeVaultMetadataStorage.deleteCallCount);

        // Verify that metadata remains stored because deletion failed.
        assertNotNull(fakeVaultMetadataStorage.metadata);

        // Verify that vault creation was attempted once.
        assertEquals(1, fakeVaultStorage.createEmptyVaultCallCount);
    }

    /**
     * Verifies that vault creation rejects a null master password.
     *
     * <p>A master password is mandatory when creating a protected vault.
     * The service must reject a null password before generating any
     * cryptographic material or attempting metadata persistence.</p>
     */
    @Test
    void shouldRejectNullMasterPassword() {

        // Arrange

        // No additional configuration is required.
        // The test will provide a null master password directly.

        // Act & Assert

        // Verify that a null master password is rejected.
        assertThrows(
                IllegalArgumentException.class,
                () -> vaultService.createVault(null)
        );

        // Verify that salt generation was never attempted.
        assertEquals(0, fakeSaltGenerator.generateSaltCallCount);

        // Verify that password verifier generation was never attempted.
        assertEquals(0, fakePasswordVerifierGenerator.generateVerifierCallCount);

        // Verify that metadata was never saved.
        assertEquals(0, fakeVaultMetadataStorage.saveCallCount);

        // Verify that vault creation was never attempted.
        assertEquals(0, fakeVaultStorage.createEmptyVaultCallCount);
    }

    /**
     * Verifies that vault creation rejects an empty master password.
     *
     * <p>An empty password does not provide a valid authentication
     * secret. The service must reject it before generating salt,
     * generating a password verifier, or saving metadata.</p>
     */
    @Test
    void shouldRejectEmptyMasterPassword() {

        // Arrange

        // Create an empty character array to represent an empty password.
        char[] emptyPassword = new char[0];

        // Act & Assert

        // Verify that an empty master password is rejected.
        assertThrows(
                IllegalArgumentException.class,
                () -> vaultService.createVault(emptyPassword)
        );

        // Verify that salt generation was never attempted.
        assertEquals(0, fakeSaltGenerator.generateSaltCallCount);

        // Verify that password verifier generation was never attempted.
        assertEquals(0, fakePasswordVerifierGenerator.generateVerifierCallCount);

        // Verify that metadata was never saved.
        assertEquals(0, fakeVaultMetadataStorage.saveCallCount);

        // Verify that vault creation was never attempted.
        assertEquals(0, fakeVaultStorage.createEmptyVaultCallCount);
    }

    /**
     * Verifies that vault creation rejects a master password
     * containing only whitespace characters.
     *
     * <p>A password containing only whitespace must be rejected
     * before generating cryptographic material or saving metadata.</p>
     */
    @Test
    void shouldRejectWhitespaceOnlyMasterPassword() {

        // Arrange

        // Create a password containing only whitespace characters.
        char[] whitespacePassword = "     ".toCharArray();

        // Act & Assert

        // Verify that a whitespace-only master password is rejected.
        assertThrows(
                IllegalArgumentException.class,
                () -> vaultService.createVault(whitespacePassword)
        );

        // Verify that salt generation was never attempted.
        assertEquals(0, fakeSaltGenerator.generateSaltCallCount);

        // Verify that password verifier generation was never attempted.
        assertEquals(0, fakePasswordVerifierGenerator.generateVerifierCallCount);

        // Verify that metadata was never saved.
        assertEquals(0, fakeVaultMetadataStorage.saveCallCount);

        // Verify that vault creation was never attempted.
        assertEquals(0, fakeVaultStorage.createEmptyVaultCallCount);
    }

    /**
     * Verifies that the temporary salt array passed to the password verifier
     * generator is cleared after the vault creation operation completes.
     *
     * <p>VaultService creates a defensive copy of the generated salt and passes
     * another copy to PasswordVerifierGenerator. Since the generator does not
     * need to retain that temporary array after generating the verifier, the
     * service should clear it to reduce the lifetime of sensitive intermediate
     * data in memory.</p>
     *
     * <p>The test keeps a reference to the array received by the fake generator.
     * After createVault returns, it checks that every byte in that array has
     * been overwritten with zero.</p>
     */
    @Test
    void shouldClearTemporarySaltPassedToPasswordVerifierGenerator() {

        // Arrange

        // Create a valid master password for this test.
        char[] masterPassword = "test-master-password".toCharArray();

        // Create a valid salt that the fake salt generator will return.
        byte[] generatedSalt = new byte[]{
                1, 1, 1, 1, 1, 1, 1, 1,
                1, 1, 1, 1, 1, 1, 1, 1
        };

        // Configure the fake salt generator with the test salt.
        FakeSaltGenerator saltGenerator = new FakeSaltGenerator();
        saltGenerator.customSalt = generatedSalt.clone();

        // Create the fake password verifier generator.
        FakePasswordVerifierGenerator verifierGenerator =
                new FakePasswordVerifierGenerator();

        // Create the fake storage dependencies.
        FakeVaultStorage vaultStorage = new FakeVaultStorage();
        FakeVaultMetadataStorage metadataStorage =
                new FakeVaultMetadataStorage();

        // Inject the locally configured dependencies into the service.
        VaultService vaultService = new VaultService(
                vaultStorage,
                saltGenerator,
                metadataStorage,
                verifierGenerator,
                fakeMasterKeyDerivation,
                fakePasswordVerification,
                fakeMasterPasswordValidation
        );

        // Act

        // Create the vault using the test master password.
        vaultService.createVault(masterPassword);

        // Assert

        // Retrieve the exact temporary salt array received by the generator.
        byte[] receivedSalt = verifierGenerator.receivedSalt;

        // Verify that the fake generator received a salt array.
        assertNotNull(receivedSalt);

        // Verify that every byte in the received array was cleared.
        assertArrayEquals(
                new byte[16],
                receivedSalt,
                "The temporary salt array passed to the verifier generator must be cleared."
        );
    }

    /**
     * Verifies that the temporary password verifier array is cleared
     * after the VaultMetadata object has been created.
     *
     * <p>VaultMetadata creates a defensive copy of the supplied password
     * verifier. Therefore, VaultService no longer needs to retain the
     * original verifier array after constructing the metadata object.</p>
     *
     * <p>The test keeps a reference to the verifier array returned by
     * the fake generator. After vault creation completes, it verifies
     * that the original array has been overwritten with zeros.</p>
     *
     * <p>The test also verifies that the metadata storage still receives
     * valid verifier data. This ensures that clearing the temporary
     * array does not modify the defensive copy retained by VaultMetadata.</p>
     */
    @Test
    void shouldClearTemporaryPasswordVerifierAfterCreatingMetadata() {

        // Arrange

        // Create a fictional master password for this test.
        char[] masterPassword = "test-master-password".toCharArray();

        // Configure the fake salt generator with a valid salt.
        FakeSaltGenerator saltGenerator = new FakeSaltGenerator();
        saltGenerator.customSalt = new byte[]{
                1, 1, 1, 1, 1, 1, 1, 1,
                1, 1, 1, 1, 1, 1, 1, 1
        };

        // Configure the fake verifier generator.
        FakePasswordVerifierGenerator verifierGenerator =
                new FakePasswordVerifierGenerator();

        // Create the fake storage dependencies.
        FakeVaultStorage vaultStorage = new FakeVaultStorage();
        FakeVaultMetadataStorage metadataStorage =
                new FakeVaultMetadataStorage();

        // Inject the locally configured dependencies into the service.
        VaultService vaultService = new VaultService(
                vaultStorage,
                saltGenerator,
                metadataStorage,
                verifierGenerator,
                fakeMasterKeyDerivation,
                fakePasswordVerification,
                fakeMasterPasswordValidation
        );

        // Act

        // Create the vault using the fictional master password.
        vaultService.createVault(masterPassword);

        // Assert

        // Verify that the verifier generator returned an array.
        assertNotNull(verifierGenerator.generatedVerifier);

        // Verify that the original verifier array was cleared.
        assertArrayEquals(
                new byte[32],
                verifierGenerator.generatedVerifier,
                "The temporary password verifier array must be cleared."
        );

        // Verify that metadata was successfully saved.
        assertNotNull(metadataStorage.metadata);

        // Create the expected verifier retained by VaultMetadata.
        byte[] expectedVerifier = new byte[32];
        Arrays.fill(expectedVerifier, (byte) 1);

        // Verify that metadata retains its own defensive copy.
        assertArrayEquals(
                expectedVerifier,
                metadataStorage.metadata.passwordVerifier(),
                "Metadata must retain its own copy of the original verifier."
        );
    }


    /**
     * Verifies that the temporary salt array returned by the salt generator
     * is cleared after the vault creation process completes.
     *
     * <p>The fake salt generator returns a defensive copy of its configured
     * salt and retains a reference to that returned array.</p>
     *
     * <p>The test verifies that VaultService clears this temporary array
     * while preserving the salt stored in VaultMetadata. The metadata
     * object must retain its own defensive copy of the original salt.</p>
     */
    @Test
    void shouldClearTemporaryGeneratedSaltAfterCreatingVault() {

        // Arrange

        // Create a fictional master password for this test.
        char[] masterPassword = "test-master-password".toCharArray();

        // Configure the fake salt generator with a valid salt.
        FakeSaltGenerator saltGenerator = new FakeSaltGenerator();
        saltGenerator.customSalt = new byte[]{
                1, 1, 1, 1, 1, 1, 1, 1,
                1, 1, 1, 1, 1, 1, 1, 1
        };

        // Configure the fake verifier generator.
        FakePasswordVerifierGenerator verifierGenerator =
                new FakePasswordVerifierGenerator();

        // Create the fake storage dependencies.
        FakeVaultStorage vaultStorage = new FakeVaultStorage();
        FakeVaultMetadataStorage metadataStorage =
                new FakeVaultMetadataStorage();

        // Inject the locally configured dependencies into the service.
        VaultService vaultService = new VaultService(
                vaultStorage,
                saltGenerator,
                metadataStorage,
                verifierGenerator,
                fakeMasterKeyDerivation,
                fakePasswordVerification,
                fakeMasterPasswordValidation
        );

        // Act

        // Create the vault using the fictional master password.
        vaultService.createVault(masterPassword);

        // Assert

        // Verify that the salt generator returned an array.
        assertNotNull(saltGenerator.lastReturnedSalt);

        // Verify that the temporary generated salt array was cleared.
        assertArrayEquals(
                new byte[16],
                saltGenerator.lastReturnedSalt,
                "The temporary generated salt array must be cleared."
        );

        // Verify that metadata was successfully saved.
        assertNotNull(metadataStorage.metadata);

        // Verify that metadata retains its own defensive copy of the original salt.
        assertArrayEquals(
                new byte[]{
                        1, 1, 1, 1, 1, 1, 1, 1,
                        1, 1, 1, 1, 1, 1, 1, 1
                },
                metadataStorage.metadata.salt(),
                "Metadata must retain its own copy of the original salt."
        );
    }

    /**
     * Verifies that temporary cryptographic arrays are cleared when
     * metadata persistence fails during vault creation.
     *
     * <p>The fake metadata storage is configured to throw an IOException
     * when the service attempts to save the metadata.</p>
     *
     * <p>Even though vault creation fails, the service must clear the
     * temporary salt and password verifier arrays. The original password
     * array must remain unchanged because it belongs to the caller.</p>
     */
    @Test
    void shouldClearTemporaryArraysWhenMetadataSavingFails() {

        // Arrange

        // Create a fictional master password owned by the test.
        char[] masterPassword = "test-master-password".toCharArray();
        char[] originalPassword = masterPassword.clone();

        // Configure the fake salt generator with a valid salt.
        FakeSaltGenerator saltGenerator = new FakeSaltGenerator();
        saltGenerator.customSalt = new byte[]{
                1, 1, 1, 1, 1, 1, 1, 1,
                1, 1, 1, 1, 1, 1, 1, 1
        };

        // Configure the fake verifier generator.
        FakePasswordVerifierGenerator verifierGenerator =
                new FakePasswordVerifierGenerator();

        // Configure metadata storage to simulate a persistence failure.
        FakeVaultMetadataStorage metadataStorage =
                new FakeVaultMetadataStorage();
        metadataStorage.throwIOExceptionOnSave = true;

        // Create the fake vault storage.
        FakeVaultStorage vaultStorage = new FakeVaultStorage();

        // Inject the locally configured dependencies into the service.
        VaultService vaultService = new VaultService(
                vaultStorage,
                saltGenerator,
                metadataStorage,
                verifierGenerator,
                fakeMasterKeyDerivation,
                fakePasswordVerification,
                fakeMasterPasswordValidation
        );

        // Act

        // Assert that metadata persistence failure is reported.
        assertThrows(
                UncheckedIOException.class,
                () -> vaultService.createVault(masterPassword)
        );

        // Verify that the generated salt array was cleared.
        assertArrayEquals(
                new byte[16],
                saltGenerator.lastReturnedSalt,
                "The generated salt array must be cleared after failure."
        );

        // Verify that the temporary password verifier array was cleared.
        assertNotNull(verifierGenerator.generatedVerifier);
        assertArrayEquals(
                new byte[32],
                verifierGenerator.generatedVerifier,
                "The temporary password verifier must be cleared after failure."
        );

        // Verify that the caller-owned password array remains unchanged.
        assertArrayEquals(
                originalPassword,
                masterPassword,
                "The caller-owned master password must remain unchanged."
        );

        // Verify that vault creation was never attempted.
        assertFalse(vaultStorage.created);
    }


    /**
     * Verifies that the temporary vault salt is cleared after successful vault creation.
     */
    @Test
    void shouldClearTemporaryVaultSaltAfterCreatingVault() {
        // Arrange: configure a non-zero salt to make the cleanup check meaningful.
        fakeSaltGenerator.customSalt = new byte[] {
                1, 2, 3, 4, 5, 6, 7, 8,
                9, 10, 11, 12, 13, 14, 15, 16
        };

        char[] masterPassword = "TestMasterPassword123!".toCharArray();

        // Act: create the vault using the master password.
        vaultService.createVault(masterPassword);

        // Assert: verify that the salt passed to the vault storage was cleared.
        assertArrayEquals(
                new byte[16],
                fakeVaultStorage.receivedSalt
        );
    }

    /**
     * Verifies that the original salt returned by the salt generator
     * is cleared after successfully creating a vault without a master password.
     */
    @Test
    void shouldClearTemporaryGeneratedSaltAfterCreatingVaultWithoutMasterPassword() {

        // Arrange

        // Create fake dependencies to observe the vault creation process.
        FakeVaultStorage fakeVaultStorage = new FakeVaultStorage();
        FakeSaltGenerator fakeSaltGenerator = new FakeSaltGenerator();

        FakeVaultMetadataStorage fakeVaultMetadataStorage =
                new FakeVaultMetadataStorage();

        FakePasswordVerifierGenerator fakePasswordVerifierGenerator =
                new FakePasswordVerifierGenerator();

        // Configure a non-zero salt to make the test meaningful.
        fakeSaltGenerator.customSalt = new byte[]{
                1, 2, 3, 4, 5, 6, 7, 8,
                9, 10, 11, 12, 13, 14, 15, 16
        };

        // Preserve the expected original salt for later comparison.
        byte[] expectedSalt = fakeSaltGenerator.customSalt.clone();

        // Create the service using the fake dependencies.
        VaultService vaultService = new VaultService(
                fakeVaultStorage,
                fakeSaltGenerator,
                fakeVaultMetadataStorage,
                fakePasswordVerifierGenerator,
                fakeMasterKeyDerivation,
                fakePasswordVerification,
                fakeMasterPasswordValidation
        );

        // Act

        // Create a vault without supplying a master password.
        vaultService.createVault();

        // Assert

        // Verify that the vault was successfully created.
        assertTrue(fakeVaultStorage.created);

        // Verify that the original generated salt array was cleared.
        assertArrayEquals(
                new byte[16],
                fakeSaltGenerator.lastReturnedSalt
        );

        // Verify that storage preserved the original salt values.
        assertArrayEquals(
                expectedSalt,
                fakeVaultStorage.savedSalt
        );
    }


    /**
     * Verifies that the temporary salt array passed to vault storage
     * is cleared after successfully creating a vault.
     */
    @Test
    void shouldClearTemporaryVaultSaltAfterCreatingVaultWithoutMasterPassword() {
        // Arrange: configure a salt with non-zero values so that the test
        // can verify that the temporary array is actually cleared.
        fakeSaltGenerator.customSalt = new byte[] {
                1, 2, 3, 4, 5, 6, 7, 8,
                9, 10, 11, 12, 13, 14, 15, 16
        };

        // Act: create the vault without providing a master password.
        vaultService.createVault();

        // Assert: verify that the temporary salt passed to the vault storage
        // has been cleared after the operation.
        assertArrayEquals(
                new byte[16],
                fakeVaultStorage.receivedSalt
        );
    }


    /**
     * Verifies that temporary salt arrays are cleared even when
     * vault creation fails with an IOException.
     */
    @Test
    void shouldClearTemporaryArraysWhenVaultCreationFails() {

        // Arrange

        // Configure a predictable salt for this test.
        byte[] customSalt = new byte[]{
                1, 2, 3, 4, 5, 6, 7, 8,
                9, 10, 11, 12, 13, 14, 15, 16
        };

        byte[] expectedSalt = customSalt.clone();

        FakeSaltGenerator saltGenerator = new FakeSaltGenerator();
        saltGenerator.customSalt = customSalt;

        // Configure vault storage to simulate a creation failure.
        FakeVaultStorage vaultStorage = new FakeVaultStorage();
        vaultStorage.creationException = new IOException("Storage failure.");

        FakeVaultMetadataStorage metadataStorage =
                new FakeVaultMetadataStorage();

        FakePasswordVerifierGenerator verifierGenerator =
                new FakePasswordVerifierGenerator();

        // Inject the locally configured dependencies into the service.
        VaultService vaultService = new VaultService(
                vaultStorage,
                saltGenerator,
                metadataStorage,
                verifierGenerator,
                fakeMasterKeyDerivation,
                fakePasswordVerification,
                fakeMasterPasswordValidation
        );

        char[] masterPassword = "TestPassword123!".toCharArray();

        // Act
        UncheckedIOException exception = assertThrows(
                UncheckedIOException.class,
                () -> vaultService.createVault(masterPassword)
        );

        // Assert
        assertEquals(
                "Failed to create the vault.",
                exception.getMessage()
        );

        // The original generated salt must be cleared.
        assertArrayEquals(
                new byte[16],
                saltGenerator.lastReturnedSalt
        );

        // The temporary salt passed to vault storage must be cleared.
        assertArrayEquals(
                new byte[16],
                vaultStorage.receivedSalt
        );

        assertFalse(vaultStorage.created);

        // Metadata deletion must have been attempted during rollback.
        assertEquals(1, metadataStorage.deleteCallCount);

        // Metadata must no longer be available after rollback.
        assertNull(metadataStorage.metadata);

        // The metadata object must still contain the original salt.
        assertNotNull(metadataStorage.savedMetadata);
        assertArrayEquals(
                expectedSalt,
                metadataStorage.savedMetadata.salt()
        );
    }


    /**
     * Verifies that a vault can be successfully unlocked when the
     * supplied master password matches the stored password verifier.
     *
     * <p>The test checks that password verification takes place before
     * master key derivation and that the returned session is unlocked.</p>
     */
    @Test
    void shouldUnlockVaultWhenMasterPasswordIsCorrect() {

        // Arrange

        // Prepare a valid salt and password verifier for the test metadata.
        byte[] expectedSalt = new byte[16];
        byte[] expectedVerifier = new byte[32];

        Arrays.fill(expectedSalt, (byte) 1);
        Arrays.fill(expectedVerifier, (byte) 2);

        // Configure the fake vault storage to indicate that a vault exists.
        fakeVaultStorage.vaultExists = true;

        // Configure the fake metadata storage with valid vault metadata.
        fakeVaultMetadataStorage.metadata = new VaultMetadata(
                expectedSalt,
                expectedVerifier
        );

        // Prepare a fictitious master password for this test.
        char[] masterPassword = "TestMasterPassword123!".toCharArray();

        // Act

        // Attempt to unlock the vault using the configured password.
        VaultSession session = vaultService.unlockVault(masterPassword);

        // Assert

        // Verify that the returned session is unlocked.
        assertTrue(session.isUnlocked());

        // Verify that the session contains the key returned by the fake derivation.
        assertSame(
                fakeMasterKeyDerivation.generatedKey,
                session.getMasterKey()
        );

        // Verify that password verification was performed exactly once.
        assertEquals(1, fakePasswordVerification.verifyPasswordCallCount);

        // Verify that master key derivation was performed exactly once.
        assertEquals(1, fakeMasterKeyDerivation.deriveKeyCallCount);

        // Verify that the original password reference was passed to verification.
        assertSame(
                masterPassword,
                fakePasswordVerification.receivedPassword
        );

        // Verify that the expected salt was used during password verification.
        assertArrayEquals(
                expectedSalt,
                fakePasswordVerification.receivedSalt
        );

        // Verify that the stored verifier was passed to password verification.
        assertArrayEquals(
                expectedVerifier,
                fakePasswordVerification.receivedExpectedVerifier
        );

        // Verify that the expected salt was used for master key derivation.
        assertArrayEquals(
                expectedSalt,
                fakeMasterKeyDerivation.receivedSalt
        );

        // Verify that the vault metadata was loaded exactly once.
        assertEquals(1, fakeVaultMetadataStorage.loadCallCount);
    }

    /**
     * Verifies that the vault cannot be unlocked when the supplied
     * master password does not match the stored password verifier.
     *
     * <p>The test also ensures that master key derivation is never
     * attempted when password verification fails.</p>
     */
    @Test
    void shouldRejectUnlockWhenMasterPasswordIsIncorrect() {

        // Arrange

        // Prepare valid metadata for the existing vault.
        byte[] salt = new byte[16];
        byte[] verifier = new byte[32];

        Arrays.fill(salt, (byte) 1);
        Arrays.fill(verifier, (byte) 2);

        fakeVaultStorage.vaultExists = true;

        fakeVaultMetadataStorage.metadata = new VaultMetadata(
                salt,
                verifier
        );

        // Configure password verification to simulate an incorrect password.
        fakePasswordVerification.passwordMatches = false;

        // Prepare a fictitious incorrect password.
        char[] incorrectPassword = "IncorrectTestPassword123!".toCharArray();

        // Act

        // Assert that unlocking fails because the password is incorrect.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> vaultService.unlockVault(incorrectPassword)
        );

        // Verify that the expected exception message is returned.
        assertEquals("Incorrect master password.", exception.getMessage());

        // Verify that password verification was performed exactly once.
        assertEquals(1, fakePasswordVerification.verifyPasswordCallCount);

        // Verify that master key derivation was never attempted.
        assertEquals(0, fakeMasterKeyDerivation.deriveKeyCallCount);

        // Verify that the metadata was loaded exactly once.
        assertEquals(1, fakeVaultMetadataStorage.loadCallCount);
    }


    /**
     * Verifies that a vault cannot be unlocked when the vault does not exist.
     *
     * <p>The test ensures that the service rejects the operation before
     * attempting to load metadata, verify the password or derive the
     * master key.</p>
     */
    @Test
    void shouldRejectUnlockWhenVaultDoesNotExist() {

        // Arrange

        // Configure the fake vault storage to indicate that no vault exists.
        fakeVaultStorage.vaultExists = false;

        // Prepare a fictitious master password.
        char[] masterPassword = "TestMasterPassword123!".toCharArray();

        // Act

        // Assert that unlocking fails because the vault does not exist.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> vaultService.unlockVault(masterPassword)
        );

        // Verify the expected exception message.
        assertEquals("Vault does not exist.", exception.getMessage());

        // Verify that metadata was never loaded.
        assertEquals(0, fakeVaultMetadataStorage.loadCallCount);

        // Verify that password verification was never attempted.
        assertEquals(0, fakePasswordVerification.verifyPasswordCallCount);

        // Verify that master key derivation was never attempted.
        assertEquals(0, fakeMasterKeyDerivation.deriveKeyCallCount);
    }


    /**
     * Verifies that a vault cannot be unlocked when its metadata does not exist.
     *
     * <p>The test ensures that the service rejects the operation before
     * attempting password verification or master key derivation.</p>
     */
    @Test
    void shouldRejectUnlockWhenVaultMetadataDoesNotExist() {

        // Arrange

        // Configure the fake vault storage to indicate that a vault exists.
        fakeVaultStorage.vaultExists = true;

        // Leave the fake metadata storage without any metadata.
        fakeVaultMetadataStorage.metadata = null;

        // Prepare a fictitious master password.
        char[] masterPassword = "TestMasterPassword123!".toCharArray();

        // Act

        // Assert that unlocking fails because metadata does not exist.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> vaultService.unlockVault(masterPassword)
        );

        // Verify the expected exception message.
        assertEquals(
                "Vault metadata does not exist.",
                exception.getMessage()
        );

        // Verify that metadata loading was not attempted.
        assertEquals(0, fakeVaultMetadataStorage.loadCallCount);

        // Verify that password verification was never attempted.
        assertEquals(0, fakePasswordVerification.verifyPasswordCallCount);

        // Verify that master key derivation was never attempted.
        assertEquals(0, fakeMasterKeyDerivation.deriveKeyCallCount);
    }

    /**
     * Verifies that an IOException occurring while loading vault metadata
     * is wrapped in an UncheckedIOException.
     *
     * <p>The test also ensures that password verification and master key
     * derivation are not attempted when metadata loading fails.</p>
     */
    @Test
    void shouldWrapIOExceptionWhenLoadingVaultMetadataFails() {

        // Arrange

        // Configure the fake vault storage to indicate that a vault exists.
        fakeVaultStorage.vaultExists = true;

        // Provide valid metadata so the metadata existence check succeeds.
        // The fake storage will throw an IOException when load() is called.
        fakeVaultMetadataStorage.metadata = new VaultMetadata(
                new byte[16],
                new byte[32]
        );

        // Create an IOException to simulate a metadata loading failure.
        IOException expectedCause = new IOException(
                "Simulated metadata loading failure."
        );

        // Configure the fake metadata storage to throw the exception.
        fakeVaultMetadataStorage.loadException = expectedCause;

        // Prepare a fictitious master password.
        char[] masterPassword = "TestMasterPassword123!".toCharArray();

        // Act

        // Assert that the IOException is wrapped in an UncheckedIOException.
        UncheckedIOException exception = assertThrows(
                UncheckedIOException.class,
                () -> vaultService.unlockVault(masterPassword)
        );

        // Verify the expected exception message.
        assertEquals(
                "Failed to load vault metadata.",
                exception.getMessage()
        );

        // Verify that the original IOException is preserved as the cause.
        assertSame(expectedCause, exception.getCause());

        // Verify that metadata loading was attempted exactly once.
        assertEquals(1, fakeVaultMetadataStorage.loadCallCount);

        // Verify that password verification was never attempted.
        assertEquals(0, fakePasswordVerification.verifyPasswordCallCount);

        // Verify that master key derivation was never attempted.
        assertEquals(0, fakeMasterKeyDerivation.deriveKeyCallCount);
    }

    @Test
    void shouldRejectUnlockWhenAuthenticationDependenciesAreUnavailable() {
        // Arrange
        VaultService serviceWithoutAuthentication = new VaultService(
                fakeVaultStorage,
                fakeSaltGenerator,
                fakeVaultMetadataStorage,
                fakePasswordVerifierGenerator
        );

        char[] masterPassword = "TestMasterPassword123!".toCharArray();

        // Act
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> serviceWithoutAuthentication.unlockVault(masterPassword)
        );

        // Assert
        assertEquals(
                "Master key derivation is not configured.",
                exception.getMessage()
        );

        // Verify that the vault storage was not accessed.
        assertEquals(0, fakeVaultStorage.existsCallCount);
    }

    @Test
    void shouldRejectUnlockWhenPasswordVerificationIsUnavailable() {
        // Arrange
        VaultService serviceWithoutPasswordVerification = new VaultService(
                fakeVaultStorage,
                fakeSaltGenerator,
                fakeVaultMetadataStorage,
                fakePasswordVerifierGenerator,
                fakeMasterKeyDerivation,
                null,
                fakeMasterPasswordValidation
        );

        char[] masterPassword = "TestMasterPassword123!".toCharArray();

        // Act
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> serviceWithoutPasswordVerification.unlockVault(masterPassword)
        );

        // Assert
        assertEquals(
                "Password verification is not configured.",
                exception.getMessage()
        );

        // Verify that the vault storage was not accessed.
        assertEquals(0, fakeVaultStorage.existsCallCount);

        // Verify that the master key was not derived.
        assertEquals(0, fakeMasterKeyDerivation.deriveKeyCallCount);
    }


    /**
     * Verifies that unlocking the vault is rejected when the master password
     * is an empty character array.
     *
     * <p>The service must throw an {@link IllegalArgumentException} before
     * accessing vault storage, attempting password verification, or deriving
     * the master key.</p>
     */
    @Test
    void shouldRejectUnlockWhenMasterPasswordIsEmpty() {
        // Arrange
        char[] masterPassword = new char[0];

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vaultService.unlockVault(masterPassword)
        );

        // Assert
        assertEquals(
                "Master password must not be null, empty or blank.",
                exception.getMessage()
        );

        // Verify that the vault storage was not accessed.
        assertEquals(0, fakeVaultStorage.existsCallCount);

        // Verify that password verification was not attempted.
        assertEquals(0, fakePasswordVerification.verifyPasswordCallCount);

        // Verify that the master key was not derived.
        assertEquals(0, fakeMasterKeyDerivation.deriveKeyCallCount);
    }


    /**
     * Verifies that unlocking the vault is rejected when the master password
     * contains only whitespace characters.
     *
     * <p>The service must recognize the password as blank and throw an
     * {@link IllegalArgumentException} before accessing vault storage,
     * attempting password verification, or deriving the master key.</p>
     */
    @Test
    void shouldRejectUnlockWhenMasterPasswordContainsOnlyWhitespace() {
        // Arrange
        char[] masterPassword = "     ".toCharArray();

        // Act
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> vaultService.unlockVault(masterPassword)
        );

        // Assert
        assertEquals(
                "Master password must not be null, empty or blank.",
                exception.getMessage()
        );

        // Verify that the vault storage was not accessed.
        assertEquals(0, fakeVaultStorage.existsCallCount);

        // Verify that password verification was not attempted.
        assertEquals(0, fakePasswordVerification.verifyPasswordCallCount);

        // Verify that the master key was not derived.
        assertEquals(0, fakeMasterKeyDerivation.deriveKeyCallCount);
    }


    /**
     * Verifies that vault unlocking is rejected when the metadata storage
     * reports that metadata exists but returns null when loading it.
     *
     * <p>This test simulates an inconsistent storage state. The service
     * must detect the invalid metadata and prevent password verification
     * and master key derivation.</p>
     */
    @Test
    void shouldRejectUnlockWhenLoadedMetadataIsNull() {

        // Arrange

        // Simulate an existing vault.
        fakeVaultStorage.vaultExists = true;

        // Force the metadata existence check to return true,
        // even though no metadata value is stored.
        fakeVaultMetadataStorage.forceMetadataExists = true;

        char[] password = "TestMasterPassword123!".toCharArray();


        // Act

        // Attempt to unlock the vault and capture the expected exception.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> vaultService.unlockVault(password)
        );


        // Assert

        // Verify that the service reports the invalid metadata state.
        assertEquals("Vault metadata is invalid.", exception.getMessage());

        // Verify that metadata loading was attempted exactly once.
        assertEquals(1, fakeVaultMetadataStorage.loadCallCount);

        // Password verification must not occur with invalid metadata.
        assertEquals(0, fakePasswordVerification.verifyPasswordCallCount);

        // Master key derivation must not occur with invalid metadata.
        assertEquals(0, fakeMasterKeyDerivation.deriveKeyCallCount);
    }


    /**
     * Verifies that an unexpected exception during password verification
     * is propagated and prevents master key derivation.
     *
     * <p>The test ensures that VaultService does not continue the
     * unlocking process when password verification fails unexpectedly.</p>
     */
    @Test
    void shouldPropagateExceptionWhenPasswordVerificationFails() {

        // Arrange

        // Configure an existing vault with valid metadata.
        byte[] salt = new byte[16];
        byte[] verifier = new byte[32];

        fakeVaultStorage.vaultExists = true;
        fakeVaultMetadataStorage.metadata = new VaultMetadata(salt, verifier);

        // Configure password verification to throw an unexpected exception.
        IllegalStateException verificationFailure =
                new IllegalStateException("Simulated verification failure.");

        fakePasswordVerification.verificationException = verificationFailure;

        char[] password = "TestMasterPassword123!".toCharArray();


        // Act

        // Attempt to unlock the vault and capture the propagated exception.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> vaultService.unlockVault(password)
        );


        // Assert

        // Verify that the original exception is propagated.
        assertSame(verificationFailure, exception);

        // Verify that password verification was attempted exactly once.
        assertEquals(1, fakePasswordVerification.verifyPasswordCallCount);

        // Verify that master key derivation was never attempted.
        assertEquals(0, fakeMasterKeyDerivation.deriveKeyCallCount);
    }



    /**
     * Verifies that temporary cryptographic metadata arrays are cleared
     * after a successful vault unlocking operation.
     *
     * <p>The test checks that VaultService clears its temporary salt
     * and password verifier copies without modifying the original
     * metadata stored in VaultMetadata.</p>
     */
    @Test
    void shouldClearTemporaryMetadataArraysAfterSuccessfulUnlock() {

        // Arrange

        // Prepare valid metadata using fictitious test data.
        byte[] salt = new byte[16];
        byte[] verifier = new byte[32];

        Arrays.fill(salt, (byte) 1);
        Arrays.fill(verifier, (byte) 2);

        VaultMetadata metadata = new VaultMetadata(salt, verifier);

        fakeVaultStorage.vaultExists = true;
        fakeVaultMetadataStorage.metadata = metadata;

        char[] password = "TestMasterPassword123!".toCharArray();


        // Act

        // Unlock the vault using the configured successful verification.
        VaultSession session = vaultService.unlockVault(password);


        // Assert

        // Verify that the vault session was successfully unlocked.
        assertTrue(session.isUnlocked());

        // Verify that the temporary salt array was cleared.
        assertArrayEquals(
                new byte[16],
                fakePasswordVerification.receivedSaltReference
        );

        // Verify that the temporary verifier array was cleared.
        assertArrayEquals(
                new byte[32],
                fakePasswordVerification.receivedExpectedVerifierReference
        );

        // Verify that the original metadata salt remains unchanged.
        assertArrayEquals(
                salt,
                metadata.salt()
        );

        // Verify that the original metadata verifier remains unchanged.
        assertArrayEquals(
                verifier,
                metadata.passwordVerifier()
        );
    }


    /**
     * Verifies that temporary cryptographic metadata arrays are cleared
     * when password verification fails.
     *
     * <p>The test ensures that VaultService clears its temporary salt
     * and password verifier copies even when the supplied password
     * is incorrect.</p>
     */
    @Test
    void shouldClearTemporaryMetadataArraysAfterFailedUnlock() {

        // Arrange

        // Prepare valid metadata using fictitious test data.
        byte[] salt = new byte[16];
        byte[] verifier = new byte[32];

        Arrays.fill(salt, (byte) 1);
        Arrays.fill(verifier, (byte) 2);

        VaultMetadata metadata = new VaultMetadata(salt, verifier);

        fakeVaultStorage.vaultExists = true;
        fakeVaultMetadataStorage.metadata = metadata;

        // Configure password verification to reject the supplied password.
        fakePasswordVerification.passwordMatches = false;

        char[] password = "IncorrectTestPassword123!".toCharArray();


        // Act

        // Attempt to unlock the vault and capture the expected exception.
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> vaultService.unlockVault(password)
        );


        // Assert

        // Verify that the service reports an incorrect master password.
        assertEquals("Incorrect master password.", exception.getMessage());

        // Verify that the temporary salt array was cleared.
        assertArrayEquals(
                new byte[16],
                fakePasswordVerification.receivedSaltReference
        );

        // Verify that the temporary verifier array was cleared.
        assertArrayEquals(
                new byte[32],
                fakePasswordVerification.receivedExpectedVerifierReference
        );

        // Verify that the original metadata salt remains unchanged.
        assertArrayEquals(salt, metadata.salt());

        // Verify that the original metadata verifier remains unchanged.
        assertArrayEquals(verifier, metadata.passwordVerifier());

        // Verify that master key derivation was never attempted.
        assertEquals(0, fakeMasterKeyDerivation.deriveKeyCallCount);
    }


    /**
     * Verifies that temporary cryptographic metadata arrays are cleared
     * when password verification throws an unexpected exception.
     *
     * <p>The test ensures that VaultService clears its temporary salt
     * and password verifier copies even when the verification component
     * fails unexpectedly.</p>
     */
    @Test
    void shouldClearTemporaryMetadataArraysWhenPasswordVerificationThrowsException() {
        // Arrange
        byte[] salt = new byte[16];
        byte[] verifier = new byte[32];

        Arrays.fill(salt, (byte) 1);
        Arrays.fill(verifier, (byte) 2);

        VaultMetadata metadata = new VaultMetadata(salt, verifier);

        fakeVaultStorage.vaultExists = true;
        fakeVaultMetadataStorage.metadata = metadata;

        IllegalStateException verificationException =
                new IllegalStateException("Simulated verification failure.");

        fakePasswordVerification.verificationException = verificationException;

        char[] password = "TestMasterPassword123!".toCharArray();

        // Act
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> vaultService.unlockVault(password)
        );

        // Assert
        assertSame(verificationException, exception);

        assertArrayEquals(
                new byte[16],
                fakePasswordVerification.receivedSaltReference
        );

        assertArrayEquals(
                new byte[32],
                fakePasswordVerification.receivedExpectedVerifierReference
        );

        assertArrayEquals(salt, metadata.salt());
        assertArrayEquals(verifier, metadata.passwordVerifier());

        assertEquals(1, fakePasswordVerification.verifyPasswordCallCount);
        assertEquals(0, fakeMasterKeyDerivation.deriveKeyCallCount);
    }


    /**
     * Verifies that the master key is not derived when loading vault
     * metadata fails.
     *
     * <p>The test ensures that VaultService stops the unlock process
     * immediately when metadata cannot be loaded.</p>
     */
    @Test
    void shouldNotDeriveMasterKeyWhenLoadingVaultMetadataFails() {
        // Arrange
        fakeVaultStorage.vaultExists = true;

        fakeVaultMetadataStorage.metadata = new VaultMetadata(
                new byte[16],
                new byte[32]
        );

        IOException loadingException =
                new IOException("Simulated metadata loading failure.");

        fakeVaultMetadataStorage.loadException = loadingException;

        char[] password = "TestMasterPassword123!".toCharArray();

        // Act
        UncheckedIOException exception = assertThrows(
                UncheckedIOException.class,
                () -> vaultService.unlockVault(password)
        );

        // Assert
        assertEquals("Failed to load vault metadata.", exception.getMessage());
        assertSame(loadingException, exception.getCause());

        assertEquals(1, fakeVaultMetadataStorage.loadCallCount);
        assertEquals(0, fakePasswordVerification.verifyPasswordCallCount);
        assertEquals(0, fakeMasterKeyDerivation.deriveKeyCallCount);
    }


    /**
     * Verifies that password-protected vault creation is rejected
     * when the vault file already exists.
     *
     * <p>No cryptographic material should be generated and no metadata
     * should be persisted when a vault already exists.</p>
     */
    @Test
    void shouldRejectPasswordProtectedVaultCreationWhenVaultAlreadyExists() {

        // Arrange
        fakeVaultStorage.vaultExists = true;

        char[] masterPassword = "TestMasterPassword123!".toCharArray();

        // Act
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> vaultService.createVault(masterPassword)
        );

        // Assert
        assertEquals("A vault already exists.", exception.getMessage());

        assertEquals(1, fakeVaultStorage.existsCallCount);
        assertEquals(0, fakeVaultMetadataStorage.existsCallCount);

        assertEquals(0, fakeSaltGenerator.generateSaltCallCount);
        assertEquals(0, fakePasswordVerifierGenerator.generateVerifierCallCount);

        assertEquals(0, fakeVaultMetadataStorage.saveCallCount);
        assertEquals(0, fakeVaultStorage.createEmptyVaultCallCount);
    }

    /**
     * Verifies that password-protected vault creation is rejected
     * when metadata already exists, even if the vault file does not.
     *
     * <p>This protects against creating a new vault over residual
     * metadata from a previous or incomplete creation operation.</p>
     */
    @Test
    void shouldRejectPasswordProtectedVaultCreationWhenMetadataAlreadyExists() {

        // Arrange
        fakeVaultMetadataStorage.forceMetadataExists = true;

        char[] masterPassword = "TestMasterPassword123!".toCharArray();

        // Act
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> vaultService.createVault(masterPassword)
        );

        // Assert
        assertEquals("Vault metadata already exists.", exception.getMessage());

        assertEquals(1, fakeVaultStorage.existsCallCount);
        assertEquals(1, fakeVaultMetadataStorage.existsCallCount);

        assertEquals(0, fakeSaltGenerator.generateSaltCallCount);
        assertEquals(0, fakePasswordVerifierGenerator.generateVerifierCallCount);

        assertEquals(0, fakeVaultMetadataStorage.saveCallCount);
        assertEquals(0, fakeVaultStorage.createEmptyVaultCallCount);
    }

    /**
     * Verifies that basic vault creation is rejected when metadata
     * already exists, even if the vault file does not.
     *
     * <p>The service must check both storage locations before generating
     * a salt or attempting to create the vault.</p>
     */
    @Test
    void shouldRejectBasicVaultCreationWhenMetadataAlreadyExists() {

        // Arrange
        fakeVaultMetadataStorage.forceMetadataExists = true;

        // Act
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> vaultService.createVault()
        );

        // Assert
        assertEquals("Vault metadata already exists.", exception.getMessage());

        assertEquals(1, fakeVaultStorage.existsCallCount);
        assertEquals(1, fakeVaultMetadataStorage.existsCallCount);

        assertEquals(0, fakeSaltGenerator.generateSaltCallCount);
        assertEquals(0, fakeVaultStorage.createEmptyVaultCallCount);
    }

    /**
     * Verifies that basic vault creation is rejected when the vault
     * file already exists.
     *
     * <p>The metadata existence check and all creation operations
     * must be skipped when the vault file is already present.</p>
     */
    @Test
    void shouldRejectBasicVaultCreationWhenVaultAlreadyExists() {

        // Arrange
        fakeVaultStorage.vaultExists = true;

        // Act
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> vaultService.createVault()
        );

        // Assert
        assertEquals("A vault already exists.", exception.getMessage());

        assertEquals(1, fakeVaultStorage.existsCallCount);
        assertEquals(0, fakeVaultMetadataStorage.existsCallCount);

        assertEquals(0, fakeSaltGenerator.generateSaltCallCount);
        assertEquals(0, fakeVaultStorage.createEmptyVaultCallCount);
    }



    /**
     * Verifies that vaultExists returns true when both the vault file
     * and its authentication metadata exist.
     *
     * <p>A complete vault requires both storage components to be present.
     * The service must therefore report that the vault exists only when
     * both existence checks return true.</p>
     */
    @Test
    void shouldReturnTrueWhenVaultAndMetadataExist() {

        // Arrange

        // Configure the fake vault storage to indicate that the vault exists.
        fakeVaultStorage.vaultExists = true;

        // Configure the fake metadata storage to indicate that metadata exists.
        fakeVaultMetadataStorage.forceMetadataExists = true;

        // Act

        // Check whether a complete vault exists.
        boolean result = vaultService.vaultExists();

        // Assert

        // Verify that the service reports that the complete vault exists.
        assertTrue(result);

        // Verify that vault storage was checked exactly once.
        assertEquals(1, fakeVaultStorage.existsCallCount);

        // Verify that metadata storage was checked exactly once.
        assertEquals(1, fakeVaultMetadataStorage.existsCallCount);
    }

    /**
     * Verifies that vaultExists returns false when the vault file exists
     * but its authentication metadata does not exist.
     */
    @Test
    void shouldReturnFalseWhenVaultExistsButMetadataDoesNotExist() {

        // Arrange

        // Configure the fake vault storage to indicate that the vault exists.
        fakeVaultStorage.vaultExists = true;

        // Ensure that no authentication metadata exists.
        fakeVaultMetadataStorage.forceMetadataExists = false;
        fakeVaultMetadataStorage.metadata = null;

        // Act

        // Check whether a complete vault exists.
        boolean result = vaultService.vaultExists();

        // Assert

        // Verify that the incomplete vault is not considered to exist.
        assertFalse(result);

        // Verify that both storage locations were checked exactly once.
        assertEquals(1, fakeVaultStorage.existsCallCount);
        assertEquals(1, fakeVaultMetadataStorage.existsCallCount);
    }

    /**
     * Verifies that vaultExists returns false when authentication metadata
     * exists but the vault file does not exist.
     */
    @Test
    void shouldReturnFalseWhenMetadataExistsButVaultDoesNotExist() {

        // Arrange

        // Configure the fake vault storage to indicate that no vault exists.
        fakeVaultStorage.vaultExists = false;

        // Configure the fake metadata storage to indicate that metadata exists.
        fakeVaultMetadataStorage.forceMetadataExists = true;

        // Act

        // Check whether a complete vault exists.
        boolean result = vaultService.vaultExists();

        // Assert

        // Verify that the incomplete vault is not considered to exist.
        assertFalse(result);

        // Verify that both storage locations were checked exactly once.
        assertEquals(1, fakeVaultStorage.existsCallCount);
        assertEquals(1, fakeVaultMetadataStorage.existsCallCount);
    }

    /**
     * Verifies that vaultExists returns false when neither the vault file
     * nor its authentication metadata exists.
     */
    @Test
    void shouldReturnFalseWhenVaultAndMetadataDoNotExist() {

        // Arrange

        // Configure the fake vault storage to indicate that no vault exists.
        fakeVaultStorage.vaultExists = false;

        // Ensure that no authentication metadata exists.
        fakeVaultMetadataStorage.forceMetadataExists = false;
        fakeVaultMetadataStorage.metadata = null;

        // Act

        // Check whether a complete vault exists.
        boolean result = vaultService.vaultExists();

        // Assert

        // Verify that the service reports that no complete vault exists.
        assertFalse(result);

        // Verify that both storage locations were checked exactly once.
        assertEquals(1, fakeVaultStorage.existsCallCount);
        assertEquals(1, fakeVaultMetadataStorage.existsCallCount);
    }




}
