
package com.passwordmanager.application.service;

// Import used to access the application-level password generation contract.
import com.passwordmanager.application.port.MasterPasswordGenerator;

// Import used to access the application-level password validation contract.
import com.passwordmanager.application.port.MasterPasswordValidation;

// Import used to validate that injected dependencies are not null.
import java.util.Objects;
import java.util.List;

/**
 * Provides application-level operations for managing master passwords.
 *
 * <p>This service offers a common interface for generating random
 * master passwords and validating passwords entered manually by the user.</p>
 *
 * <p>It coordinates the password generation and validation operations
 * through application ports, keeping the application layer independent
 * from infrastructure implementations.</p>
 *
 * <p>The actual generation and validation rules are delegated to the
 * corresponding dependencies. This avoids duplicating security logic
 * across application services.</p>
 */
public class MasterPasswordService {

    /**
     * Defines the component responsible for generating master passwords.
     */
    private final MasterPasswordGenerator masterPasswordGenerator;

    /**
     * Defines the component responsible for validating master passwords.
     */
    private final MasterPasswordValidation masterPasswordValidation;

    /**
     * Creates a new service using the supplied generation and validation components.
     *
     * <p>Both dependencies are injected through the constructor.
     * This makes the service easier to test and prevents it from depending
     * directly on infrastructure implementations.</p>
     *
     * @param masterPasswordGenerator the component used to generate passwords
     * @param masterPasswordValidation the component used to validate passwords
     * @throws NullPointerException if either dependency is null
     */
    public MasterPasswordService(
            MasterPasswordGenerator masterPasswordGenerator,
            MasterPasswordValidation masterPasswordValidation
    ) {

        // Validate the generator dependency to ensure password generation
        // is available whenever this service is used.
        this.masterPasswordGenerator = Objects.requireNonNull(
                masterPasswordGenerator,
                "MasterPasswordGenerator must not be null."
        );

        // Validate the password validation dependency to ensure that
        // manually entered passwords can always be checked.
        this.masterPasswordValidation = Objects.requireNonNull(
                masterPasswordValidation,
                "MasterPasswordValidation must not be null."
        );
    }

    /**
     * Generates a random master password using the requested character categories.
     *
     * <p>The generation process is delegated to the injected
     * {@link MasterPasswordGenerator} implementation.</p>
     *
     * @param length the requested password length
     * @param includeUppercase whether uppercase letters should be included
     * @param includeLowercase whether lowercase letters should be included
     * @param includeDigits whether decimal digits should be included
     * @param includeSymbols whether symbols should be included
     * @return the generated master password
     * @throws IllegalArgumentException if the generation parameters are invalid
     */
    public String generateMasterPassword(
            int length,
            boolean includeUppercase,
            boolean includeLowercase,
            boolean includeDigits,
            boolean includeSymbols
    ) {

        // Delegate password generation to the configured implementation.
        // The application service does not need to know how random
        // characters are selected or shuffled.
        return masterPasswordGenerator.generate(
                length,
                includeUppercase,
                includeLowercase,
                includeDigits,
                includeSymbols
        );
    }

    /**
     * Validates a master password entered manually by the user.
     *
     * <p>The validation process is delegated to the injected
     * {@link MasterPasswordValidation} implementation.</p>
     *
     * <p>If the password does not meet the security requirements,
     * the validation implementation throws an IllegalArgumentException.</p>
     *
     * @param password the master password to validate
     * @throws IllegalArgumentException if the password is invalid
     */
    public void validateMasterPassword(char[] password) {

        // Delegate validation to the configured implementation.
        // This keeps all password security rules in one place.
        masterPasswordValidation.validate(password);
    }

    /**
     * Returns the validation errors found in a master password.
     *
     * <p>This method delegates the validation process to the injected
     * validation component, keeping the application service independent
     * of the concrete validation implementation.</p>
     *
     * @param password the master password to validate
     * @return an immutable list containing the validation errors
     */
    public List<String> getMasterPasswordValidationErrors(char[] password) {
        return masterPasswordValidation.getValidationErrors(password);
    }
}
