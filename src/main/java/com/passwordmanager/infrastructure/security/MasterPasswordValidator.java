
package com.passwordmanager.infrastructure.security;

// Import used to validate objects and prevent null references.
import java.util.Objects;

/**
 * Validates master passwords entered manually by the user.
 *
 * <p>This class checks whether a master password meets the minimum
 * security requirements defined by the application.</p>
 *
 * <p>A valid master password must:</p>
 * <ul>
 *     <li>Contain at least 16 characters.</li>
 *     <li>Contain at least one uppercase letter (A-Z).</li>
 *     <li>Contain at least one lowercase letter (a-z).</li>
 *     <li>Contain at least one digit (0-9).</li>
 *     <li>Contain at least one symbol.</li>
 *     <li>Not start or end with whitespace.</li>
 * </ul>
 *
 * <p>The password is received as a char array instead of a String.
 * This allows the caller to overwrite the array when it is no longer
 * needed, reducing the time sensitive data remains in memory.</p>
 *
 * <p>This class does not modify the supplied password array.
 * The caller remains responsible for clearing it when appropriate.</p>
 */
public class MasterPasswordValidator {

    /**
     * Defines the minimum permitted length for a master password.
     */
    private static final int MIN_PASSWORD_LENGTH = 16;

    /**
     * Private constructor prevents unnecessary instances
     * from being created if the class is later adapted to a utility design.
     *
     * <p>This class currently uses public instance methods, so this
     * constructor is intentionally not declared.</p>
     */

    /**
     * Checks whether a password satisfies all master password requirements.
     *
     * <p>This method returns false instead of throwing an exception
     * when the supplied password is null or does not meet the requirements.</p>
     *
     * @param password the password to validate
     * @return true if the password satisfies every requirement;
     *         false otherwise
     */
    public boolean isValid(char[] password) {

        // A null password cannot satisfy the validation requirements.
        if (password == null) {
            return false;
        }

        // Reject passwords shorter than the required minimum length.
        if (password.length < MIN_PASSWORD_LENGTH) {
            return false;
        }

        // A master password must not start or end with whitespace.
        // Internal spaces are permitted.
        if (Character.isWhitespace(password[0])
                || Character.isWhitespace(password[password.length - 1])) {
            return false;
        }

        // Track whether each required character category is present.
        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasDigit = false;
        boolean hasSymbol = false;

        // Inspect every character without converting the password
        // into a String or modifying the original char array.
        for (char character : password) {

            // Check whether the current character is an uppercase letter.
            if (character >= 'A' && character <= 'Z') {
                hasUppercase = true;
            }

            // Check whether the current character is a lowercase letter.
            else if (character >= 'a' && character <= 'z') {
                hasLowercase = true;
            }

            // Check whether the current character is a decimal digit.
            else if (character >= '0' && character <= '9') {
                hasDigit = true;
            }

            // Any character that is not an ASCII letter or digit
            // and is not whitespace is considered a symbol.
            else if (!Character.isWhitespace(character)) {
                hasSymbol = true;
            }
        }

        // The password is valid only when all four categories are present.
        return hasUppercase && hasLowercase && hasDigit && hasSymbol;
    }

    /**
     * Validates a master password and throws an exception if it is invalid.
     *
     * <p>This method is useful when password validation is mandatory
     * before continuing with vault creation.</p>
     *
     * @param password the password to validate
     * @throws IllegalArgumentException if the password is null
     *         or does not satisfy the required rules
     */
    public void validate(char[] password) {

        // Reuse the central validation method to avoid duplicating
        // the password validation rules.
        if (!isValid(password)) {
            throw new IllegalArgumentException(
                    "Master password does not meet the security requirements."
            );
        }
    }
}
