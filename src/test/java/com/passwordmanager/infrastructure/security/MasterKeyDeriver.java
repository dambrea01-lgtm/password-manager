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



}