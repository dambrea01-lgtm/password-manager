
package com.passwordmanager.presentation.javafx.controller;

// Import application ports.
import com.passwordmanager.application.port.MasterPasswordValidation;
import com.passwordmanager.application.port.MasterKeyDerivation;
import com.passwordmanager.application.port.PasswordVerification;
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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

// Import JUnit 5.
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Import Java utilities.
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

// Import assertions.
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link CreateVaultController}.
 *
 * <p>These tests verify password validation, vault creation,
 * error handling, password visibility and JavaFX interface updates.</p>
 *
 * <p>Fake implementations are used instead of Mockito to keep
 * the tests independent of additional mocking libraries.</p>
 */
class CreateVaultControllerTest {

    private CreateVaultController controller;

    private PasswordField masterPasswordField;
    private PasswordField confirmPasswordField;

    private TextField masterPasswordVisibleField;
    private TextField confirmPasswordVisibleField;

    private Button toggleMasterPasswordButton;
    private Button toggleConfirmPasswordButton;

    private Label statusLabel;

    private Label lengthRequirementLabel;
    private Label uppercaseRequirementLabel;
    private Label lowercaseRequirementLabel;
    private Label digitRequirementLabel;
    private Label symbolRequirementLabel;
    private Label whitespaceRequirementLabel;

    private Button createButton;
    private Button cancelButton;

    /**
     * Initializes the JavaFX toolkit before executing the tests.
     *
     * @throws InterruptedException if toolkit initialization is interrupted
     */
    @BeforeAll
    static void initializeJavaFXToolkit() throws InterruptedException {

        CountDownLatch latch = new CountDownLatch(1);

        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException exception) {

            // The JavaFX toolkit is already initialized.
            latch.countDown();
        }

