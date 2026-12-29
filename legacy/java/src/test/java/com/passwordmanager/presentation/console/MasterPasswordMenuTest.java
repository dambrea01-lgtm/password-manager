
package com.passwordmanager.presentation.console;

import com.passwordmanager.domain.model.Language;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the MasterPasswordMenu class.
 *
 * <p>These tests verify that the menu displays the correct
 * translated messages, accepts supported options, rejects
 * invalid options and validates its dependencies.</p>
 */
class MasterPasswordMenuTest {

    /**
     * Verifies that the English master password menu
     * is displayed correctly.
     */
    @Test
    void shouldDisplayMenuInEnglish() {

        // Arrange
        Scanner scanner = new Scanner("0\n");
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        MasterPasswordMenu menu =
                new MasterPasswordMenu(scanner, messageProvider);

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        PrintStream originalOutput = System.out;

        try (PrintStream testOutput =
                     new PrintStream(outputStream, true, StandardCharsets.UTF_8)) {

            System.setOut(testOutput);

            // Act
            String option = menu.displayMenu();

            // Assert
            String output = outputStream.toString(StandardCharsets.UTF_8);

            assertEquals("0", option);
            assertTrue(output.contains("CREATE YOUR MASTER PASSWORD"));
            assertTrue(output.contains("Generate a master password automatically"));
            assertTrue(output.contains("Create my own master password"));
            assertTrue(output.contains("Return to main menu"));
            assertTrue(output.contains("Select an option:"));

        } finally {
            // Restore the original console output.
            System.setOut(originalOutput);
        }
    }

    /**
     * Verifies that the Spanish master password menu
     * is displayed correctly.
     */
    @Test
    void shouldDisplayMenuInSpanish() {

        // Arrange
        Scanner scanner = new Scanner("0\n");
        MessageProvider messageProvider =
                new MessageProvider(Language.SPANISH);

        MasterPasswordMenu menu =
                new MasterPasswordMenu(scanner, messageProvider);

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        PrintStream originalOutput = System.out;

        try (PrintStream testOutput =
                     new PrintStream(outputStream, true, StandardCharsets.UTF_8)) {

            System.setOut(testOutput);

            // Act
            String option = menu.displayMenu();

            // Assert
            String output = outputStream.toString(StandardCharsets.UTF_8);

            assertEquals("0", option);
            assertTrue(output.contains("CREA TU CONTRASEÑA MAESTRA"));
            assertTrue(output.contains("Generar una contraseña maestra automáticamente"));
            assertTrue(output.contains("Crear mi propia contraseña maestra"));
            assertTrue(output.contains("Volver al menú principal"));
            assertTrue(output.contains("Selecciona una opción:"));

        } finally {
            // Restore the original console output.
            System.setOut(originalOutput);
        }
    }

    /**
     * Verifies that option 1 is returned when selected.
     */
    @Test
    void shouldReturnOptionOneWhenUserSelectsAutomaticGeneration() {

        // Arrange
        Scanner scanner = new Scanner("1\n");
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        MasterPasswordMenu menu =
                new MasterPasswordMenu(scanner, messageProvider);

        // Act
        String option = menu.displayMenu();

        // Assert
        assertEquals("1", option);
    }

    /**
     * Verifies that option 2 is returned when selected.
     */
    @Test
    void shouldReturnOptionTwoWhenUserSelectsManualCreation() {

        // Arrange
        Scanner scanner = new Scanner("2\n");
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        MasterPasswordMenu menu =
                new MasterPasswordMenu(scanner, messageProvider);

        // Act
        String option = menu.displayMenu();

        // Assert
        assertEquals("2", option);
    }

    /**
     * Verifies that option 0 is returned when the user
     * chooses to return to the main menu.
     */
    @Test
    void shouldReturnOptionZeroWhenUserSelectsReturnToMainMenu() {

        // Arrange
        Scanner scanner = new Scanner("0\n");
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        MasterPasswordMenu menu =
                new MasterPasswordMenu(scanner, messageProvider);

        // Act
        String option = menu.displayMenu();

        // Assert
        assertEquals("0", option);
    }

    /**
     * Verifies that the menu is displayed again when
     * the user enters an invalid option.
     */
    @Test
    void shouldDisplayMenuAgainWhenUserEntersInvalidOption() {

        // Arrange
        Scanner scanner = new Scanner("invalid\n5\n1\n");
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        MasterPasswordMenu menu =
                new MasterPasswordMenu(scanner, messageProvider);

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        PrintStream originalOutput = System.out;

        try (PrintStream testOutput =
                     new PrintStream(outputStream, true, StandardCharsets.UTF_8)) {

            System.setOut(testOutput);

            // Act
            String option = menu.displayMenu();

            // Assert
            String output = outputStream.toString(StandardCharsets.UTF_8);

            assertEquals("1", option);
            assertTrue(output.contains("Invalid option. Please try again."));

            // The menu title must appear again after invalid input.
            assertTrue(
                    output.indexOf("CREATE YOUR MASTER PASSWORD")
                            != output.lastIndexOf("CREATE YOUR MASTER PASSWORD")
            );

        } finally {
            // Restore the original console output.
            System.setOut(originalOutput);
        }
    }

    /**
     * Verifies that a null scanner is rejected.
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenScannerIsNull() {

        // Arrange
        MessageProvider messageProvider =
                new MessageProvider(Language.ENGLISH);

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new MasterPasswordMenu(null, messageProvider)
        );
    }

    /**
     * Verifies that a null message provider is rejected.
     */
    @Test
    void shouldThrowIllegalArgumentExceptionWhenMessageProviderIsNull() {

        // Arrange
        Scanner scanner = new Scanner("0\n");

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> new MasterPasswordMenu(scanner, null)
        );
    }
}
