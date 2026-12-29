
package com.passwordmanager.domain.model;

import java.util.Objects;

/**
 * Represents the security metadata associated with a password vault.
 *
 * <p>This record stores the cryptographic salt and password verifier
 * required to validate a master password without storing the original
 * password or the derived master key.</p>
 *
 * <p>The salt is used during master key derivation and password
 * verification. The password verifier is independently derived
 * using PBKDF2-HMAC-SHA-256 with a dedicated authentication
 * domain-separation label.</p>
 *
 * <p>Both byte arrays are protected through defensive copying. This
 * prevents external code from modifying the internal metadata after
 * construction or through accessor methods.</p>
 *
 * <p>This class belongs to the domain layer because it represents
 * security-related data independently of how that data is persisted.</p>
 *
 * @param salt the 16-byte cryptographic salt used for key derivation
 * @param passwordVerifier the 32-byte cryptographic password verifier
 */
public record VaultMetadata(byte[] salt, byte[] passwordVerifier) {

    /**
     * Validates and defensively copies the supplied security metadata.
     *
     * @throws NullPointerException if salt or passwordVerifier is null
     * @throws IllegalArgumentException if either array has an invalid length
     */
    public VaultMetadata {

        Objects.requireNonNull(salt, "Salt must not be null.");
        Objects.requireNonNull(
                passwordVerifier,
                "Password verifier must not be null."
        );

        if (salt.length != 16) {
            throw new IllegalArgumentException(
                    "Salt must contain exactly 16 bytes."
            );
        }

        if (passwordVerifier.length != 32) {
            throw new IllegalArgumentException(
                    "Password verifier must contain exactly 32 bytes."
            );
        }

        // Store independent copies to prevent external modifications.
        salt = salt.clone();
        passwordVerifier = passwordVerifier.clone();
    }

    /**
     * Returns a defensive copy of the cryptographic salt.
     *
     * @return a copy of the salt
     */
    @Override
    public byte[] salt() {
        return salt.clone();
    }

    /**
     * Returns a defensive copy of the password verifier.
     *
     * @return a copy of the password verifier
     */
    @Override
    public byte[] passwordVerifier() {
        return passwordVerifier.clone();
    }
}
