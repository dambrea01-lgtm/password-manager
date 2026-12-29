package com.passwordmanager.presentation.console;

// Imports the application service responsible for password generation.
import com.passwordmanager.application.service.MasterPasswordService;

// Imports the application port implemented by the fake password generator.
import com.passwordmanager.application.port.MasterPasswordGenerator;

import static org.junit.jupiter.api.Assertions.assertFalse;

// Imports byte array streams to simulate and capture console interaction.
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

// Imports the Scanner used by the console component.
import java.util.Scanner;

// Imports JUnit annotations and assertions.
import com.passwordmanager.domain.model.Language;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Imports static assertion methods.
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for PasswordGeneratorConsole.
 *
 * <p>These tests verify the console interaction required to generate
 * passwords, including input validation, language support and
 * interaction with the application service.</p>
 *
 * <p>A fake password generator is used to avoid depending on random
 * password generation during these tests.</p>
 */
class PasswordGeneratorConsoleTest {

    /**
     * Stores the original standard input stream.
     *
     * <p>This allows the original console input to be restored
     * after each test.</p>
     */
    private InputStream originalSystemIn;

    /**
     * Stores the original standard output stream.
     *
     * <p>This allows the original console output to be restored
     * after each test.</p>
     */
    private PrintStream originalSystemOut;

    /**
     * Captures the output printed by the console component.
     */
    private ByteArrayOutputStream outputStream;

    /**
     * Restores the original system streams before each test.
     *
     * <p>Console tests use simulated input and captured output
     * instead of interacting with the real terminal.</p>
     */
    @BeforeEach
    void setUp() {

        // Preserve the original system streams.
        originalSystemIn = System.in;
        originalSystemOut = System.out;

        // Create a new output buffer for the current test.
        outputStream = new ByteArrayOutputStream();

        // Redirect console output to the buffer.
        System.setOut(new PrintStream(outputStream));
    }

    /**
     * Restores the original system streams after each test.
     *
     * <p>This prevents changes to System.in and System.out
     * from affecting other tests.</p>
     */
    @AfterEach
    void tearDown() {

        // Restore the original input stream.
        System.setIn(originalSystemIn);

        // Restore the original output stream.
        System.setOut(originalSystemOut);
    }

    /**
     * Verifies that a password is generated successfully in English.
     *
     * <p>Arrange: Configure English messages and valid user input.</p>
     * <p>Act: Execute the password generation interaction.</p>
     * <p>Assert: Verify that the generated password is displayed.</p>
     */
    @Test
    void shouldGeneratePasswordInEnglish() {

        // Arrange
        String userInput = "16\ny\ny\ny\ny\n\n";

        Scanner scanner = createScanner(userInput);

        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        FakeMasterPasswordGenerator fakeGenerator =
                new FakeMasterPasswordGenerator();

        MasterPasswordService masterPasswordService =
                createMasterPasswordService(fakeGenerator);

        PasswordGeneratorConsole console = new PasswordGeneratorConsole(
                scanner,
                messageProvider,
                masterPasswordService
        );

        // Act
        console.run();

        // Assert
        String output = outputStream.toString();

        assertTrue(output.contains("Generated password:"));
        assertTrue(output.contains("FakePassword123!"));
        assertTrue(output.contains("Press Enter to return to the main menu."));

        assertEquals(16, fakeGenerator.generatedLength);
        assertTrue(fakeGenerator.includeUppercase);
        assertTrue(fakeGenerator.includeLowercase);
        assertTrue(fakeGenerator.includeDigits);
        assertTrue(fakeGenerator.includeSymbols);
    }

    /**
     * Verifies that a password is generated successfully in Spanish.
     *
     * <p>Arrange: Configure Spanish messages and valid user input.</p>
     * <p>Act: Execute the password generation interaction.</p>
     * <p>Assert: Verify that the generated password is displayed in Spanish.</p>
     */
    @Test
    void shouldGeneratePasswordInSpanish() {

        // Arrange
        String userInput = "16\ns\ns\ns\ns\n\n";

        Scanner scanner = createScanner(userInput);

        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        FakeMasterPasswordGenerator fakeGenerator =
                new FakeMasterPasswordGenerator();

        MasterPasswordService masterPasswordService =
                createMasterPasswordService(fakeGenerator);

        PasswordGeneratorConsole console = new PasswordGeneratorConsole(
                scanner,
                messageProvider,
                masterPasswordService
        );

        // Act
        console.run();

        // Assert
        String output = outputStream.toString();

        assertTrue(output.contains("Contraseña generada:"));
        assertTrue(output.contains("FakePassword123!"));
        assertTrue(output.contains("Pulsa Enter para volver al menú principal."));
    }

