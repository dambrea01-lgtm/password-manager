package com.passwordmanager.application.service;

import com.passwordmanager.application.port.MasterKeyDerivation;

import javax.crypto.SecretKey;
import java.util.Objects;

/**
 * Represents an active or locked vault session.
 *
 * <p>A vault session manages the master encryption key while the vault
 * is unlocked. It provides controlled access to the key and allows
 * the session to be locked when access is no longer required.</p>
 *
 * <p>The master key is derived through the MasterKeyDerivation
 * application port, keeping this class independent of a specific
 * key derivation implementation.</p>
 *
 * <p>Locking a session removes the application's reference to the
 * master key. However, this does not guarantee that the key material
 * has been physically erased from memory.</p>
 */
public class VaultSession {

    /**
     * Application port responsible for deriving the master key.
     */
    private final MasterKeyDerivation masterKeyDerivation;

    /**
     * Master encryption key available while the vault is unlocked.
     */
    private SecretKey masterKey;

    /**
     * Indicates whether the vault session is currently unlocked.
     */
    private boolean unlocked;

    /**
     * Creates a new locked vault session.
     *
     * @param masterKeyDerivation the service used to derive the master key
     * @throws NullPointerException if the key derivation dependency is null
     */
    public VaultSession(MasterKeyDerivation masterKeyDerivation) {
        this.masterKeyDerivation = Objects.requireNonNull(
                masterKeyDerivation,
                "Master key derivation must not be null."
        );

        // A newly created session must always start in a locked state.
        this.masterKey = null;
        this.unlocked = false;
    }

    /**
     * Unlocks the vault by deriving its master encryption key.
     *
     * <p>The supplied salt must belong to the vault being unlocked.
     * Password verification must be performed by the application
     * service before this method is called.</p>
     *
     * @param masterPassword the master password used for key derivation
     * @param salt           the salt stored in the vault metadata
     * @throws NullPointerException     if the password or salt is null
     * @throws IllegalArgumentException if the password or salt is invalid
     */
    public void unlock(char[] masterPassword, byte[] salt) {
        // Derive the encryption key using the supplied password and salt.
        SecretKey derivedKey = masterKeyDerivation.deriveKey(
                masterPassword,
                salt
        );

        // Store the derived key only after derivation succeeds.
        this.masterKey = Objects.requireNonNull(
                derivedKey,
                "Derived master key must not be null."
        );

        // Mark the session as unlocked once the key is available.
        this.unlocked = true;
    }

    /**
     * Returns the master encryption key if the session is unlocked.
     *
     * @return the current master encryption key
     * @throws IllegalStateException if the session is locked
     */
    public SecretKey getMasterKey() {
        // Prevent access to the encryption key while the vault is locked.
        if (!unlocked) {
            throw new IllegalStateException("Vault is locked.");
        }

        return masterKey;
    }

    /**
     * Locks the vault session and removes the master key reference.
     *
     * <p>This method prevents further access to the key through this
     * session. It does not guarantee physical memory erasure.</p>
     */
    public void lock() {
        // Remove the application's reference to the master key.
        this.masterKey = null;

        // Update the session state.
        this.unlocked = false;
    }

    /**
     * Indicates whether the vault session is currently unlocked.
     *
     * @return true if the session is unlocked; false otherwise
     */
    public boolean isUnlocked() {
        return unlocked;
    }
}