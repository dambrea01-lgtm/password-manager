
package com.passwordmanager.application.port;

/**
 * Defines the application contract for generating password verifiers.
 *
 * <p>This interface belongs to the application layer and allows application
 * services to request password verifier generation without depending on a
 * specific cryptographic implementation.</p>
 *
 * <p>Infrastructure components are responsible for implementing this
 * contract using an appropriate password-based key derivation algorithm.</p>
 */
public interface PasswordVerifierGenerator {

    /**
     * Generates a cryptographic verifier from a password and a salt.
     *
     * <p>The generated verifier can later be used to check whether a
     * password supplied by the user matches the password originally
     * associated with the vault.</p>
     *
     * <p>The implementation must not modify the original password array
     * or salt array supplied by the caller.</p>
     *
     * @param password the password used to generate the verifier
     * @param salt the 16-byte salt associated with the vault
     * @return the generated password verifier as a byte array
     * @throws IllegalArgumentException if the password or salt is invalid
     */
    byte[] generateVerifier(char[] password, byte[] salt);
}
