package com.passwordmanager.infrastructure.persistence;

// Import ArrayList to create a mutable credentials list for validation tests.
import java.util.ArrayList;

// Import JUnit's @Test annotation to identify test methods.
import org.junit.jupiter.api.Test;

// Import UUID to create unique identifiers for encrypted credentials.
import java.util.UUID;

// Import List to create collections of encrypted credentials.
import java.util.List;

// Import static assertions to verify expected test results.
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the VaultFile record.
 *
 * <p>These tests verify constructor validation, immutable collections,
 * and defensive copying of the cryptographic salt.</p>
 */
class VaultFileTest {

    /**
     * Verifies that a VaultFile record can be successfully created when
     * all its components contain valid values.
     *
     * <p>A vault file represents the complete structure required to store
     * the password manager's encrypted data. It contains a format version,
     * a cryptographic salt used during master key derivation, and a list
     * of encrypted credentials.</p>
     *
     * <p>This test ensures that the record accepts a positive format version,
     * a salt containing exactly 16 bytes, and a valid list of encrypted
     * credentials.</p>
     *
     * <p>It also verifies that the record correctly exposes the values
     * provided during construction through its accessors.</p>
     *
     * <p>Test follows the Arrange, Act, Assert (AAA) pattern:</p>
     * <ul>
     *     <li>Arrange: Prepare a valid format version, cryptographic salt,
     *     and encrypted credentials.</li>
     *     <li>Act: Construct a new VaultFile using the prepared values.</li>
     *     <li>Assert: Verify that the format version, salt, and credentials
     *     are stored and returned correctly.</li>
     * </ul>
     *
     * <p>This test does not verify encryption or key derivation.
     * Those responsibilities are covered by dedicated security tests.</p>
     */
    @Test
    void shouldCreateVaultFileWhenValuesAreValid() {

        // Arrange: Define a valid vault format version.
        int formatVersion = 1;

        // Arrange: Create a valid 16-byte cryptographic salt.
        byte[] salt = {
                1, 2, 3, 4, 5, 6, 7, 8,
                9, 10, 11, 12, 13, 14, 15, 16
        };

        // Arrange: Create a valid encrypted credential.
        EncryptedCredentialData credentialData =
                new EncryptedCredentialData(
                        UUID.randomUUID(),
                        new byte[]{10, 20, 30, 40}
                );

        // Arrange: Create a list containing the encrypted credential.
        List<EncryptedCredentialData> credentials =
                List.of(credentialData);

        // Act: Construct the vault using the prepared values.
        VaultFile vaultFile = new VaultFile(
                formatVersion,
                salt,
                credentials
        );

        // Assert: Verify that the format version is stored correctly.
        assertEquals(formatVersion, vaultFile.formatVersion());

        // Assert: Verify that the salt contains the expected bytes.
        assertArrayEquals(salt, vaultFile.salt());

        // Assert: Verify that the credentials list contains the expected element.
        assertEquals(credentials, vaultFile.credentials());
    }

    /**
     * Verifies that VaultFile rejects a format version that is zero or negative.
     *
     * <p>The format version identifies the structure and serialization rules
     * used by a vault file. It must be a positive number so that the
     * application can distinguish valid file formats and handle future
     * format changes correctly.</p>
     *
     * <p>A zero or negative version does not represent a valid vault format.
     * Accepting such values could make it impossible to reliably determine
     * how the stored vault data should be interpreted.</p>
     *
     * <p>This test uses a parameterized approach through multiple assertions
     * to verify both zero and negative values.</p>
     *
     * <p>Test follows the Arrange, Act, Assert (AAA) pattern:</p>
     * <ul>
     *     <li>Arrange: Prepare invalid format versions and otherwise valid
     *     vault components.</li>
     *     <li>Act: Attempt to construct a VaultFile for each invalid version.</li>
     *     <li>Assert: Verify that each construction throws an
     *     IllegalArgumentException.</li>
     * </ul>
     *
     * @throws IllegalArgumentException when the format version is not positive
     */
    @Test
    void shouldRejectInvalidFormatVersionWhenCreatingVaultFile() {

        // Arrange: Prepare a valid 16-byte cryptographic salt.
        byte[] salt = {
                1, 2, 3, 4, 5, 6, 7, 8,
                9, 10, 11, 12, 13, 14, 15, 16
        };

        // Arrange: Prepare an empty list because credentials are not relevant here.
        List<EncryptedCredentialData> credentials = List.of();

        // Act and Assert: Verify that a zero format version is rejected.
        assertThrows(
                IllegalArgumentException.class,
                () -> new VaultFile(0, salt, credentials)
        );

        // Act and Assert: Verify that a negative format version is rejected.
        assertThrows(
                IllegalArgumentException.class,
                () -> new VaultFile(-1, salt, credentials)
        );
    }

