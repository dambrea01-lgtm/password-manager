
package com.passwordmanager.presentation.javafx.controller;

import com.passwordmanager.application.port.PasswordVerifierGenerator;
import com.passwordmanager.application.port.SaltGenerator;
import com.passwordmanager.application.port.VaultMetadataStorage;
import com.passwordmanager.application.port.VaultStorage;
import com.passwordmanager.application.service.VaultService;
import com.passwordmanager.domain.model.VaultMetadata;

import javafx.application.Platform;
import javafx.scene.control.Label;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link MainController} class.
 *
 * <p>This test class verifies controller initialization,
 * dependency injection validation, service access behavior
 * and vault status presentation.</p>
 *
 * <p>Each test follows the Arrange, Act and Assert (AAA) pattern.</p>
 *
 * <p>These tests use JUnit 5 without additional mocking libraries.</p>
 */
class MainControllerTest {

    /**
     * Controller instance used by the test methods.
     *
     * <p>A new instance is created before each test to guarantee
     * test isolation.</p>
     */
    private MainController mainController;

    /**
     * Initializes the JavaFX Toolkit before executing the test suite.
     *
     * <p>JavaFX controls require the JavaFX Toolkit to be initialized
     * before they can be instantiated.</p>
     *
     * @throws InterruptedException if the initialization wait is interrupted
     */
    @BeforeAll
    static void initializeJavaFXToolkit() throws InterruptedException {

        // Arrange: create a synchronization mechanism.
        CountDownLatch initializationLatch = new CountDownLatch(1);

        // Act: request JavaFX Toolkit initialization.
        Platform.startup(initializationLatch::countDown);

        // Assert: wait until the Toolkit is ready.
        boolean initialized = initializationLatch.await(10, TimeUnit.SECONDS);

        assertTrue(
                initialized,
                "JavaFX Toolkit should initialize within the expected time."
        );
    }

    /**
     * Initializes a fresh controller before each test.
     */
    @BeforeEach
    void setUp() {

        // Arrange: create a new controller instance.
        mainController = new MainController();
    }

    /**
     * Verifies that the initialization method sets the expected
     * temporary status message.
     *
     * @throws Exception if reflection cannot access the controller fields or methods
     */
    @Test
    void initializeShouldSetInitialStatusMessage() throws Exception {

        // Arrange: create a label to simulate the FXML-injected component.
        Label statusLabel = new Label();

        // Inject the label into the controller.
        injectStatusLabel(statusLabel);

        // Act: retrieve and invoke the private initialization method.
        var initializeMethod =
                MainController.class.getDeclaredMethod("initialize");

        initializeMethod.setAccessible(true);
        initializeMethod.invoke(mainController);

        // Assert: verify the temporary initialization message.
        assertEquals(
                "Initializing application...",
                statusLabel.getText(),
                "The status label should display the initialization message."
        );
    }

    /**
     * Verifies that the controller rejects a null service dependency.
     */
    @Test
    void setVaultServiceShouldThrowExceptionWhenServiceIsNull() {

        // Arrange: define a null service dependency.
        VaultService vaultService = null;

        // Act and Assert: verify that null injection is rejected.
        assertThrows(
                IllegalArgumentException.class,
                () -> mainController.setVaultService(vaultService),
                "The controller should reject a null VaultService dependency."
        );
    }

    /**
     * Verifies that accessing the service before dependency injection
     * throws an IllegalStateException.
     */
    @Test
    void getVaultServiceShouldThrowExceptionWhenServiceIsNotInitialized() {

        // Act and Assert: attempt to access the service before injection.
        assertThrows(
                IllegalStateException.class,
                () -> mainController.getVaultService(),
                "Accessing VaultService before initialization should throw an exception."
        );
    }

    /**
     * Verifies that the controller accepts and stores a valid service.
     */
    @Test
    void setVaultServiceShouldAcceptValidService() {

        // Arrange: create a service representing an application without a vault.
        VaultService vaultService = createVaultService(false, false);

        // Act: inject the service into the controller.
        mainController.setVaultService(vaultService);

        // Assert: verify that the controller stores the same service instance.
        assertSame(
                vaultService,
                mainController.getVaultService(),
                "The controller should store and return the injected VaultService instance."
        );
    }

