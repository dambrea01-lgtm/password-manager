
package com.passwordmanager.presentation.javafx.controller;

import com.passwordmanager.application.port.MasterKeyDerivation;
import com.passwordmanager.application.service.VaultSession;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.spec.SecretKeySpec;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the VaultController class.
 *
 * <p>This test class verifies screen initialization, vault session
 * injection and the presentation of the locked state.</p>
 *
 * <p>Each test follows the Arrange, Act and Assert (AAA) pattern.
 * JavaFX components are initialized and accessed using the JavaFX
 * application thread.</p>
 *
 * <p>No additional mocking libraries are required.</p>
 */
class VaultControllerTest {

    /**
     * Controller instance used by the test methods.
     *
     * <p>A new instance is created before each test to guarantee
     * test isolation.</p>
     */
    private VaultController vaultController;

    /**
     * Initializes the JavaFX toolkit before executing the tests.
     *
     * <p>If another test class has already initialized JavaFX,
     * the existing toolkit is reused.</p>
     *
     * @throws InterruptedException if toolkit initialization is interrupted
     */
    @BeforeAll
    static void initializeJavaFXToolkit() throws InterruptedException {

        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(latch::countDown);

        } catch (IllegalStateException exception) {

            // JavaFX has already been initialized by another test class.
            latch.countDown();
        }

