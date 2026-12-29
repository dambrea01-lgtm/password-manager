package com.passwordmanager.infrastructure.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for the PasswordVerifier class.
 *
 * <p>These tests verify that password verifiers are generated correctly
 * and that password verification behaves as expected.</p>
 */
class PasswordVerifierTest {

    private PasswordVerifier passwordVerifier;

    /**
     * Creates a new PasswordVerifier instance before each test.
     *
     * <p>Using a fresh instance ensures that tests remain independent
     * and do not share mutable state.</p>
     */
    @BeforeEach
    void setUp() {
        passwordVerifier = new PasswordVerifier();
    }


    /**
     * Verifies that generating a password verifier produces
     * a 256-bit cryptographic value.
     *
     * <p>A 32-byte verifier provides a fixed output length and is
     * suitable for storing as authentication metadata.</p>
     */
    @Test
    void shouldGenerateVerifierWithExpectedLength() {

        // Arrange: Prepare a sample master password and salt.
        char[] password = "TestMasterPassword123!".toCharArray();
        byte[] salt = new byte[16];

        // Act: Generate the password verifier.
        byte[] verifier = passwordVerifier.generateVerifier(password, salt);

        // Assert: Verify that the result contains exactly 32 bytes.
        assertEquals(32, verifier.length);
    }


    /**
     * Verifies that different master passwords produce different
     * password verifiers when the same salt is used.
     *
     * <p>This test ensures that the derived verifier depends on
     * the supplied password.</p>
     */
    @Test
    void shouldGenerateDifferentVerifiersForDifferentPasswords() {

        // Arrange: Prepare two different passwords and one shared salt.
        char[] firstPassword = "FirstMasterPassword123!".toCharArray();
        char[] secondPassword = "SecondMasterPassword456!".toCharArray();
        byte[] salt = new byte[16];

        // Act: Generate a verifier for each password.
        byte[] firstVerifier =
                passwordVerifier.generateVerifier(firstPassword, salt);

        byte[] secondVerifier =
                passwordVerifier.generateVerifier(secondPassword, salt);

        // Assert: Verify that both generated values are different.
        org.junit.jupiter.api.Assertions.assertFalse(
                java.util.Arrays.equals(firstVerifier, secondVerifier)
        );
    }



    /**
     * Verifies that generating a password verifier with the same
     * password and salt produces the same result.
     *
     * <p>PBKDF2 is deterministic when its input password, salt,
     * iteration count and output length remain unchanged.</p>
     */
    @Test
    void shouldGenerateSameVerifierForSamePasswordAndSalt() {

        // Arrange: Prepare the same password and salt for both operations.
        char[] password = "TestMasterPassword123!".toCharArray();
        byte[] salt = new byte[16];

        // Act: Generate the verifier twice using identical inputs.
        byte[] firstVerifier =
                passwordVerifier.generateVerifier(password, salt);

        byte[] secondVerifier =
                passwordVerifier.generateVerifier(password, salt);

        // Assert: Both generated verifiers must contain identical bytes.
        org.junit.jupiter.api.Assertions.assertArrayEquals(
                firstVerifier,
                secondVerifier
        );
    }


    /**
     * Verifies that generating a password verifier with a null
     * password throws an IllegalArgumentException.
     *
     * <p>A password is mandatory because PBKDF2 requires password
     * material to derive a cryptographic verifier.</p>
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenPasswordIsNull() {

        // Arrange: Prepare a valid salt and a null password.
        char[] password = null;
        byte[] salt = new byte[16];

        // Act and Assert: Verify that the operation rejects the null password.
        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> passwordVerifier.generateVerifier(password, salt)
        );
    }


    /**
     * Verifies that generating a password verifier with an empty
     * password throws an IllegalArgumentException.
     *
     * <p>An empty password does not provide valid authentication
     * material and must be rejected before invoking PBKDF2.</p>
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenPasswordIsEmpty() {

        // Arrange: Prepare an empty password and a valid salt.
        char[] password = new char[0];
        byte[] salt = new byte[16];

        // Act and Assert: Verify that the empty password is rejected.
        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> passwordVerifier.generateVerifier(password, salt)
        );
    }



    /**
     * Verifies that generating a password verifier with a null
     * salt throws an IllegalArgumentException.
     *
     * <p>A salt is mandatory because PBKDF2 uses it as part of
     * the derivation process.</p>
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenSaltIsNull() {

        // Arrange: Prepare a valid password and a null salt.
        char[] password = "TestMasterPassword123!".toCharArray();
        byte[] salt = null;

        // Act and Assert: Verify that the null salt is rejected.
        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> passwordVerifier.generateVerifier(password, salt)
        );
    }



    /**
     * Verifies that generating a password verifier with a salt
     * whose length is not 16 bytes throws an IllegalArgumentException.
     *
     * <p>Using a fixed salt length ensures consistency with the
     * vault metadata format and the project's key derivation design.</p>
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenSaltLengthIsInvalid() {

        // Arrange: Prepare a valid password and an invalid 8-byte salt.
        char[] password = "TestMasterPassword123!".toCharArray();
        byte[] salt = new byte[8];

        // Act and Assert: Verify that the invalid salt length is rejected.
        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> passwordVerifier.generateVerifier(password, salt)
        );
    }


    /**
     * Verifies that the correct master password is accepted
     * when compared against its previously generated verifier.
     *
     * <p>The password and salt must match the values used during
     * verifier generation.</p>
     */
    @Test
    void shouldReturnTrueWhenPasswordMatchesVerifier() {

        // Arrange: Prepare a password, salt and its expected verifier.
        char[] password = "TestMasterPassword123!".toCharArray();
        byte[] salt = new byte[16];

        byte[] expectedVerifier =
                passwordVerifier.generateVerifier(password, salt);

        // Act: Verify the password against the generated verifier.
        boolean result = passwordVerifier.verifyPassword(
                password,
                salt,
                expectedVerifier
        );

        // Assert: The correct password must be accepted.
        org.junit.jupiter.api.Assertions.assertTrue(result);
    }


