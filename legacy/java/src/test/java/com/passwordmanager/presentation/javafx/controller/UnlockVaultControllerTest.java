
package com.passwordmanager.presentation.javafx.controller;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link UnlockVaultController}.
 *
 * <p>This test class verifies the controller's initialization,
 * dependency validation, password visibility management,
 * input validation and navigation behaviour.</p>
 *
 * <p>Since the controller normally receives its JavaFX components
 * through FXML, reflection is used to inject the required controls
 * during test setup.</p>
 *
 * <p>All JavaFX operations are executed on the JavaFX Application
 * Thread to ensure that the controls are accessed safely.</p>
 */
class UnlockVaultControllerTest {

    /**
     * Initializes the JavaFX toolkit before executing the test suite.
     *
     * <p>The JavaFX toolkit must be initialized before creating or
     * interacting with JavaFX controls.</p>
     *
     * <p>A {@link CountDownLatch} is used to wait until JavaFX
     * initialization has completed.</p>
     *
     * @throws InterruptedException if the initialization wait is interrupted
     */
    @BeforeAll
    static void initializeJavaFx() throws InterruptedException {

        // Arrange: create a synchronization mechanism for JavaFX startup.
        CountDownLatch latch = new CountDownLatch(1);

        try {

            // Act: initialize the JavaFX toolkit.
            Platform.startup(latch::countDown);

        } catch (IllegalStateException exception) {

            // JavaFX has already been initialized by another test class.
            latch.countDown();
        }

        // Assert: ensure that JavaFX initialization has completed.
        assertTrue(
                latch.await(5, TimeUnit.SECONDS),
                "JavaFX toolkit failed to initialize."
        );

        // Prevent JavaFX from shutting down automatically after tests.
        Platform.setImplicitExit(false);
    }

    /**
     * Executes an action on the JavaFX Application Thread.
     *
     * <p>JavaFX controls must be created and accessed on the JavaFX
     * Application Thread. This helper allows test methods to execute
     * their operations safely regardless of the thread running JUnit.</p>
     *
     * @param action operation to execute on the JavaFX thread
     */
    private void runOnFxThread(Runnable action) {

        // If the current thread is already the JavaFX thread,
        // execute the action directly.
        if (Platform.isFxApplicationThread()) {
            action.run();
            return;
        }

        // Arrange: create a latch to wait for the JavaFX operation.
        CountDownLatch latch = new CountDownLatch(1);

        try {

            // Act: schedule the action on the JavaFX Application Thread.
            Platform.runLater(() -> {

                try {
                    action.run();

                } finally {

                    // Always release the waiting test thread.
                    latch.countDown();
                }
            });

            // Wait until the scheduled operation has finished.
            assertTrue(
                    latch.await(5, TimeUnit.SECONDS),
                    "JavaFX action did not finish in time."
            );

        } catch (InterruptedException exception) {

            // Restore the interrupted status of the current thread.
            Thread.currentThread().interrupt();

            fail("JavaFX test execution was interrupted.", exception);
        }
    }

    /**
     * Creates a new controller and injects its JavaFX components.
     *
     * <p>In the application, these components are automatically
     * initialized by the FXMLLoader. In unit tests, they must be
     * created and assigned manually.</p>
     *
     * <p>The controller's initialization method is invoked after
     * injecting the components to reproduce the normal FXML lifecycle.</p>
     *
     * @return a controller with all required JavaFX components initialized
     */
    private UnlockVaultController createController() {

        // Arrange: create a new controller instance.
        UnlockVaultController controller = new UnlockVaultController();

        // Inject the JavaFX components normally supplied by FXML.
        injectField(controller, "titleLabel", new Label());
        injectField(controller, "descriptionLabel", new Label());
        injectField(controller, "masterPasswordField", new PasswordField());
        injectField(controller, "masterPasswordVisibleField", new TextField());
        injectField(controller, "statusLabel", new Label());
        injectField(controller, "unlockButton", new Button());
        injectField(controller, "cancelButton", new Button());
        injectField(controller, "toggleMasterPasswordButton", new Button());
        injectField(controller, "masterPasswordTooltip", new Tooltip());

        // Initialize the controller after all components are available.
        invokeMethod(controller, "initialize");

        return controller;
    }

