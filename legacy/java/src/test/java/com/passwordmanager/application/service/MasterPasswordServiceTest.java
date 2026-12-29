
package com.passwordmanager.application.service;

// Import used to access the password generation contract.
import com.passwordmanager.application.port.MasterPasswordGenerator;

// Import used to access the password validation contract.
import com.passwordmanager.application.port.MasterPasswordValidation;

// Import used to access the service being tested.
import com.passwordmanager.application.service.MasterPasswordService;

// Import used to create unit tests.
import org.junit.jupiter.api.Test;

// Import used to group related test instances.
import org.junit.jupiter.api.Nested;

// Import used to verify expected exceptions and results.
import static org.junit.jupiter.api.Assertions.*;

// Import used to verify interactions with dependencies.
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.passwordmanager.infrastructure.security.MasterPasswordValidator;

import java.util.List;

/**
 * Unit tests for {@link MasterPasswordService}.
 *
 * <p>These tests verify that the service correctly delegates password
 * generation and validation operations to its injected dependencies.</p>
 *
 * <p>Fake implementations are used to isolate the application service
 * from infrastructure components.</p>
 */
class MasterPasswordServiceTest {

    /**
     * Verifies the password generation operations.
     */
    @Nested
    class GenerateMasterPasswordTests {

        /**
         * Verifies that password generation delegates to the generator
         * using the requested parameters.
         */
        @Test
        void shouldGenerateMasterPasswordUsingRequestedOptions() {

            // Arrange
            String expectedPassword = "GeneratedPassword123!";

            FakeMasterPasswordGenerator generator =
                    new FakeMasterPasswordGenerator(expectedPassword);

            FakeMasterPasswordValidation validator =
                    new FakeMasterPasswordValidation();

            MasterPasswordService service =
                    new MasterPasswordService(generator, validator);

            // Act
            String generatedPassword = service.generateMasterPassword(
                    20,
                    true,
                    true,
                    true,
                    true
            );

            // Assert
            assertEquals(expectedPassword, generatedPassword);
            assertEquals(1, generator.getCallCount());
            assertEquals(20, generator.getLength());
            assertTrue(generator.isIncludeUppercase());
            assertTrue(generator.isIncludeLowercase());
            assertTrue(generator.isIncludeDigits());
            assertTrue(generator.isIncludeSymbols());
        }

        /**
         * Verifies that generation parameters are forwarded correctly
         * when only selected character categories are enabled.
         */
        @Test
        void shouldGeneratePasswordWithSelectedCharacterCategories() {

            // Arrange
            FakeMasterPasswordGenerator generator =
                    new FakeMasterPasswordGenerator("GeneratedPassword123!");

            FakeMasterPasswordValidation validator =
                    new FakeMasterPasswordValidation();

            MasterPasswordService service =
                    new MasterPasswordService(generator, validator);

            // Act
            service.generateMasterPassword(
                    18,
                    true,
                    false,
                    true,
                    false
            );

            // Assert
            assertEquals(18, generator.getLength());
            assertTrue(generator.isIncludeUppercase());
            assertFalse(generator.isIncludeLowercase());
            assertTrue(generator.isIncludeDigits());
            assertFalse(generator.isIncludeSymbols());
            assertEquals(1, generator.getCallCount());
        }

        /**
         * Verifies that exceptions thrown by the generator
         * are propagated to the caller.
         */
        @Test
        void shouldPropagateExceptionWhenPasswordGenerationFails() {

            // Arrange
            MasterPasswordGenerator generator =
                    (length, uppercase, lowercase, digits, symbols) -> {
                        throw new IllegalArgumentException(
                                "Invalid password generation parameters."
                        );
                    };

            FakeMasterPasswordValidation validator =
                    new FakeMasterPasswordValidation();

            MasterPasswordService service =
                    new MasterPasswordService(generator, validator);

            // Act and Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.generateMasterPassword(
                            10,
                            true,
                            true,
                            true,
                            true
                    )
            );

