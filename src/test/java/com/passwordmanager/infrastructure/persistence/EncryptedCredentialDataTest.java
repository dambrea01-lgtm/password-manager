package com.passwordmanager.infrastructure.persistence;

// Import JUnit's @Test annotation to identify test methods.
import org.junit.jupiter.api.Test;

// Import UUID to create unique identifiers for test credentials.
import java.util.UUID;

// Import static assertions to verify expected test results.
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the EncryptedCredentialData record.
 *
 * <p>These tests verify constructor validation and defensive copying
 * of encrypted credential data.</p>
 */
class EncryptedCredentialDataTest {

    /**
     * Verifies that an EncryptedCredentialData record can be created
     * successfully when all required values are valid.
     *
     * <p>Arrange: Create a valid UUID and encrypted data array.</p>
     * <p>Act: Construct the EncryptedCredentialData record.</p>
     * <p>Assert: Verify that both values are stored correctly.</p>
     */
    @Test
    void shouldCreateEncryptedCredentialDataWhenValuesAreValid() {

        // Arrange: Generate a unique identifier for the encrypted credential.
        UUID id = UUID.randomUUID();

        // Arrange: Create sample encrypted data for testing purposes.
        byte[] encryptedData = {10, 20, 30, 40};

        // Act: Create the record using the valid test values.
        EncryptedCredentialData credentialData =
                new EncryptedCredentialData(id, encryptedData);

        // Assert: Verify that the identifier is stored correctly.
        assertEquals(id, credentialData.id());

        // Assert: Verify that the encrypted data has the expected contents.
        assertArrayEquals(encryptedData, credentialData.encryptedData());
    }

    /**
     * Verifies that the constructor rejects a null identifier.
     *
     * <p>Arrange: Prepare a null identifier and valid encrypted data.</p>
     * <p>Act: Attempt to construct the record.</p>
     * <p>Assert: Verify that an IllegalArgumentException is thrown.</p>
     */
    @Test
    void shouldRejectNullIdWhenCreatingEncryptedCredentialData() {

        // Arrange: Prepare valid encrypted data.
        byte[] encryptedData = {10, 20, 30, 40};

        // Act and Assert: Verify that construction fails when the ID is null.
        assertThrows(
                IllegalArgumentException.class,
                () -> new EncryptedCredentialData(null, encryptedData)
        );
    }

    /**
     * Verifies that the constructor rejects null encrypted data.
     *
     * <p>Arrange: Prepare a valid identifier and null encrypted data.</p>
     * <p>Act: Attempt to construct the record.</p>
     * <p>Assert: Verify that an IllegalArgumentException is thrown.</p>
     */
    @Test
    void shouldRejectNullEncryptedDataWhenCreatingEncryptedCredentialData() {

        // Arrange: Generate a valid identifier for the credential.
        UUID id = UUID.randomUUID();

        // Act and Assert: Verify that construction fails when encrypted data is null.
        assertThrows(
                IllegalArgumentException.class,
                () -> new EncryptedCredentialData(id, null)
        );
    }

    /**
     * Verifies that the constructor creates a defensive copy of the
     * encrypted data array.
     *
     * <p>Arrange: Create an encrypted data array and construct the record.</p>
     * <p>Act: Modify the original array after construction.</p>
     * <p>Assert: Verify that the record retains the original data.</p>
     */
    @Test
    void shouldCreateDefensiveCopyWhenConstructingEncryptedCredentialData() {

        // Arrange: Create the original encrypted data array.
        UUID id = UUID.randomUUID();
        byte[] encryptedData = {10, 20, 30, 40};

        // Arrange: Create the record using the original array.
        EncryptedCredentialData credentialData =
                new EncryptedCredentialData(id, encryptedData);

        // Act: Modify the original array after constructing the record.
        encryptedData[0] = 99;

        // Assert: Verify that the record still contains the original value.
        assertArrayEquals(
                new byte[]{10, 20, 30, 40},
                credentialData.encryptedData()
        );
    }

    /**
     * Verifies that the encryptedData accessor returns a defensive copy.
     *
     * <p>Arrange: Create a record containing encrypted data.</p>
     * <p>Act: Retrieve the data array and modify the returned array.</p>
     * <p>Assert: Verify that the internal data remains unchanged.</p>
     */
    @Test
    void shouldReturnDefensiveCopyWhenAccessingEncryptedData() {

        // Arrange: Create a valid identifier and encrypted data.
        UUID id = UUID.randomUUID();
        byte[] encryptedData = {10, 20, 30, 40};

        // Arrange: Construct the record with the test data.
        EncryptedCredentialData credentialData =
                new EncryptedCredentialData(id, encryptedData);

        // Act: Retrieve the encrypted data through the record accessor.
        byte[] retrievedData = credentialData.encryptedData();

        // Act: Modify the retrieved array.
        retrievedData[0] = 99;

        // Assert: Verify that the internal data remains unchanged.
        assertArrayEquals(
                new byte[]{10, 20, 30, 40},
                credentialData.encryptedData()
        );
    }

    /**
     * Verifies that consecutive calls to the encryptedData accessor
     * return different array instances.
     *
     * <p>Arrange: Create a record containing encrypted data.</p>
     * <p>Act: Retrieve the encrypted data twice.</p>
     * <p>Assert: Verify that both returned arrays are different instances
     * but contain identical values.</p>
     */
    @Test
    void shouldReturnDifferentArrayInstancesWhenAccessingEncryptedData() {

        // Arrange: Create a valid identifier and encrypted data.
        UUID id = UUID.randomUUID();
        byte[] encryptedData = {10, 20, 30, 40};

        // Arrange: Construct the record.
        EncryptedCredentialData credentialData =
                new EncryptedCredentialData(id, encryptedData);

        // Act: Retrieve the encrypted data twice.
        byte[] firstCopy = credentialData.encryptedData();
        byte[] secondCopy = credentialData.encryptedData();

        // Assert: Verify that both arrays are different instances.
        assertNotSame(firstCopy, secondCopy);

        // Assert: Verify that both arrays contain the same data.
        assertArrayEquals(firstCopy, secondCopy);
    }

}