    /**
     * Verifies that VaultFile rejects a null cryptographic salt.
     *
     * <p>The salt is an essential component of the vault because it is
     * required to derive the master encryption key from the user's
     * master password.</p>
     *
     * <p>Without the original salt, the application cannot reproduce
     * the same encryption key when reopening an existing vault.
     * Therefore, a vault without a salt must never be accepted as valid.</p>
     *
     * <p>This test ensures that the constructor performs the required
     * null validation before the vault can be created.</p>
     *
     * <p>Test follows the Arrange, Act, Assert (AAA) pattern:</p>
     * <ul>
     *     <li>Arrange: Prepare a valid format version and an empty
     *     credentials list, but provide a null salt.</li>
     *     <li>Act: Attempt to construct a VaultFile using the invalid salt.</li>
     *     <li>Assert: Verify that an IllegalArgumentException is thrown.</li>
     * </ul>
     *
     * @throws IllegalArgumentException if the cryptographic salt is null
     */
    @Test
    void shouldRejectNullSaltWhenCreatingVaultFile() {

        // Arrange: Prepare a valid format version.
        int formatVersion = 1;

        // Arrange: Prepare an empty credentials list.
        List<EncryptedCredentialData> credentials = List.of();

        // Act and Assert: Verify that construction fails when the salt is null.
        assertThrows(
                IllegalArgumentException.class,
                () -> new VaultFile(formatVersion, null, credentials)
        );
    }

    /**
     * Verifies that VaultFile rejects cryptographic salts whose length
     * is different from the required 16 bytes.
     *
     * <p>The salt is used as an input when deriving the master encryption
     * key through PBKDF2-HMAC-SHA-256. The application expects a salt
     * containing exactly 16 bytes (128 bits), as defined by the
     * MasterKeyDeriver implementation.</p>
     *
     * <p>Accepting salts with an unexpected length could introduce
     * inconsistencies between vault creation and vault unlocking.
     * Validating the length at construction time ensures that every
     * VaultFile contains a salt compatible with the key derivation
     * component.</p>
     *
     * <p>This test verifies two invalid cases: a salt shorter than
     * 16 bytes and a salt longer than 16 bytes.</p>
     *
     * <p>Test follows the Arrange, Act, Assert (AAA) pattern:</p>
     * <ul>
     *     <li>Arrange: Prepare a valid format version, an empty credentials
     *     list, and salts with invalid lengths.</li>
     *     <li>Act: Attempt to construct a VaultFile using each invalid salt.</li>
     *     <li>Assert: Verify that both construction attempts throw an
     *     IllegalArgumentException.</li>
     * </ul>
     *
     * @throws IllegalArgumentException if the salt does not contain
     * exactly 16 bytes
     */
    @Test
    void shouldRejectInvalidSaltLengthWhenCreatingVaultFile() {

        // Arrange: Prepare a valid format version.
        int formatVersion = 1;

        // Arrange: Prepare an empty credentials list.
        List<EncryptedCredentialData> credentials = List.of();

        // Arrange: Create a salt shorter than the required 16 bytes.
        byte[] shortSalt = {1, 2, 3, 4, 5, 6, 7, 8};

        // Arrange: Create a salt longer than the required 16 bytes.
        byte[] longSalt = {
                1, 2, 3, 4, 5, 6, 7, 8,
                9, 10, 11, 12, 13, 14, 15, 16, 17
        };

        // Act and Assert: Verify that a salt shorter than 16 bytes is rejected.
        assertThrows(
                IllegalArgumentException.class,
                () -> new VaultFile(formatVersion, shortSalt, credentials)
        );

        // Act and Assert: Verify that a salt longer than 16 bytes is rejected.
        assertThrows(
                IllegalArgumentException.class,
                () -> new VaultFile(formatVersion, longSalt, credentials)
        );
    }

