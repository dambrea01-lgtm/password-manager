
package com.passwordmanager.presentation.javafx.controller;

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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;

// Import JUnit 5.
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Import Java utilities.
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

// Import assertions.
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for CreateVaultController.
 *
 * <p>These tests verify password validation, vault creation,
 * error handling and JavaFX interface updates.</p>
 *
 * <p>Fake implementations are used instead of Mockito.</p>
 */
class CreateVaultControllerTest {

    private CreateVaultController controller;

    private PasswordField masterPasswordField;
    private PasswordField confirmPasswordField;
    private Label statusLabel;
    private Button createButton;
    private Button cancelButton;

    /**
     * Initializes the JavaFX toolkit before executing the tests.
     */
    @BeforeAll
    static void initializeJavaFXToolkit() throws InterruptedException {

        CountDownLatch latch = new CountDownLatch(1);

        Platform.startup(latch::countDown);

        assertTrue(
                latch.await(10, TimeUnit.SECONDS),
                "JavaFX toolkit failed to initialize."
        );
    }

    /**
     * Creates a new controller and its JavaFX components before each test.
     */
    @BeforeEach
    void setUp() throws Exception {

        runOnJavaFXThread(() -> {

            controller = new CreateVaultController();

            masterPasswordField = new PasswordField();
            confirmPasswordField = new PasswordField();
            statusLabel = new Label();
            createButton = new Button();
            cancelButton = new Button();

            injectField("masterPasswordField", masterPasswordField);
            injectField("confirmPasswordField", confirmPasswordField);
            injectField("statusLabel", statusLabel);
            injectField("createButton", createButton);
            injectField("cancelButton", cancelButton);
        });
    }

    @Test
    void setVaultServiceShouldThrowExceptionWhenServiceIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.setVaultService(null)
        );
    }

    @Test
    void getVaultServiceShouldThrowExceptionWhenServiceIsNotInitialized() {

        assertThrows(
                IllegalStateException.class,
                () -> controller.getVaultService()
        );
    }

    @Test
    void handleCreateVaultShouldDisplayErrorWhenServiceIsNotInitialized()
            throws Exception {

        runOnJavaFXThread(() -> {

            invokeHandleCreateVault();

            assertEquals(
                    "Application service is not initialized.",
                    statusLabel.getText()
            );
        });
    }

    @Test
    void handleCreateVaultShouldRejectEmptyPasswordFields()
            throws Exception {

        runOnJavaFXThread(() -> {

            masterPasswordField.clear();
            confirmPasswordField.clear();

            controller.setVaultService(
                    createVaultService(false, false, false, false)
            );

            invokeHandleCreateVault();

            assertEquals(
                    "Please complete both password fields.",
                    statusLabel.getText()
            );
        });
    }

    @Test
    void handleCreateVaultShouldRejectDifferentPasswords()
            throws Exception {

        runOnJavaFXThread(() -> {

            masterPasswordField.setText("TestPassword123!");
            confirmPasswordField.setText("DifferentPassword123!");

            controller.setVaultService(
                    createVaultService(false, false, false, false)
            );

            invokeHandleCreateVault();

            assertEquals(
                    "The passwords do not match.",
                    statusLabel.getText()
            );
        });
    }

    @Test
    void handleCreateVaultShouldCreateVaultWhenPasswordsAreValid()
            throws Exception {

        runOnJavaFXThread(() -> {

            masterPasswordField.setText("TestPassword123!");
            confirmPasswordField.setText("TestPassword123!");

            controller.setVaultService(
                    createVaultService(false, false, false, false)
            );

            invokeHandleCreateVault();

            assertEquals(
                    "Vault created successfully.",
                    statusLabel.getText()
            );

            assertTrue(createButton.isDisabled());

            assertEquals("", masterPasswordField.getText());
            assertEquals("", confirmPasswordField.getText());
        });
    }

    @Test
    void handleCreateVaultShouldDisplayValidationError()
            throws Exception {

        runOnJavaFXThread(() -> {

            masterPasswordField.setText("WeakPassword");
            confirmPasswordField.setText("WeakPassword");

            controller.setVaultService(
                    createVaultService(false, false, false, true)
            );

            invokeHandleCreateVault();

            assertEquals(
                    "Password does not meet security requirements.",
                    statusLabel.getText()
            );

            assertEquals("", masterPasswordField.getText());
            assertEquals("", confirmPasswordField.getText());
        });
    }

    @Test
    void handleCreateVaultShouldDisplayExistingVaultError()
            throws Exception {

        runOnJavaFXThread(() -> {

            masterPasswordField.setText("TestPassword123!");
            confirmPasswordField.setText("TestPassword123!");

            controller.setVaultService(
                    createVaultService(true, false, false, false)
            );

            invokeHandleCreateVault();

            assertEquals(
                    "A vault already exists.",
                    statusLabel.getText()
            );
        });
    }

    @Test
    void handleCreateVaultShouldDisplayPersistenceError()
            throws Exception {

        runOnJavaFXThread(() -> {

            masterPasswordField.setText("TestPassword123!");
            confirmPasswordField.setText("TestPassword123!");

            controller.setVaultService(
                    createVaultService(false, false, true, false)
            );

            invokeHandleCreateVault();

            assertEquals(
                    "Unable to create the vault. Please try again.",
                    statusLabel.getText()
            );
        });
    }

    /**
     * Creates a VaultService using fake implementations of its dependencies.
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

        VaultStorage vaultStorage = new VaultStorage() {

            @Override
            public boolean exists() {
                return vaultExists;
            }

            @Override
            public void createEmptyVault(byte[] salt) {
                // No physical files are created during unit tests.
            }

            @Override
            public void delete() {
                // No physical files need to be deleted during unit tests.
            }
        };

        SaltGenerator saltGenerator = () -> new byte[16];

        VaultMetadataStorage metadataStorage = new VaultMetadataStorage() {

            @Override
            public boolean exists() {
                return metadataExists;
            }

            @Override
            public void save(VaultMetadata metadata) throws IOException {

                if (failMetadataSave) {
                    throw new IOException("Simulated persistence failure.");
                }
            }

            @Override
            public VaultMetadata load() {
                return null;
            }

            @Override
            public void delete() {
                // No physical metadata files are created during unit tests.
            }
        };

        PasswordVerifierGenerator verifierGenerator =
                (password, salt) -> new byte[32];

        MasterPasswordValidation passwordValidation = password -> {

            if (rejectPassword) {
                throw new IllegalArgumentException(
                        "Password does not meet security requirements."
                );
            }
        };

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
     * Invokes the private vault creation handler.
     */
    private void invokeHandleCreateVault() {

        try {
            Method method = CreateVaultController.class
                    .getDeclaredMethod("handleCreateVault");

            method.setAccessible(true);
            method.invoke(controller);

        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(
                    "Unable to invoke vault creation handler.",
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
            Field field = CreateVaultController.class
                    .getDeclaredField(fieldName);

            field.setAccessible(true);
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
     */
    private void runOnJavaFXThread(Runnable operation) throws Exception {

        if (Platform.isFxApplicationThread()) {
            operation.run();
            return;
        }

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();

        Platform.runLater(() -> {

            try {
                operation.run();

            } catch (Throwable exception) {
                error.set(exception);

            } finally {
                latch.countDown();
            }
        });

        assertTrue(
                latch.await(10, TimeUnit.SECONDS),
                "JavaFX operation timed out."
        );

        if (error.get() != null) {
            throw new AssertionError(
                    "JavaFX operation failed.",
                    error.get()
            );
        }
    }
}
