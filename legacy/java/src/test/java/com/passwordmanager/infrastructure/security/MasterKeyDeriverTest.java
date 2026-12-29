package com.passwordmanager.infrastructure.security;

// JUnit 5 annotations used to define and organize unit tests.
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.util.Arrays;
import java.nio.charset.StandardCharsets;

// JUnit 5 assertions used to verify expected test outcomes.
import static org.junit.jupiter.api.Assertions.*;

import java.security.GeneralSecurityException;

/**
 * Unit tests for {@link MasterKeyDeriver}.
 *
 * <p>This test class verifies the behavior of the master key
 * derivation component, focusing initially on cryptographically
 * secure random salt generation.</p>
 *
 * <p>The tests verify the following requirements:</p>
 *
 * <ul>
 *     <li>Generated salts must never be null.</li>
 *     <li>Generated salts must contain exactly 16 bytes.</li>
 *     <li>Consecutive salt generation operations should produce
 *     different values.</li>
 * </ul>
 *
 * <p>These tests help ensure that the salt generation mechanism
 * complies with the requirements established by the
 * {@link MasterKeyDeriver} implementation.</p>
 *
 * <p>All test data is fictional and is used exclusively
 * for testing purposes.</p>
 *
 * <p>Tests follow the Arrange-Act-Assert (AAA) pattern to
 * maintain a consistent structure, improve readability
 * and make failures easier to identify.</p>
 *
 * @see MasterKeyDeriver
 */
class MasterKeyDeriverTest {


    // Fictional master password used exclusively for unit testing.
    // Never use real passwords or sensitive credentials in test code.
    private static final char[] TEST_MASTER_PASSWORD =
            "TestMasterPassword123!".toCharArray();


    /**
     * Component under test.
     *
     * <p>A fresh instance is created before each test to ensure
     * that individual test executions remain independent.</p>
     */
    private MasterKeyDeriver masterKeyDeriver;

    /**
     * Initializes the component under test before each test.
     *
     * <p>JUnit executes this method before every test method,
     * ensuring that each test receives a newly initialized
     * {@link MasterKeyDeriver} instance.</p>
     *
     * <p>This prevents accidental dependencies between tests
     * and helps maintain test isolation.</p>
     */
    @BeforeEach
    void setUp() {
        masterKeyDeriver = new MasterKeyDeriver();
    }

    /**
     * Verifies that {@link MasterKeyDeriver#generateSalt()}
     * returns a non-null salt containing exactly 16 bytes.
     *
     * <p>The salt length is configured through the
     * {@code SALT_LENGTH_BYTES} constant in the component.</p>
     *
     * <p>A 16-byte salt provides 128 bits of random data and
     * is the configured salt size for the PBKDF2 key
     * derivation process.</p>
     *
     * <p>This test ensures that the generated salt complies
     * with the expected length and that the method returns
     * a valid byte array.</p>
     */
    @Test
    void generateSaltShouldReturn16Bytes() {

        // Arrange
        // The MasterKeyDeriver instance is initialized in setUp().

        // Act
        byte[] salt = masterKeyDeriver.generateSalt();

        // Assert
        assertNotNull(salt);
        assertEquals(16, salt.length);
    }

    /**
     * Verifies that consecutive calls to
     * {@link MasterKeyDeriver#generateSalt()} produce
     * different salt values.
     *
     * <p>Each independent key derivation should use a newly
     * generated random salt. This ensures that identical
     * master passwords do not automatically produce
     * identical derived keys.</p>
     *
     * <p>The test compares the contents of both byte arrays
     * rather than their object references.</p>
     *
     * <p>Although a cryptographically secure random generator
     * makes collisions extremely unlikely, random generation
     * cannot mathematically guarantee that two generated
     * salts will always be different.</p>
     */
    @Test
    void generateSaltShouldProduceDifferentValues() {

        // Arrange
        // No additional setup is required.

        // Act
        byte[] firstSalt = masterKeyDeriver.generateSalt();
        byte[] secondSalt = masterKeyDeriver.generateSalt();

        // Assert
        assertFalse(
                java.util.Arrays.equals(firstSalt, secondSalt),
                "Consecutive salt generations should produce different values."
        );
    }