    /**
     * Injects a value into a private field using reflection.
     *
     * <p>This helper is required because the controller's JavaFX fields
     * are private and are normally populated by the FXMLLoader.</p>
     *
     * @param target object containing the field
     * @param fieldName name of the field to inject
     * @param value value assigned to the field
     * @throws RuntimeException if the field cannot be accessed or assigned
     */
    private void injectField(
            Object target,
            String fieldName,
            Object value
    ) {

        try {

            // Locate the private field using its name.
            Field field = target.getClass().getDeclaredField(fieldName);

            // Allow access to the private field during testing.
            field.setAccessible(true);

            // Assign the supplied value to the field.
            field.set(target, value);

        } catch (ReflectiveOperationException exception) {

            throw new RuntimeException(
                    "Failed to inject field: " + fieldName,
                    exception
            );
        }
    }

    /**
     * Retrieves the value of a private controller field.
     *
     * <p>This helper allows tests to inspect JavaFX controls and
     * controller state without changing the production class visibility.</p>
     *
     * @param target object containing the field
     * @param fieldName name of the field to retrieve
     * @return current value of the requested field
     * @throws RuntimeException if the field cannot be accessed
     */
    private Object getField(Object target, String fieldName) {

        try {

            // Locate the requested private field.
            Field field = target.getClass().getDeclaredField(fieldName);

            // Allow the test to inspect its value.
            field.setAccessible(true);

            return field.get(target);

        } catch (ReflectiveOperationException exception) {

            throw new RuntimeException(
                    "Failed to retrieve field: " + fieldName,
                    exception
            );
        }
    }

    /**
     * Invokes a private controller method using reflection.
     *
     * <p>This helper is used to execute methods normally triggered
     * by JavaFX FXML event handlers, such as password visibility
     * changes and navigation actions.</p>
     *
     * @param target object containing the method
     * @param methodName name of the method to invoke
     * @throws RuntimeException if the method cannot be accessed or invoked
     */
    private void invokeMethod(Object target, String methodName) {

        try {

            // Locate the requested private method.
            Method method = target.getClass().getDeclaredMethod(methodName);

            // Allow access to the private method during testing.
            method.setAccessible(true);

            // Execute the method.
            method.invoke(target);

        } catch (ReflectiveOperationException exception) {

            throw new RuntimeException(
                    "Failed to invoke method: " + methodName,
                    exception
            );
        }
    }

    /**
     * Verifies that controller initialization sets the default
     * password visibility icon.
     */
    @Test
    void initializeShouldSetPasswordVisibilityIcon() {

        runOnFxThread(() -> {

            // Arrange: create a controller with initialized components.
            UnlockVaultController controller = createController();

            Button toggleButton = (Button) getField(
                    controller,
                    "toggleMasterPasswordButton"
            );

            // Act: retrieve the initial visibility icon.
            String actualText = toggleButton.getText();

            // Assert: the default state must represent a hidden password.
            assertEquals("◎", actualText);
        });
    }

    /**
     * Verifies that the controller rejects a null vault service.
     */
    @Test
    void setVaultServiceShouldRejectNull() {

        runOnFxThread(() -> {

            // Arrange: create a controller without an application service.
            UnlockVaultController controller = createController();

            // Act & Assert: assigning null must throw an exception.
            assertThrows(
                    IllegalArgumentException.class,
                    () -> controller.setVaultService(null)
            );
        });
    }

