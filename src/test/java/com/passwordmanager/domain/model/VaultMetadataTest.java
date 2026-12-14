
package com.passwordmanager.domain.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Unit tests for the VaultMetadata domain model.
 *
 * <p>These tests verify the validation and defensive-copying behavior
 * of the security metadata associated with a password vault.</p>
 */
class VaultMetadataTest {

    /**
     * Verifies that VaultMetadata can be created successfully
     * when valid salt and password verifier arrays are provided.
     *
     * <p>The salt must contain exactly 16 bytes, while the password
     * verifier must contain exactly 32 bytes.</p>
     *
     * <p>Arrange: Create valid salt and password verifier arrays.</p>
     * <p>Act: Construct a new VaultMetadata instance.</p>
     * <p>Assert: Verify that the object exists and preserves both values.</p>
     */
    @Test
    void shouldCreateVaultMetadataWithValidValues() {

        // Arrange

        // Create a valid 16-byte salt.
        byte[] salt = new byte[16];

        // Create a valid 32-byte password verifier.
        byte[] passwordVerifier = new byte[32];

        // Act

        // Construct the metadata object using valid cryptographic data.
        VaultMetadata metadata = new VaultMetadata(salt, passwordVerifier);

        // Assert

        // Verify that the metadata object was successfully created.
        assertNotNull(metadata);

        // Verify that the stored salt matches the original value.
        assertArrayEquals(salt, metadata.salt());

        // Verify that the stored password verifier matches the original value.
        assertArrayEquals(passwordVerifier, metadata.passwordVerifier());
    }


    /**
     * Verifies that the constructor rejects a null salt.
     *
     * <p>A salt is mandatory because it is required for deriving
     * the master encryption key. Creating metadata without a salt
     * would result in invalid security information.</p>
     *
     * <p>Arrange: Prepare a null salt and a valid password verifier.</p>
     * <p>Act: Attempt to construct VaultMetadata.</p>
     * <p>Assert: Verify that a NullPointerException is thrown.</p>
     */
    @Test
    void shouldThrowNullPointerExceptionWhenSaltIsNull() {

        // Arrange

        // Provide a null salt to simulate invalid metadata.
        byte[] salt = null;

        // Provide a valid 32-byte password verifier.
        byte[] passwordVerifier = new byte[32];

        // Act and Assert

        // Verify that the constructor rejects the null salt.
        assertThrows(
                NullPointerException.class,
                () -> new VaultMetadata(salt, passwordVerifier)
        );
    }


    /**
     * Verifies that the constructor rejects a null password verifier.
     *
     * <p>The password verifier is mandatory because it allows the
     * application to validate future master password attempts
     * without storing the original password.</p>
     *
     * <p>Arrange: Prepare a valid salt and a null password verifier.</p>
     * <p>Act: Attempt to construct VaultMetadata.</p>
     * <p>Assert: Verify that a NullPointerException is thrown.</p>
     */
    @Test
    void shouldThrowNullPointerExceptionWhenPasswordVerifierIsNull() {

        // Arrange

        // Provide a valid 16-byte cryptographic salt.
        byte[] salt = new byte[16];

        // Provide a null password verifier to simulate invalid metadata.
        byte[] passwordVerifier = null;

        // Act and Assert

        // Verify that the constructor rejects the null password verifier.
        assertThrows(
                NullPointerException.class,
                () -> new VaultMetadata(salt, passwordVerifier)
        );
    }