    /**
     * Verifies that VaultFile rejects a null credentials list.
     *
     * <p>The credentials collection represents all encrypted credentials
     * stored inside the vault. Even when a vault does not contain any
     * credentials, the collection itself must exist and must be represented
     * by an empty list rather than null.</p>
     *
     * <p>Using an empty list provides a consistent data structure and
     * prevents other components from having to perform additional null
     * checks whenever they access the vault credentials.</p>
     *
     * <p>The VaultFile compact constructor uses List.copyOf() to create
     * an immutable copy of the supplied collection. This operation
     * automatically rejects a null collection.</p>
     *
     * <p>Test follows the Arrange, Act, Assert (AAA) pattern:</p>
     * <ul>
     *     <li>Arrange: Prepare a valid format version and a valid
     *     16-byte cryptographic salt.</li>
     *     <li>Act: Attempt to construct a VaultFile with a null
     *     credentials list.</li>
     *     <li>Assert: Verify that a NullPointerException is thrown.</li>
     * </ul>
     *
     * @throws NullPointerException if the credentials list is null
     */
    @Test
    void shouldRejectNullCredentialsListWhenCreatingVaultFile() {

        // Arrange: Prepare a valid format version.
        int formatVersion = 1;

        // Arrange: Prepare a valid 16-byte cryptographic salt.
        byte[] salt = {
                1, 2, 3, 4, 5, 6, 7, 8,
                9, 10, 11, 12, 13, 14, 15, 16
        };

        // Act and Assert: Verify that construction fails when the list is null.
        assertThrows(
                NullPointerException.class,
                () -> new VaultFile(formatVersion, salt, null)
        );
    }

    /**
     * Verifies that VaultFile rejects a credentials list containing
     * a null element.
     *
     * <p>Every element in the credentials collection must represent
     * a valid EncryptedCredentialData record. A null element does not
     * represent an encrypted credential and could cause unexpected
     * NullPointerExceptions when other components process the vault.</p>
     *
     * <p>The VaultFile compact constructor uses List.copyOf() to create
     * an immutable copy of the credentials collection. This method
     * automatically rejects null elements, ensuring that the resulting
     * collection contains only non-null references.</p>
     *
     * <p>Test follows the Arrange, Act, Assert (AAA) pattern:</p>
     * <ul>
     *     <li>Arrange: Prepare a valid format version, a valid 16-byte
     *     salt, and a credentials list containing a null element.</li>
     *     <li>Act: Attempt to construct a VaultFile using that list.</li>
     *     <li>Assert: Verify that a NullPointerException is thrown.</li>
     * </ul>
     *
     * @throws NullPointerException if the credentials list contains
     * a null element
     */
    @Test
    void shouldRejectNullCredentialWhenCreatingVaultFile() {

        // Arrange: Prepare a valid format version.
        int formatVersion = 1;

        // Arrange: Prepare a valid 16-byte cryptographic salt.
        byte[] salt = {
                1, 2, 3, 4, 5, 6, 7, 8,
                9, 10, 11, 12, 13, 14, 15, 16
        };

        // Arrange: Create a mutable list containing a null element.
        List<EncryptedCredentialData> credentials = new ArrayList<>();

        credentials.add(null);

        // Act and Assert: Verify that construction fails because the list
        // contains a null credential.
        assertThrows(
                NullPointerException.class,
                () -> new VaultFile(formatVersion, salt, credentials)
        );
    }