    /**
     * Verifies that the controller rejects a null message provider.
     */
    @Test
    void setMessageProviderShouldRejectNull() {

        runOnFxThread(() -> {

            // Arrange: create a controller.
            UnlockVaultController controller = createController();

            // Act & Assert: the provider is a required dependency.
            assertThrows(
                    NullPointerException.class,
                    () -> controller.setMessageProvider(null)
            );
        });
    }

    /**
     * Verifies that the controller rejects a null language manager.
     */
    @Test
    void setLanguageManagerShouldRejectNull() {

        runOnFxThread(() -> {

            // Arrange: create a controller.
            UnlockVaultController controller = createController();

            // Act & Assert: the language manager cannot be null.
            assertThrows(
                    NullPointerException.class,
                    () -> controller.setLanguageManager(null)
            );
        });
    }

    /**
     * Verifies that the cancel navigation callback cannot be null.
     */
    @Test
    void setCancelNavigationShouldRejectNull() {

        runOnFxThread(() -> {

            // Arrange: create a controller.
            UnlockVaultController controller = createController();

            // Act & Assert: a null callback must be rejected.
            assertThrows(
                    IllegalArgumentException.class,
                    () -> controller.setCancelNavigation(null)
            );
        });
    }

    /**
     * Verifies that the vault navigation callback cannot be null.
     */
    @Test
    void setVaultNavigationShouldRejectNull() {

        runOnFxThread(() -> {

            // Arrange: create a controller.
            UnlockVaultController controller = createController();

            // Act & Assert: a null callback must be rejected.
            assertThrows(
                    IllegalArgumentException.class,
                    () -> controller.setVaultNavigation(null)
            );
        });
    }

    /**
     * Verifies that retrieving the vault service before configuration
     * results in an IllegalStateException.
     */
    @Test
    void getVaultServiceShouldThrowWhenServiceIsNotInitialized() {

        runOnFxThread(() -> {

            // Arrange: create a controller without configuring its service.
            UnlockVaultController controller = createController();

            // Act & Assert: accessing the missing service must fail.
            assertThrows(
                    IllegalStateException.class,
                    controller::getVaultService
            );
        });
    }

    /**
     * Verifies that toggling password visibility displays the password.
     *
     * <p>The password must be copied from the masked field into the
     * visible text field without changing its value.</p>
     */
    @Test
    void toggleMasterPasswordVisibilityShouldShowPassword() {

        runOnFxThread(() -> {

            // Arrange: create a controller and retrieve its controls.
            UnlockVaultController controller = createController();

            PasswordField passwordField = (PasswordField) getField(
                    controller,
                    "masterPasswordField"
            );

            TextField visibleField = (TextField) getField(
                    controller,
                    "masterPasswordVisibleField"
            );

            Button toggleButton = (Button) getField(
                    controller,
                    "toggleMasterPasswordButton"
            );

            // Enter a fictitious password for testing.
            passwordField.setText("TestPassword123!");

            // Act: switch from the masked field to the visible field.
            invokeMethod(
                    controller,
                    "handleToggleMasterPasswordVisibility"
            );

            // Assert: verify the password was transferred correctly.
            assertEquals("TestPassword123!", visibleField.getText());

            // Verify that the masked field is no longer displayed.
            assertFalse(passwordField.isVisible());
            assertFalse(passwordField.isManaged());

            // Verify that the visible field is displayed.
            assertTrue(visibleField.isVisible());
            assertTrue(visibleField.isManaged());

            // Verify that the icon represents the visible state.
            assertEquals("◉", toggleButton.getText());
        });
    }