    /**
     * Verifies that a valid master password and salt produce
     * a non-null AES secret key containing exactly 256 bits.
     *
     * <p>This test checks the successful execution of the PBKDF2
     * key derivation process and verifies that the resulting key
     * is compatible with the AES-256 encryption implementation.</p>
     */
    @Test
    void deriveKeyShouldReturnValidAes256SecretKey() {

        // Arrange: generate a valid random salt for the derivation process.
        byte[] salt = masterKeyDeriver.generateSalt();

        // Act: derive an AES secret key using the fictional test password.
        SecretKey derivedKey =
                masterKeyDeriver.deriveKey(TEST_MASTER_PASSWORD, salt);

        // Assert: verify that the derived key exists and uses AES.
        assertNotNull(derivedKey);
        assertEquals("AES", derivedKey.getAlgorithm());

        // Verify that the derived key contains exactly 32 bytes (256 bits).
        assertEquals(32, derivedKey.getEncoded().length);
    }


    /**
     * Verifies that deriving a key multiple times with the same
     * master password and salt produces identical key material.
     *
     * <p>PBKDF2 is deterministic: when all input parameters are
     * identical, the resulting derived key must also be identical.</p>
     *
     * <p>This property is essential for password managers because
     * the application must be able to derive the same encryption
     * key again when the user unlocks the vault.</p>
     */
    @Test
    void deriveKeyShouldReturnSameKeyForSamePasswordAndSalt() {

        // Arrange: generate one salt that will be reused in both derivations.
        byte[] salt = masterKeyDeriver.generateSalt();

        // Act: derive two keys using exactly the same password and salt.
        SecretKey firstKey =
                masterKeyDeriver.deriveKey(TEST_MASTER_PASSWORD, salt);

        SecretKey secondKey =
                masterKeyDeriver.deriveKey(TEST_MASTER_PASSWORD, salt);

        // Assert: compare the encoded key bytes.
        // Arrays.equals compares the contents of both byte arrays.
        assertArrayEquals(firstKey.getEncoded(), secondKey.getEncoded());
    }

    /**
     * Verifies that different salts produce different derived keys
     * when the same master password is used.
     *
     * <p>This test checks that the salt influences the PBKDF2
     * derivation process, preventing identical passwords from
     * always producing identical encryption keys.</p>
     */
    @Test
    void deriveKeyShouldReturnDifferentKeysForDifferentSalts() {

        // Arrange: generate two independent random salts.
        byte[] firstSalt = masterKeyDeriver.generateSalt();
        byte[] secondSalt = masterKeyDeriver.generateSalt();

        // Act: derive keys using the same password but different salts.
        SecretKey firstKey =
                masterKeyDeriver.deriveKey(TEST_MASTER_PASSWORD, firstSalt);

        SecretKey secondKey =
                masterKeyDeriver.deriveKey(TEST_MASTER_PASSWORD, secondSalt);

        // Assert: verify that the resulting key material is different.
        assertFalse(Arrays.equals(firstKey.getEncoded(), secondKey.getEncoded()));
    }

    /**
     * Verifies that key derivation rejects a null master password.
     *
     * <p>A master password is mandatory for PBKDF2. Passing null
     * must result in an IllegalArgumentException rather than
     * allowing the derivation process to continue.</p>
     */
    @Test
    void deriveKeyShouldRejectNullMasterPassword() {

        // Arrange: generate a valid salt.
        byte[] salt = masterKeyDeriver.generateSalt();

        // Act and Assert: verify that null is rejected.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> masterKeyDeriver.deriveKey(null, salt)
        );