        assertTrue(
                latch.await(10, TimeUnit.SECONDS),
                "JavaFX toolkit failed to initialize."
        );
    }

    /**
     * Initializes a fresh controller before each test.
     */
    @BeforeEach
    void setUp() {

        // Arrange: create a new controller instance.
        vaultController = new VaultController();
    }

    /**
     * Verifies that initialization sets the expected screen title
     * and disables credential actions when no credential is selected.
     *
     * @throws Exception if JavaFX execution fails
     */
    @Test
    void initializeShouldSetTitleAndDisableSelectionActions()
            throws Exception {

        // Arrange: create the JavaFX components required by initialize().
        Label titleLabel = new Label();
        Label emptyMessageLabel = new Label();
        Label credentialsTitleLabel = new Label();

        ListView<com.passwordmanager.domain.model.Credential>
                credentialListView = new ListView<>();

        Button addCredentialButton = new Button();
        Button editCredentialButton = new Button();
        Button deleteCredentialButton = new Button();
        Button viewPasswordButton = new Button();
        Button backToMainMenuButton = new Button();

        runOnFxThread(() -> {

            injectField("titleLabel", titleLabel);
            injectField("emptyMessageLabel", emptyMessageLabel);
            injectField("credentialsTitleLabel", credentialsTitleLabel);
            injectField("credentialListView", credentialListView);

            injectField("addCredentialButton", addCredentialButton);
            injectField("editCredentialButton", editCredentialButton);
            injectField("deleteCredentialButton", deleteCredentialButton);
            injectField("viewPasswordButton", viewPasswordButton);
            injectField("backToMainMenuButton", backToMainMenuButton);

            // Act: invoke the private JavaFX initialization method.
            invokeInitialize();

            // Assert: verify the initial screen configuration.
            assertEquals(
                    "My Password Space",
                    titleLabel.getText(),
                    "The title should identify the password space."
            );

            assertTrue(
                    editCredentialButton.isDisabled(),
                    "The edit button should be disabled without a selection."
            );

            assertTrue(
                    deleteCredentialButton.isDisabled(),
                    "The delete button should be disabled without a selection."
            );

            assertTrue(
                    viewPasswordButton.isDisabled(),
                    "The view password button should be disabled without a selection."
            );

            assertFalse(
                    credentialListView.isVisible(),
                    "The credential list should be hidden when the vault is locked."
            );
        });
    }

    /**
     * Verifies that injecting a locked session clears and hides
     * the credential list.
     *
     * @throws Exception if JavaFX execution fails
     */
    @Test
    void setVaultSessionShouldClearCredentialListWhenSessionIsLocked()
            throws Exception {

        // Arrange: create the components used by the controller.
        ListView<com.passwordmanager.domain.model.Credential>
                credentialListView = new ListView<>();

        Label emptyMessageLabel = new Label();

        VaultSession vaultSession = createVaultSession();

        runOnFxThread(() -> {

            injectField("credentialListView", credentialListView);
            injectField("emptyMessageLabel", emptyMessageLabel);

            // Start with both components visible.
            credentialListView.setVisible(true);
            credentialListView.setManaged(true);

            emptyMessageLabel.setVisible(true);
            emptyMessageLabel.setManaged(true);

            // Act: inject a session that starts locked.
            vaultController.setVaultSession(vaultSession);

            // Assert: verify that locked state clears the screen.
            assertTrue(
                    credentialListView.getItems().isEmpty(),
                    "The credential list should be empty."
            );

            assertFalse(
                    credentialListView.isVisible(),
                    "The credential list should be hidden."
            );

            assertFalse(
                    credentialListView.isManaged(),
                    "The hidden credential list should not occupy layout space."
            );

            assertFalse(
                    emptyMessageLabel.isVisible(),
                    "The empty message should be hidden while the vault is locked."
            );

            assertFalse(
                    emptyMessageLabel.isManaged(),
                    "The hidden empty message should not occupy layout space."
            );
        });
    }

    /**
     * Verifies that the controller rejects a null vault session.
     */
    @Test
    void setVaultSessionShouldRejectNull() {

        // Arrange: define a null session.
        VaultSession vaultSession = null;

        // Act and Assert: verify that null injection is rejected.
        assertThrows(
                NullPointerException.class,
                () -> vaultController.setVaultSession(vaultSession),
                "The controller should reject a null vault session."
        );
    }

    /**
     * Creates a VaultSession using a minimal key derivation implementation.
     *
     * <p>The implementation returns a test-only AES key. No real
     * credentials or production encryption operations are involved.</p>
     *
     * @return a new locked vault session
     */
    private VaultSession createVaultSession() {

        // Arrange: provide a minimal key derivation implementation.
        MasterKeyDerivation masterKeyDerivation =
                (masterPassword, salt) ->
                        new SecretKeySpec(new byte[32], "AES");

        // Act: construct and return a new vault session.
        return new VaultSession(masterKeyDerivation);
    }

    /**
     * Injects a JavaFX component into a private controller field.
     *
     * <p>This simulates the dependency injection normally performed
     * by the JavaFX FXML loader.</p>
     *
     * @param fieldName name of the private controller field
     * @param value component to inject
     */
    private void injectField(String fieldName, Object value) {

        try {
            // Arrange: retrieve the requested private field.
            Field field =
                    VaultController.class.getDeclaredField(fieldName);

            // Allow the test to access the private field.
            field.setAccessible(true);

            // Inject the supplied component into the controller.
            field.set(vaultController, value);

        } catch (ReflectiveOperationException exception) {

            throw new IllegalStateException(
                    "Failed to inject controller field: " + fieldName,
                    exception
            );
        }
    }

    /**
     * Invokes the private JavaFX initialization method.
     *
     * @throws IllegalStateException if initialization cannot be invoked
     */
    private void invokeInitialize() {

        try {
            // Arrange: retrieve the private initialization method.
            Method initializeMethod =
                    VaultController.class.getDeclaredMethod("initialize");

            // Allow the test to invoke the private method.
            initializeMethod.setAccessible(true);

            // Act: initialize the controller.
            initializeMethod.invoke(vaultController);

        } catch (ReflectiveOperationException exception) {

            throw new IllegalStateException(
                    "Failed to initialize the vault controller.",
                    exception
            );
        }
    }

    /**
     * Executes an action on the JavaFX application thread.
     *
     * <p>FutureTask allows exceptions raised by the action to be
     * propagated back to the test thread instead of being silently
     * printed by the JavaFX application thread.</p>
     *
     * @param action operation to execute
     * @throws Exception if execution fails or times out
     */
    private void runOnFxThread(Runnable action) throws Exception {

        // Arrange: wrap the action in a FutureTask.
        FutureTask<Void> futureTask = new FutureTask<>(action, null);

        // Act: schedule the action on the JavaFX application thread.
        Platform.runLater(futureTask);

        // Assert: wait for completion and propagate any exception.
        futureTask.get(10, TimeUnit.SECONDS);
    }
}