            assertEquals(
                    "Invalid password generation parameters.",
                    exception.getMessage()
            );
        }
    }

    /**
     * Verifies the password validation operations.
     */
    @Nested
    class ValidateMasterPasswordTests {

        /**
         * Verifies that password validation delegates to the validator
         * using the supplied password.
         */
        @Test
        void shouldValidateMasterPasswordSuccessfully() {

            // Arrange
            FakeMasterPasswordGenerator generator =
                    new FakeMasterPasswordGenerator("GeneratedPassword123!");

            FakeMasterPasswordValidation validator =
                    new FakeMasterPasswordValidation();

            MasterPasswordService service =
                    new MasterPasswordService(generator, validator);

            char[] password = "StrongPassword123!".toCharArray();

            // Act
            service.validateMasterPassword(password);

            // Assert
            assertEquals(1, validator.getCallCount());
            assertArrayEquals(password, validator.getReceivedPassword());
        }

        /**
         * Verifies that validation exceptions are propagated
         * to the caller.
         */
        @Test
        void shouldPropagateExceptionWhenPasswordIsInvalid() {

            // Arrange
            MasterPasswordGenerator generator =
                    new FakeMasterPasswordGenerator("GeneratedPassword123!");

            MasterPasswordValidation validator = password -> {
                throw new IllegalArgumentException(
                        "Master password does not meet the security requirements."
                );
            };

            MasterPasswordService service =
                    new MasterPasswordService(generator, validator);

            char[] password = "weak".toCharArray();

            // Act and Assert
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> service.validateMasterPassword(password)
            );

            assertEquals(
                    "Master password does not meet the security requirements.",
                    exception.getMessage()
            );
        }

        /**
         * Verifies that the original password array is not modified
         * by the application service.
         */
        @Test
        void shouldPassOriginalPasswordArrayToValidator() {

            // Arrange
            FakeMasterPasswordGenerator generator =
                    new FakeMasterPasswordGenerator("GeneratedPassword123!");

            FakeMasterPasswordValidation validator =
                    new FakeMasterPasswordValidation();

            MasterPasswordService service =
                    new MasterPasswordService(generator, validator);

            char[] password = "StrongPassword123!".toCharArray();

            // Act
            service.validateMasterPassword(password);

            // Assert
            assertSame(password, validator.getPasswordReference());
        }
    }

    /**
     * Verifies constructor dependency validation.
     */
    @Nested
    class ConstructorTests {

        /**
         * Verifies that the constructor rejects a null generator.
         */
        @Test
        void shouldThrowExceptionWhenGeneratorIsNull() {

            // Arrange
            FakeMasterPasswordValidation validator =
                    new FakeMasterPasswordValidation();

            // Act and Assert
            NullPointerException exception = assertThrows(
                    NullPointerException.class,
                    () -> new MasterPasswordService(null, validator)
            );

            assertEquals(
                    "MasterPasswordGenerator must not be null.",
                    exception.getMessage()
            );
        }

        /**
         * Verifies that the constructor rejects a null validator.
         */
        @Test
        void shouldThrowExceptionWhenValidatorIsNull() {

            // Arrange
            FakeMasterPasswordGenerator generator =
                    new FakeMasterPasswordGenerator("GeneratedPassword123!");

            // Act and Assert
            NullPointerException exception = assertThrows(
                    NullPointerException.class,
                    () -> new MasterPasswordService(generator, null)
            );

            assertEquals(
                    "MasterPasswordValidation must not be null.",
                    exception.getMessage()
            );
        }
    }

    /**
     * Fake implementation of the password generator.
     *
     * <p>This class records the received parameters and returns
     * a predefined password, allowing the service to be tested
     * without generating actual random passwords.</p>
     */
    private static class FakeMasterPasswordGenerator
            implements MasterPasswordGenerator {

        private final String generatedPassword;

        private int callCount;

        private int length;

        private boolean includeUppercase;

        private boolean includeLowercase;

        private boolean includeDigits;

        private boolean includeSymbols;

        private FakeMasterPasswordGenerator(String generatedPassword) {
            this.generatedPassword = generatedPassword;
        }

        @Override
        public String generate(
                int length,
                boolean includeUppercase,
                boolean includeLowercase,
                boolean includeDigits,
                boolean includeSymbols
        ) {

            // Record the invocation and all received parameters.
            this.callCount++;
            this.length = length;
            this.includeUppercase = includeUppercase;
            this.includeLowercase = includeLowercase;
            this.includeDigits = includeDigits;
            this.includeSymbols = includeSymbols;

            // Return the predefined password.
            return generatedPassword;
        }

        private int getCallCount() {
            return callCount;
        }

        private int getLength() {
            return length;
        }

        private boolean isIncludeUppercase() {
            return includeUppercase;
        }

        private boolean isIncludeLowercase() {
            return includeLowercase;
        }

        private boolean isIncludeDigits() {
            return includeDigits;
        }

        private boolean isIncludeSymbols() {
            return includeSymbols;
        }
    }

    /**
     * Fake implementation of the password validator.
     *
     * <p>This class records validation calls and preserves the reference
     * to the received password array for delegation tests.</p>
     */
    private static class FakeMasterPasswordValidation
            implements MasterPasswordValidation {

        private int callCount;

        private char[] receivedPassword;

        private char[] passwordReference;

        @Override
        public void validate(char[] password) {

            // Record the invocation.
            this.callCount++;

            // Store a copy to verify the received password content.
            this.receivedPassword = password == null
                    ? null
                    : password.clone();

            // Preserve the original reference to verify delegation.
            this.passwordReference = password;
        }

        private int getCallCount() {
            return callCount;
        }

        private char[] getReceivedPassword() {
            return receivedPassword;
        }

        private char[] getPasswordReference() {
            return passwordReference;
        }
    }

    /**
     * Verifies that the service returns an empty list when the master password
     * satisfies all validation requirements.
     */
    @Test
    void shouldReturnEmptyListWhenPasswordIsValid() {
        FakeMasterPasswordGenerator generator =
                new FakeMasterPasswordGenerator("GeneratedPassword123!");

        MasterPasswordValidation validator = new MasterPasswordValidator();
        MasterPasswordService service = new MasterPasswordService(generator, validator);

        char[] password = "StrongPassword123!".toCharArray();

        List<String> errors = service.getMasterPasswordValidationErrors(password);

        assertTrue(errors.isEmpty());
    }

    /**
     * Verifies that the service returns the validation errors when the master
     * password does not satisfy the required password rules.
     */
    @Test
    void shouldReturnValidationErrorsWhenPasswordIsInvalid() {
        FakeMasterPasswordGenerator generator =
                new FakeMasterPasswordGenerator("GeneratedPassword123!");

        MasterPasswordValidation validator = new MasterPasswordValidator();
        MasterPasswordService service = new MasterPasswordService(generator, validator);

        char[] password = "weakpassword".toCharArray();

        List<String> errors = service.getMasterPasswordValidationErrors(password);

        assertEquals(
                List.of(
                        "Master password must contain at least 16 characters.",
                        "Master password must contain at least one uppercase letter (A-Z).",
                        "Master password must contain at least one digit (0-9).",
                        "Master password must contain at least one symbol (e.g. @, _, !, #, $, %, &, *)."
                ),
                errors
        );
    }


}
