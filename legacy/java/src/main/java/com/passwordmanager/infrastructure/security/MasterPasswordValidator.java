
package com.passwordmanager.infrastructure.security;

// Import used to implement the application-level password validation contract.
import com.passwordmanager.application.port.MasterPasswordValidation;

// Import used to create a list containing all validation errors.
import java.util.ArrayList;

// Import used to define the list returned by the validation method.
import java.util.List;

/**
 * Validates master passwords entered manually by the user.
 *
 * <p>This class belongs to the infrastructure layer and provides the
 * concrete implementation of the {@link MasterPasswordValidation}
 * application port.</p>
 *
 * <p>A valid master password must:</p>
 * <ul>
 *     <li>Contain at least 16 characters.</li>
 *     <li>Contain at least one uppercase letter (A-Z).</li>
 *     <li>Contain at least one lowercase letter (a-z).</li>
 *     <li>Contain at least one digit (0-9).</li>
 *     <li>Contain at least one symbol, such as @, _, !, #, $, %, &amp; or *.</li>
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
public class MasterPasswordValidator implements MasterPasswordValidation {

    /**
     * Defines the minimum permitted length for a master password.
     */
    private static final int MIN_PASSWORD_LENGTH = 16;

    /**
     * Checks whether a password satisfies all master password requirements.
     *
     * <p>This method delegates to {@link #getValidationErrors(char[])}
     * to keep all validation rules in one place.</p>
     *
     * @param password the password to validate
     * @return true if the password satisfies every requirement;
     *         false otherwise
     */
    public boolean isValid(char[] password) {

        // A password is valid only when no validation errors are found.
        return getValidationErrors(password).isEmpty();
    }

    /**
     * Identifies every security requirement that a master password fails.
     *
     * <p>The method checks all requirements independently instead of
     * stopping after finding the first error. This allows the presentation
     * layer to explain exactly what the user needs to correct.</p>
     *
     * <p>Leading and trailing whitespace are treated as a single
     * requirement. If either condition is detected, only one error
     * is returned for this rule.</p>
     *
     * <p>The supplied password array is never modified.</p>
     *
     * @param password the password to validate
     * @return a list containing every validation error;
     *         an empty list means the password is valid
     */
    @Override
    public List<String> getValidationErrors(char[] password) {

        // Create a list to collect every requirement that is not satisfied.
        List<String> errors = new ArrayList<>();

        // A null password cannot be inspected or satisfy any requirement.
        if (password == null) {
            errors.add("Master password must not be null.");
            return List.copyOf(errors);
        }

        // Check the minimum password length.
        if (password.length < MIN_PASSWORD_LENGTH) {
            errors.add("Master password must contain at least 16 characters.");
        }

        // Check whether the password starts or ends with whitespace.
        // Both conditions belong to the same validation requirement.
        if (password.length > 0
                && (Character.isWhitespace(password[0])
                || Character.isWhitespace(password[password.length - 1]))) {

            errors.add(
                    "Master password must not start or end with whitespace."
            );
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

        // Add an error when no uppercase letter was found.
        if (!hasUppercase) {
            errors.add(
                    "Master password must contain at least one uppercase letter (A-Z)."
            );
        }

        // Add an error when no lowercase letter was found.
        if (!hasLowercase) {
            errors.add(
                    "Master password must contain at least one lowercase letter (a-z)."
            );
        }

        // Add an error when no digit was found.
        if (!hasDigit) {
            errors.add(
                    "Master password must contain at least one digit (0-9)."
            );
        }

        // Add an error when no symbol was found.
        // Examples of valid symbols are @, _, !, #, $, %, & and *.
        if (!hasSymbol) {
            errors.add(
                    "Master password must contain at least one symbol "
                            + "(e.g. @, _, !, #, $, %, &, *)."
            );
        }

        // Return an immutable copy to prevent external modifications.
        return List.copyOf(errors);
    }

    /**
     * Validates a master password and throws an exception if it is invalid.
     *
     * <p>This method implements the {@link MasterPasswordValidation}
     * contract and reuses {@link #getValidationErrors(char[])} to avoid
     * duplicating validation logic.</p>
     *
     * @param password the password to validate
     * @throws IllegalArgumentException if the password is null
     *         or does not satisfy the required rules
     */
    @Override
    public void validate(char[] password) {

        // Retrieve every validation error found in the supplied password.
        List<String> errors = getValidationErrors(password);

        // Reject the password when at least one requirement is not satisfied.
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(
                    String.join(" ", errors)
            );
        }
    }
}
