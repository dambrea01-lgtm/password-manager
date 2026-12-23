
package com.passwordmanager.application.port;

import com.passwordmanager.domain.model.VaultMetadata;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for the VaultMetadataStorage application port.
 *
 * <p>These tests verify the expected behavior of metadata storage
 * implementations through a controlled fake implementation.</p>
 */
class VaultMetadataStorageTest {

    /**
     * Verifies that exists() returns false when no metadata is stored.
     *
     * <p>Arrange: Create a fake storage without stored metadata.</p>
     *
     * <p>Act: Call the exists() method.</p>
     *
     * <p>Assert: Verify that the result is false.</p>
     */
    @Test
    void shouldReturnFalseWhenMetadataDoesNotExist() {

        // Arrange

        // Create a fake storage that initially contains no metadata.
        FakeVaultMetadataStorage storage = new FakeVaultMetadataStorage();

        // Act

        // Check whether metadata exists in the fake storage.
        boolean metadataExists = storage.exists();

        // Assert

        // Verify that the storage reports that metadata does not exist.
        assertFalse(metadataExists);
    }

    /**
     * Simple fake implementation of VaultMetadataStorage for testing.
     *
     * <p>This implementation stores metadata in memory instead of
     * writing it to a physical file.</p>
     */
    private static class FakeVaultMetadataStorage implements VaultMetadataStorage {

        private VaultMetadata metadata;

        /**
         * Checks whether metadata has been stored in memory.
         *
         * @return true if metadata exists, false otherwise
         */
        @Override
        public boolean exists() {

            // Metadata exists only when a value has been stored.
            return metadata != null;
        }

        /**
         * Stores metadata in memory.
         *
         * @param metadata the metadata to store
         * @throws IOException if a persistence error occurs
         */
        @Override
        public void save(VaultMetadata metadata) throws IOException {

            this.metadata = java.util.Objects.requireNonNull(
                    metadata,
                    "VaultMetadata must not be null."
            );
        }

        /**
         * Retrieves metadata from memory.
         *
         * @return the stored metadata
         * @throws IOException if metadata cannot be retrieved
         */
        @Override
        public VaultMetadata load() throws IOException {

            return metadata;
        }

        /**
         * Deletes the metadata stored in memory.
         *
         * <p>Setting the metadata reference to null simulates
         * deleting the persisted metadata file.</p>
         *
         * @throws IOException if a persistence error occurs
         */
        @Override
        public void delete() throws IOException {

            // Remove the stored metadata from memory.
            metadata = null;
        }
    }


    /**
     * Verifies that exists() returns true after metadata has been stored.
     *
     * <p>Arrange: Create a fake storage and valid vault metadata.</p>
     *
     * <p>Act: Store the metadata and check whether it exists.</p>
     *
     * <p>Assert: Verify that the result is true.</p>
     */
    @Test
    void shouldReturnTrueWhenMetadataExists() throws IOException {

        // Arrange

        // Create an empty fake metadata storage.
        FakeVaultMetadataStorage storage = new FakeVaultMetadataStorage();

        // Create valid security metadata.
        VaultMetadata metadata = new VaultMetadata(
                new byte[16],
                new byte[32]
        );

        // Act

        // Store the metadata in the fake storage.
        storage.save(metadata);

        // Check whether metadata exists.
        boolean metadataExists = storage.exists();

        // Assert

        // Verify that the storage reports that metadata exists.
        assertTrue(metadataExists);
    }


    /**
     * Verifies that metadata can be saved and subsequently retrieved.
     *
     * <p>Arrange: Create a fake storage and valid vault metadata.</p>
     *
     * <p>Act: Save the metadata and retrieve it from storage.</p>
     *
     * <p>Assert: Verify that the retrieved metadata contains the
     * original salt and password verifier.</p>
     *
     * @throws IOException if a storage operation fails
     */
    @Test
    void shouldSaveMetadataSuccessfully() throws IOException {

        // Arrange

        // Create a fake metadata storage.
        FakeVaultMetadataStorage storage = new FakeVaultMetadataStorage();

        // Create valid security metadata with known values.
        byte[] salt = new byte[16];
        salt[0] = 10;

        byte[] passwordVerifier = new byte[32];
        passwordVerifier[0] = 20;

        VaultMetadata metadata = new VaultMetadata(salt, passwordVerifier);

        // Act

        // Save the metadata.
        storage.save(metadata);

        // Retrieve the saved metadata.
        VaultMetadata retrievedMetadata = storage.load();

        // Assert

        // Verify that the retrieved salt matches the original salt.
        assertArrayEquals(salt, retrievedMetadata.salt());

        // Verify that the retrieved verifier matches the original verifier.
        assertArrayEquals(
                passwordVerifier,
                retrievedMetadata.passwordVerifier()
        );
    }



    /**
     * Verifies that load() returns null when no metadata has been stored.
     *
     * <p>Arrange: Create a fake storage without metadata.</p>
     *
     * <p>Act: Attempt to retrieve metadata.</p>
     *
     * <p>Assert: Verify that the returned value is null.</p>
     */
    @Test
    void shouldReturnNullWhenMetadataDoesNotExist() throws IOException {

        // Arrange

        // Create a fake storage that contains no metadata.
        FakeVaultMetadataStorage storage = new FakeVaultMetadataStorage();

        // Act

        // Attempt to retrieve metadata from the empty storage.
        VaultMetadata retrievedMetadata = storage.load();

        // Assert

        // Verify that no metadata is returned when storage is empty.
        assertNull(retrievedMetadata);
    }