    /**
     * Verifies that toggling password visibility hides the password again.
     *
     * <p>The password must be transferred back to the masked field
     * without losing its value.</p>
     */
    @Test
    void toggleMasterPasswordVisibilityShouldHidePassword() {

        runOnFxThread(() -> {

            // Arrange: create a controller and retrieve its controls.
            UnlockVaultController controller = createController();

            PasswordField passwordField = (PasswordField) getField(
                    controller,
                    "masterPasswordField"
            );

            TextField visibleField = (TextField) getField(
                    controller,
                    "masterPasswordVisibleField"
            );

            Button toggleButton = (Button) getField(
                    controller,
                    "toggleMasterPasswordButton"
            );

            // Enter a fictitious password in the visible field.
            visibleField.setText("TestPassword123!");

            // First toggle: activate password visibility.
            invokeMethod(
                    controller,
                    "handleToggleMasterPasswordVisibility"
            );

            // Act: toggle visibility again to hide the password.
            invokeMethod(
                    controller,
                    "handleToggleMasterPasswordVisibility"
            );

            // Assert: verify the password was transferred back.
            assertEquals("TestPassword123!", passwordField.getText());

            // Verify that the masked field is displayed.
            assertTrue(passwordField.isVisible());
            assertTrue(passwordField.isManaged());

            // Verify that the visible field is hidden.
            assertFalse(visibleField.isVisible());
            assertFalse(visibleField.isManaged());

            // Verify that the icon represents the hidden state.
            assertEquals("◎", toggleButton.getText());
        });
    }

    /**
     * Verifies that the unlock action displays an error when
     * the vault service has not been configured.
     */
    @Test
    void handleUnlockVaultShouldShowServiceErrorWhenServiceIsMissing() {

        runOnFxThread(() -> {

            // Arrange: create a controller without a vault service.
            UnlockVaultController controller = createController();

            Label statusLabel = (Label) getField(
                    controller,
                    "statusLabel"
            );

            // Act: attempt to unlock the password space.
            invokeMethod(controller, "handleUnlockVault");

            // Assert: verify that the missing service is reported.
            assertEquals(
                    "Application service is not initialized.",
                    statusLabel.getText()
            );
        });
    }

    /**
     * Verifies that the unlock action rejects an empty password.
     *
     * <p>The application service must not be required for this
     * validation because the controller checks the input first.</p>
     */
    @Test
    void handleUnlockVaultShouldRejectEmptyPassword() {

        runOnFxThread(() -> {

            // Arrange: create a controller with an empty password field.
            UnlockVaultController controller = createController();

            Label statusLabel = (Label) getField(
                    controller,
                    "statusLabel"
            );

            PasswordField passwordField = (PasswordField) getField(
                    controller,
                    "masterPasswordField"
            );

            // Act: attempt to unlock without entering a password.
            invokeMethod(controller, "handleUnlockVault");

            // Assert: verify that the empty-password message is displayed.
            assertEquals(
                    "Please enter your master password.",
                    statusLabel.getText()
            );

            // Verify that the input remains empty.
            assertEquals("", passwordField.getText());
        });
    }

    /**
     * Verifies that cancelling the unlock screen clears the password
     * and executes the configured navigation callback.
     */
    @Test
    void handleCancelShouldClearPasswordAndNavigateBack() {

        runOnFxThread(() -> {

            // Arrange: create a controller and retrieve its input fields.
            UnlockVaultController controller = createController();

            PasswordField passwordField = (PasswordField) getField(
                    controller,
                    "masterPasswordField"
            );

            TextField visibleField = (TextField) getField(
                    controller,
                    "masterPasswordVisibleField"
            );

            // Track whether the navigation callback has been executed.
            AtomicBoolean navigationExecuted = new AtomicBoolean(false);

            // Configure the callback to update the tracking variable.
            controller.setCancelNavigation(
                    () -> navigationExecuted.set(true)
            );

            // Enter fictitious data to verify that it is cleared.
            passwordField.setText("TestPassword123!");

            // Act: execute the cancellation action.
            invokeMethod(controller, "handleCancel");

            // Assert: both password fields must be cleared.
            assertEquals("", passwordField.getText());
            assertEquals("", visibleField.getText());

            // Verify that navigation back to the main screen was requested.
            assertTrue(navigationExecuted.get());
        });
    }
}