    /**
     * Verifies that the controller displays a creation message
     * when no complete password vault exists.
     *
     * @throws Exception if reflection cannot access the controller fields
     */
    @Test
    void setVaultServiceShouldDisplayCreateVaultMessageWhenVaultDoesNotExist()
            throws Exception {

        // Arrange: create and inject the status label.
        Label statusLabel = new Label();
        injectStatusLabel(statusLabel);

        // Arrange: create a service representing an application without a vault.
        VaultService vaultService = createVaultService(false, false);

        // Act: inject the service, triggering the vault status update.
        mainController.setVaultService(vaultService);

        // Assert: verify that the interface invites the user to create a vault.
        assertEquals(
                "No password vault found. Create a new vault to get started.",
                statusLabel.getText(),
                "The controller should display the create-vault message when no vault exists."
        );
    }

    /**
     * Verifies that the controller displays an unlock message
     * when a complete password vault exists.
     *
     * @throws Exception if reflection cannot access the controller fields
     */
    @Test
    void setVaultServiceShouldDisplayUnlockMessageWhenVaultExists()
            throws Exception {

        // Arrange: create and inject the status label.
        Label statusLabel = new Label();
        injectStatusLabel(statusLabel);

        // Arrange: create a service representing an application with a complete vault.
        VaultService vaultService = createVaultService(true, true);

        // Act: inject the service, triggering the vault status update.
        mainController.setVaultService(vaultService);

        // Assert: verify that the interface invites the user to unlock the vault.
        assertEquals(
                "An existing password vault was found. Unlock it to continue.",
                statusLabel.getText(),
                "The controller should display the unlock message when a vault exists."
        );
    }

    /**
     * Injects a Label into the controller's private statusLabel field.
     *
     * <p>This simulates the dependency injection normally performed
     * by the JavaFX FXML loader.</p>
     *
     * @param statusLabel the label to inject
     * @throws Exception if the field cannot be accessed or assigned
     */
    private void injectStatusLabel(Label statusLabel) throws Exception {

        // Retrieve the private statusLabel field.
        Field statusLabelField =
                MainController.class.getDeclaredField("statusLabel");

        // Allow the test to access the private field.
        statusLabelField.setAccessible(true);

        // Inject the label into the controller.
        statusLabelField.set(mainController, statusLabel);
    }

    /**
     * Creates a VaultService instance using minimal implementations
     * of its required application ports.
     *
     * <p>The boolean parameters allow each test to simulate the
     * existence or absence of the vault and its metadata.</p>
     *
     * @param vaultExists whether the encrypted vault file exists
     * @param metadataExists whether the authentication metadata exists
     * @return a VaultService instance configured for the requested scenario
     */
    private VaultService createVaultService(
            boolean vaultExists,
            boolean metadataExists
    ) {

        // Arrange: provide a minimal vault storage implementation.
        VaultStorage vaultStorage = new VaultStorage() {

            @Override
            public boolean exists() {
                return vaultExists;
            }

            @Override
            public void createEmptyVault(byte[] salt) {
                // No persistence operation is required by this test.
            }

            @Override
            public void delete() {
                // No persistence operation is required by this test.
            }
        };

        // Arrange: provide a minimal salt generator.
        SaltGenerator saltGenerator = () -> new byte[16];

        // Arrange: provide a minimal metadata storage implementation.
        VaultMetadataStorage vaultMetadataStorage =
                new VaultMetadataStorage() {

                    @Override
                    public boolean exists() {
                        return metadataExists;
                    }

                    @Override
                    public void save(VaultMetadata metadata) {
                        // No metadata persistence is required by this test.
                    }

                    @Override
                    public VaultMetadata load() {
                        return null;
                    }

                    @Override
                    public void delete() {
                        // No metadata persistence is required by this test.
                    }
                };

        // Arrange: provide a minimal password verifier generator.
        PasswordVerifierGenerator passwordVerifierGenerator =
                (password, salt) -> new byte[32];

        // Act: construct the service using its four required dependencies.
        return new VaultService(
                vaultStorage,
                saltGenerator,
                vaultMetadataStorage,
                passwordVerifierGenerator
        );
    }
}