    /**
     * Verifies that saving new metadata replaces previously stored metadata.
     *
     * <p>Arrange: Create a fake storage and two different metadata instances.</p>
     *
     * <p>Act: Save the first metadata instance, then save the second one.</p>
     *
     * <p>Assert: Verify that loading metadata returns the second instance's
     * values rather than the first instance's values.</p>
     *
     * @throws IOException if a storage operation fails
     */
    @Test
    void shouldReplacePreviouslyStoredMetadataWhenSavingNewMetadata()
            throws IOException {

        // Arrange

        // Create an empty fake metadata storage.
        FakeVaultMetadataStorage storage = new FakeVaultMetadataStorage();

        // Create the first metadata instance with known values.
        byte[] firstSalt = new byte[16];
        firstSalt[0] = 10;

        byte[] firstVerifier = new byte[32];
        firstVerifier[0] = 20;

        VaultMetadata firstMetadata =
                new VaultMetadata(firstSalt, firstVerifier);

        // Create a second metadata instance with different values.
        byte[] secondSalt = new byte[16];
        secondSalt[0] = 30;

        byte[] secondVerifier = new byte[32];
        secondVerifier[0] = 40;

        VaultMetadata secondMetadata =
                new VaultMetadata(secondSalt, secondVerifier);

        // Act

        // Store the first metadata instance.
        storage.save(firstMetadata);

        // Replace the previously stored metadata with the second instance.
        storage.save(secondMetadata);

        // Retrieve the currently stored metadata.
        VaultMetadata retrievedMetadata = storage.load();

        // Assert

        // Verify that the second salt has replaced the first salt.
        assertArrayEquals(secondSalt, retrievedMetadata.salt());

        // Verify that the second password verifier has replaced the first.
        assertArrayEquals(secondVerifier, retrievedMetadata.passwordVerifier());
    }



    /**
     * Verifies that save() rejects null metadata.
     *
     * <p>Saving null metadata would leave the storage in an invalid
     * or ambiguous state. Implementations should reject this input.</p>
     *
     * <p>Arrange: Create an empty fake metadata storage.</p>
     *
     * <p>Act: Attempt to save null metadata.</p>
     *
     * <p>Assert: Verify that a NullPointerException is thrown.</p>
     */
    @Test
    void shouldThrowNullPointerExceptionWhenSavingNullMetadata() {

        // Arrange

        // Create an empty fake metadata storage.
        FakeVaultMetadataStorage storage = new FakeVaultMetadataStorage();

        // Act and Assert

        // Verify that saving null metadata is rejected.
        assertThrows(
                NullPointerException.class,
                () -> storage.save(null)
        );
    }


    /**
     * Verifies that previously stored metadata remains unchanged
     * when an attempt to save null metadata is made.
     *
     * <p>Arrange: Store valid metadata in the fake storage.</p>
     *
     * <p>Act: Attempt to replace the stored metadata with null.</p>
     *
     * <p>Assert: Verify that a NullPointerException is thrown and
     * the original metadata remains unchanged.</p>
     */
    @Test
    void shouldPreservePreviouslyStoredMetadataWhenSavingNullMetadata()
            throws IOException {

        // Arrange

        // Create a fake metadata storage.
        FakeVaultMetadataStorage storage = new FakeVaultMetadataStorage();

        // Create valid metadata with known values.
        byte[] salt = new byte[16];
        salt[0] = 10;

        byte[] passwordVerifier = new byte[32];
        passwordVerifier[0] = 20;

        VaultMetadata originalMetadata =
                new VaultMetadata(salt, passwordVerifier);

        // Store the original metadata.
        storage.save(originalMetadata);

        // Act and Assert

        // Verify that attempting to save null metadata throws an exception.
        assertThrows(
                NullPointerException.class,
                () -> storage.save(null)
        );

        // Retrieve the metadata after the failed operation.
        VaultMetadata retrievedMetadata = storage.load();

        // Verify that the original salt remains unchanged.
        assertArrayEquals(salt, retrievedMetadata.salt());

        // Verify that the original password verifier remains unchanged.
        assertArrayEquals(
                passwordVerifier,
                retrievedMetadata.passwordVerifier()
        );
    }


    /**
     * Verifies that multiple load() calls return the same stored metadata.
     *
     * <p>Arrange: Create a fake storage and save valid metadata.</p>
     *
     * <p>Act: Retrieve the metadata twice.</p>
     *
     * <p>Assert: Verify that both results contain identical salt and
     * password verifier values.</p>
     *
     * @throws IOException if a storage operation fails
     */
    @Test
    void shouldReturnSameMetadataWhenLoadingMultipleTimes() throws IOException {

        // Arrange

        // Create a fake metadata storage.
        FakeVaultMetadataStorage storage = new FakeVaultMetadataStorage();

        // Create valid metadata with known values.
        byte[] salt = new byte[16];
        salt[0] = 10;

        byte[] passwordVerifier = new byte[32];
        passwordVerifier[0] = 20;

        VaultMetadata metadata = new VaultMetadata(salt, passwordVerifier);

        // Save the metadata.
        storage.save(metadata);

        // Act

        // Retrieve the metadata for the first time.
        VaultMetadata firstLoad = storage.load();

        // Retrieve the metadata for the second time.
        VaultMetadata secondLoad = storage.load();

        // Assert

        // Verify that both retrieved salts contain identical values.
        assertArrayEquals(firstLoad.salt(), secondLoad.salt());

        // Verify that both retrieved verifiers contain identical values.
        assertArrayEquals(
                firstLoad.passwordVerifier(),
                secondLoad.passwordVerifier()
        );
    }


}