    /**
     * Verifies that the console requests the password length again
     * when the entered length is below the minimum requirement.
     *
     * <p>Arrange: Provide an invalid length followed by a valid one.</p>
     * <p>Act: Execute the password generation interaction.</p>
     * <p>Assert: Verify that the validation message is displayed.</p>
     */
    @Test
    void shouldAskAgainWhenPasswordLengthIsBelowMinimum() {

        // Arrange
        String userInput = "8\n16\ny\nn\nn\nn\n\n";

        Scanner scanner = createScanner(userInput);

        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        FakeMasterPasswordGenerator fakeGenerator =
                new FakeMasterPasswordGenerator();

        MasterPasswordService masterPasswordService =
                createMasterPasswordService(fakeGenerator);

        PasswordGeneratorConsole console = new PasswordGeneratorConsole(
                scanner,
                messageProvider,
                masterPasswordService
        );

        // Act
        console.run();

        // Assert
        String output = outputStream.toString();

        assertTrue(output.contains(
                "Invalid length. Enter a number greater than or equal to 16."
        ));

        assertEquals(16, fakeGenerator.generatedLength);
    }

    /**
     * Verifies that the console requests the password length again
     * when the entered value is not numeric.
     *
     * <p>Arrange: Provide non-numeric input followed by a valid length.</p>
     * <p>Act: Execute the password generation interaction.</p>
     * <p>Assert: Verify that the validation message is displayed.</p>
     */
    @Test
    void shouldAskAgainWhenPasswordLengthIsNotNumeric() {

        // Arrange
        String userInput = "abc\n16\ny\nn\nn\nn\n\n";

        Scanner scanner = createScanner(userInput);

        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        FakeMasterPasswordGenerator fakeGenerator =
                new FakeMasterPasswordGenerator();

        MasterPasswordService masterPasswordService =
                createMasterPasswordService(fakeGenerator);

        PasswordGeneratorConsole console = new PasswordGeneratorConsole(
                scanner,
                messageProvider,
                masterPasswordService
        );

        // Act
        console.run();

        // Assert
        String output = outputStream.toString();

        assertTrue(output.contains(
                "Invalid length. Enter a number greater than or equal to 16."
        ));

        assertEquals(16, fakeGenerator.generatedLength);
    }

    /**
     * Verifies that the console requests a yes/no answer again
     * when the entered answer is invalid.
     *
     * <p>Arrange: Provide an invalid answer followed by valid answers.</p>
     * <p>Act: Execute the password generation interaction.</p>
     * <p>Assert: Verify that the invalid answer message is displayed.</p>
     */
    @Test
    void shouldAskAgainWhenYesNoAnswerIsInvalid() {

        // Arrange
        String userInput = "16\nmaybe\ny\nn\nn\nn\n\n";

        Scanner scanner = createScanner(userInput);

        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        FakeMasterPasswordGenerator fakeGenerator =
                new FakeMasterPasswordGenerator();

        MasterPasswordService masterPasswordService =
                createMasterPasswordService(fakeGenerator);

        PasswordGeneratorConsole console = new PasswordGeneratorConsole(
                scanner,
                messageProvider,
                masterPasswordService
        );

        // Act
        console.run();

        // Assert
        String output = outputStream.toString();

        assertTrue(output.contains(
                "Invalid answer. Enter y or n."
        ));

        assertTrue(fakeGenerator.includeUppercase);
    }

    /**
     * Verifies that the console repeats category selection when
     * the user does not select any character category.
     *
     * <p>Arrange: First reject every category, then select uppercase.</p>
     * <p>Act: Execute the password generation interaction.</p>
     * <p>Assert: Verify that the category validation message is displayed.</p>
     */
    @Test
    void shouldAskAgainWhenNoCharacterCategoryIsSelected() {

        // Arrange
        String userInput = "16\nn\nn\nn\nn\ny\nn\nn\nn\n\n";

        Scanner scanner = createScanner(userInput);

        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        FakeMasterPasswordGenerator fakeGenerator =
                new FakeMasterPasswordGenerator();

        MasterPasswordService masterPasswordService =
                createMasterPasswordService(fakeGenerator);

        PasswordGeneratorConsole console = new PasswordGeneratorConsole(
                scanner,
                messageProvider,
                masterPasswordService
        );

        // Act
        console.run();

        // Assert
        String output = outputStream.toString();

        assertTrue(output.contains(
                "Select at least one character category."
        ));

        assertTrue(fakeGenerator.includeUppercase);
        assertFalse(fakeGenerator.includeLowercase);
        assertFalse(fakeGenerator.includeDigits);
        assertFalse(fakeGenerator.includeSymbols);
    }

