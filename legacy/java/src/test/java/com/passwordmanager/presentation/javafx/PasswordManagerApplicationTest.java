
package com.passwordmanager.presentation.javafx;

// Import the application dependency container.
import com.passwordmanager.config.ApplicationDependencies;

// Import application ports.
import com.passwordmanager.application.port.MasterPasswordValidation;
import com.passwordmanager.application.port.PasswordVerifierGenerator;
import com.passwordmanager.application.port.SaltGenerator;
import com.passwordmanager.application.port.VaultMetadataStorage;
import com.passwordmanager.application.port.VaultStorage;

// Import application services.
import com.passwordmanager.application.service.VaultService;

// Import domain models.
import com.passwordmanager.domain.model.VaultMetadata;

// Import JavaFX components.
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

// Import JUnit 5.
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

// Import Java utilities.
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

// Import assertions.
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for PasswordManagerApplication.
 *
 * <p>These tests verify application initialization, primary
 * window creation and navigation between JavaFX views.</p>
 *
 * <p>Fake implementations are used to avoid accessing real
 * persistence files or infrastructure dependencies.</p>
 */
class PasswordManagerApplicationTest {

    /**
     * Maximum time allowed for JavaFX operations.
     */
    private static final long TIMEOUT_SECONDS = 10;

    /**
     * Initializes the JavaFX toolkit before executing the tests.
     *
     * <p>If another test has already initialized the toolkit,
     * the existing JavaFX runtime is reused.</p>
     *
     * <p>Implicit exit is disabled so closing a test window
     * does not shut down the JavaFX application thread.</p>
     *
     * @throws InterruptedException if toolkit initialization is interrupted
     */
    @BeforeAll
    static void initializeJavaFXToolkit() throws InterruptedException {

        CountDownLatch latch = new CountDownLatch(1);

        try {

            // Start the JavaFX toolkit.
            // Configure it before notifying the test thread.
            Platform.startup(() -> {
                Platform.setImplicitExit(false);
                latch.countDown();
            });

        } catch (IllegalStateException exception) {

            // The JavaFX toolkit is already initialized.
            // Reuse the existing application thread.
            Platform.runLater(() -> {
                Platform.setImplicitExit(false);
                latch.countDown();
            });
        }

        // Wait until JavaFX has completed initialization.
        assertTrue(
                latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS),
                "JavaFX toolkit failed to initialize."
        );
    }

    /**
     * Executes an operation on the JavaFX application thread
     * and waits for its completion.
     *
     * <p>JavaFX UI components must be accessed from the
     * JavaFX application thread.</p>
     *
     * <p>Any exception or assertion error raised by the operation
     * is captured and rethrown on the test thread.</p>
     *
     * @param operation operation to execute
     * @throws Exception if the operation fails or times out
     */
    private void runOnJavaFXThread(Runnable operation) throws Exception {

        // If the current thread is already the JavaFX thread,
        // execute the operation directly.
        if (Platform.isFxApplicationThread()) {
            operation.run();
            return;
        }

        CountDownLatch latch = new CountDownLatch(1);

        // Store any error raised by the JavaFX operation.
        AtomicReference<Throwable> error = new AtomicReference<>();

        // Schedule the operation on the JavaFX application thread.
        Platform.runLater(() -> {

            try {

                // Execute the requested UI operation.
                operation.run();

            } catch (Throwable exception) {

                // Preserve the original error for the test thread.
                error.set(exception);

            } finally {

                // Always notify the waiting test thread.
                latch.countDown();
            }
        });

        // Wait until the JavaFX operation has completed.
        assertTrue(
                latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS),
                "JavaFX operation timed out. The JavaFX application thread may not be processing events."
        );

        // Propagate errors to the JUnit test thread.
        if (error.get() != null) {
            throw new AssertionError(
                    "JavaFX operation failed.",
                    error.get()
            );
        }
    }

    /**
     * Creates a VaultService using fake implementations.
     *
     * <p>The fake dependencies prevent the tests from creating,
     * modifying or deleting real vault files.</p>
     *
     * @return a test-specific VaultService
     */
    private VaultService createTestVaultService() {

        // Create a fake vault storage implementation.
        VaultStorage vaultStorage = new VaultStorage() {

            @Override
            public boolean exists() {
                return false;
            }

            @Override
            public void createEmptyVault(byte[] salt) {
                // No physical files are created during tests.
            }

            @Override
            public void delete() {
                // No physical files need to be deleted.
            }
        };

        // Create a fake salt generator.
        SaltGenerator saltGenerator = () -> new byte[16];

        // Create a fake metadata storage implementation.
        VaultMetadataStorage metadataStorage = new VaultMetadataStorage() {

            @Override
            public boolean exists() {
                return false;
            }

            @Override
            public void save(VaultMetadata metadata) throws IOException {
                // No physical metadata files are created.
            }

            @Override
            public VaultMetadata load() {
                return null;
            }

            @Override
            public void delete() {
                // No physical metadata files need to be deleted.
            }
        };

        // Create a fake password verifier generator.
        PasswordVerifierGenerator verifierGenerator =
                (password, salt) -> new byte[32];

        // Create a password validation implementation for testing.
        MasterPasswordValidation passwordValidation = password -> {
            // No password validation is required for these tests.
        };

        // Build the service using the fake dependencies.
        return new VaultService(
                vaultStorage,
                saltGenerator,
                metadataStorage,
                verifierGenerator,
                null,
                null,
                passwordValidation
        );
    }

    /**
     * Test application that provides fake application dependencies.
     *
     * <p>Overriding createApplicationDependencies() prevents the
     * application from creating real infrastructure dependencies.</p>
     */
    private class TestPasswordManagerApplication
            extends PasswordManagerApplication {

        private final VaultService testVaultService =
                createTestVaultService();

        private final ApplicationDependencies testDependencies =
                new ApplicationDependencies(
                        testVaultService,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                );

        /**
         * Provides the test-specific application dependencies.
         *
         * @return the fake application dependencies used during testing
         */
        @Override
        protected ApplicationDependencies createApplicationDependencies() {
            return testDependencies;
        }
    }

    /**
     * Verifies that application initialization obtains
     * and retains the application dependency container.
     */
    @Test
    void initShouldCreateApplicationDependenciesUsingFactoryMethod() {

        // Arrange
        TestPasswordManagerApplication application =
                new TestPasswordManagerApplication();

        // Act
        application.init();

        // Assert
        assertSame(
                application.testDependencies,
                application.getApplicationDependencies(),
                "The application should retain the dependency container provided by the factory method."
        );

        assertSame(
                application.testVaultService,
                application.getVaultService(),
                "The application should use the VaultService provided by the dependency container."
        );

        assertSame(
                application.getApplicationDependencies().vaultService(),
                application.getVaultService(),
                "The application service should come from the shared dependency container."
        );
    }

    /**
     * Verifies that the application loads the main view
     * and displays the primary stage correctly.
     *
     * <p>The test starts the application on the JavaFX application
     * thread because JavaFX UI operations must run on that thread.</p>
     *
     * @throws Exception if the JavaFX operation fails
     */
    @Test
    void startShouldLoadMainViewAndDisplayPrimaryStage() throws Exception {

        // Arrange
        TestPasswordManagerApplication application =
                new TestPasswordManagerApplication();

        application.init();

        // Act and Assert
        runOnJavaFXThread(() -> {

            Stage stage = new Stage();

            try {

                // Start the application and load the main view.
                application.start(stage);

                // Verify the main window title.
                assertEquals(
                        "Password Manager",
                        stage.getTitle()
                );

                // Verify that the main scene has been created.
                assertNotNull(
                        stage.getScene(),
                        "The main scene should be initialized."
                );

                // Verify that the main view has been loaded.
                assertNotNull(
                        stage.getScene().getRoot(),
                        "The main view root should not be null."
                );

                // Verify that the primary window is visible.
                assertTrue(
                        stage.isShowing(),
                        "The primary stage should be visible."
                );

            } catch (Exception exception) {

                throw new AssertionError(
                        "The main application window could not be started.",
                        exception
                );

            } finally {

                // Close the stage without shutting down JavaFX.
                stage.close();
            }
        });
    }

    /**
     * Verifies navigation from the main view to the vault
     * creation view and back to the main view.
     *
     * <p>The test simulates clicking the Create Vault and
     * Cancel buttons using their JavaFX fire() methods.</p>
     *
     * @throws Exception if the JavaFX operation fails
     */
    @Test
    void navigationShouldOpenCreateVaultViewAndReturnToMainView()
            throws Exception {

        // Arrange
        TestPasswordManagerApplication application =
                new TestPasswordManagerApplication();

        application.init();

        // Act and Assert
        runOnJavaFXThread(() -> {

            Stage stage = new Stage();

            try {

                // Start the application and load the main view.
                application.start(stage);

                // Keep a reference to the original main scene.
                Scene mainScene = stage.getScene();

                // Find the Create Vault button.
                Button createVaultButton =
                        (Button) mainScene.getRoot()
                                .lookup("#createVaultButton");

                assertNotNull(
                        createVaultButton,
                        "The Create Vault button should exist."
                );

                // Simulate clicking the Create Vault button.
                createVaultButton.fire();

                // Verify that the creation view has been opened.
                assertEquals(
                        "Create Password Vault",
                        stage.getTitle()
                );

                assertNotNull(
                        stage.getScene(),
                        "The creation scene should not be null."
                );

                assertNotSame(
                        mainScene,
                        stage.getScene(),
                        "The creation view should use a different scene."
                );

                // Find the Cancel button in the creation view.
                Button cancelButton =
                        (Button) stage.getScene().getRoot()
                                .lookup("#cancelButton");

                assertNotNull(
                        cancelButton,
                        "The Cancel button should exist."
                );

                // Simulate clicking the Cancel button.
                cancelButton.fire();

                // Verify that the main window title is restored.
                assertEquals(
                        "Password Manager",
                        stage.getTitle()
                );

                // Verify that the original main scene is restored.
                assertSame(
                        mainScene,
                        stage.getScene(),
                        "The original main scene should be restored."
                );

            } catch (Exception exception) {

                throw new AssertionError(
                        "The application navigation test failed.",
                        exception
                );

            } finally {

                // Close the stage after completing the test.
                stage.close();
            }
        });
    }
}