        assertTrue(
                latch.await(10, TimeUnit.SECONDS),
                "JavaFX toolkit failed to initialize."
        );
    }

    /**
     * Creates a new controller and its JavaFX components before each test.
     *
     * <p>All JavaFX components are injected before the controller is
     * initialized, reproducing the initialization sequence performed
     * when JavaFX loads the FXML file.</p>
     *
     * @throws Exception if JavaFX component initialization fails
     */
    @BeforeEach
    void setUp() throws Exception {

        runOnJavaFXThread(() -> {

            // Create a fresh controller for the current test.
            controller = new CreateVaultController();

            // Create the masked and visible master password controls.
            masterPasswordField = new PasswordField();
            masterPasswordVisibleField = new TextField();

            // Create the masked and visible confirmation controls.
            confirmPasswordField = new PasswordField();
            confirmPasswordVisibleField = new TextField();

            // Configure visible fields as initially hidden.
            masterPasswordVisibleField.setVisible(false);
            masterPasswordVisibleField.setManaged(false);

            confirmPasswordVisibleField.setVisible(false);
            confirmPasswordVisibleField.setManaged(false);

            // Create password visibility buttons.
            toggleMasterPasswordButton = new Button();
            toggleConfirmPasswordButton = new Button();

            // Create status and action controls.
            statusLabel = new Label();
            createButton = new Button();
            cancelButton = new Button();

            // Create password requirement indicator labels.
            lengthRequirementLabel = new Label();
            uppercaseRequirementLabel = new Label();
            lowercaseRequirementLabel = new Label();
            digitRequirementLabel = new Label();
            symbolRequirementLabel = new Label();
            whitespaceRequirementLabel = new Label();

            // Inject password input controls.
            injectField("masterPasswordField", masterPasswordField);
            injectField("masterPasswordVisibleField", masterPasswordVisibleField);
            injectField("confirmPasswordField", confirmPasswordField);
            injectField("confirmPasswordVisibleField", confirmPasswordVisibleField);

            // Inject password visibility buttons.
            injectField(
                    "toggleMasterPasswordButton",
                    toggleMasterPasswordButton
            );

            injectField(
                    "toggleConfirmPasswordButton",
                    toggleConfirmPasswordButton
            );

            // Inject status and action controls.
            injectField("statusLabel", statusLabel);
            injectField("createButton", createButton);
            injectField("cancelButton", cancelButton);

            // Inject password requirement labels.
            injectField("lengthRequirementLabel", lengthRequirementLabel);
            injectField("uppercaseRequirementLabel", uppercaseRequirementLabel);
            injectField("lowercaseRequirementLabel", lowercaseRequirementLabel);
            injectField("digitRequirementLabel", digitRequirementLabel);
            injectField("symbolRequirementLabel", symbolRequirementLabel);
            injectField("whitespaceRequirementLabel", whitespaceRequirementLabel);

            // Initialize the controller after all FXML components
            // have been injected.
            invokeHandler("initialize");
        });
    }

    /**
     * Verifies that setting a null application service is rejected.
     */
    @Test
    void setVaultServiceShouldThrowExceptionWhenServiceIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.setVaultService(null)
        );
    }

    /**
     * Verifies that the application service cannot be retrieved
     * before it has been initialized.
     */
    @Test
    void getVaultServiceShouldThrowExceptionWhenServiceIsNotInitialized() {

        assertThrows(
                IllegalStateException.class,
                () -> controller.getVaultService()
        );
    }

    /**
     * Verifies that vault creation displays an error when the
     * application service has not been initialized.
     *
     * @throws Exception if the JavaFX operation fails
     */
    @Test
    void handleCreateVaultShouldDisplayErrorWhenServiceIsNotInitialized()
            throws Exception {

        runOnJavaFXThread(() -> {

            // Act
            invokeHandleCreateVault();

            // Assert
            assertEquals(
                    "Application service is not initialized.",
                    statusLabel.getText()
            );
        });
    }

    /**
     * Verifies that vault creation rejects empty password fields.
     *
     * @throws Exception if the JavaFX operation fails
     */
    @Test
    void handleCreateVaultShouldRejectEmptyPasswordFields()
            throws Exception {

        runOnJavaFXThread(() -> {

            // Arrange
            masterPasswordField.clear();
            confirmPasswordField.clear();

            controller.setVaultService(
                    createVaultService(false, false, false, false)
            );

            // Act
            invokeHandleCreateVault();

            // Assert
            assertEquals(
                    "Please complete both password fields.",
                    statusLabel.getText()
            );
        });
    }

    /**
     * Verifies that vault creation rejects different password values.
     *
     * @throws Exception if the JavaFX operation fails
     */
    @Test
    void handleCreateVaultShouldRejectDifferentPasswords()
            throws Exception {

        runOnJavaFXThread(() -> {

            // Arrange
            masterPasswordField.setText("TestPassword123!");
            confirmPasswordField.setText("DifferentPassword123!");

            controller.setVaultService(
                    createVaultService(false, false, false, false)
            );

            // Act
            invokeHandleCreateVault();

            // Assert
            assertEquals(
                    "The passwords do not match.",
                    statusLabel.getText()
            );
        });
    }

    /**
     * Verifies that a vault is created successfully when both
     * password fields contain a valid matching password.
     *
     * @throws Exception if the JavaFX operation fails
     */
    @Test
    void handleCreateVaultShouldCreateVaultWhenPasswordsAreValid()
            throws Exception {

        runOnJavaFXThread(() -> {

            // Arrange
            masterPasswordField.setText("TestPassword123!");
            confirmPasswordField.setText("TestPassword123!");

            controller.setVaultService(
                    createVaultService(false, false, false, false)
            );

            // Act
            invokeHandleCreateVault();

            // Assert
            assertEquals(
                    "Vault created successfully.",
                    statusLabel.getText()
            );

            assertFalse(createButton.isDisabled());

            // Verify that all password controls are cleared.
            assertEquals("", masterPasswordField.getText());
            assertEquals("", confirmPasswordField.getText());
            assertEquals("", masterPasswordVisibleField.getText());
            assertEquals("", confirmPasswordVisibleField.getText());

            // Verify that password visibility returns to its initial state.
            assertTrue(masterPasswordField.isVisible());
            assertTrue(confirmPasswordField.isVisible());

            assertFalse(masterPasswordVisibleField.isVisible());
            assertFalse(confirmPasswordVisibleField.isVisible());
        });
    }

    /**
     * Verifies that a password validation error is displayed when
     * the master password does not meet the security requirements.
     *
     * <p>The entered passwords must remain in their respective fields
     * after validation fails, allowing the user to correct them.</p>
     *
     * @throws Exception if the JavaFX operation fails
     */
    @Test
    void handleCreateVaultShouldDisplayValidationError()
            throws Exception {

        runOnJavaFXThread(() -> {

            // Arrange
            masterPasswordField.setText("WeakPassword");
            confirmPasswordField.setText("WeakPassword");

            controller.setVaultService(
                    createVaultService(false, false, false, true)
            );

            // Act
            invokeHandleCreateVault();

            // Assert
            assertEquals(
                    "Password does not meet security requirements.",
                    statusLabel.getText()
            );

            // Verify that the entered passwords are preserved.
            assertEquals("WeakPassword", masterPasswordField.getText());
            assertEquals("WeakPassword", confirmPasswordField.getText());

            // Verify that the visible fields remain empty.
            assertEquals("", masterPasswordVisibleField.getText());
            assertEquals("", confirmPasswordVisibleField.getText());
        });
    }

    /**
     * Verifies that vault creation displays an error when a vault
     * already exists.
     *
     * @throws Exception if the JavaFX operation fails
     */
    @Test
    void handleCreateVaultShouldDisplayExistingVaultError()
            throws Exception {

        runOnJavaFXThread(() -> {

            // Arrange
            masterPasswordField.setText("TestPassword123!");
            confirmPasswordField.setText("TestPassword123!");

            controller.setVaultService(
                    createVaultService(true, false, false, false)
            );

            // Act
            invokeHandleCreateVault();

            // Assert
            assertEquals(
                    "A vault already exists.",
                    statusLabel.getText()
            );
        });
    }

    /**
     * Verifies that a persistence error is displayed when metadata
     * cannot be saved.
     *
     * @throws Exception if the JavaFX operation fails
     */
    @Test
    void handleCreateVaultShouldDisplayPersistenceError()
            throws Exception {

        runOnJavaFXThread(() -> {

            // Arrange
            masterPasswordField.setText("TestPassword123!");
            confirmPasswordField.setText("TestPassword123!");

            controller.setVaultService(
                    createVaultService(false, false, true, false)
            );

            // Act
            invokeHandleCreateVault();

            // Assert
            assertEquals(
                    "Unable to create the vault. Please try again.",
                    statusLabel.getText()
            );
        });
    }

    /**
     * Verifies that fulfilled password requirements are green and
     * unmet requirements remain grey before the first creation attempt.
     *
     * @throws Exception if the JavaFX operation fails
     */
    @Test
    void updatePasswordRequirementsShouldDisplayInitialIndicatorStates()
            throws Exception {

        runOnJavaFXThread(() -> {

            // Arrange
            masterPasswordField.setText("weakpassword123!");

            controller.setVaultService(
                    createVaultService(false, false, false, false)
            );

            // Assert: Fulfilled requirements must be green.
            assertTrue(lengthRequirementLabel.getText().startsWith("✓ "));
            assertTrue(lowercaseRequirementLabel.getText().startsWith("✓ "));
            assertTrue(digitRequirementLabel.getText().startsWith("✓ "));
            assertTrue(symbolRequirementLabel.getText().startsWith("✓ "));
            assertTrue(whitespaceRequirementLabel.getText().startsWith("✓ "));

            // Assert: The unmet uppercase requirement must remain neutral.
            assertTrue(uppercaseRequirementLabel.getText().startsWith("○ "));
            assertTrue(uppercaseRequirementLabel.getStyle().contains("grey"));
        });
    }

    /**
     * Verifies that unmet password requirements become red after the
     * first attempt to create a vault.
     *
     * @throws Exception if the JavaFX operation fails
     */
    @Test
    void handleCreateVaultShouldDisplayUnmetRequirementsInRed()
            throws Exception {

        runOnJavaFXThread(() -> {

            // Arrange
            masterPasswordField.setText("weakpassword123!");

            controller.setVaultService(
                    createVaultService(false, false, false, false)
            );

            // Act: The empty confirmation prevents creation,
            // but the first attempt activates validation feedback.
            invokeHandleCreateVault();

            // Assert: Fulfilled requirements remain green.
            assertTrue(lengthRequirementLabel.getText().startsWith("✓ "));
            assertTrue(lowercaseRequirementLabel.getText().startsWith("✓ "));
            assertTrue(digitRequirementLabel.getText().startsWith("✓ "));
            assertTrue(symbolRequirementLabel.getText().startsWith("✓ "));
            assertTrue(whitespaceRequirementLabel.getText().startsWith("✓ "));

            // Assert: The unmet uppercase requirement becomes red.
            assertTrue(uppercaseRequirementLabel.getText().startsWith("✗ "));
            assertTrue(uppercaseRequirementLabel.getStyle().contains("red"));
        });
    }

    /**
     * Verifies that password requirement indicators update immediately
     * when the master password changes after the first creation attempt.
     *
     * @throws Exception if the JavaFX operation fails
     */
    @Test
    void updatePasswordRequirementsShouldRefreshIndicatorsAfterFirstAttempt()
            throws Exception {

        runOnJavaFXThread(() -> {

            // Arrange
            masterPasswordField.setText("weakpassword123!");

            controller.setVaultService(
                    createVaultService(false, false, false, false)
            );

            // Activate validation feedback through the first creation attempt.
            invokeHandleCreateVault();

            // Act: Add an uppercase character to satisfy the requirement.
            masterPasswordField.setText("Weakpassword123!");

            // Assert: The uppercase requirement becomes green immediately.
            assertTrue(uppercaseRequirementLabel.getText().startsWith("✓ "));
            assertTrue(uppercaseRequirementLabel.getStyle().contains("green"));

            // Act: Remove the uppercase character again.
            masterPasswordField.setText("weakpassword123!");

            // Assert: The uppercase requirement becomes red immediately.
            assertTrue(uppercaseRequirementLabel.getText().startsWith("✗ "));
            assertTrue(uppercaseRequirementLabel.getStyle().contains("red"));
        });
    }

    /**
     * Creates a VaultService using fake implementations of its dependencies.
     *
     * <p>The fake password validator reproduces the password requirements
     * used by the application, allowing the controller indicators to be
     * tested independently.</p>
     *
     * @param vaultExists indicates whether a vault already exists
     * @param metadataExists indicates whether metadata already exists
     * @param failMetadataSave indicates whether metadata persistence should fail
     * @param rejectPassword indicates whether password validation should fail
     * @return configured VaultService
     */
    private VaultService createVaultService(
            boolean vaultExists,
            boolean metadataExists,
            boolean failMetadataSave,
            boolean rejectPassword
    ) {

        // Maintain the simulated vault existence state during the test.
        boolean[] vaultExistsState = {vaultExists};

        // Create a fake vault storage without physical file operations.
        VaultStorage vaultStorage = new VaultStorage() {

            @Override
            public boolean exists() {
                return vaultExistsState[0];
            }

            @Override
            public void createEmptyVault(byte[] salt) {
                // Simulate successful vault creation.
                vaultExistsState[0] = true;
            }

            @Override
            public void delete() {
                // Simulate vault deletion.
                vaultExistsState[0] = false;
            }
        };

        // Return a deterministic salt for predictable test execution.
        SaltGenerator saltGenerator = () -> new byte[16];

        // Maintain the simulated metadata existence state during the test.
        boolean[] metadataExistsState = {metadataExists};

        // Store the metadata object so it can be retrieved during vault unlocking.
        VaultMetadata[] storedMetadata = {null};

        // Create a fake metadata storage.
        VaultMetadataStorage metadataStorage = new VaultMetadataStorage() {

            @Override
            public boolean exists() {
                return metadataExistsState[0];
            }

            @Override
            public void save(VaultMetadata metadata) throws IOException {

                if (failMetadataSave) {
                    throw new IOException("Simulated persistence failure.");
                }

                // Preserve the metadata generated during vault creation.
                storedMetadata[0] = metadata;

                // Simulate successful metadata persistence.
                metadataExistsState[0] = true;
            }

            @Override
            public VaultMetadata load() {
                // Return the metadata previously stored by save().
                return storedMetadata[0];
            }

            @Override
            public void delete() {
                // Remove the stored metadata and reset its existence state.
                storedMetadata[0] = null;
                metadataExistsState[0] = false;
            }
        };

        // Generate a deterministic fake password verifier.
        PasswordVerifierGenerator verifierGenerator =
                (password, salt) -> new byte[32];

        // Provide a fake master key derivation implementation.
        MasterKeyDerivation masterKeyDerivation =
                (password, salt) -> new SecretKeySpec(
                        new byte[32],
                        "AES"
                );

        // Provide a fake password verification implementation.
        PasswordVerification passwordVerification =
                (password, salt, expectedVerifier) -> true;

        // Create a fake validator that exposes individual requirement errors.
        MasterPasswordValidation passwordValidation =
                new MasterPasswordValidation() {

                    @Override
                    public void validate(char[] password) {

                        List<String> errors = getValidationErrors(password);

                        if (!errors.isEmpty()) {
                            throw new IllegalArgumentException(
                                    String.join(" ", errors)
                            );
                        }
                    }

                    @Override
                    public List<String> getValidationErrors(char[] password) {

                        if (rejectPassword) {
                            return List.of(
                                    "Password does not meet security requirements."
                            );
                        }

                        String value = new String(password);

                        List<String> errors = new ArrayList<>();

                        if (value.length() < 16) {
                            errors.add(
                                    "Master password must contain at least 16 characters."
                            );
                        }

                        if (value.startsWith(" ") || value.endsWith(" ")) {
                            errors.add(
                                    "Master password must not start or end with whitespace."
                            );
                        }

                        if (!value.matches(".*[A-Z].*")) {
                            errors.add(
                                    "Master password must contain at least one uppercase letter (A-Z)."
                            );
                        }

                        if (!value.matches(".*[a-z].*")) {
                            errors.add(
                                    "Master password must contain at least one lowercase letter (a-z)."
                            );
                        }

                        if (!value.matches(".*[0-9].*")) {
                            errors.add(
                                    "Master password must contain at least one digit (0-9)."
                            );
                        }

                        if (!value.matches(".*[^a-zA-Z0-9\\s].*")) {
                            errors.add(
                                    "Master password must contain at least one symbol (e.g. @, _, !, #, $, %, &, *)."
                            );
                        }

                        return errors;
                    }
                };

        // Inject all fake dependencies into the application service.
        return new VaultService(
                vaultStorage,
                saltGenerator,
                metadataStorage,
                verifierGenerator,
                masterKeyDerivation,
                passwordVerification,
                passwordValidation
        );
    }

    /**
     * Invokes the private vault creation handler.
     */
    private void invokeHandleCreateVault() {

        invokeHandler("handleCreateVault");
    }

    /**
     * Invokes a private controller handler using reflection.
     *
     * <p>This helper allows the tests to execute JavaFX event handler
     * methods directly without requiring graphical user interaction.</p>
     *
     * @param methodName exact name of the private handler method
     * @throws IllegalStateException if the handler cannot be found or invoked
     */
    private void invokeHandler(String methodName) {

        try {

            // Locate the handler method by its name.
            Method method = CreateVaultController.class
                    .getDeclaredMethod(methodName);

            // Allow access to the private method for testing purposes.
            method.setAccessible(true);

            // Execute the handler on the controller instance.
            method.invoke(controller);

        } catch (ReflectiveOperationException exception) {

            // Convert reflection errors into an unchecked exception.
            throw new IllegalStateException(
                    "Unable to invoke controller handler: " + methodName,
                    exception
            );
        }
    }

    /**
     * Injects a JavaFX component into a private controller field.
     *
     * @param fieldName name of the controller field
     * @param value component to inject
     */
    private void injectField(String fieldName, Object value) {

        try {

            // Locate the private field using reflection.
            Field field = CreateVaultController.class
                    .getDeclaredField(fieldName);

            // Allow access to the private field.
            field.setAccessible(true);

            // Inject the JavaFX component into the controller.
            field.set(controller, value);

        } catch (ReflectiveOperationException exception) {

            throw new IllegalStateException(
                    "Unable to inject controller field: " + fieldName,
                    exception
            );
        }
    }

    /**
     * Executes an operation on the JavaFX application thread
     * and waits for its completion.
     *
     * @param operation operation to execute
     * @throws Exception if the operation fails or times out
     */
    private void runOnJavaFXThread(Runnable operation) throws Exception {

        // Execute directly when the current thread is already the JavaFX thread.
        if (Platform.isFxApplicationThread()) {
            operation.run();
            return;
        }

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();

        // Schedule the operation on the JavaFX application thread.
        Platform.runLater(() -> {

            try {

                operation.run();

            } catch (Throwable exception) {

                error.set(exception);

            } finally {

                // Signal that the JavaFX operation has completed.
                latch.countDown();
            }
        });

        // Wait until the scheduled operation has finished.
        assertTrue(
                latch.await(10, TimeUnit.SECONDS),
                "JavaFX operation timed out."
        );

        // Propagate any exception raised by the JavaFX operation.
        if (error.get() != null) {
            throw new AssertionError(
                    "JavaFX operation failed.",
                    error.get()
            );
        }
    }

    /**
     * Verifies that the master password visibility handler displays
     * the password in a regular text field when activated.
     *
     * @throws Exception if the JavaFX operation fails
     */
    @Test
    void handleToggleMasterPasswordVisibilityShouldShowPassword()
            throws Exception {

        runOnJavaFXThread(() -> {

            // Arrange
            masterPasswordField.setText("TestPassword123!");

            // Act
            invokeHandler("handleToggleMasterPasswordVisibility");

            // Assert
            assertFalse(masterPasswordField.isVisible());
            assertTrue(masterPasswordVisibleField.isVisible());

            assertEquals(
                    "TestPassword123!",
                    masterPasswordVisibleField.getText()
            );

            // Verify that the visibility icon reflects the visible state.
            assertEquals("◉", toggleMasterPasswordButton.getText());
        });
    }

    /**
     * Verifies that activating the master password visibility handler
     * a second time restores the masked password field.
     *
     * @throws Exception if the JavaFX operation fails
     */
    @Test
    void handleToggleMasterPasswordVisibilityShouldHidePassword()
            throws Exception {

        runOnJavaFXThread(() -> {

            // Arrange
            masterPasswordField.setText("TestPassword123!");

            // Act
            invokeHandler("handleToggleMasterPasswordVisibility");
            invokeHandler("handleToggleMasterPasswordVisibility");

            // Assert
            assertTrue(masterPasswordField.isVisible());
            assertFalse(masterPasswordVisibleField.isVisible());

            assertEquals(
                    "TestPassword123!",
                    masterPasswordField.getText()
            );

            // Verify that the visibility icon returns to its initial state.
            assertEquals("◎", toggleMasterPasswordButton.getText());
        });
    }

    /**
     * Verifies that the confirmation password visibility handler
     * displays the confirmation password in a regular text field.
     *
     * @throws Exception if the JavaFX operation fails
     */
    @Test
    void handleToggleConfirmPasswordVisibilityShouldShowPassword()
            throws Exception {

        runOnJavaFXThread(() -> {

            // Arrange
            confirmPasswordField.setText("ConfirmPassword123!");

            // Act
            invokeHandler("handleToggleConfirmPasswordVisibility");

            // Assert
            assertFalse(confirmPasswordField.isVisible());
            assertTrue(confirmPasswordVisibleField.isVisible());

            assertEquals(
                    "ConfirmPassword123!",
                    confirmPasswordVisibleField.getText()
            );

            // Verify that the confirmation visibility icon is updated.
            assertEquals("◉", toggleConfirmPasswordButton.getText());
        });
    }

    /**
     * Verifies that the confirmation password visibility toggle
     * operates independently from the master password toggle.
     *
     * @throws Exception if the JavaFX operation fails
     */
    @Test
    void handleToggleConfirmPasswordVisibilityShouldNotAffectMasterPassword()
            throws Exception {

        runOnJavaFXThread(() -> {

            // Arrange
            masterPasswordField.setText("MasterPassword123!");
            confirmPasswordField.setText("ConfirmPassword123!");

            // Act
            invokeHandler("handleToggleConfirmPasswordVisibility");

            // Assert: The master password remains masked and unchanged.
            assertTrue(masterPasswordField.isVisible());
            assertFalse(masterPasswordVisibleField.isVisible());

            assertEquals(
                    "MasterPassword123!",
                    masterPasswordField.getText()
            );

            // Assert: Only the confirmation password becomes visible.
            assertFalse(confirmPasswordField.isVisible());
            assertTrue(confirmPasswordVisibleField.isVisible());

            assertEquals(
                    "ConfirmPassword123!",
                    confirmPasswordVisibleField.getText()
            );

            // Verify that both icons represent their independent states.
            assertEquals("◎", toggleMasterPasswordButton.getText());
            assertEquals("◉", toggleConfirmPasswordButton.getText());
        });
    }
}
