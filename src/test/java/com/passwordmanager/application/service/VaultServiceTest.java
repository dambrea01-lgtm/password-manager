
package com.passwordmanager.application.service;

import com.passwordmanager.application.port.SaltGenerator;
import com.passwordmanager.application.port.VaultStorage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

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
     * Service under test.
     */
    private VaultService vaultService;

    /**
     * Initializes the fake dependencies and the service before each test.
     */
    @BeforeEach
    void setUp() {

        // Create fresh fake dependencies for each test.
        fakeVaultStorage = new FakeVaultStorage();
        fakeSaltGenerator = new FakeSaltGenerator();

        // Inject the fake dependencies into the service.
        vaultService = new VaultService(
                fakeVaultStorage,
                fakeSaltGenerator
        );
    }

    /**
     * Fake storage implementation used to observe storage operations.
     */
    private static class FakeVaultStorage implements VaultStorage {

        /**
         * Optional I/O exception used to simulate a storage failure.
         */
        private IOException creationException;

        /**
         * Indicates whether a vault already exists.
         */
        private boolean vaultExists;

        /**
         * Stores the salt received when creating an empty vault.
         */
        private byte[] savedSalt;

        /**
         * Counts how many times the vault existence check is performed.
         */
        private int existsCallCount;

        /**
         * Counts how many times an empty vault creation is requested.
         */
        private int createEmptyVaultCallCount;

        @Override
        public boolean exists() {

            // Record the invocation so tests can verify that the service
            // checks for an existing vault before attempting to create one.
            existsCallCount++;

            // Return the configurable state of the fake storage.
            return vaultExists;
        }

        @Override
        public void createEmptyVault(byte[] salt) throws IOException {

            // Record the invocation so tests can verify whether vault creation
            // was requested and how many times it happened.
            createEmptyVaultCallCount++;

            // Simulate a storage failure when an exception has been configured.
            // Throwing the configured exception allows tests to verify how
            // VaultService handles persistence errors.
            if (creationException != null) {
                throw creationException;
            }

            // Keep a defensive copy of the supplied salt.
            // This prevents later modifications to the original array
            // from changing the value observed by the test.
            savedSalt = salt.clone();
        }

        /**
         * Deletes the vault stored by this fake implementation.
         *
         * <p>Resets the simulated storage state so that subsequent
         * existence checks report that no vault is present.</p>
         *
         * @throws IOException if a simulated storage error occurs
         */
        @Override
        public void delete() throws IOException {

            // Mark the vault as no longer existing.
            vaultExists = false;

            // Remove the salt retained by the fake storage.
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
         * Predictable salt returned by this fake generator.
         */
        private final byte[] generatedSalt = new byte[16];

        /**
         * Counts how many times salt generation is requested.
         */
        private int generateSaltCallCount;

        /**
         * Optional salt returned by the fake generator.
         * When null, the fake returns the default generated salt.
         */
        private byte[] saltToReturn;

        /**
         * Indicates whether the fake should return a null salt.
         */
        private boolean returnNullSalt;

        /**
         * Generates and returns a salt according to the configuration of this fake
         * salt generator.
         *
         * <p>This method simulates the behavior of the {@link SaltGenerator}
         * application port. It allows unit tests to control the salt returned
         * by the fake implementation and to simulate both valid and invalid
         * generator results.</p>
         *
         * <p>The method supports three possible behaviors:</p>
         * <ul>
         *     <li>If {@code returnNullSalt} is {@code true}, the method returns
         *     {@code null} to simulate a salt generation failure.</li>
         *     <li>If {@code customSalt} is not {@code null}, the method returns
         *     a defensive copy of the configured custom salt. This allows tests
         *     to simulate salts with invalid lengths.</li>
         *     <li>Otherwise, the method returns a defensive copy of the default
         *     16-byte salt, representing a valid salt for the application.</li>
         * </ul>
         *
         * <p>The invocation counter is incremented every time this method is called.
         * This allows unit tests to verify whether salt generation was requested
         * and how many times the application service invoked this dependency.</p>
         *
         * <p>Defensive copies are returned to prevent callers from modifying
         * the internal byte arrays maintained by this fake implementation.
         * This keeps the test data isolated and predictable.</p>
         *
         * @return a defensive copy of the configured salt, the default 16-byte
         *         salt, or {@code null} when null-result simulation is enabled
         */
        @Override
        public byte[] generateSalt() {

            // Record the invocation so tests can verify how often salt generation occurs.
            generateSaltCallCount++;

            // Simulate an invalid null result when requested.
            if (returnNullSalt) {
                return null;
            }

            // Return a defensive copy of the custom salt when configured.
            if (customSalt != null) {
                return customSalt.clone();
            }

            // Return a defensive copy of the default 16-byte salt.
            return generatedSalt.clone();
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
                () -> new VaultService(null, saltGenerator)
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
                () -> new VaultService(vaultStorage, null)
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


}