    /**
     * Verifies that an incorrect master password is rejected
     * when compared against the verifier of the original password.
     *
     * <p>The verifier must only match the password from which
     * it was originally generated when the same salt is used.</p>
     */
    @Test
    void shouldReturnFalseWhenPasswordDoesNotMatchVerifier() {

        // Arrange: Prepare the original password and an incorrect password.
        char[] originalPassword = "OriginalMasterPassword123!".toCharArray();
        char[] incorrectPassword = "IncorrectMasterPassword456!".toCharArray();
        byte[] salt = new byte[16];

        // Generate the expected verifier using the original password.
        byte[] expectedVerifier =
                passwordVerifier.generateVerifier(originalPassword, salt);

        // Act: Attempt verification using the incorrect password.
        boolean result = passwordVerifier.verifyPassword(
                incorrectPassword,
                salt,
                expectedVerifier
        );

        // Assert: The incorrect password must be rejected.
        org.junit.jupiter.api.Assertions.assertFalse(result);
    }


    /**
     * Verifies that password verification throws an
     * IllegalArgumentException when the expected verifier is null.
     *
     * <p>A stored verifier is mandatory because the method needs
     * a reference value against which to compare the derived verifier.</p>
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenExpectedVerifierIsNull() {

        // Arrange: Prepare a valid password and salt, but a null verifier.
        char[] password = "TestMasterPassword123!".toCharArray();
        byte[] salt = new byte[16];
        byte[] expectedVerifier = null;

        // Act and Assert: Verify that the null verifier is rejected.
        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> passwordVerifier.verifyPassword(
                        password,
                        salt,
                        expectedVerifier
                )
        );
    }



    /**
     * Verifies that password verification rejects an expected verifier
     * whose length is different from the required 32 bytes.
     *
     * <p>Enforcing a fixed verifier length ensures consistency with
     * the PBKDF2 output configuration.</p>
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenExpectedVerifierLengthIsInvalid() {

        // Arrange: Prepare a valid password and salt with an invalid verifier.
        char[] password = "TestMasterPassword123!".toCharArray();
        byte[] salt = new byte[16];
        byte[] expectedVerifier = new byte[16];

        // Act and Assert: Verify that the incorrect verifier length is rejected.
        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> passwordVerifier.verifyPassword(
                        password,
                        salt,
                        expectedVerifier
                )
        );
    }


    /**
     * Verifies that the password verifier is cryptographically
     * independent from the master encryption key.
     *
     * <p>Authentication and encryption must use separate derived
     * values, even when they originate from the same password and
     * vault salt.</p>
     */
    @Test
    void shouldGenerateVerifierDifferentFromMasterKey() {

        // Arrange: Prepare a password and a shared vault salt.
        char[] password = "TestMasterPassword123!".toCharArray();
        byte[] salt = new byte[16];

        MasterKeyDeriver masterKeyDeriver = new MasterKeyDeriver();

        // Act: Derive the encryption key and authentication verifier.
        byte[] masterKey = masterKeyDeriver.deriveKey(password, salt).getEncoded();

        byte[] verifier =
                passwordVerifier.generateVerifier(password, salt);

        // Assert: Both cryptographic values must be different.
        org.junit.jupiter.api.Assertions.assertFalse(
                java.util.Arrays.equals(masterKey, verifier)
        );
    }



    /**
     * Verifies that generating a password verifier does not modify
     * the original salt supplied by the caller.
     *
     * <p>The verifier implementation must use temporary copies when
     * preparing its domain-separated salt.</p>
     */
    @Test
    void shouldNotModifyOriginalSaltWhenGeneratingVerifier() {

        // Arrange: Prepare a password and a salt containing known values.
        char[] password = "TestMasterPassword123!".toCharArray();
        byte[] salt = new byte[16];

        java.util.Arrays.fill(salt, (byte) 7);

        byte[] originalSalt = salt.clone();

        // Act: Generate the password verifier.
        passwordVerifier.generateVerifier(password, salt);

        // Assert: Verify that the original salt remains unchanged.
        org.junit.jupiter.api.Assertions.assertArrayEquals(
                originalSalt,
                salt
        );
    }






}