package com.passwordmanager.infrastructure.security;

// Java Cryptography Architecture (JCA) classes used for key management.
import javax.crypto.SecretKey;          // Represents a cryptographic secret key.
import javax.crypto.SecretKeyFactory;   // Generates secret keys using a specified derivation algorithm.

// Classes used by the Password-Based Key Derivation Function 2 (PBKDF2).
import javax.crypto.spec.PBEKeySpec;     // Holds the password, salt, iteration count and derived key length.
import javax.crypto.spec.SecretKeySpec;  // Converts derived key bytes into an AES secret key.

// Java security classes.
import java.security.GeneralSecurityException; // Represents errors during cryptographic operations.
import java.security.SecureRandom;              // Generates cryptographically secure random values.

// Utility classes.
import java.util.Arrays; // Provides methods for handling and clearing temporary arrays.

/**
 * Derives cryptographic AES-256 keys from master passwords using PBKDF2.
 *
 * <p>PBKDF2 (Password-Based Key Derivation Function 2) is a key derivation
 * algorithm designed to transform passwords into cryptographic keys.
 * It uses a pseudorandom function, a salt and multiple iterations to
 * make password-based key derivation computationally expensive.</p>
 *
 * <p>This implementation uses PBKDF2WithHmacSHA256 as its derivation
 * algorithm. HMAC-SHA-256 provides the underlying pseudorandom function
 * used by PBKDF2.</p>
 *
 * <p>A randomly generated 128-bit (16-byte) salt is used during each
 * derivation operation. The salt does not need to be secret and must
 * be stored alongside the encrypted data so that the same key can
 * be derived again when needed.</p>
 *
 * <p>The resulting key contains 256 bits (32 bytes), making it
 * compatible with AES-256-GCM encryption and decryption.</p>
 *
 * <p>The master password itself must never be stored. This class
 * is responsible exclusively for deriving cryptographic keys.
 * Encryption and decryption are handled by {@link CredentialEncryptor}.</p>
 *
 * @see CredentialEncryptor
 * @see SecretKeyFactory
 * @see PBEKeySpec
 * @see SecretKeySpec
 * @see SecureRandom
 */
public class MasterKeyDeriver {

    /**
     * Cryptographic algorithm used for password-based key derivation.
     *
     * <p>PBKDF2WithHmacSHA256 combines PBKDF2 with HMAC-SHA-256
     * to derive cryptographic keys from passwords.</p>
     */
    private static final String DERIVATION_ALGORITHM = "PBKDF2WithHmacSHA256";

    /**
     * Length of the randomly generated salt in bytes.
     *
     * <p>A 128-bit (16-byte) salt is used for each key derivation.</p>
     */
    private static final int SALT_LENGTH_BYTES = 16;

    /**
     * Length of the derived AES key in bits.
     *
     * <p>AES-256 requires a 256-bit key, equivalent to 32 bytes.</p>
     */
    private static final int KEY_LENGTH_BITS = 256;

    /**
     * Number of PBKDF2 iterations.
     *
     * <p>This value will be selected through performance benchmarking
     * and reviewed against current security recommendations.</p>
     */
    private static final int ITERATION_COUNT = 600_000;

    /**
     * Cryptographically secure random number generator.
     *
     * <p>Used to generate a new random salt for each key derivation.</p>
     */
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Generates a cryptographically secure random salt.
     *
     * <p>The generated salt contains 16 bytes (128 bits) and is used
     * during the PBKDF2 key derivation process.</p>
     *
     * <p>A new salt should be generated for each independent key
     * derivation. Using a different salt prevents identical master
     * passwords from automatically producing identical derived keys.</p>
     *
     * <p>The salt is not a secret value. It must be stored alongside
     * the encrypted vault data because the same salt is required
     * to derive the original key again.</p>
     *
     * @return a newly generated 16-byte random salt.
     */
    public byte[] generateSalt() {

        // Create a new byte array with the configured salt length.
        byte[] salt = new byte[SALT_LENGTH_BYTES];

        // Fill the array with cryptographically secure random bytes.
        secureRandom.nextBytes(salt);

        // Return the generated salt to the caller.
        return salt;
    }


    /**
     * Validates the master password used during key derivation.
     *
     * <p>The password must not be null, empty or contain only
     * whitespace characters.</p>
     *
     * <p>The original password array is not modified by this method.</p>
     *
     * @param masterPassword the master password to validate.
     * @throws IllegalArgumentException if the password is null,
     * empty or contains only whitespace characters.
     */
    private void validateMasterPassword(char[] masterPassword) {

        // Reject a null password reference.
        if (masterPassword == null) {
            throw new IllegalArgumentException(
                    "Master password cannot be null."
            );
        }

        // Reject an empty password array.
        if (masterPassword.length == 0) {
            throw new IllegalArgumentException(
                    "Master password cannot be empty."
            );
        }

        // Check whether every character is a whitespace character.
        boolean containsNonWhitespace = false;

        for (char character : masterPassword) {
            if (!Character.isWhitespace(character)) {
                containsNonWhitespace = true;
                break;
            }
        }

        // Reject passwords containing only whitespace characters.
        if (!containsNonWhitespace) {
            throw new IllegalArgumentException(
                    "Master password cannot contain only whitespace characters."
            );
        }
    }

    /**
     * Validates the salt used during key derivation.
     *
     * <p>The salt must not be null and must contain exactly
     * {@value #SALT_LENGTH_BYTES} bytes.</p>
     *
     * <p>A salt with an invalid length cannot be used reliably
     * with the expected key derivation configuration.</p>
     *
     * @param salt the salt to validate.
     * @throws IllegalArgumentException if the salt is null
     * or its length is invalid.
     */
    private void validateSalt(byte[] salt) {

        // Reject a null salt reference.
        if (salt == null) {
            throw new IllegalArgumentException(
                    "Salt cannot be null."
            );
        }

        // Reject salts whose length differs from the configured length.
        if (salt.length != SALT_LENGTH_BYTES) {
            throw new IllegalArgumentException(
                    "Salt must contain exactly "
                            + SALT_LENGTH_BYTES
                            + " bytes."
            );
        }
    }





}