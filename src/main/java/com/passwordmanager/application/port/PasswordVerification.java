package com.passwordmanager.application.port;

/**
 * Defines the application contract for verifying master passwords.
 *
 * <p>This interface allows application services to verify a supplied
 * password against a previously generated password verifier without
 * depending on a specific cryptographic implementation.</p>
 *
 * <p>Infrastructure components are responsible for implementing
 * this contract using an appropriate password verification mechanism.</p>
 */
public interface PasswordVerification {

    /**
     * Checks whether a supplied password matches the expected verifier.
     *
     * @param password the password supplied for authentication
     * @param salt the salt associated with the vault
     * @param expectedVerifier the previously stored password verifier
     * @return true if the password matches, false otherwise
     * @throws IllegalArgumentException if any argument is invalid
     */
    boolean verifyPassword(
            char[] password,
            byte[] salt,
            byte[] expectedVerifier
    );
}