
package com.passwordmanager.presentation.console;

import com.passwordmanager.domain.model.Language;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import com.passwordmanager.domain.model.Credential;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link CredentialConsole}.
 *
 * <p>These tests verify dependency validation, credential input
 * collection, whitespace handling and translated console messages.</p>
 */
class CredentialConsoleTest {

    /**
     * Verifies that all credential fields are collected correctly.
     */
    @Test
    void shouldReturnCredentialDataWhenAllFieldsAreProvided() {
        // Arrange
        String input = "GitHub\njohn_doe\nTestPassword123!\nPersonal account\n";

        Scanner scanner = new Scanner(input);
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        CredentialConsole credentialConsole =
                new CredentialConsole(scanner, messageProvider);

        // Act
        String[] result = credentialConsole.requestCredentialData();

        // Assert
        assertEquals(4, result.length);
        assertEquals("GitHub", result[0]);
        assertEquals("john_doe", result[1]);
        assertEquals("TestPassword123!", result[2]);
        assertEquals("Personal account", result[3]);
    }

    /**
     * Verifies that surrounding whitespace is removed from
     * the service and username fields.
     */
    @Test
    void shouldTrimWhitespaceFromServiceAndUsername() {
        // Arrange
        String input = "  GitHub  \n  john_doe  \nTestPassword123!\nNotes\n";

        Scanner scanner = new Scanner(input);
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        CredentialConsole credentialConsole =
                new CredentialConsole(scanner, messageProvider);

        // Act
        String[] result = credentialConsole.requestCredentialData();

        // Assert
        assertEquals("GitHub", result[0]);
        assertEquals("john_doe", result[1]);
    }

    /**
     * Verifies that optional notes can be empty.
     */
    @Test
    void shouldAcceptEmptyNotes() {
        // Arrange
        String input = "GitHub\njohn_doe\nTestPassword123!\n\n";

        Scanner scanner = new Scanner(input);
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        CredentialConsole credentialConsole =
                new CredentialConsole(scanner, messageProvider);

        // Act
        String[] result = credentialConsole.requestCredentialData();

        // Assert
        assertEquals("", result[3]);
    }

    /**
     * Verifies that surrounding whitespace is removed from notes.
     */
    @Test
    void shouldTrimWhitespaceFromNotes() {
        // Arrange
        String input = "GitHub\njohn_doe\nTestPassword123!\n  Personal account  \n";

        Scanner scanner = new Scanner(input);
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        CredentialConsole credentialConsole =
                new CredentialConsole(scanner, messageProvider);

        // Act
        String[] result = credentialConsole.requestCredentialData();

        // Assert
        assertEquals("Personal account", result[3]);
    }

    /**
     * Verifies that the console displays English input messages.
     */
    @Test
    void shouldDisplayEnglishInputMessages() {
        // Arrange
        String input = "GitHub\njohn_doe\nTestPassword123!\nNotes\n";

        Scanner scanner = new Scanner(input);
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        CredentialConsole credentialConsole =
                new CredentialConsole(scanner, messageProvider);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOutput = System.out;

        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

            // Act
            credentialConsole.requestCredentialData();

        } finally {
            System.setOut(originalOutput);
        }

        // Assert
        String consoleOutput = output.toString(StandardCharsets.UTF_8);

