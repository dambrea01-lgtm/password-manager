
package com.passwordmanager.infrastructure.security;

import com.passwordmanager.application.port.SaltGenerator;

// Application layer port for master key derivation.
import com.passwordmanager.application.port.MasterKeyDerivation;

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
 * Derives cryptographic AES-256 keys from master passwords using PBKDF2
 * and provides cryptographically secure salt generation.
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
 * new vault creation. The salt does not need to be secret and must
 * be stored alongside the encrypted data so that the same key can
 * be derived again when the vault is unlocked.</p>
 *
 * <p>The resulting key contains 256 bits (32 bytes), making it
 * compatible with AES-256-GCM encryption and decryption.</p>
 *
 * <p>The master password itself must never be stored. This class
 * is responsible exclusively for generating salts and deriving
 * cryptographic keys. Encryption and decryption are handled by
 * {@link CredentialEncryptor}.</p>
 *
 * <p>This class implements {@link SaltGenerator}, allowing the
 * application layer to request cryptographically secure salts
 * without depending directly on this infrastructure implementation.</p>
 *
 * <p>It also implements {@link MasterKeyDerivation}, providing
 * the application layer with an abstraction for deriving
 * AES encryption keys from master passwords and stored salts.</p>
 *
 * @see CredentialEncryptor
 * @see SecretKeyFactory
 * @see PBEKeySpec
 * @see SecretKeySpec
 * @see SecureRandom
 * @see SaltGenerator
 * @see MasterKeyDerivation
 */
public class MasterKeyDeriver implements SaltGenerator, MasterKeyDerivation {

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
     * <p>This value determines how computationally expensive
     * the password-based key derivation process will be.</p>
     */
    private static final int ITERATION_COUNT = 600_000;