    /**
     * Verifies that the constructor rejects a salt with an invalid length.
     *
     * <p>The salt must contain exactly 16 bytes to comply with the
     * cryptographic requirements established by the application.</p>
     *
     * <p>Arrange: Prepare a salt containing only 15 bytes and a valid
     * 32-byte password verifier.</p>
     *
     * <p>Act: Attempt to construct VaultMetadata.</p>
     *
     * <p>Assert: Verify that an IllegalArgumentException is thrown.</p>
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenSaltHasInvalidLength() {

        // Arrange

        // Create a salt with 15 bytes instead of the required 16.
        byte[] salt = new byte[15];

        // Create a valid 32-byte password verifier.
        byte[] passwordVerifier = new byte[32];

        // Act and Assert

        // Verify that the constructor rejects the invalid salt length.
        assertThrows(
                IllegalArgumentException.class,
                () -> new VaultMetadata(salt, passwordVerifier)
        );
    }


    /**
     * Verifies that the constructor rejects a password verifier
     * with an invalid length.
     *
     * <p>The password verifier must contain exactly 32 bytes,
     * corresponding to a 256-bit cryptographic value.</p>
     *
     * <p>Arrange: Prepare a valid 16-byte salt and a password verifier
     * containing only 31 bytes.</p>
     *
     * <p>Act: Attempt to construct VaultMetadata.</p>
     *
     * <p>Assert: Verify that an IllegalArgumentException is thrown.</p>
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenPasswordVerifierHasInvalidLength() {

        // Arrange

        // Create a valid 16-byte cryptographic salt.
        byte[] salt = new byte[16];

        // Create a password verifier with 31 bytes instead of the required 32.
        byte[] passwordVerifier = new byte[31];

        // Act and Assert

        // Verify that the constructor rejects the invalid verifier length.
        assertThrows(
                IllegalArgumentException.class,
                () -> new VaultMetadata(salt, passwordVerifier)
        );
    }


    /**
     * Verifies that the salt accessor returns a defensive copy.
     *
     * <p>Modifying the returned array must not affect the internal
     * salt stored inside the VaultMetadata instance.</p>
     *
     * <p>Arrange: Create valid metadata using a salt with known values.</p>
     *
     * <p>Act: Retrieve the salt and modify the returned array.</p>
     *
     * <p>Assert: Verify that the original salt stored in the metadata
     * remains unchanged.</p>
     */
    @Test
    void shouldReturnDefensiveCopyOfSalt() {

        // Arrange

        // Create a salt containing known values.
        byte[] salt = new byte[16];
        salt[0] = 10;

        // Create a valid password verifier.
        byte[] passwordVerifier = new byte[32];

        // Construct the metadata object.
        VaultMetadata metadata = new VaultMetadata(salt, passwordVerifier);

        // Act

        // Retrieve a copy of the internally stored salt.
        byte[] retrievedSalt = metadata.salt();

        // Modify the retrieved array.
        retrievedSalt[0] = 99;

        // Assert

        // Verify that modifying the returned array did not affect
        // the original salt stored inside VaultMetadata.
        assertArrayEquals(salt, metadata.salt());
    }


    /**
     * Verifies that the passwordVerifier accessor returns a defensive copy.
     *
     * <p>Modifying the returned array must not affect the internal
     * password verifier stored inside the VaultMetadata instance.</p>
     *
     * <p>Arrange: Create valid metadata using a verifier with known values.</p>
     *
     * <p>Act: Retrieve the verifier and modify the returned array.</p>
     *
     * <p>Assert: Verify that the original verifier stored in the metadata
     * remains unchanged.</p>
     */
    @Test
    void shouldReturnDefensiveCopyOfPasswordVerifier() {

        // Arrange

        // Create a valid 16-byte cryptographic salt.
        byte[] salt = new byte[16];

        // Create a verifier containing a known value.
        byte[] passwordVerifier = new byte[32];
        passwordVerifier[0] = 10;

        // Construct the metadata object.
        VaultMetadata metadata = new VaultMetadata(salt, passwordVerifier);

        // Act

        // Retrieve a defensive copy of the stored password verifier.
        byte[] retrievedVerifier = metadata.passwordVerifier();

        // Modify the retrieved array.
        retrievedVerifier[0] = 99;

        // Assert

        // Verify that the internal password verifier remains unchanged.
        assertArrayEquals(passwordVerifier, metadata.passwordVerifier());
    }



    /**
     * Verifies that the constructor creates defensive copies of both
     * input arrays.
     *
     * <p>Changes made to the original arrays after construction must
     * not affect the metadata stored internally.</p>
     *
     * <p>Arrange: Create valid salt and password verifier arrays.</p>
     *
     * <p>Act: Construct VaultMetadata and modify both original arrays.</p>
     *
     * <p>Assert: Verify that the metadata retains the original values.</p>
     */
    @Test
    void shouldCreateDefensiveCopiesOfInputArrays() {

        // Arrange

        // Create a salt containing a known value.
        byte[] salt = new byte[16];
        salt[0] = 10;

        // Create a password verifier containing a known value.
        byte[] passwordVerifier = new byte[32];
        passwordVerifier[0] = 20;

        // Construct the metadata object.
        VaultMetadata metadata = new VaultMetadata(salt, passwordVerifier);

        // Act

        // Modify the original salt array after construction.
        salt[0] = 99;

        // Modify the original password verifier array after construction.
        passwordVerifier[0] = 88;

        // Assert

        // Verify that the internally stored salt retains its original value.
        assertArrayEquals(createExpectedSalt(), metadata.salt());

        // Verify that the internally stored verifier retains its original value.
        assertArrayEquals(
                createExpectedPasswordVerifier(),
                metadata.passwordVerifier()
        );
    }

