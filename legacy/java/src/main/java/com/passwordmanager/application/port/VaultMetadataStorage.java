
package com.passwordmanager.application.port;

import com.passwordmanager.domain.model.VaultMetadata;

import java.io.IOException;

/**
 * Defines the storage operations required to manage vault security metadata.
 *
 * <p>This interface belongs to the application layer and acts as an
 * output port for metadata persistence.</p>
 *
 * <p>It allows application services to store and retrieve vault metadata
 * without depending on a specific persistence technology or infrastructure
 * implementation.</p>
 *
 * <p>Infrastructure components are responsible for implementing this
 * interface and handling the actual persistence operations.</p>
 */
public interface VaultMetadataStorage {

    /**
     * Checks whether vault security metadata already exists.
     *
     * @return true if metadata exists, false otherwise
     */
    boolean exists();

    /**
     * Stores the security metadata associated with a password vault.
     *
     * @param metadata the metadata to store
     * @throws IOException if the metadata cannot be persisted
     */
    void save(VaultMetadata metadata) throws IOException;

    /**
     * Loads the security metadata associated with a password vault.
     *
     * @return the stored vault metadata
     * @throws IOException if the metadata cannot be retrieved
     */
    VaultMetadata load() throws IOException;

    /**
     * Deletes the stored security metadata.
     *
     * <p>This operation can be used by application services to compensate
     * for a failed vault creation process.</p>
     *
     * @throws IOException if an error occurs while deleting the metadata
     */
    void delete() throws IOException;
}
