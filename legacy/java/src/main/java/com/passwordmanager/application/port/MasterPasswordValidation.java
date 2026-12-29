package com.passwordmanager.application.port;

import java.util.List;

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

    /**
     * Returns the validation errors found in the supplied password.
     *
     * <p>The default implementation executes the validation process
     * and returns the exception message when validation fails.
     * Implementations may override this method to provide detailed
     * validation errors.</p>
     *
     * @param password the master password to inspect
     * @return a list containing the validation errors
     */
    default List<String> getValidationErrors(char[] password) {
        try {
            validate(password);
            return List.of();
        } catch (IllegalArgumentException exception) {
            return List.of(exception.getMessage());
        }
    }
}