    /**
     * Creates the expected salt used to verify defensive copying.
     *
     * @return a 16-byte salt with its first byte set to 10
     */
    private byte[] createExpectedSalt() {

        byte[] expectedSalt = new byte[16];
        expectedSalt[0] = 10;

        return expectedSalt;
    }

    /**
     * Creates the expected password verifier used to verify defensive copying.
     *
     * @return a 32-byte verifier with its first byte set to 20
     */
    private byte[] createExpectedPasswordVerifier() {

        byte[] expectedVerifier = new byte[32];
        expectedVerifier[0] = 20;

        return expectedVerifier;
    }



    /**
     * Verifies that the constructor rejects a salt containing
     * more than the required 16 bytes.
     *
     * <p>Accepting a salt with an unexpected length could lead to
     * inconsistent cryptographic metadata.</p>
     *
     * <p>Arrange: Prepare a 17-byte salt and a valid password verifier.</p>
     *
     * <p>Act: Attempt to construct VaultMetadata.</p>
     *
     * <p>Assert: Verify that an IllegalArgumentException is thrown.</p>
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenSaltExceedsRequiredLength() {

        // Arrange

        // Create a salt containing 17 bytes instead of exactly 16.
        byte[] salt = new byte[17];

        // Create a valid 32-byte password verifier.
        byte[] passwordVerifier = new byte[32];

        // Act and Assert

        // Verify that the constructor rejects the oversized salt.
        assertThrows(
                IllegalArgumentException.class,
                () -> new VaultMetadata(salt, passwordVerifier)
        );
    }


    /**
     * Verifies that the constructor rejects a password verifier
     * containing more than the required 32 bytes.
     *
     * <p>The verifier must have an exact length of 32 bytes to
     * maintain a consistent cryptographic metadata format.</p>
     *
     * <p>Arrange: Prepare a valid 16-byte salt and a 33-byte verifier.</p>
     *
     * <p>Act: Attempt to construct VaultMetadata.</p>
     *
     * <p>Assert: Verify that an IllegalArgumentException is thrown.</p>
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenPasswordVerifierExceedsRequiredLength() {

        // Arrange

        // Create a valid 16-byte cryptographic salt.
        byte[] salt = new byte[16];

        // Create a verifier containing 33 bytes instead of exactly 32.
        byte[] passwordVerifier = new byte[33];

        // Act and Assert

        // Verify that the constructor rejects the oversized verifier.
        assertThrows(
                IllegalArgumentException.class,
                () -> new VaultMetadata(salt, passwordVerifier)
        );
    }


    /**
     * Verifies that separate VaultMetadata instances maintain
     * independent copies of their input arrays.
     *
     * <p>Modifying the original arrays after constructing both instances
     * must not affect the data stored in either instance.</p>
     *
     * <p>Arrange: Create valid salt and password verifier arrays.</p>
     *
     * <p>Act: Construct two metadata instances and modify the original arrays.</p>
     *
     * <p>Assert: Verify that both instances preserve the original values.</p>
     */
    @Test
    void shouldMaintainIndependentMetadataInstances() {

        // Arrange

        // Create shared input arrays with known values.
        byte[] salt = new byte[16];
        salt[0] = 10;

        byte[] passwordVerifier = new byte[32];
        passwordVerifier[0] = 20;

        // Construct two independent metadata instances.
        VaultMetadata firstMetadata =
                new VaultMetadata(salt, passwordVerifier);

        VaultMetadata secondMetadata =
                new VaultMetadata(salt, passwordVerifier);

        // Act

        // Modify the original input arrays.
        salt[0] = 99;
        passwordVerifier[0] = 88;

        // Assert

        // Verify that the first instance preserves the original values.
        assertArrayEquals(createExpectedSalt(), firstMetadata.salt());
        assertArrayEquals(
                createExpectedPasswordVerifier(),
                firstMetadata.passwordVerifier()
        );

        // Verify that the second instance also preserves the original values.
        assertArrayEquals(createExpectedSalt(), secondMetadata.salt());
        assertArrayEquals(
                createExpectedPasswordVerifier(),
                secondMetadata.passwordVerifier()
        );
    }


}
