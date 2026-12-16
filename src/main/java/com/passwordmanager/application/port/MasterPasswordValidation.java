
package com.passwordmanager.application.port;

/**
 * Defines the application-level contract for validating master passwords.
 *
 * <p>This interface keeps the application layer independent from the
 * infrastructure implementation responsible for enforcing password
 * security requirements.</p>
 *
 * <p>The implementation determines whether a password satisfies the
 * application's security policy and reports invalid passwords through
 * an IllegalArgumentException.</p>
 */
public interface MasterPasswordValidation {

    /**
     * Validates a master password against the security requirements.
     *
     * @param password the master password to validate
     * @throws IllegalArgumentException if the password does not meet
     *                                  the security requirements
     */
    void validate(char[] password);
}
