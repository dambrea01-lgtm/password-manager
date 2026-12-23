package com.passwordmanager.presentation.console;

// Imports the application service responsible for master password operations.
import com.passwordmanager.application.service.MasterPasswordService;

// Imports the concrete master password validator.
import com.passwordmanager.domain.model.Language;
import com.passwordmanager.infrastructure.security.MasterPasswordValidator;

// Imports Java utilities for simulating console input and capturing output.
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

// Imports JUnit annotations.
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

// Imports static JUnit assertions.
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link MasterPasswordConsole}.
 *
 * <p>These tests verify automatic master password generation,
 * manual master password creation, password confirmation,
 * validation error handling, language selection and
 * constructor dependency validation.</p>
 */
class MasterPasswordConsoleTest {

    /**
     * Stores the original standard output stream.
     *
     * <p>This allows the original console output to be restored after
     * each test, preventing interference with other tests.</p>
     */
    private final PrintStream originalSystemOut = System.out;

    /**
     * Restores the original standard output after each test.
     */
    @AfterEach
    void restoreSystemOutput() {
        System.setOut(originalSystemOut);
    }

    /**
     * Verifies that a master password is generated when the user
     * selects the automatic generation option.
     */
    @Test
    void shouldGenerateMasterPasswordWhenUserSelectsOptionOne() {

        // Arrange
        String userInput = "1\n16\n\n";
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        MessageProvider messageProvider = new MessageProvider(Language.ENGLISH);

        MasterPasswordConsole console = createConsole(
                userInput,
                Language.ENGLISH,
                createMasterPasswordService(),
                output
        );

        // Act
        char[] result = console.obtainMasterPassword();

        String consoleOutput = output.toString(StandardCharsets.UTF_8);

        // Assert
        assertArrayEquals("GeneratedPassword123!".toCharArray(), result);

        assertTrue(consoleOutput.contains("GeneratedPassword123!"));

        assertTrue(consoleOutput.contains(
                messageProvider.getMessage("master_password_generated")
        ));
    }

    /**
     * Verifies that a valid manually entered master password
     * is returned when both password entries match.
     */
    @Test
    void shouldReturnMasterPasswordWhenManualPasswordIsValid() {

        // Arrange
        String password = "StrongPassword123!";
        String userInput = "2\n" + password + "\n" + password + "\n\n";

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        MessageProvider messageProvider = new MessageProvider(Language.ENGLISH);

        MasterPasswordConsole console = createConsole(
                userInput,
                Language.ENGLISH,
                createMasterPasswordService(),
                output
        );

        // Act
        char[] result = console.obtainMasterPassword();

        String consoleOutput = output.toString(StandardCharsets.UTF_8);

        // Assert
        assertArrayEquals(password.toCharArray(), result);

        assertTrue(consoleOutput.contains(
                messageProvider.getMessage("master_password_created")
        ));
    }

    /**
     * Verifies that the console requests both password entries again
     * when the entered password and its confirmation do not match.
     */
    @Test
    void shouldAskAgainWhenManualPasswordConfirmationDoesNotMatch() {

        // Arrange
        String password = "StrongPassword123!";
        String userInput =
                "2\n"
                        + "DifferentPassword123!\n"
                        + password + "\n"
                        + password + "\n"
                        + password + "\n\n";

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        MessageProvider messageProvider = new MessageProvider(Language.ENGLISH);

        MasterPasswordConsole console = createConsole(
                userInput,
                Language.ENGLISH,
                createMasterPasswordService(),
                output
        );

        // Act
        char[] result = console.obtainMasterPassword();

        String consoleOutput = output.toString(StandardCharsets.UTF_8);

        // Assert
        assertArrayEquals(password.toCharArray(), result);

        assertTrue(consoleOutput.contains(
                messageProvider.getMessage("master_password_mismatch")
        ));

        assertTrue(consoleOutput.contains(
                messageProvider.getMessage("confirm_master_password")
        ));
    }

    /**
     * Verifies that the console displays validation errors and
     * requests another password when the manually entered password
     * does not satisfy the requirements.
     */
    @Test
    void shouldAskAgainWhenManualPasswordIsInvalid() {

        // Arrange
        String validPassword = "StrongPassword123!";

        String userInput =
                "2\n"
                        + "weakpassword\n"
                        + "weakpassword\n"
                        + validPassword + "\n"
                        + validPassword + "\n\n";

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        MessageProvider messageProvider = new MessageProvider(Language.ENGLISH);

        MasterPasswordConsole console = createConsole(
                userInput,
                Language.ENGLISH,
                createMasterPasswordService(),
                output
        );

        // Act
        char[] result = console.obtainMasterPassword();

        String consoleOutput = output.toString(StandardCharsets.UTF_8);

        // Assert
        assertArrayEquals(validPassword.toCharArray(), result);

        assertTrue(consoleOutput.contains(
                messageProvider.getMessage("master_password_invalid")
        ));

        assertTrue(consoleOutput.contains(
                messageProvider.getMessage("master_password_min_length")
        ));

        assertTrue(consoleOutput.contains(
                messageProvider.getMessage("master_password_uppercase")
        ));
    }

