
package com.passwordmanager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the application's main entry point.
 *
 * <p>These tests verify the language selection and main menu
 * interaction by simulating console input and capturing output.</p>
 */
class MainTest {

    /**
     * Stores the original standard input stream.
     */
    private InputStream originalInput;

    /**
     * Stores the original standard output stream.
     */
    private PrintStream originalOutput;

    /**
     * Captures the application's console output.
     */
    private ByteArrayOutputStream outputStream;

    /**
     * Redirects standard input and output before each test.
     */
    @BeforeEach
    void setUp() {

        // Preserve the original system streams.
        originalInput = System.in;
        originalOutput = System.out;

        // Create an in-memory stream to capture console output.
        outputStream = new ByteArrayOutputStream();

        // Redirect standard output to the capture stream.
        System.setOut(new PrintStream(outputStream, true, StandardCharsets.UTF_8));
    }

    /**
     * Restores the original system streams after each test.
     */
    @AfterEach
    void tearDown() {

        // Restore the original input and output streams.
        System.setIn(originalInput);
        System.setOut(originalOutput);
    }

    @Test
    void shouldDisplayEnglishMenuAndExitApplication() {

        // Arrange: simulate selecting English and then exiting.
        String simulatedInput = "1\n0\n";
        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act: execute the application's main method.
        Main.main(new String[0]);

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert: verify the English menu and exit message.
        assertTrue(displayedOutput.contains("MAIN MENU"));
        assertTrue(displayedOutput.contains("Create a new vault"));
        assertTrue(displayedOutput.contains("Goodbye!"));
    }

    @Test
    void shouldDisplaySpanishMenuAndExitApplication() {

        // Arrange: simulate selecting Spanish and then exiting.
        String simulatedInput = "2\n0\n";
        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act: execute the application's main method.
        Main.main(new String[0]);

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert: verify the Spanish menu and exit message.
        assertTrue(displayedOutput.contains("MENÚ PRINCIPAL"));
        assertTrue(displayedOutput.contains("Crear una bóveda nueva"));
        assertTrue(displayedOutput.contains("¡Hasta pronto!"));
    }


    @Test
    void shouldDisplayInvalidOptionMessageAndShowMenuAgain() {

        // Arrange: simulate selecting English, entering an invalid
        // option and finally choosing to exit.
        String simulatedInput = "1\n9\n0\n";
        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act: execute the application's main method.
        Main.main(new String[0]);

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert: verify the invalid option message and repeated menu.
        assertTrue(displayedOutput.contains(
                "Invalid option. Please try again."
        ));

        assertTrue(displayedOutput.contains("MAIN MENU"));

        // The menu must appear at least twice: before and after
        // the invalid option was entered.
        int firstMenuPosition = displayedOutput.indexOf("MAIN MENU");
        int secondMenuPosition = displayedOutput.indexOf(
                "MAIN MENU",
                firstMenuPosition + 1
        );

        assertTrue(secondMenuPosition >= 0);
    }


    /**
     * Verifies that the application can change its language
     * from English to Spanish through the main menu.
     *
     * <p>The test simulates the following interaction:
     * <ol>
     *     <li>Select English as the initial language.</li>
     *     <li>Select the option to change the language.</li>
     *     <li>Select Spanish.</li>
     *     <li>Exit the application.</li>
     * </ol>
     *
     * <p>It verifies that the main menu is initially displayed in English,
     * subsequently displayed in Spanish and that the exit message
     * uses the newly selected language.</p>
     */
    @Test
    void shouldChangeLanguageFromEnglishToSpanish() {

        // Arrange: simulate selecting English, choosing the change language
        // option, selecting Spanish and finally exiting the application.
        String simulatedInput = "1\n4\n2\n0\n";

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act: execute the application's main method.
        Main.main(new String[0]);

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert: verify that the application initially displays English.
        assertTrue(displayedOutput.contains("MAIN MENU"));
        assertTrue(displayedOutput.contains("Create a new vault"));

        // Verify that the application displays the Spanish menu after
        // the user changes the language.
        assertTrue(displayedOutput.contains("MENÚ PRINCIPAL"));
        assertTrue(displayedOutput.contains("Crear una bóveda nueva"));

        // Verify that the exit message uses the newly selected language.
        assertTrue(displayedOutput.contains("¡Hasta pronto!"));
    }

}