    /**
     * Verifies that the VaultFile constructor creates a defensive copy
     * of the cryptographic salt provided during construction.
     *
     * <p>Java arrays are mutable objects. When an array is passed to a
     * constructor, the receiving object normally stores a reference to
     * the same array unless an explicit copy is created.</p>
     *
     * <p>If VaultFile stored the original salt reference, external code
     * could modify the cryptographic salt after construction. This could
     * change the data required to derive the master encryption key and
     * make the vault inconsistent.</p>
     *
     * <p>The constructor uses clone() to create an independent copy of
     * the original array. This ensures that modifications to the array
     * supplied by the caller do not affect the salt stored internally
     * by the VaultFile record.</p>
     *
     * <p>Test follows the Arrange, Act, Assert (AAA) pattern:</p>
     * <ul>
     *     <li>Arrange: Prepare a valid format version, a 16-byte salt,
     *     and an empty credentials list. Construct the VaultFile.</li>
     *     <li>Act: Modify the original salt array after construction.</li>
     *     <li>Assert: Verify that the salt stored inside VaultFile
     *     retains its original contents.</li>
     * </ul>
     *
     * @see VaultFile#VaultFile(int, byte[], List)
     */
    @Test
    void shouldCreateDefensiveCopyOfSaltWhenConstructingVaultFile() {

        // Arrange: Prepare a valid format version.
        int formatVersion = 1;

        // Arrange: Create the original 16-byte cryptographic salt.
        byte[] salt = {
                1, 2, 3, 4, 5, 6, 7, 8,
                9, 10, 11, 12, 13, 14, 15, 16
        };

        // Arrange: Prepare an empty credentials list.
        List<EncryptedCredentialData> credentials = List.of();

        // Arrange: Construct the vault using the original salt array.
        VaultFile vaultFile = new VaultFile(
                formatVersion,
                salt,
                credentials
        );

        // Act: Modify the original array after constructing the vault.
        salt[0] = 99;

        // Assert: Verify that the vault retains the original salt contents.
        assertArrayEquals(
                new byte[]{
                        1, 2, 3, 4, 5, 6, 7, 8,
                        9, 10, 11, 12, 13, 14, 15, 16
                },
                vaultFile.salt()
        );
    }

    /**
     * Verifies that the salt accessor returns a defensive copy instead
     * of exposing the internal cryptographic salt array.
     *
     * <p>Java records automatically generate accessor methods for their
     * components. However, when a record component is an array, the
     * automatically generated accessor returns a reference to the
     * original internal array.</p>
     *
     * <p>Exposing the internal salt array would allow external code to
     * modify the cryptographic salt stored inside the VaultFile object.
     * This could compromise the consistency of the vault because the
     * salt is required to derive the master encryption key.</p>
     *
     * <p>To prevent this problem, VaultFile overrides the generated
     * salt() accessor and returns a cloned array. This ensures that
     * modifications made to the returned array cannot affect the
     * internal state of the record.</p>
     *
     * <p>Test follows the Arrange, Act, Assert (AAA) pattern:</p>
     * <ul>
     *     <li>Arrange: Create a VaultFile containing a valid cryptographic
     *     salt and an empty credentials list.</li>
     *     <li>Act: Retrieve the salt through the accessor and modify
     *     the returned array.</li>
     *     <li>Assert: Verify that the salt stored inside VaultFile
     *     remains unchanged.</li>
     * </ul>
     *
     * @see VaultFile#salt()
     */
    @Test
    void shouldReturnDefensiveCopyWhenAccessingSalt() {

        // Arrange: Prepare a valid format version.
        int formatVersion = 1;

        // Arrange: Create the original 16-byte cryptographic salt.
        byte[] salt = {
                1, 2, 3, 4, 5, 6, 7, 8,
                9, 10, 11, 12, 13, 14, 15, 16
        };

        // Arrange: Prepare an empty credentials list.
        List<EncryptedCredentialData> credentials = List.of();

        // Arrange: Construct the vault with the prepared values.
        VaultFile vaultFile = new VaultFile(
                formatVersion,
                salt,
                credentials
        );

        // Act: Retrieve the salt through the record accessor.
        byte[] retrievedSalt = vaultFile.salt();

        // Act: Modify the returned array.
        retrievedSalt[0] = 99;

        // Assert: Verify that the internal salt remains unchanged.
        assertArrayEquals(
                new byte[]{
                        1, 2, 3, 4, 5, 6, 7, 8,
                        9, 10, 11, 12, 13, 14, 15, 16
                },
                vaultFile.salt()
        );
    }