    /**
     * Cryptographically secure random number generator.
     *
     * <p>Used to generate a new random salt for each new vault.</p>
     */
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Generates a cryptographically secure random salt for a new
     * password-based key derivation context.
     *
     * <p>The method creates a salt containing exactly
     * {@value #SALT_LENGTH_BYTES} bytes (128 bits) using the
     * {@link SecureRandom} class.</p>
     *
     * <p><strong>Salt lifecycle:</strong></p>
     *
     * <ul>
     *     <li>When a new vault is created, generate a fresh salt and
     *         store it alongside the vault's encrypted data or metadata.</li>
     *
     *     <li>When the same vault is unlocked again, reuse its previously
     *         stored salt together with the supplied master password.
     *         This is necessary to derive the same encryption key.</li>
     *
     *     <li>Do not generate a new salt every time the vault is unlocked.
     *         Doing so would produce a different derived key, preventing
     *         the application from decrypting the existing data.</li>
     *
     *     <li>When creating a new vault or intentionally changing its
     *         encryption key, generate a new salt and coordinate its
     *         storage with the corresponding key derivation and encryption
     *         process.</li>
     * </ul>
     *
     * <p>The salt is not a secret and does not need to be encrypted.
     * Its purpose is to ensure that identical master passwords can
     * produce different derived keys when different salts are used.</p>
     *
     * <p>This method implements the {@link SaltGenerator#generateSalt()}
     * contract defined in the application layer.</p>
     *
     * @return a newly generated random salt containing exactly
     *         {@value #SALT_LENGTH_BYTES} bytes.
     *
     * @see SecureRandom
     * @see #deriveKey(char[], byte[])
     * @see SaltGenerator#generateSalt()
     */
    @Override
    public byte[] generateSalt() {

        // Create a new byte array with the configured salt length.
        byte[] salt = new byte[SALT_LENGTH_BYTES];

        // Fill the array with cryptographically secure random bytes.
        // SecureRandom is designed for generating unpredictable values
        // suitable for cryptographic operations.
        secureRandom.nextBytes(salt);

        // Return the generated salt to the caller.
        // The caller is responsible for storing it with the vault.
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

    /**
     * Derives an AES-256 secret key from a master password and a salt
     * using the PBKDF2 key derivation function with HMAC-SHA-256.
     *
     * <p>The master password is processed together with the provided
     * salt and a configurable iteration count to derive a
     * cryptographic key containing 256 bits (32 bytes).</p>
     *
     * <p>The resulting key is compatible with the AES-256-GCM
     * encryption mechanism implemented by {@link CredentialEncryptor}.</p>
     *
     * <p>The supplied password array is not modified by this method.
     * The caller remains responsible for clearing its contents
     * when they are no longer required.</p>
     *
     * @param masterPassword the master password used as the input
     *                       for key derivation.
     * @param salt the 16-byte random salt used during derivation.
     * @return an AES secret key containing 256 bits.
     * @throws IllegalArgumentException if the password or salt
     *                                  does not satisfy the validation rules.
     * @throws IllegalStateException if the configured key derivation
     *                               algorithm is unavailable or fails.
     *
     * <p><strong>Classes involved in key derivation:</strong></p>
     *
     * <ul>
     *     <li>{@link PBEKeySpec}: Holds the master password, salt,
     *         iteration count and requested key length. Its
     *         {@link PBEKeySpec#clearPassword()} method clears its
     *         internal password copy when it is no longer needed.</li>
     *
     *     <li>{@link SecretKeyFactory}: Creates a secret key using
     *         the configured PBKDF2-HMAC-SHA-256 algorithm.</li>
     *
     *     <li>{@link SecretKeySpec}: Wraps the derived key bytes
     *         in an object that represents an AES secret key.</li>
     *
     *     <li>{@link GeneralSecurityException}: Represents security-related
     *         failures that may occur while obtaining the key factory
     *         or deriving the secret key.</li>
     *
     *     <li>{@link Arrays}: Provides methods such as
     *         {@link Arrays#fill(byte[], byte)} to overwrite temporary
     *         key material after it has been used.</li>
     * </ul>
     */
    @Override
    public SecretKey deriveKey(char[] masterPassword, byte[] salt) {

        // Validate the master password before starting the derivation process.
        // This prevents null, empty or whitespace-only passwords from being used.
        validateMasterPassword(masterPassword);

        // Validate the salt to ensure it has the required length of 16 bytes.
        // A valid salt is necessary for the PBKDF2 derivation process.
        validateSalt(salt);

        // Create a PBEKeySpec containing all parameters required by PBKDF2:
        //
        // - masterPassword: the password from which the key will be derived.
        // - salt: a random value that helps prevent identical passwords
        //   from producing identical derived keys.
        // - ITERATION_COUNT: the number of derivation iterations.
        // - KEY_LENGTH_BITS: the desired length of the resulting key (256 bits).
        //
        // PBEKeySpec maintains its own internal copy of the password.
        // This copy must be cleared with clearPassword() when no longer needed.
        PBEKeySpec keySpec = new PBEKeySpec(
                masterPassword,
                salt,
                ITERATION_COUNT,
                KEY_LENGTH_BITS
        );

        // Initialize the temporary key byte array to null.
        // It will receive the derived key material inside the try block.
        // Initializing it here allows the finally block to access it safely,
        // even if an exception occurs before key derivation is completed.
        byte[] derivedKeyBytes = null;

        try {

            // Obtain a SecretKeyFactory configured with PBKDF2 and HMAC-SHA-256.
            // This factory provides the cryptographic implementation
            // responsible for deriving a secret key from the supplied parameters.
            SecretKeyFactory secretKeyFactory =
                    SecretKeyFactory.getInstance(DERIVATION_ALGORITHM);

            // Execute the PBKDF2 key derivation process using the parameters
            // stored in the PBEKeySpec object.
            //
            // 1. generateSecret(keySpec):
            //    Performs the actual PBKDF2 derivation using the master password,
            //    salt, iteration count and requested key length.
            //
            // 2. getEncoded():
            //    Extracts the raw binary representation of the derived secret key
            //    as a byte array.
            //
            // The resulting byte array contains the derived key material.
            // These bytes are sensitive cryptographic data and must be cleared
            // when they are no longer needed.
            derivedKeyBytes =
                    secretKeyFactory.generateSecret(keySpec).getEncoded();

            // Verify that the cryptographic provider returned encoded key material.
            // A null result means that the derived key cannot be represented
            // as a byte array, so it cannot be used to construct an AES key.
            if (derivedKeyBytes == null) {
                throw new IllegalStateException(
                        "The key derivation provider returned no encoded key material."
                );
            }

            // Verify that the derived key contains exactly 32 bytes (256 bits).
            // This ensures that the resulting key has the expected AES-256 length.
            if (derivedKeyBytes.length != KEY_LENGTH_BITS / Byte.SIZE) {
                throw new IllegalStateException(
                        "The key derivation provider returned an invalid key length."
                );
            }

            // Create an AES secret key from the derived key bytes.
            //
            // SecretKeySpec implements the SecretKey interface and associates
            // the supplied byte array with the AES algorithm.
            //
            // Its constructor copies the supplied key bytes, allowing the temporary
            // derivedKeyBytes array to be cleared later without affecting the AES key.
            SecretKey secretKey = new SecretKeySpec(derivedKeyBytes, "AES");

            // Return the derived AES-256 secret key.
            //
            // The finally block will still execute before the method returns,
            // ensuring that temporary sensitive data is cleaned up.
            return secretKey;

        } catch (GeneralSecurityException exception) {

            // Convert checked cryptographic exceptions into IllegalStateException.
            //
            // This provides a consistent exception contract for callers of this method.
            // The original exception is preserved as the cause to retain diagnostic
            // information without exposing sensitive password or key material.
            throw new IllegalStateException(
                    "Unable to derive the master encryption key.",
                    exception
            );

        } finally {

            // Clear the internal password copy maintained by PBEKeySpec.
            // This reduces the time that the copied password remains in memory.
            keySpec.clearPassword();

            // Overwrite the temporary derived key byte array with zeros.
            //
            // SecretKeySpec has already copied the key bytes into its own storage,
            // so clearing this temporary array does not invalidate the AES key.
            //
            // The null check prevents an error if key derivation failed before
            // the temporary array was initialized with key material.
            if (derivedKeyBytes != null) {
                Arrays.fill(derivedKeyBytes, (byte) 0);
            }
        }
    }
}
