package com.passwordmanager.application.port;

/**
 * Defines the contract for verifying a master password.
 *
 * <p>Implementations compare a supplied password against the
 * previously stored password verifier.</p>
 */
public interface PasswordVerification {

    /**
     * Checks whether the supplied password matches the expected verifier.
     *
     * @param password the password to verify
     * @param salt the salt associated with the stored verifier
     * @param expectedVerifier the previously stored password verifier
     * @return true if the password matches; false otherwise
     */
    boolean verifyPassword(
            char[] password,
            byte[] salt,
            byte[] expectedVerifier
    );
}