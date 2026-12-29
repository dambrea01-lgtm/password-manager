package com.passwordmanager.infrastructure.persistence;

// Import List to represent the collection of encrypted credentials.
import java.util.List;

/**
 * Represents the complete data structure of a password vault.
 *
 * <p>A vault contains a format version, the cryptographic salt required
 * to derive the master encryption key, and a collection of encrypted
 * credentials.</p>
 *
 * <p>This record belongs to the persistence layer. It does not contain
 * encryption or decryption logic; those responsibilities belong to
 * the security components.</p>
 *
 * @param formatVersion the version of the vault file format
 * @param salt the cryptographic salt used for master key derivation
 * @param credentials the collection of encrypted credentials
 */
public record VaultFile(
        int formatVersion,
        byte[] salt,
        List<EncryptedCredentialData> credentials
) {

    /**
     * Validates and defensively copies the data provided to the record.
     *
     * <p>A compact constructor allows validation and normalization of
     * record components without explicitly declaring constructor parameters
     * or assigning each component manually.</p>
     *
     * @throws IllegalArgumentException if the format version is invalid
     * @throws IllegalArgumentException if the salt is null or does not
     * contain exactly 16 bytes
     * @throws NullPointerException if the credentials list is null or
     * contains a null element
     */
    public VaultFile {

        // A valid vault format version must be a positive number.
        if (formatVersion <= 0) {
            throw new IllegalArgumentException(
                    "Vault format version must be greater than zero."
            );
        }

        // A salt is mandatory because it is required to derive the master key.
        if (salt == null) {
            throw new IllegalArgumentException(
                    "Vault salt must not be null."
            );
        }

        // MasterKeyDeriver generates and expects exactly 16 salt bytes.
        if (salt.length != 16) {
            throw new IllegalArgumentException(
                    "Vault salt must contain exactly 16 bytes."
            );
        }

        // Clone the array to prevent external modifications after construction.
        salt = salt.clone();

        // List.copyOf creates an immutable copy and rejects null lists or elements.
        credentials = List.copyOf(credentials);
    }

    /**
     * Returns a defensive copy of the cryptographic salt.
     *
     * <p>Although the compact constructor already creates a copy of the
     * original salt array, Java records normally return their internal
     * array reference through the automatically generated accessor.</p>
     *
     * <p>Returning another copy prevents external code from modifying
     * the internal salt stored in this record.</p>
     *
     * @return a new byte array containing the same salt bytes
     */
    @Override
    public byte[] salt() {

        // Return a copy instead of exposing the internal array reference.
        return salt.clone();
    }
}