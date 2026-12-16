
package com.passwordmanager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the application's main entry point.
 *
 * <p>These tests verify language selection, main menu interaction,
 * language changes and navigation through the master password menu
 * by simulating console input and capturing output.</p>
 *
 * <p>Each test uses an isolated temporary directory for vault storage.
 * This prevents tests from interacting with real application data
 * or affecting the results of other tests.</p>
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
     * Provides an isolated temporary directory for each test.
     *
     * <p>JUnit creates this directory before each test and removes it
     * after the test has finished.</p>
     */
    @TempDir
    Path temporaryDirectory;

    /**
     * Stores the path used by the encrypted vault during a test.
     */
    private Path vaultFilePath;

    /**
     * Stores the path used by the vault metadata during a test.
     */
    private Path vaultMetadataFilePath;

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
        System.setOut(
                new PrintStream(
                        outputStream,
                        true,
                        StandardCharsets.UTF_8
                )
        );

        // Configure independent storage paths inside the temporary directory.
        vaultFilePath = temporaryDirectory.resolve("vault.json");
        vaultMetadataFilePath =
                temporaryDirectory.resolve("vault-metadata.json");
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

    /**
     * Verifies that the application displays the English main menu
     * and exits when the user selects option zero.
     */
    @Test
    void shouldDisplayEnglishMenuAndExitApplication() {

        // Arrange: simulate selecting English and then exiting.
        String simulatedInput = "1\n0\n";

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act: execute the application using isolated storage paths.
        Main.run(vaultFilePath, vaultMetadataFilePath);

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert: verify the English menu and exit message.
        assertTrue(displayedOutput.contains("MAIN MENU"));
        assertTrue(displayedOutput.contains("Create my password space"));
        assertFalse(displayedOutput.contains("Open my password space"));
        assertTrue(displayedOutput.contains("Goodbye!"));
    }

    /**
     * Verifies that the application displays the Spanish main menu
     * and exits when the user selects option zero.
     */
    @Test
    void shouldDisplaySpanishMenuAndExitApplication() {

        // Arrange: simulate selecting Spanish and then exiting.
        String simulatedInput = "2\n0\n";

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act: execute the application using isolated storage paths.
        Main.run(vaultFilePath, vaultMetadataFilePath);

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert: verify the Spanish menu and exit message.
        assertTrue(displayedOutput.contains("MENÚ PRINCIPAL"));
        assertTrue(displayedOutput.contains("Crear mi espacio de contraseñas"));
        assertFalse(displayedOutput.contains("Abrir mi espacio de contraseñas"));
        assertTrue(displayedOutput.contains("¡Hasta pronto!"));
    }

    /**
     * Verifies that an invalid menu option displays an error message
     * and causes the main menu to be displayed again.
     */
    @Test
    void shouldDisplayInvalidOptionMessageAndShowMenuAgain() {

        // Arrange: simulate selecting English, entering an invalid
        // option and finally choosing to exit.
        String simulatedInput = "1\n9\n0\n";

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act: execute the application using isolated storage paths.
        Main.run(vaultFilePath, vaultMetadataFilePath);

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
     * <p>The test simulates selecting English, changing the language
     * to Spanish and finally exiting the application.</p>
     */
    @Test
    void shouldChangeLanguageFromEnglishToSpanish() {

        // Arrange: simulate selecting English, choosing the change language
        // option, selecting Spanish and finally exiting the application.
        String simulatedInput = "1\n4\n2\n0\n";

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act: execute the application using isolated storage paths.
        Main.run(vaultFilePath, vaultMetadataFilePath);

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert: verify that the application initially displays English.
        assertTrue(displayedOutput.contains("MAIN MENU"));
        assertTrue(displayedOutput.contains("Create my password space"));

        // Verify that the application displays the Spanish menu after
        // the user changes the language.
        assertTrue(displayedOutput.contains("MENÚ PRINCIPAL"));
        assertTrue(displayedOutput.contains("Crear mi espacio de contraseñas"));

        // Verify that the exit message uses the newly selected language.
        assertTrue(displayedOutput.contains("¡Hasta pronto!"));
    }

    /**
     * Verifies that the user can enter the master password menu
     * and return to the main menu without creating a password space.
     *
     * <p>The test simulates selecting English, entering the master
     * password menu, returning to the main menu and exiting.</p>
     */
    @Test
    void shouldReturnToMainMenuWhenUserCancelsMasterPasswordCreation() {

        // Arrange: simulate entering the master password menu,
        // returning to the main menu and exiting the application.
        String simulatedInput = "1\n1\n0\n0\n";

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act: execute the application using isolated storage paths.
        Main.run(vaultFilePath, vaultMetadataFilePath);

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert: verify that the master password menu was displayed.
        assertTrue(displayedOutput.contains("MASTER PASSWORD"));

        // Verify that the application returned to the main menu.
        assertTrue(displayedOutput.contains("MAIN MENU"));

        // Verify that the application exited successfully.
        assertTrue(displayedOutput.contains("Goodbye!"));
    }
}
