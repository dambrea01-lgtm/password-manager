
package com.passwordmanager.presentation.javafx.controller;

import com.passwordmanager.application.port.MasterKeyDerivation;
import com.passwordmanager.application.service.VaultSession;

import javafx.application.Platform;
import javafx.scene.control.Label;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the VaultController class.
 *
 * <p>This test class verifies screen initialization, vault session
 * injection and the presentation of locked and unlocked states.</p>
 *
 * <p>Each test follows the Arrange, Act and Assert (AAA) pattern.
 * JavaFX components are initialized using the JavaFX application thread.</p>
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
     * Verifies that initialization sets the expected title
     * and displays the locked status.
     *
     * @throws Exception if reflection cannot access controller members
     */
    @Test
    void initializeShouldSetTitleAndLockedStatus() throws Exception {

        // Arrange: create labels simulating FXML-injected components.
        Label titleLabel = new Label();
        Label statusLabel = new Label();

        injectField("titleLabel", titleLabel);
        injectField("statusLabel", statusLabel);

        // Act: invoke the private JavaFX initialization method.
        Method initializeMethod =
                VaultController.class.getDeclaredMethod("initialize");

        initializeMethod.setAccessible(true);
        initializeMethod.invoke(vaultController);

        // Assert: verify the initial screen texts.
        assertEquals(
                "My Password Space",
                titleLabel.getText(),
                "The title should identify the password space."
        );

        assertEquals(
                "Your password space is locked.",
                statusLabel.getText(),
                "The initial status should indicate that the vault is locked."
        );
    }

    /**
     * Verifies that injecting a locked session displays
     * the appropriate locked status.
     *
     * @throws Exception if reflection cannot access controller fields
     */
    @Test
    void setVaultSessionShouldDisplayLockedStatus() throws Exception {

        // Arrange: create and inject the status label.
        Label statusLabel = new Label();
        injectField("statusLabel", statusLabel);

        // Arrange: create a new session, which starts locked.
        VaultSession vaultSession = createVaultSession();

        // Act: inject the locked session.
        vaultController.setVaultSession(vaultSession);

        // Assert: verify that the locked status is displayed.
        assertEquals(
                "Your password space is locked.",
                statusLabel.getText(),
                "The screen should display the locked status."
        );
    }

    /**
     * Verifies that injecting an unlocked session displays
     * the appropriate unlocked status.
     *
     * @throws Exception if reflection cannot access controller fields
     */
    @Test
    void setVaultSessionShouldDisplayUnlockedStatus() throws Exception {

        // Arrange: create and inject the status label.
        Label statusLabel = new Label();
        injectField("statusLabel", statusLabel);

        // Arrange: create and unlock a vault session.
        VaultSession vaultSession = createVaultSession();

        char[] masterPassword = "TestPassword123!".toCharArray();
        byte[] salt = new byte[16];

        vaultSession.unlock(masterPassword, salt);

        // Act: inject the unlocked session.
        vaultController.setVaultSession(vaultSession);

        // Assert: verify that the unlocked status is displayed.
        assertEquals(
                "Your password space is unlocked.",
                statusLabel.getText(),
                "The screen should display the unlocked status."
        );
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
     * @throws Exception if the field cannot be accessed or assigned
     */
    private void injectField(String fieldName, Object value)
            throws Exception {

        // Arrange: retrieve the requested private field.
        Field field =
                VaultController.class.getDeclaredField(fieldName);

        // Allow the test to access the private field.
        field.setAccessible(true);

        // Inject the supplied component into the controller.
        field.set(vaultController, value);
    }
}
