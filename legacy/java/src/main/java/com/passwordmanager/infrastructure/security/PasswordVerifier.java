
package com.passwordmanager.infrastructure.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.util.Objects;
import java.security.MessageDigest;
import java.util.Arrays;
import java.nio.charset.StandardCharsets;
import com.passwordmanager.application.port.PasswordVerifierGenerator;

// Application layer port for password verification.
import com.passwordmanager.application.port.PasswordVerification;

/**
 * Generates and verifies password verifiers used to authenticate
 * access to the password vault.
 *
 * <p>This class uses PBKDF2 with HMAC-SHA-256 to derive a dedicated
 * authentication verifier from the master password and vault salt.</p>
 *
 * <p>The verifier is independent of the AES encryption key. This
 * separation prevents the same derived key from being reused for
 * different cryptographic purposes.</p>
 */
public class PasswordVerifier implements PasswordVerifierGenerator, PasswordVerification {

    /**
     * Number of PBKDF2 iterations used for password verification.
     *
     * <p>This value is intentionally aligned with the project's
     * existing password-based key derivation configuration.</p>
     */
    private static final int ITERATIONS = 600_000;

    /**
     * Length of the generated verifier, expressed in bits.
     */
    private static final int VERIFIER_LENGTH_BITS = 256;

    /**
     * Expected salt length, expressed in bytes.
     */
    private static final int SALT_LENGTH_BYTES = 16;

    /**
     * Domain-separation label used exclusively for password verification.
     *
     * <p>This label ensures that password verification uses a different
     * PBKDF2 salt from the one used for master encryption key derivation.</p>
     */
    private static final byte[] VERIFIER_DOMAIN =
            "PASSWORD_MANAGER_AUTH_VERIFIER_V1"
                    .getBytes(StandardCharsets.UTF_8);


    /**
     * Generates a password verifier using PBKDF2-HMAC-SHA-256.
     *
     * <p>A dedicated domain-separation label is combined with the
     * vault salt. This ensures that the authentication verifier
     * differs from the master encryption key derived by MasterKeyDeriver.</p>
     *
     * @param password master password used to generate the verifier
     * @param salt unique salt associated with the vault
     * @return a 32-byte password verifier
     * @throws IllegalArgumentException if the password or salt is invalid
     * @throws IllegalStateException if the cryptographic algorithm is unavailable
     */
    @Override
    public byte[] generateVerifier(char[] password, byte[] salt) {

        // Validate the supplied password.
        if (password == null || password.length == 0) {
            throw new IllegalArgumentException("Password must not be null or empty.");
        }

        // Validate the supplied salt.
        if (salt == null || salt.length != SALT_LENGTH_BYTES) {
            throw new IllegalArgumentException("Salt must contain exactly 16 bytes.");
        }

        // Create a defensive copy of the original vault salt.
        byte[] saltCopy = salt.clone();

        // Create a new salt containing the authentication domain label
        // followed by the original vault salt.
        byte[] verifierSalt = new byte[VERIFIER_DOMAIN.length + saltCopy.length];

        System.arraycopy(
                VERIFIER_DOMAIN,
                0,
                verifierSalt,
                0,
                VERIFIER_DOMAIN.length
        );

        System.arraycopy(
                saltCopy,
                0,
                verifierSalt,
                VERIFIER_DOMAIN.length,
                saltCopy.length
        );

        // Configure PBKDF2 using the dedicated authentication salt.
        PBEKeySpec keySpec = new PBEKeySpec(
                password,
                verifierSalt,
                ITERATIONS,
                VERIFIER_LENGTH_BITS
        );

        try {
            // Obtain the PBKDF2 implementation provided by the JCA.
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            // Derive the dedicated authentication verifier.
            return factory.generateSecret(keySpec).getEncoded();

        } catch (GeneralSecurityException exception) {

            // Convert the checked cryptographic exception into an
            // unchecked exception suitable for this infrastructure class.
            throw new IllegalStateException(
                    "Unable to generate password verifier.",
                    exception
            );

        } finally {

            // Clear the password copy maintained internally by PBEKeySpec.
            keySpec.clearPassword();

            // Clear temporary salt arrays.
            java.util.Arrays.fill(saltCopy, (byte) 0);
            java.util.Arrays.fill(verifierSalt, (byte) 0);
        }
    }



    /**
     * Verifies whether the supplied password matches an expected verifier.
     *
     * <p>The method derives a new verifier using the supplied password
     * and salt, then compares it with the previously stored verifier.</p>
     *
     * <p>MessageDigest.isEqual() is used instead of Arrays.equals()
     * to perform a comparison designed to avoid timing differences
     * based on the matching prefix.</p>
     *
     * @param password         password to verify
     * @param salt             salt associated with the vault
     * @param expectedVerifier previously stored password verifier
     * @return true if the generated verifier matches the expected verifier;
     *         false otherwise
     * @throws IllegalArgumentException if any required argument is invalid
     */
    @Override
    public boolean verifyPassword(
            char[] password,
            byte[] salt,
            byte[] expectedVerifier
    ) {

        // Reject a null expected verifier.
        if (expectedVerifier == null) {
            throw new IllegalArgumentException(
                    "Expected verifier must not be null."
            );
        }

        // Reject verifiers whose length differs from the expected 32 bytes.
        if (expectedVerifier.length != VERIFIER_LENGTH_BITS / 8) {
            throw new IllegalArgumentException(
                    "Expected verifier must contain exactly 32 bytes."
            );
        }

        // Generate a verifier using the supplied password and salt.
        byte[] actualVerifier = generateVerifier(password, salt);

        try {
            // Compare both values using a timing-resistant comparison method.
            return MessageDigest.isEqual(actualVerifier, expectedVerifier);

        } finally {
            // Clear the temporary verifier after the comparison.
            Arrays.fill(actualVerifier, (byte) 0);
        }
    }

}
