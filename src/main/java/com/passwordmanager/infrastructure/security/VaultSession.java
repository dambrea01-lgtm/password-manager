package com.passwordmanager.infrastructure.security;

// Import the SecretKey interface to represent the derived AES encryption key.
// SecretKey provides a standard abstraction for cryptographic keys in Java.
import javax.crypto.SecretKey;

// Import Objects to validate constructor dependencies against null values.
import java.util.Objects;

/**
 * Manages the unlocked state of a password vault.
 *
 * <p>This class is responsible for maintaining the AES encryption key
 * derived from the user's master password while the vault is unlocked.</p>
 *
 * <p>The session does not generate a new salt. It receives the salt
 * associated with the existing vault when the vault is unlocked.</p>
 *
 * <p>When the vault is locked, the session clears its reference to the
 * derived key so that the key is no longer available through this object.</p>
 */
public class VaultSession {

    /**
     * Provides the functionality required to derive an AES key
     * from the user's master password and the vault's salt.
     */
    private final MasterKeyDeriver masterKeyDeriver;

    /**
     * Stores the AES key derived for the current unlocked session.
     *
     * <p>This field is null while the vault is locked.</p>
     */
    private SecretKey masterKey;

    /**
     * Indicates whether the vault is currently unlocked.
     */
    private boolean unlocked;

    /**
     * Creates a new vault session.
     *
     * @param masterKeyDeriver the component responsible for deriving
     *                         the AES encryption key; must not be null
     * @throws NullPointerException if masterKeyDeriver is null
     */
    public VaultSession(MasterKeyDeriver masterKeyDeriver) {
        this.masterKeyDeriver = Objects.requireNonNull(
                masterKeyDeriver,
                "MasterKeyDeriver must not be null."
        );

        this.masterKey = null;
        this.unlocked = false;
    }

    /**
     * Unlocks the vault by deriving its AES encryption key.
     *
     * <p>The supplied master password is processed together with the
     * salt stored in the vault. The resulting key is retained for
     * the duration of the unlocked session.</p>
     *
     * <p>The original password array belongs to the caller and is not
     * modified by this method. The caller remains responsible for
     * clearing it after use.</p>
     *
     * @param masterPassword the user's master password as a character array
     * @param salt the salt stored in the vault
     * @throws IllegalArgumentException if the password or salt is invalid
     */
    public void unlock(char[] masterPassword, byte[] salt) {

        // Derive the AES encryption key using the master password and the existing vault salt.
        // The salt must be the one stored in the vault because it is required to reproduce
        // the same encryption key whenever the user unlocks the vault.
        //
        // Objects.requireNonNull() verifies that the key derivation process returned
        // a valid SecretKey reference instead of null.
        //
        // If the derivation process unexpectedly returns null, a NullPointerException
        // is thrown immediately, preventing the session from entering an invalid state
        // where the vault would be marked as unlocked without having an encryption key.
        SecretKey derivedKey = Objects.requireNonNull(
                masterKeyDeriver.deriveKey(masterPassword, salt),
                "Derived master key must not be null."
        );

        // Retain the derived key for the current session.
        this.masterKey = derivedKey;

        // Mark the vault as unlocked only after successful key derivation.
        this.unlocked = true;
    }

    /**
     * Returns the AES encryption key associated with the current session.
     *
     * <p>The key can only be accessed while the vault is unlocked.
     * This prevents repository operations from using a key when
     * the session has already been locked.</p>
     *
     * @return the AES encryption key derived for this session
     * @throws IllegalStateException if the vault is locked
     */
    public SecretKey getMasterKey() {

        // Prevent access to the encryption key when the vault is locked.
        if (!unlocked) {
            throw new IllegalStateException("Vault is locked.");
        }

        // Return the key required by encryption and decryption operations.
        return masterKey;
    }

    /**
     * Locks the vault and clears the reference to the derived AES key.
     *
     * <p>After this method is called, the encryption key can no longer
     * be accessed through this session.</p>
     *
     * <p>Setting the key reference to null does not guarantee that the
     * underlying key material has been physically erased from memory.</p>
     */
    public void lock() {

        // Remove the reference to the AES key held by this session.
        this.masterKey = null;

        // Mark the vault as locked.
        this.unlocked = false;
    }

    /**
     * Checks whether the vault is currently unlocked.
     *
     * @return true if the vault is unlocked; false otherwise
     */
    public boolean isUnlocked() {

        // Return the current state of the vault session.
        return unlocked;
    }
}