        assertTrue(consoleOutput.contains("Enter service name:"));
        assertTrue(consoleOutput.contains("Enter username:"));
        assertTrue(consoleOutput.contains("Enter password:"));
        assertTrue(consoleOutput.contains("Enter notes (optional):"));
    }

    /**
     * Verifies that the console displays Spanish input messages.
     */
    @Test
    void shouldDisplaySpanishInputMessages() {
        // Arrange
        String input = "GitHub\njohn_doe\nTestPassword123!\nNotas\n";

        Scanner scanner = new Scanner(input);
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        CredentialConsole credentialConsole =
                new CredentialConsole(scanner, messageProvider);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOutput = System.out;

        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

            // Act
            credentialConsole.requestCredentialData();

        } finally {
            System.setOut(originalOutput);
        }

        // Assert
        String consoleOutput = output.toString(StandardCharsets.UTF_8);

        assertTrue(consoleOutput.contains("Introduce el nombre del servicio:"));
        assertTrue(consoleOutput.contains("Introduce el nombre de usuario:"));
        assertTrue(consoleOutput.contains("Introduce la contraseña:"));
        assertTrue(consoleOutput.contains("Introduce notas (opcional):"));
    }

    /**
     * Verifies that an IllegalArgumentException is thrown
     * when the scanner dependency is null.
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenScannerIsNull() {
        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new CredentialConsole(null, messageProvider)
        );
    }

    /**
     * Verifies that an IllegalArgumentException is thrown
     * when the message provider dependency is null.
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenMessageProviderIsNull() {
        // Arrange
        Scanner scanner = new Scanner("");

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new CredentialConsole(scanner, null)
        );
    }


    /**
     * Verifies that an IllegalArgumentException is thrown
     * when the credential to update is null.
     *
     * <p>A credential must exist before its information
     * can be requested for editing.</p>
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenCredentialIsNull() {

        // Arrange
        Scanner scanner = new Scanner("");

        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        CredentialConsole credentialConsole =
                new CredentialConsole(scanner, messageProvider);

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> credentialConsole.requestUpdatedCredentialData(null)
        );
    }

    /**
     * Verifies that the original password and notes are preserved
     * when the user chooses not to modify either field.
     */
    @Test
    void shouldPreserveOriginalPasswordAndNotesWhenUserDeclinesChanges() {

        // Arrange
        Credential credential = new Credential(
                "GitHub",
                "john_doe",
                "OldTestPassword123!",
                "Original notes"
        );

        String input = "N\nN\n";

        Scanner scanner = new Scanner(input);

        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        CredentialConsole credentialConsole =
                new CredentialConsole(scanner, messageProvider);

        // Act
        String[] result =
                credentialConsole.requestUpdatedCredentialData(credential);

        // Assert
        assertEquals(4, result.length);
        assertEquals("GitHub", result[0]);
        assertEquals("john_doe", result[1]);
        assertEquals("OldTestPassword123!", result[2]);
        assertEquals("Original notes", result[3]);
    }

    /**
     * Verifies that the password is updated when the user
     * explicitly chooses to change it.
     *
     * <p>The original notes must remain unchanged when the
     * user declines to modify their description.</p>
     */
    @Test
    void shouldUpdatePasswordAndPreserveOriginalNotes() {

        // Arrange
        Credential credential = new Credential(
                "GitHub",
                "john_doe",
                "OldTestPassword123!",
                "Original notes"
        );

        String input =
                "Y\nNewTestPassword456!\nN\n";

        Scanner scanner = new Scanner(input);

        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        CredentialConsole credentialConsole =
                new CredentialConsole(scanner, messageProvider);

        // Act
        String[] result =
                credentialConsole.requestUpdatedCredentialData(credential);

        // Assert
        assertEquals("GitHub", result[0]);
        assertEquals("john_doe", result[1]);
        assertEquals("NewTestPassword456!", result[2]);
        assertEquals("Original notes", result[3]);
    }

    /**
     * Verifies that the notes are updated when the user
     * explicitly chooses to change their description.
     *
     * <p>The original password must remain unchanged when the
     * user declines to modify it.</p>
     */
    @Test
    void shouldUpdateNotesAndPreserveOriginalPassword() {

        // Arrange
        Credential credential = new Credential(
                "GitHub",
                "john_doe",
                "OldTestPassword123!",
                "Original notes"
        );

        String input =
                "N\nY\nUpdated notes\n";

        Scanner scanner = new Scanner(input);

        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        CredentialConsole credentialConsole =
                new CredentialConsole(scanner, messageProvider);

        // Act
        String[] result =
                credentialConsole.requestUpdatedCredentialData(credential);

        // Assert
        assertEquals("GitHub", result[0]);
        assertEquals("john_doe", result[1]);
        assertEquals("OldTestPassword123!", result[2]);
        assertEquals("Updated notes", result[3]);
    }

    /**
     * Verifies that both the password and notes are updated
     * when the user chooses to modify both fields.
     */
    @Test
    void shouldUpdatePasswordAndNotesWhenUserAcceptsBothChanges() {

        // Arrange
        Credential credential = new Credential(
                "GitHub",
                "john_doe",
                "OldTestPassword123!",
                "Original notes"
        );

        String input =
                "Y\nNewTestPassword456!\nY\nUpdated notes\n";

        Scanner scanner = new Scanner(input);

        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        CredentialConsole credentialConsole =
                new CredentialConsole(scanner, messageProvider);

        // Act
        String[] result =
                credentialConsole.requestUpdatedCredentialData(credential);

        // Assert
        assertEquals("GitHub", result[0]);
        assertEquals("john_doe", result[1]);
        assertEquals("NewTestPassword456!", result[2]);
        assertEquals("Updated notes", result[3]);
    }

    /**
     * Verifies that invalid answers are rejected and the question
     * is repeated until a valid answer is provided.
     *
     * <p>The test also verifies that the invalid-answer message
     * is displayed to the user.</p>
     */
    @Test
    void shouldRepeatQuestionWhenUserProvidesInvalidAnswer() {

        // Arrange
        Credential credential = new Credential(
                "GitHub",
                "john_doe",
                "OldTestPassword123!",
                "Original notes"
        );

        // The first answer is invalid.
        // The second answer accepts the password change.
        // The final answer declines the notes change.
        String input =
                "INVALID\nY\nNewTestPassword456!\nN\n";

        Scanner scanner = new Scanner(input);

        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        CredentialConsole credentialConsole =
                new CredentialConsole(scanner, messageProvider);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOutput = System.out;

        try {
            System.setOut(
                    new PrintStream(output, true, StandardCharsets.UTF_8)
            );

            // Act
            String[] result =
                    credentialConsole.requestUpdatedCredentialData(credential);

            // Assert
            assertEquals("GitHub", result[0]);
            assertEquals("john_doe", result[1]);
            assertEquals("NewTestPassword456!", result[2]);
            assertEquals("Original notes", result[3]);

        } finally {
            // Restore the original console output even if an assertion fails.
            System.setOut(originalOutput);
        }

        // Verify that the invalid-answer message was displayed.
        String consoleOutput = output.toString(StandardCharsets.UTF_8);

        assertTrue(
                consoleOutput.contains("Invalid answer. Enter y or n.")
        );
    }

}
