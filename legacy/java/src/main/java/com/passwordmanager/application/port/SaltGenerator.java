
package com.passwordmanager.application.port;

/**
 * Defines the operation required by the application to generate
 * cryptographic salts.
 *
 * <p>This interface isolates the application layer from the concrete
 * cryptographic implementation used by the infrastructure layer.</p>
 */
public interface SaltGenerator {

    /**
     * Generates a new cryptographically secure salt.
     *
     * @return a newly generated salt
     */
    byte[] generateSalt();
}
