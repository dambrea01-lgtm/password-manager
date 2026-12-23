package com.passwordmanager.application.port;

import javax.crypto.SecretKey;

/**
 * Defines the contract for deriving a master encryption key.
 *
 * <p>This interface allows the application layer to request
 * cryptographic key derivation without depending on a specific
 * infrastructure implementation.</p>
 */
public interface MasterKeyDerivation {

    /**
     * Derives an encryption key from a master password and salt.
     *
     * @param masterPassword the master password
     * @param salt the salt associated with the vault
     * @return the derived AES secret key
     */
    SecretKey deriveKey(char[] masterPassword, byte[] salt);
}