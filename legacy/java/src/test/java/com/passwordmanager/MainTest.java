
package com.passwordmanager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.util.Arrays;
import java.util.List;
import java.nio.file.Files;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import com.passwordmanager.application.service.CreateCredentialService;
import com.passwordmanager.application.service.VaultService;
import com.passwordmanager.domain.model.Credential;
import com.passwordmanager.infrastructure.persistence.EncryptedCredentialRepository;
import com.passwordmanager.infrastructure.persistence.VaultFileStorage;
import com.passwordmanager.infrastructure.persistence.VaultJsonMapper;
import com.passwordmanager.infrastructure.persistence.VaultMetadataFileStorage;
import com.passwordmanager.infrastructure.security.CredentialEncryptor;
import com.passwordmanager.infrastructure.security.MasterKeyDeriver;
import com.passwordmanager.infrastructure.security.MasterPasswordValidator;
import com.passwordmanager.infrastructure.security.PasswordVerifier;
import com.passwordmanager.application.service.VaultSession;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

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


    /**
     * Creates an isolated vault with two fictitious credentials for testing.
     *
     * @return an unlocked vault session containing the test credentials
     */
    private VaultSession createVaultWithCredentials() {

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        VaultJsonMapper vaultJsonMapper =
                new VaultJsonMapper(objectMapper);

        VaultFileStorage vaultFileStorage =
                new VaultFileStorage(vaultFilePath, vaultJsonMapper);

        VaultMetadataFileStorage vaultMetadataFileStorage =
                new VaultMetadataFileStorage(
                        vaultMetadataFilePath,
                        objectMapper
                );

        MasterKeyDeriver masterKeyDeriver = new MasterKeyDeriver();
        PasswordVerifier passwordVerifier = new PasswordVerifier();
        MasterPasswordValidator validator = new MasterPasswordValidator();

        VaultService vaultService = new VaultService(
                vaultFileStorage,
                masterKeyDeriver,
                vaultMetadataFileStorage,
                passwordVerifier,
                masterKeyDeriver,
                passwordVerifier,
                validator
        );

        char[] masterPassword =
                "TestMasterPassword2026!".toCharArray();

        try {
            vaultService.createVault(masterPassword);

            VaultSession vaultSession =
                    vaultService.unlockVault(masterPassword);

            EncryptedCredentialRepository repository =
                    new EncryptedCredentialRepository(
                            vaultFileStorage,
                            vaultJsonMapper,
                            new CredentialEncryptor(),
                            vaultSession
                    );

            CreateCredentialService createCredentialService =
                    new CreateCredentialService(repository);

            createCredentialService.execute(
                    "GitHub",
                    "test-user",
                    "FakeGitHubPassword2026!",
                    "First fictitious credential"
            );

            createCredentialService.execute(
                    "Email",
                    "test@example.com",
                    "FakeEmailPassword2026!",
                    "Second fictitious credential"
            );

            return vaultSession;

        } finally {
            Arrays.fill(masterPassword, '\0');
        }
    }


    /**
     * Verifies that saved credentials are displayed with sequential numbers
     * and that their passwords remain hidden.
     */
    @Test
    void shouldDisplayNumberedCredentialsWithoutRevealingPasswords() {

        // Arrange: create a vault containing two fictitious credentials.
        VaultSession vaultSession = createVaultWithCredentials();

        // Lock the preparation session so Main must authenticate independently.
        vaultSession.lock();

        // Simulate selecting English, opening the vault, authenticating,
        // viewing the credentials, returning to the saved credentials menu,
        // returning to the main menu and exiting.
        String simulatedInput =
                "1\n"       // Select English.
                        + "2\n"     // Open the existing password space.
                        + "TestMasterPassword2026!\n"
                        + "1\n"     // View saved credentials.
                        + "0\n"     // Return to the saved credentials menu.
                        + "0\n"     // Return to the main menu.
                        + "0\n";    // Exit the application.

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act: run the application using the prepared temporary vault.
        Main.run(vaultFilePath, vaultMetadataFilePath);

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert: verify that both credentials are displayed with numbers.
        assertTrue(displayedOutput.contains("[1] GitHub"));
        assertTrue(displayedOutput.contains("[2] Email"));

        // Verify that the actual passwords are never displayed.
        assertFalse(displayedOutput.contains("FakeGitHubPassword2026!"));
        assertFalse(displayedOutput.contains("FakeEmailPassword2026!"));

        // Verify that the password placeholders are displayed.
        assertTrue(displayedOutput.contains("********"));
    }

    /**
     * Verifies that the user can select a saved credential
     * and display its password without exposing other passwords.
     */
    @Test
    void shouldDisplaySelectedCredentialPassword() {

        // Arrange: prepare a vault containing two fictitious credentials.
        createVaultWithCredentials();

        // Simulate the following interaction:
        // 1. Select English.
        // 2. Open the existing password space.
        // 3. Enter the master password.
        // 4. Select the option to view saved credentials.
        // 5. Select the option to view a password.
        // 6. Select credential number one.
        // 7. Press Enter to return to the credentials list.
        // 8. Return to the main menu.
        // 9. Exit the application.
        String simulatedInput =
                "1\n"       // Select English.
                        + "2\n"     // Open the existing password space.
                        + "TestMasterPassword2026!\n"
                        + "1\n"     // View saved credentials.
                        + "1\n"     // Select View a password.
                        + "1\n"     // Select the first credential.
                        + "\n"      // Press Enter after displaying the password.
                        + "0\n"     // Return to the saved credentials menu.
                        + "0\n"     // Return to the main menu.
                        + "0\n";    // Exit the application.

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act: execute the application using the prepared vault.
        Main.run(vaultFilePath, vaultMetadataFilePath);

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert: verify that the selected password is displayed.
        assertTrue(displayedOutput.contains("FakeGitHubPassword2026!"));

        // Verify that the other credential password is not displayed.
        assertFalse(displayedOutput.contains("FakeEmailPassword2026!"));
    }

    /**
     * Verifies that the user can update a saved credential's password and notes.
     *
     * <p>Arrange: Create a vault containing two fictitious credentials and
     * simulate the complete editing interaction.</p>
     * <p>Act: Run the application and retrieve the saved credentials again.</p>
     * <p>Assert: Verify that the password and notes have changed while the
     * service name and username remain unchanged.</p>
     */
    @Test
    void shouldUpdateSelectedCredentialPasswordAndNotes() {

        // Arrange
        createVaultWithCredentials();

        String simulatedInput =
                "1\n" // Select English.
                        + "2\n" // Open the existing password space.
                        + "TestMasterPassword2026!\n"
                        + "3\n" // Edit a saved credential.
                        + "1\n" // Select the first credential.
                        + "Y\n" // Confirm password editing.
                        + "UpdatedFakePassword2026!\n"
                        + "Y\n" // Confirm notes editing.
                        + "Updated fictitious description\n"
                        + "0\n" // Return to the main menu.
                        + "0\n"; // Exit the application.

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act
        Main.run(vaultFilePath, vaultMetadataFilePath);

        List<Credential> savedCredentials = loadSavedCredentials();

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert
        Credential updatedCredential = savedCredentials.get(0);

        assertEquals("GitHub", updatedCredential.getService());
        assertEquals("test-user", updatedCredential.getUsername());
        assertEquals(
                "UpdatedFakePassword2026!",
                updatedCredential.getPassword()
        );
        assertEquals(
                "Updated fictitious description",
                updatedCredential.getNotes()
        );

        assertTrue(displayedOutput.contains(
                "Credential updated successfully."
        ));
    }

    /**
     * Verifies that the original password and notes are preserved when
     * the user declines both editing options.
     *
     * <p>Arrange: Create a vault containing fictitious credentials and
     * simulate declining both editing options.</p>
     * <p>Act: Run the application and retrieve the saved credentials.</p>
     * <p>Assert: Verify that the original password and notes remain unchanged.</p>
     */
    @Test
    void shouldPreserveOriginalPasswordAndNotesWhenUserDeclinesChanges() {

        // Arrange
        createVaultWithCredentials();

        String simulatedInput =
                "1\n" // Select English.
                        + "2\n" // Open the existing password space.
                        + "TestMasterPassword2026!\n"
                        + "3\n" // Edit a saved credential.
                        + "1\n" // Select the first credential.
                        + "N\n" // Decline password editing.
                        + "N\n" // Decline notes editing.
                        + "0\n" // Return to the main menu.
                        + "0\n"; // Exit the application.

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act
        Main.run(vaultFilePath, vaultMetadataFilePath);

        List<Credential> savedCredentials = loadSavedCredentials();

        // Assert
        Credential unchangedCredential = savedCredentials.get(0);

        assertEquals("GitHub", unchangedCredential.getService());
        assertEquals("test-user", unchangedCredential.getUsername());
        assertEquals(
                "FakeGitHubPassword2026!",
                unchangedCredential.getPassword()
        );
        assertEquals(
                "First fictitious credential",
                unchangedCredential.getNotes()
        );
    }

    /**
     * Verifies that selecting a non-existing credential displays an error
     * and leaves all saved credentials unchanged.
     *
     * <p>Arrange: Create a vault containing fictitious credentials and
     * simulate selecting an invalid credential number.</p>
     * <p>Act: Run the application and retrieve the saved credentials.</p>
     * <p>Assert: Verify that the error message is displayed and the original
     * credential data remains unchanged.</p>
     */
    @Test
    void shouldDisplayErrorAndPreserveCredentialsWhenSelectedNumberIsInvalid() {

        // Arrange
        createVaultWithCredentials();

        String simulatedInput =
                "1\n" // Select English.
                        + "2\n" // Open the existing password space.
                        + "TestMasterPassword2026!\n"
                        + "3\n" // Edit a saved credential.
                        + "99\n" // Select a non-existing credential.
                        + "0\n" // Return to the main menu.
                        + "0\n"; // Exit the application.

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act
        Main.run(vaultFilePath, vaultMetadataFilePath);

        List<Credential> savedCredentials = loadSavedCredentials();

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert
        assertTrue(displayedOutput.contains("Credential not found."));

        Credential unchangedCredential = savedCredentials.get(0);

        assertEquals("GitHub", unchangedCredential.getService());
        assertEquals("test-user", unchangedCredential.getUsername());
        assertEquals(
                "FakeGitHubPassword2026!",
                unchangedCredential.getPassword()
        );
        assertEquals(
                "First fictitious credential",
                unchangedCredential.getNotes()
        );
    }

    /**
     * Verifies that the user can delete a saved credential
     * after confirming the deletion in English.
     *
     * <p>Arrange: Create a vault containing two fictitious credentials
     * and simulate selecting and confirming the deletion of the first one.</p>
     *
     * <p>Act: Run the application and retrieve the remaining credentials.</p>
     *
     * <p>Assert: Verify that the selected credential has been deleted
     * and the other credential remains unchanged.</p>
     */
    @Test
    void shouldDeleteSelectedCredentialWhenUserConfirmsInEnglish() {

        // Arrange
        createVaultWithCredentials();

        String simulatedInput =
                "1\n" // Select English.
                        + "2\n" // Open the existing password space.
                        + "TestMasterPassword2026!\n"
                        + "4\n" // Select Delete a saved password.
                        + "1\n" // Select the first credential.
                        + "Y\n" // Confirm the deletion in English.
                        + "0\n" // Return to the main menu.
                        + "0\n"; // Exit the application.

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act
        Main.run(vaultFilePath, vaultMetadataFilePath);

        List<Credential> savedCredentials = loadSavedCredentials();

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert
        assertEquals(1, savedCredentials.size());

        Credential remainingCredential = savedCredentials.get(0);

        assertEquals("Email", remainingCredential.getService());
        assertEquals("test@example.com", remainingCredential.getUsername());
        assertEquals(
                "FakeEmailPassword2026!",
                remainingCredential.getPassword()
        );

        assertTrue(displayedOutput.contains(
                "Credential deleted successfully."
        ));
    }

    /**
     * Verifies that the user can delete a saved credential
     * after confirming the deletion in Spanish.
     *
     * <p>Arrange: Create a vault containing two fictitious credentials
     * and simulate the deletion confirmation using the Spanish response.</p>
     *
     * <p>Act: Run the application and retrieve the remaining credentials.</p>
     *
     * <p>Assert: Verify that the selected credential has been deleted
     * and the Spanish success message is displayed.</p>
     */
    @Test
    void shouldDeleteSelectedCredentialWhenUserConfirmsInSpanish() {

        // Arrange
        createVaultWithCredentials();

        String simulatedInput =
                "2\n" // Select Spanish.
                        + "2\n" // Open the existing password space.
                        + "TestMasterPassword2026!\n"
                        + "4\n" // Select Delete a saved password.
                        + "1\n" // Select the first credential.
                        + "S\n" // Confirm the deletion in Spanish.
                        + "0\n" // Return to the main menu.
                        + "0\n"; // Exit the application.

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act
        Main.run(vaultFilePath, vaultMetadataFilePath);

        List<Credential> savedCredentials = loadSavedCredentials();

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert
        assertEquals(1, savedCredentials.size());

        Credential remainingCredential = savedCredentials.get(0);

        assertEquals("Email", remainingCredential.getService());
        assertEquals("test@example.com", remainingCredential.getUsername());

        assertTrue(displayedOutput.contains(
                "Credencial eliminada correctamente."
        ));
    }

    /**
     * Verifies that the credential remains unchanged when
     * the user cancels the deletion.
     *
     * <p>Arrange: Create a vault containing two fictitious credentials
     * and simulate declining the deletion confirmation.</p>
     *
     * <p>Act: Run the application and retrieve the saved credentials.</p>
     *
     * <p>Assert: Verify that both credentials remain stored
     * and the cancellation message is displayed.</p>
     */
    @Test
    void shouldPreserveCredentialsWhenUserCancelsDeletion() {

        // Arrange
        createVaultWithCredentials();

        String simulatedInput =
                "1\n" // Select English.
                        + "2\n" // Open the existing password space.
                        + "TestMasterPassword2026!\n"
                        + "4\n" // Select Delete a saved password.
                        + "1\n" // Select the first credential.
                        + "N\n" // Cancel the deletion.
                        + "0\n" // Return to the main menu.
                        + "0\n"; // Exit the application.

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act
        Main.run(vaultFilePath, vaultMetadataFilePath);

        List<Credential> savedCredentials = loadSavedCredentials();

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert
        assertEquals(2, savedCredentials.size());

        assertEquals("GitHub", savedCredentials.get(0).getService());
        assertEquals("Email", savedCredentials.get(1).getService());

        assertTrue(displayedOutput.contains(
                "Credential deletion cancelled."
        ));
    }

    /**
     * Verifies that selecting a non-existing credential
     * displays an error and does not delete any saved credentials.
     *
     * <p>Arrange: Create a vault containing two fictitious credentials
     * and simulate entering a credential number outside the available range.</p>
     *
     * <p>Act: Run the application and retrieve the saved credentials.</p>
     *
     * <p>Assert: Verify that both credentials remain unchanged
     * and the appropriate error message is displayed.</p>
     */
    @Test
    void shouldPreserveCredentialsWhenSelectedNumberDoesNotExist() {

        // Arrange
        createVaultWithCredentials();

        String simulatedInput =
                "1\n" // Select English.
                        + "2\n" // Open the existing password space.
                        + "TestMasterPassword2026!\n"
                        + "4\n" // Select Delete a saved password.
                        + "99\n" // Enter a non-existing credential number.
                        + "0\n" // Return to the main menu.
                        + "0\n"; // Exit the application.

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act
        Main.run(vaultFilePath, vaultMetadataFilePath);

        List<Credential> savedCredentials = loadSavedCredentials();

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert
        assertEquals(2, savedCredentials.size());

        assertEquals("GitHub", savedCredentials.get(0).getService());
        assertEquals("Email", savedCredentials.get(1).getService());

        assertTrue(displayedOutput.contains("Credential not found."));
    }

    /**
     * Verifies that entering a non-numeric credential number
     * displays an error and preserves all saved credentials.
     *
     * <p>Arrange: Create a vault containing two fictitious credentials
     * and simulate entering text instead of a credential number.</p>
     *
     * <p>Act: Run the application and retrieve the saved credentials.</p>
     *
     * <p>Assert: Verify that both credentials remain stored
     * and the appropriate error message is displayed.</p>
     */
    @Test
    void shouldPreserveCredentialsWhenSelectedNumberIsNotNumeric() {

        // Arrange
        createVaultWithCredentials();

        String simulatedInput =
                "1\n" // Select English.
                        + "2\n" // Open the existing password space.
                        + "TestMasterPassword2026!\n"
                        + "4\n" // Select Delete a saved password.
                        + "abc\n" // Enter invalid non-numeric input.
                        + "0\n" // Return to the main menu.
                        + "0\n"; // Exit the application.

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act
        Main.run(vaultFilePath, vaultMetadataFilePath);

        List<Credential> savedCredentials = loadSavedCredentials();

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert
        assertEquals(2, savedCredentials.size());

        assertEquals("GitHub", savedCredentials.get(0).getService());
        assertEquals("Email", savedCredentials.get(1).getService());

        assertTrue(displayedOutput.contains("Credential not found."));
    }

    /**
     * Loads all saved credentials from the temporary encrypted vault.
     *
     * <p>The method creates a new vault session, authenticates with the
     * fictitious master password and retrieves the saved credentials
     * through the encrypted repository.</p>
     *
     * @return the list of credentials stored in the temporary vault
     */
    private List<Credential> loadSavedCredentials() {

        // Arrange: recreate the storage components for the existing vault.
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        VaultJsonMapper vaultJsonMapper =
                new VaultJsonMapper(objectMapper);

        VaultFileStorage vaultFileStorage =
                new VaultFileStorage(vaultFilePath, vaultJsonMapper);

        VaultMetadataFileStorage vaultMetadataFileStorage =
                new VaultMetadataFileStorage(
                        vaultMetadataFilePath,
                        objectMapper
                );

        MasterKeyDeriver masterKeyDeriver = new MasterKeyDeriver();
        PasswordVerifier passwordVerifier = new PasswordVerifier();

        VaultService vaultService = new VaultService(
                vaultFileStorage,
                masterKeyDeriver,
                vaultMetadataFileStorage,
                passwordVerifier,
                masterKeyDeriver,
                passwordVerifier,
                new MasterPasswordValidator()
        );

        char[] masterPassword =
                "TestMasterPassword2026!".toCharArray();

        VaultSession vaultSession = null;

        try {
            // Act: authenticate and retrieve the saved credentials.
            vaultSession = vaultService.unlockVault(masterPassword);

            EncryptedCredentialRepository repository =
                    new EncryptedCredentialRepository(
                            vaultFileStorage,
                            vaultJsonMapper,
                            new CredentialEncryptor(),
                            vaultSession
                    );

            return repository.findAll();

        } finally {
            // Clear the temporary password and lock the verification session.
            Arrays.fill(masterPassword, '\0');

            if (vaultSession != null) {
                vaultSession.lock();
            }
        }
    }


    /**
     * Verifies that the password space remains intact when the user
     * cancels its permanent deletion in English.
     *
     * <p>Arrange: Create a vault containing fictitious credentials
     * and simulate declining the deletion confirmation.</p>
     *
     * <p>Act: Run the application and select the deletion option.</p>
     *
     * <p>Assert: Verify that both vault files still exist and that
     * the cancellation message is displayed.</p>
     */
    @Test
    void shouldPreservePasswordSpaceWhenUserCancelsDeletionInEnglish() {

        // Arrange
        createVaultWithCredentials();

        String simulatedInput =
                "1\n" // Select English.
                        + "5\n" // Select Delete my password space.
                        + "N\n" // Cancel permanent deletion.
                        + "0\n"; // Exit the application.

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act
        Main.run(vaultFilePath, vaultMetadataFilePath);

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert
        assertTrue(Files.exists(vaultFilePath));
        assertTrue(Files.exists(vaultMetadataFilePath));

        assertTrue(displayedOutput.contains(
                "Password space deletion cancelled."
        ));
    }

    /**
     * Verifies that the password space remains intact when the user
     * cancels its permanent deletion in Spanish.
     *
     * <p>Arrange: Create a vault containing fictitious credentials
     * and simulate declining the deletion confirmation.</p>
     *
     * <p>Act: Run the application using the Spanish language.</p>
     *
     * <p>Assert: Verify that both vault files still exist and that
     * the Spanish cancellation message is displayed.</p>
     */
    @Test
    void shouldPreservePasswordSpaceWhenUserCancelsDeletionInSpanish() {

        // Arrange
        createVaultWithCredentials();

        String simulatedInput =
                "2\n" // Select Spanish.
                        + "5\n" // Select Delete my password space.
                        + "N\n" // Cancel permanent deletion.
                        + "0\n"; // Exit the application.

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act
        Main.run(vaultFilePath, vaultMetadataFilePath);

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert
        assertTrue(Files.exists(vaultFilePath));
        assertTrue(Files.exists(vaultMetadataFilePath));

        assertTrue(displayedOutput.contains(
                "Eliminación del espacio de contraseñas cancelada."
        ));
    }

    /**
     * Verifies that the password space is preserved when the user
     * confirms deletion but enters an incorrect master password.
     *
     * <p>Arrange: Create a vault containing fictitious credentials
     * and simulate entering an incorrect master password.</p>
     *
     * <p>Act: Run the application and attempt to delete the vault.</p>
     *
     * <p>Assert: Verify that both vault files still exist and that
     * the incorrect password message is displayed.</p>
     */
    @Test
    void shouldPreservePasswordSpaceWhenMasterPasswordIsIncorrect() {

        // Arrange
        createVaultWithCredentials();

        String simulatedInput =
                "1\n" // Select English.
                        + "5\n" // Select Delete my password space.
                        + "Y\n" // Confirm permanent deletion.
                        + "IncorrectMasterPassword2026!\n"
                        + "0\n"; // Exit the application.

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act
        Main.run(vaultFilePath, vaultMetadataFilePath);

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert
        assertTrue(Files.exists(vaultFilePath));
        assertTrue(Files.exists(vaultMetadataFilePath));

        assertTrue(displayedOutput.contains(
                "Incorrect master password."
        ));
    }

    /**
     * Verifies that the user can permanently delete the entire password space
     * after confirming the operation and entering the correct master password.
     *
     * <p>Arrange: Create a vault containing fictitious credentials.</p>
     *
     * <p>Act: Run the application, confirm deletion and authenticate
     * using the correct master password.</p>
     *
     * <p>Assert: Verify that both vault files have been deleted and
     * that the success message is displayed.</p>
     */
    @Test
    void shouldDeletePasswordSpaceWhenUserConfirmsWithCorrectMasterPassword() {

        // Arrange
        createVaultWithCredentials();

        assertTrue(Files.exists(vaultFilePath));
        assertTrue(Files.exists(vaultMetadataFilePath));

        String simulatedInput =
                "1\n" // Select English.
                        + "5\n" // Select Delete my password space.
                        + "Y\n" // Confirm permanent deletion.
                        + "TestMasterPassword2026!\n"
                        + "0\n"; // Exit the application.

        System.setIn(new ByteArrayInputStream(
                simulatedInput.getBytes(StandardCharsets.UTF_8)
        ));

        // Act
        Main.run(vaultFilePath, vaultMetadataFilePath);

        String displayedOutput =
                outputStream.toString(StandardCharsets.UTF_8);

        // Assert
        assertFalse(Files.exists(vaultFilePath));
        assertFalse(Files.exists(vaultMetadataFilePath));

        assertTrue(displayedOutput.contains(
                "Your password space has been deleted successfully."
        ));
    }




}
