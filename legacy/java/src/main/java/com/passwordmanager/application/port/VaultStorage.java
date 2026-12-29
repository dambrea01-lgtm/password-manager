
package com.passwordmanager.application.port;

import java.io.IOException;

/**
 * Defines the storage operations required by the application to manage a vault.
 *
 * <p>This interface acts as an application port. It allows application
 * services to interact with vault storage without depending on a concrete
 * infrastructure implementation or its persistence models.</p>
 *
 * <p>The infrastructure layer is responsible for implementing this
 * interface and translating application requests into file operations.</p>
 */
public interface VaultStorage {

    /**
     * Checks whether a vault already exists in persistent storage.
     *
     * @return true if the vault exists; false otherwise
     */
    boolean exists();

    /**
     * Creates and persists a new empty vault using the supplied salt.
     *
     * @param salt the cryptographic salt associated with the new vault
     * @throws IOException if an error occurs while creating or saving the vault
     */
    void createEmptyVault(byte[] salt) throws IOException;

    /**
     * Deletes the vault from persistent storage.
     *
     * <p>This operation can be used by application services to compensate
     * for a failed vault creation process.</p>
     *
     * @throws IOException if an error occurs while deleting the vault
     */
    void delete() throws IOException;
}