    /**
     * Verifies that the credentials collection returned by VaultFile
     * cannot be modified by external code.
     *
     * <p>VaultFile represents a snapshot of the data contained in a
     * password vault. Allowing external components to modify its
     * credentials collection could introduce unexpected changes to
     * the vault state.</p>
     *
     * <p>The constructor uses List.copyOf() to create an immutable
     * copy of the supplied collection. This prevents callers from
     * adding, removing, or replacing elements through the returned
     * list reference.</p>
     *
     * <p>It is important to distinguish between an immutable list
     * and immutable objects stored inside that list. List.copyOf()
     * protects the collection structure, while each
     * EncryptedCredentialData record is responsible for protecting
     * its own internal encrypted data.</p>
     *
     * <p>Test follows the Arrange, Act, Assert (AAA) pattern:</p>
     * <ul>
     *     <li>Arrange: Create a VaultFile containing one valid
     *     encrypted credential.</li>
     *     <li>Act: Attempt to add another credential through the
     *     credentials accessor.</li>
     *     <li>Assert: Verify that an UnsupportedOperationException
     *     is thrown and the original collection remains unchanged.</li>
     * </ul>
     *
     * @throws UnsupportedOperationException if an attempt is made
     * to modify the returned credentials collection
     */
    @Test
    void shouldReturnUnmodifiableCredentialsListWhenAccessingVaultFile() {

        // Arrange: Prepare a valid format version.
        int formatVersion = 1;

        // Arrange: Create a valid 16-byte cryptographic salt.
        byte[] salt = {
                1, 2, 3, 4, 5, 6, 7, 8,
                9, 10, 11, 12, 13, 14, 15, 16
        };

        // Arrange: Create a valid encrypted credential.
        EncryptedCredentialData credentialData =
                new EncryptedCredentialData(
                        UUID.randomUUID(),
                        new byte[]{10, 20, 30, 40}
                );

        // Arrange: Create a list containing the encrypted credential.
        List<EncryptedCredentialData> credentials =
                List.of(credentialData);

        // Arrange: Construct the vault with the prepared values.
        VaultFile vaultFile = new VaultFile(
                formatVersion,
                salt,
                credentials
        );

        // Act: Retrieve the credentials collection.
        List<EncryptedCredentialData> retrievedCredentials =
                vaultFile.credentials();

        // Act and Assert: Verify that adding an element is not allowed.
        assertThrows(
                UnsupportedOperationException.class,
                () -> retrievedCredentials.add(
                        new EncryptedCredentialData(
                                UUID.randomUUID(),
                                new byte[]{50, 60, 70}
                        )
                )
        );

        // Assert: Verify that the original collection remains unchanged.
        assertEquals(1, retrievedCredentials.size());
        assertEquals(credentialData, retrievedCredentials.get(0));
    }

    /**
     * Verifies that VaultFile allows the creation of a valid vault
     * containing an empty credentials collection.
     *
     * <p>A newly created password vault does not necessarily contain
     * any credentials. The user may create the vault first and add
     * credentials later.</p>
     *
     * <p>For this reason, an empty credentials list must be considered
     * valid. It is important to distinguish between an empty collection
     * and a null collection: an empty list represents a valid vault
     * without stored credentials, whereas null represents missing
     * collection data and is rejected by the constructor.</p>
     *
     * <p>This test also verifies that the VaultFile constructor preserves
     * the empty collection correctly when creating the record.</p>
     *
     * <p>Test follows the Arrange, Act, Assert (AAA) pattern:</p>
     * <ul>
     *     <li>Arrange: Prepare a valid format version, a valid 16-byte
     *     cryptographic salt, and an empty credentials list.</li>
     *     <li>Act: Construct a VaultFile using the prepared values.</li>
     *     <li>Assert: Verify that the vault is created successfully
     *     and that its credentials collection is empty.</li>
     * </ul>
     */
    @Test
    void shouldAllowEmptyCredentialsListWhenCreatingVaultFile() {

        // Arrange: Prepare a valid format version.
        int formatVersion = 1;

        // Arrange: Create a valid 16-byte cryptographic salt.
        byte[] salt = {
                1, 2, 3, 4, 5, 6, 7, 8,
                9, 10, 11, 12, 13, 14, 15, 16
        };

        // Arrange: Create an empty credentials list.
        List<EncryptedCredentialData> credentials = List.of();

        // Act: Construct a vault without any stored credentials.
        VaultFile vaultFile = new VaultFile(
                formatVersion,
                salt,
                credentials
        );

        // Assert: Verify that the vault was created successfully.
        assertNotNull(vaultFile);

        // Assert: Verify that the credentials collection is empty.
        assertTrue(vaultFile.credentials().isEmpty());

        // Assert: Verify that the credentials collection has no elements.
        assertEquals(0, vaultFile.credentials().size());
    }



}