    /**
     * Verifies that the console displays translated messages
     * when the Spanish language is selected.
     */
    @Test
    void shouldDisplayMessagesInSpanishWhenSpanishLanguageIsSelected() {

        // Arrange
        String validPassword = "StrongPassword123!";

        String userInput =
                "2\n"
                        + "weakpassword\n"
                        + "weakpassword\n"
                        + validPassword + "\n"
                        + validPassword + "\n\n";

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        MessageProvider messageProvider = new MessageProvider(Language.SPANISH);

        MasterPasswordConsole console = createConsole(
                userInput,
                Language.SPANISH,
                createMasterPasswordService(),
                output
        );

        // Act
        char[] result = console.obtainMasterPassword();

        String consoleOutput = output.toString(StandardCharsets.UTF_8);

        // Assert
        assertArrayEquals(validPassword.toCharArray(), result);

        assertTrue(consoleOutput.contains(
                messageProvider.getMessage("master_password_invalid")
        ));

        assertTrue(consoleOutput.contains(
                messageProvider.getMessage("master_password_min_length")
        ));

        assertTrue(consoleOutput.contains(
                messageProvider.getMessage("master_password_created")
        ));
    }

    /**
     * Verifies that the console returns null when the user
     * chooses to return to the main menu.
     */
    @Test
    void shouldReturnNullWhenUserSelectsReturnToMainMenu() {

        // Arrange
        String userInput = "0\n";
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        MasterPasswordConsole console = createConsole(
                userInput,
                Language.ENGLISH,
                createMasterPasswordService(),
                output
        );

        // Act
        char[] result = console.obtainMasterPassword();

        // Assert
        assertNull(result);
    }

    /**
     * Verifies that the console requests another length when
     * the user enters a non-numeric or too-short value.
     */
    @Test
    void shouldAskAgainWhenPasswordLengthIsInvalid() {

        // Arrange
        String userInput = "1\nabc\n15\n16\n\n";
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        MessageProvider messageProvider = new MessageProvider(Language.ENGLISH);

        MasterPasswordConsole console = createConsole(
                userInput,
                Language.ENGLISH,
                createMasterPasswordService(),
                output
        );

        // Act
        char[] result = console.obtainMasterPassword();

        String consoleOutput = output.toString(StandardCharsets.UTF_8);

        // Assert
        assertArrayEquals("GeneratedPassword123!".toCharArray(), result);

        assertTrue(consoleOutput.contains(
                messageProvider.getMessage("invalid_password_length")
        ));
    }

    /**
     * Verifies that the constructor rejects a null Scanner.
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenScannerIsNull() {

        // Arrange
        MessageProvider messageProvider = new MessageProvider(Language.ENGLISH);
        MasterPasswordService service = createMasterPasswordService();

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new MasterPasswordConsole(null, messageProvider, service)
        );
    }

    /**
     * Verifies that the constructor rejects a null MessageProvider.
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenMessageProviderIsNull() {

        // Arrange
        Scanner scanner = new Scanner("");
        MasterPasswordService service = createMasterPasswordService();

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new MasterPasswordConsole(scanner, null, service)
        );
    }

    /**
     * Verifies that the constructor rejects a null MasterPasswordService.
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenMasterPasswordServiceIsNull() {

        // Arrange
        Scanner scanner = new Scanner("");
        MessageProvider messageProvider = new MessageProvider(Language.ENGLISH);

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new MasterPasswordConsole(scanner, messageProvider, null)
        );
    }

    /**
     * Creates a console instance using simulated user input.
     *
     * @param userInput simulated console input
     * @param language language used for console messages
     * @param service service used for master password operations
     * @param output output stream used to capture console messages
     * @return configured MasterPasswordConsole instance
     */
    private MasterPasswordConsole createConsole(
            String userInput,
            Language language,
            MasterPasswordService service,
            ByteArrayOutputStream output
    ) {

        Scanner scanner = new Scanner(
                new ByteArrayInputStream(
                        userInput.getBytes(StandardCharsets.UTF_8)
                )
        );

        MessageProvider messageProvider = new MessageProvider(language);

        // Redirect standard output so tests can inspect console messages.
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

        return new MasterPasswordConsole(scanner, messageProvider, service);
    }

    /**
     * Creates a MasterPasswordService with a predictable generated password
     * and the real master password validator.
     *
     * @return configured MasterPasswordService instance
     */
    private MasterPasswordService createMasterPasswordService() {

        return new MasterPasswordService(
                (length, uppercase, lowercase, digits, symbols) ->
                        "GeneratedPassword123!",
                new MasterPasswordValidator()
        );
    }
}