        // Verify the exception message.
        assertEquals("Master password cannot be null.", exception.getMessage());
    }

    /**
     * Verifies that key derivation rejects an empty master password.
     *
     * <p>An empty character array does not contain any password
     * characters and must therefore be rejected.</p>
     */
    @Test
    void deriveKeyShouldRejectEmptyMasterPassword() {

        // Arrange: create an empty password and a valid salt.
        char[] emptyPassword = new char[0];
        byte[] salt = masterKeyDeriver.generateSalt();

        // Act and Assert: verify that an empty password is rejected.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> masterKeyDeriver.deriveKey(emptyPassword, salt)
        );

        // Verify the exception message.
        assertEquals("Master password cannot be empty.", exception.getMessage());
    }

    /**
     * Verifies that key derivation rejects a master password
     * containing only whitespace characters.
     *
     * <p>A password consisting exclusively of whitespace does not
     * provide meaningful password content and must be rejected.</p>
     */
    @Test
    void deriveKeyShouldRejectWhitespaceOnlyMasterPassword() {

        // Arrange: create a password containing only whitespace characters.
        char[] whitespacePassword = "   \t\n".toCharArray();

        // Generate a valid salt for the derivation process.
        byte[] salt = masterKeyDeriver.generateSalt();

        // Act and Assert: verify that the whitespace-only password is rejected.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> masterKeyDeriver.deriveKey(whitespacePassword, salt)
        );

        // Verify the exception message.
        assertEquals(
                "Master password cannot contain only whitespace characters.",
                exception.getMessage()
        );
    }

    /**
     * Verifies that key derivation rejects a null salt.
     *
     * <p>PBKDF2 requires a valid salt to derive a cryptographic key.
     * Passing null must result in an IllegalArgumentException.</p>
     */
    @Test
    void deriveKeyShouldRejectNullSalt() {

        // Arrange: use a valid fictional master password.
        char[] masterPassword = TEST_MASTER_PASSWORD;

        // Act and Assert: verify that a null salt is rejected.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> masterKeyDeriver.deriveKey(masterPassword, null)
        );

        // Verify the exception message.
        assertEquals("Salt cannot be null.", exception.getMessage());
    }

    /**
     * Verifies that key derivation rejects a salt with an invalid length.
     *
     * <p>The implementation requires salts containing exactly 16 bytes.
     * A shorter salt must therefore be rejected before PBKDF2 starts.</p>
     */
    @Test
    void deriveKeyShouldRejectSaltWithInvalidLength() {

        // Arrange: create a valid master password and an invalid 8-byte salt.
        byte[] invalidSalt = new byte[8];

        // Act and Assert: verify that the salt is rejected.
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> masterKeyDeriver.deriveKey(TEST_MASTER_PASSWORD, invalidSalt)
        );

        // Verify that the exception message identifies the required salt length.
        assertEquals("Salt must contain exactly 16 bytes.", exception.getMessage());
    }

    /**
     * Verifies that key derivation does not modify the original
     * master password character array supplied by the caller.
     *
     * <p>PBEKeySpec creates its own internal password copy.
     * The implementation clears that internal copy after derivation,
     * but must not modify the caller's original array.</p>
     */
    @Test
    void deriveKeyShouldNotModifyOriginalMasterPassword() {

        // Arrange: create a separate fictional password array for this test.
        char[] originalPassword = "AnotherFictionalPassword456!".toCharArray();

        // Create a snapshot of the original password contents.
        // clone() creates an independent copy for later comparison.
        char[] expectedPassword = originalPassword.clone();

        // Generate a valid salt.
        byte[] salt = masterKeyDeriver.generateSalt();

        // Act: derive the encryption key.
        masterKeyDeriver.deriveKey(originalPassword, salt);

        // Assert: verify that the original password remains unchanged.
        assertArrayEquals(expectedPassword, originalPassword);
    }

    /**
     * Verifies that each salt generation call returns an independent array.
     *
     * <p>Modifying one generated salt must not affect another salt.
     * This ensures that each invocation returns a newly allocated array.</p>
     */
    @Test
    void generateSaltShouldReturnIndependentArrays() {

        // Arrange: generate two independent salts.
        byte[] firstSalt = masterKeyDeriver.generateSalt();
        byte[] secondSalt = masterKeyDeriver.generateSalt();

        // Create a snapshot of the second salt before modifying the first.
        byte[] expectedSecondSalt = secondSalt.clone();

        // Act: modify the first salt.
        firstSalt[0] = (byte) (firstSalt[0] ^ 1);

        // Assert: verify that modifying the first salt did not affect the second.
        assertArrayEquals(expectedSecondSalt, secondSalt);

        // Verify that both arrays are different objects in memory.
        assertNotSame(firstSalt, secondSalt);
    }

    /**
     * Verifies that an invalid salt does not cause the original
     * master password array to be modified.
     *
     * <p>Input validation must take place before the key derivation
     * process starts. An invalid salt must therefore be rejected
     * without changing the caller's password array.</p>
     */
    @Test
    void deriveKeyShouldNotModifyPasswordWhenSaltIsInvalid() {

        // Arrange: create a fictional master password.
        char[] masterPassword = "FictionalPassword789!".toCharArray();

        // Preserve the original password contents for comparison.
        char[] expectedPassword = masterPassword.clone();

        // Create an invalid salt containing only 8 bytes.
        byte[] invalidSalt = new byte[8];

        // Act and Assert: verify that the invalid salt is rejected.
        assertThrows(
                IllegalArgumentException.class,
                () -> masterKeyDeriver.deriveKey(masterPassword, invalidSalt)
        );

        // Verify that the original password remains unchanged.
        assertArrayEquals(expectedPassword, masterPassword);
    }

    /**
     * Verifies the integration between {@link MasterKeyDeriver} and
     * {@link CredentialEncryptor} by ensuring that a key derived from
     * a master password can successfully encrypt and decrypt data.
     *
     * <p><strong>Purpose of this integration test:</strong></p>
     *
     * <p>This test verifies that the AES-256 key produced by the
     * PBKDF2-HMAC-SHA-256 key derivation process is compatible with
     * the AES-256-GCM encryption and decryption implementation.</p>
     *
     * <p><strong>Cryptographic process being tested:</strong></p>
     *
     * <ol>
     *     <li>
     *         <strong>Salt generation:</strong>
     *         {@link MasterKeyDeriver#generateSalt()} generates a
     *         cryptographically secure random salt containing 16 bytes.
     *         This salt is used as an input to the key derivation process.
     *     </li>
     *
     *     <li>
     *         <strong>Key derivation:</strong>
     *         {@link MasterKeyDeriver#deriveKey(char[], byte[])} uses
     *         PBKDF2 with HMAC-SHA-256 to derive a 256-bit AES secret key
     *         from the fictional master password and generated salt.
     *     </li>
     *
     *     <li>
     *         <strong>Data encryption:</strong>
     *         {@link CredentialEncryptor#encrypt(byte[], javax.crypto.SecretKey)}
     *         encrypts the original plaintext using AES-256-GCM and the
     *         derived secret key. GCM also generates an authentication tag
     *         that allows the integrity and authenticity of the encrypted
     *         data to be verified during decryption.
     *     </li>
     *
     *     <li>
     *         <strong>Data decryption:</strong>
     *         {@link CredentialEncryptor#decrypt(byte[], javax.crypto.SecretKey)}
     *         decrypts the encrypted data using the same derived secret key.
     *         The authentication tag is verified as part of this operation.
     *     </li>
     *
     *     <li>
     *         <strong>Data integrity verification:</strong>
     *         The decrypted byte array is compared with the original
     *         plaintext to ensure that the encryption and decryption
     *         operations preserve the original information.
     *     </li>
     * </ol>
     *
     * <p><strong>Expected result:</strong></p>
     *
     * <p>The decrypted data must be identical to the original plaintext.
     * This confirms that the derived AES-256 key can be used successfully
     * by the encryption component and that both cryptographic classes
     * are compatible.</p>
     *
     * <p><strong>Security considerations:</strong></p>
     *
     * <ul>
     *     <li>
     *         A fictional master password is used exclusively for testing.
     *         No real passwords or credentials are involved.
     *     </li>
     *     <li>
     *         The salt is generated randomly for this test and is not
     *         treated as secret information.
     *     </li>
     *     <li>
     *         The same derived key is used for encryption and decryption.
     *     </li>
     *     <li>
     *         AES-GCM provides authenticated encryption, allowing the
     *         implementation to detect modifications to encrypted data.
     *     </li>
     * </ul>
     *
     * <p><strong>Testing approach:</strong></p>
     *
     * <p>This test follows the Arrange-Act-Assert (AAA) pattern.
     * It is an integration test because it verifies the collaboration
     * between two independent infrastructure components rather than
     * testing either component in isolation.</p>
     *
     * @see MasterKeyDeriver
     * @see CredentialEncryptor
     * @see javax.crypto.SecretKey
     */
    @Test
    void derivedKeyShouldWorkWithCredentialEncryptor()
            throws GeneralSecurityException {

        // Arrange: create the key derivation salt.
        byte[] salt = masterKeyDeriver.generateSalt();

        // Derive an AES-256 key from the fictional master password.
        SecretKey derivedKey =
                masterKeyDeriver.deriveKey(TEST_MASTER_PASSWORD, salt);

        // Create fictional data to encrypt.
        byte[] originalData =
                "Fictional test credential".getBytes(StandardCharsets.UTF_8);

        // Create the encryption component.
        CredentialEncryptor encryptor = new CredentialEncryptor();

        // Act: encrypt the original data using the derived key.
        byte[] encryptedData = encryptor.encrypt(originalData, derivedKey);

        // Decrypt the encrypted data using the same derived key.
        byte[] decryptedData = encryptor.decrypt(encryptedData, derivedKey);

        // Assert: verify that encryption produced data.
        assertNotNull(encryptedData);

        // Verify that decryption recovered the original information.
        assertArrayEquals(originalData, decryptedData);
    }


    /**
     * Verifies that encrypted data cannot be successfully decrypted
     * using a key derived from a different master password.
     *
     * <p>This test demonstrates that the master password influences
     * the resulting AES-256 key, even when the same salt is used.</p>
     *
     * <p><strong>Cryptographic process:</strong></p>
     *
     * <ol>
     *     <li>Generate a valid random salt.</li>
     *     <li>Derive an AES-256 key using the original fictional password.</li>
     *     <li>Encrypt sample data using the first derived key.</li>
     *     <li>Derive another AES-256 key using a different fictional password
     *         and the same salt.</li>
     *     <li>Attempt to decrypt the original encrypted data using the
     *         second derived key.</li>
     * </ol>
     *
     * <p><strong>Expected result:</strong></p>
     *
     * <p>AES-GCM must reject the decryption operation because the
     * authentication tag cannot be successfully verified with a key
     * derived from a different password.</p>
     *
     * <p>This test follows the Arrange-Act-Assert (AAA) pattern and
     * verifies the integration between {@link MasterKeyDeriver}
     * and {@link CredentialEncryptor}.</p>
     *
     * @throws GeneralSecurityException if an unexpected cryptographic
     *         operation fails during encryption or key derivation.
     *
     * @see MasterKeyDeriver
     * @see CredentialEncryptor
     */
    @Test
    void derivedKeyFromDifferentPasswordShouldNotDecryptOriginalData()
            throws GeneralSecurityException {

        // Arrange: generate one salt shared by both derivation operations.
        byte[] salt = masterKeyDeriver.generateSalt();

        // Create two different fictional master passwords.
        char[] firstPassword = "FictionalMasterPassword123!".toCharArray();
        char[] secondPassword = "DifferentFictionalPassword456!".toCharArray();

        // Derive the first AES-256 key.
        SecretKey firstKey =
                masterKeyDeriver.deriveKey(firstPassword, salt);

        // Derive another AES-256 key using the different password.
        // The same salt is intentionally reused to isolate the password's influence.
        SecretKey secondKey =
                masterKeyDeriver.deriveKey(secondPassword, salt);

        // Create fictional data to encrypt.
        byte[] originalData =
                "Fictional test credential".getBytes(StandardCharsets.UTF_8);

        // Create the encryption component.
        CredentialEncryptor encryptor = new CredentialEncryptor();

        // Act: encrypt the original data using the first derived key.
        byte[] encryptedData = encryptor.encrypt(originalData, firstKey);

        // Attempt to decrypt using the second derived key.
        // AES-GCM should reject the operation because authentication fails.
        assertThrows(
                GeneralSecurityException.class,
                () -> encryptor.decrypt(encryptedData, secondKey)
        );
    }

    /**
     * Verifies that multiple successful key derivation operations
     * do not modify the original master password character array.
     *
     * <p>This test performs two independent PBKDF2 derivations
     * using the same password and salt. It then verifies that
     * the caller's original password remains unchanged.</p>
     *
     * <p>The test reinforces the separation between the password
     * array supplied by the caller and the internal password copies
     * managed by {@link PBEKeySpec}.</p>
     *
     * <p>This is important because {@link PBEKeySpec#clearPassword()}
     * must clear its internal password copy without modifying
     * the original array owned by the caller.</p>
     *
     * <p>The test follows the Arrange-Act-Assert (AAA) pattern.</p>
     *
     * @see MasterKeyDeriver
     * @see PBEKeySpec
     */
    @Test
    void repeatedKeyDerivationShouldNotModifyOriginalMasterPassword() {

        // Arrange: create a fictional master password.
        char[] masterPassword = "RepeatedDerivationTest123!".toCharArray();

        // Create an independent copy of the original password.
        char[] expectedPassword = masterPassword.clone();

        // Generate a valid salt.
        byte[] salt = masterKeyDeriver.generateSalt();

        // Act: derive the first AES-256 key.
        SecretKey firstKey =
                masterKeyDeriver.deriveKey(masterPassword, salt);

        // Derive a second key using the same password and salt.
        SecretKey secondKey =
                masterKeyDeriver.deriveKey(masterPassword, salt);

        // Assert: verify that both derivations produced valid keys.
        assertNotNull(firstKey);
        assertNotNull(secondKey);

        // Verify that the original password remains unchanged.
        assertArrayEquals(expectedPassword, masterPassword);
    }

    /**
     * Verifies that every successfully derived AES secret key
     * contains exactly 256 bits of key material.
     *
     * <p>PBKDF2 must consistently return a 256-bit key, regardless
     * of the valid master password and salt supplied to the method.</p>
     *
     * <p>This test checks the encoded key length in bytes and confirms
     * that the resulting key is suitable for AES-256 operations.</p>
     *
     * <p>The test follows the Arrange-Act-Assert (AAA) pattern.</p>
     *
     * @see MasterKeyDeriver
     * @see javax.crypto.SecretKey
     */
    @Test
    void deriveKeyShouldAlwaysReturn256BitKey() {

        // Arrange: create two fictional master passwords.
        char[] firstPassword = "FictionalPassword123!".toCharArray();
        char[] secondPassword = "AnotherFictional456!".toCharArray();

        // Generate independent valid salts.
        byte[] firstSalt = masterKeyDeriver.generateSalt();
        byte[] secondSalt = masterKeyDeriver.generateSalt();

        // Act: derive two AES secret keys.
        SecretKey firstKey =
                masterKeyDeriver.deriveKey(firstPassword, firstSalt);

        SecretKey secondKey =
                masterKeyDeriver.deriveKey(secondPassword, secondSalt);

        // Assert: verify that both keys use the AES algorithm.
        assertEquals("AES", firstKey.getAlgorithm());
        assertEquals("AES", secondKey.getAlgorithm());

        // Verify that both keys contain exactly 32 bytes (256 bits).
        assertEquals(32, firstKey.getEncoded().length);
        assertEquals(32, secondKey.getEncoded().length);
    }


}