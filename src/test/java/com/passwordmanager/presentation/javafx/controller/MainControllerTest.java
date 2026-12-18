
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
 * <p>This test class verifies the controller initialization,
 * dependency injection validation and service access behavior.</p>
 *
 * <p>Each test follows the Arrange, Act and Assert (AAA) pattern:</p>
 * <ul>
 *     <li><b>Arrange:</b> Prepare the objects and initial conditions.</li>
 *     <li><b>Act:</b> Execute the method being tested.</li>
 *     <li><b>Assert:</b> Verify the expected result.</li>
 * </ul>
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
     * <p>JavaFX controls require the JavaFX application thread
     * to be initialized before they can be instantiated.</p>
     *
     * <p>The CountDownLatch ensures that the test execution waits
     * until the JavaFX Toolkit initialization has completed.</p>
     *
     * @throws InterruptedException if the initialization wait is interrupted.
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
     *
     * <p>This prevents changes made by one test from affecting
     * the execution of another test.</p>
     */
    @BeforeEach
    void setUp() {

        // Arrange: create a new controller instance.
        mainController = new MainController();
    }

    /**
     * Verifies that the initialization method sets the expected
     * message in the status label.
     *
     * <p>The label is normally injected by the JavaFX FXML loader.
     * In this unit test, reflection is used to simulate that injection.</p>
     *
     * @throws Exception if the private status label field cannot
     *                   be accessed or assigned.
     */
    @Test
    void initializeShouldSetInitialStatusMessage() throws Exception {

        // Arrange: create a label to simulate the FXML-injected component.
        Label statusLabel = new Label();

        // Retrieve the private statusLabel field from the controller.
        Field statusLabelField =
                MainController.class.getDeclaredField("statusLabel");

        // Allow the test to access the private field.
        statusLabelField.setAccessible(true);

        // Inject the label into the controller.
        statusLabelField.set(mainController, statusLabel);

        // Act: retrieve and invoke the private initialization method.
        var initializeMethod =
                MainController.class.getDeclaredMethod("initialize");

        initializeMethod.setAccessible(true);
        initializeMethod.invoke(mainController);

        // Assert: verify the initial status message.
        assertEquals(
                "Password Manager is ready.",
                statusLabel.getText(),
                "The status label should display the initial ready message."
        );
    }

    /**
     * Verifies that the controller rejects a null service dependency.
     *
     * <p>A null dependency would leave the controller in an invalid
     * state and could cause errors when application operations
     * are requested.</p>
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
     *
     * <p>The controller must not allow access to the application
     * service before it has been initialized.</p>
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
     *
     * <p>A real VaultService instance is created using minimal
     * implementations of its required application ports.</p>
     *
     * <p>No persistence or cryptographic operations are executed
     * during this test.</p>
     */
    @Test
    void setVaultServiceShouldAcceptValidService() {

        // Arrange: create a real service with minimal port implementations.
        VaultService vaultService = createVaultService();

        // Act: inject the service into the controller.
        mainController.setVaultService(vaultService);

        // Assert: verify that the controller returns the same instance.
        assertSame(
                vaultService,
                mainController.getVaultService(),
                "The controller should store and return the injected VaultService instance."
        );
    }

    /**
     * Creates a VaultService instance using minimal implementations
     * of its required application ports.
     *
     * <p>These implementations satisfy the service constructor
     * requirements without introducing mocking libraries or
     * performing actual infrastructure operations.</p>
     *
     * @return a VaultService instance for testing.
     */
    private VaultService createVaultService() {

        // Arrange: provide a minimal vault storage implementation.
        VaultStorage vaultStorage = new VaultStorage() {

            @Override
            public boolean exists() {
                return false;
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
                        return false;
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