    /**
     * Verifies that the console constructor rejects a null Scanner.
     *
     * <p>Arrange: Prepare the remaining valid dependencies.</p>
     * <p>Act: Attempt to create the console with a null Scanner.</p>
     * <p>Assert: Verify that IllegalArgumentException is thrown.</p>
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenScannerIsNull() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        MasterPasswordService masterPasswordService =
                createMasterPasswordService(new FakeMasterPasswordGenerator());

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new PasswordGeneratorConsole(
                        null,
                        messageProvider,
                        masterPasswordService
                )
        );
    }

    /**
     * Verifies that the console constructor rejects a null MessageProvider.
     *
     * <p>Arrange: Prepare the remaining valid dependencies.</p>
     * <p>Act: Attempt to create the console with a null MessageProvider.</p>
     * <p>Assert: Verify that IllegalArgumentException is thrown.</p>
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenMessageProviderIsNull() {

        // Arrange
        Scanner scanner = createScanner("");

        MasterPasswordService masterPasswordService =
                createMasterPasswordService(new FakeMasterPasswordGenerator());

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new PasswordGeneratorConsole(
                        scanner,
                        null,
                        masterPasswordService
                )
        );
    }

    /**
     * Verifies that the console constructor rejects a null MasterPasswordService.
     *
     * <p>Arrange: Prepare a valid Scanner and MessageProvider.</p>
     * <p>Act: Attempt to create the console with a null service.</p>
     * <p>Assert: Verify that IllegalArgumentException is thrown.</p>
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenMasterPasswordServiceIsNull() {

        // Arrange
        Scanner scanner = createScanner("");

        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new PasswordGeneratorConsole(
                        scanner,
                        messageProvider,
                        null
                )
        );
    }

    /**
     * Creates a Scanner containing simulated console input.
     *
     * @param input the text to provide as console input
     * @return a Scanner that reads from the supplied text
     */
    private Scanner createScanner(String input) {

        // Convert the supplied text into an input stream.
        ByteArrayInputStream inputStream =
                new ByteArrayInputStream(input.getBytes());

        // Return a Scanner that reads from the simulated input stream.
        return new Scanner(inputStream);
    }

    /**
     * Creates a MasterPasswordService using a fake generator.
     *
     * <p>The validator accepts the password because password validation
     * is not part of the console generation tests.</p>
     *
     * @param fakeGenerator the fake password generator
     * @return a configured MasterPasswordService
     */
    private MasterPasswordService createMasterPasswordService(
            FakeMasterPasswordGenerator fakeGenerator
    ) {

        // Inject the fake generator and a no-op validation implementation.
        return new MasterPasswordService(
                fakeGenerator,
                password -> {
                    // No validation is required for these console tests.
                }
        );
    }

    /**
     * Fake implementation of MasterPasswordGenerator.
     *
     * <p>This class records the arguments received and returns a fixed
     * test password instead of generating a random password.</p>
     */
    private static class FakeMasterPasswordGenerator
            implements MasterPasswordGenerator {

        /**
         * Stores the requested password length.
         */
        private int generatedLength;

        /**
         * Records whether uppercase characters were requested.
         */
        private boolean includeUppercase;

        /**
         * Records whether lowercase characters were requested.
         */
        private boolean includeLowercase;

        /**
         * Records whether digits were requested.
         */
        private boolean includeDigits;

        /**
         * Records whether symbols were requested.
         */
        private boolean includeSymbols;

        /**
         * Returns a fixed test password and records the generation options.
         *
         * @param length requested password length
         * @param includeUppercase whether uppercase characters are included
         * @param includeLowercase whether lowercase characters are included
         * @param includeDigits whether digits are included
         * @param includeSymbols whether symbols are included
         * @return a fixed test password
         */
        @Override
        public String generate(
                int length,
                boolean includeUppercase,
                boolean includeLowercase,
                boolean includeDigits,
                boolean includeSymbols
        ) {

            // Record the arguments received from the application service.
            this.generatedLength = length;
            this.includeUppercase = includeUppercase;
            this.includeLowercase = includeLowercase;
            this.includeDigits = includeDigits;
            this.includeSymbols = includeSymbols;

            // Return a fictitious password for testing purposes.
            return "FakePassword123!";
        }
    }
}