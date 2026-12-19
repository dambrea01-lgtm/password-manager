
package com.passwordmanager.presentation.javafx.controller;

// Import JavaFX components used by the controller.
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;

// Import the application service.
import com.passwordmanager.application.service.VaultService;

// Import utilities for clearing sensitive data.
import java.util.Arrays;
import java.io.UncheckedIOException;

/**
 * Controller responsible for handling the vault creation screen.
 *
 * <p>This controller manages the user interactions required to
 * create a password-protected vault.</p>
 *
 * <p>It delegates password validation and vault creation to
 * VaultService. It does not contain business or persistence logic.</p>
 *
 * <p>The application service is provided externally through
 * dependency injection.</p>
 */
public class CreateVaultController {

    /**
     * Password field used to enter the new master password.
     */
    @FXML
    private PasswordField masterPasswordField;

    /**
     * Password field used to confirm the new master password.
     */
    @FXML
    private PasswordField confirmPasswordField;

    /**
     * Label used to display validation messages and operation results.
     */
    @FXML
    private Label statusLabel;

    /**
     * Button that starts the vault creation process.
     */
    @FXML
    private Button createButton;

    /**
     * Button used to cancel the vault creation process.
     */
    @FXML
    private Button cancelButton;

    /**
     * Stores the action used to return to the main screen.
     */
    private Runnable cancelNavigation;

    /**
     * Application service responsible for vault operations.
     */
    private VaultService vaultService;

    /**
     * Injects the application service into this controller.
     *
     * @param vaultService application service used to manage the vault
     * @throws IllegalArgumentException if the service is null
     */
    public void setVaultService(VaultService vaultService) {
        if (vaultService == null) {
            throw new IllegalArgumentException(
                    "VaultService must not be null."
            );
        }

        this.vaultService = vaultService;
    }

    /**
     * Handles the vault creation request.
     *
     * <p>The method checks that both password fields are completed
     * and that their values match before delegating the operation
     * to VaultService.</p>
     *
     * <p>Temporary password arrays are cleared after the operation,
     * regardless of whether vault creation succeeds or fails.</p>
     */
    @FXML
    private void handleCreateVault() {

        if (vaultService == null) {
            showStatus("Application service is not initialized.");
            return;
        }

        String passwordText = masterPasswordField.getText();
        String confirmationText = confirmPasswordField.getText();

        if (passwordText == null || passwordText.isEmpty()
                || confirmationText == null || confirmationText.isEmpty()) {
            showStatus("Please complete both password fields.");
            return;
        }

        if (!passwordText.equals(confirmationText)) {
            showStatus("The passwords do not match.");
            return;
        }

        char[] masterPassword = masterPasswordField.getText().toCharArray();

        try {
            // Delegate password validation and vault creation
            // to the application service.
            vaultService.createVault(masterPassword);

            showStatus("Vault created successfully.");

            // Prevent accidental repeated creation.
            createButton.setDisable(true);

            // Clear both password fields after successful creation.
            masterPasswordField.clear();
            confirmPasswordField.clear();

        } catch (IllegalArgumentException exception) {

            // Display validation errors produced by the application layer.
            showStatus(exception.getMessage());

        } catch (IllegalStateException exception) {

            // Display errors such as an already existing vault.
            showStatus(exception.getMessage());

        } catch (UncheckedIOException exception) {

            // Display persistence errors without exposing stack traces.
            showStatus("Unable to create the vault. Please try again.");

        } finally {

            // Clear the temporary password array from memory.
            Arrays.fill(masterPassword, '\0');

            // Clear password fields regardless of the operation result.
            masterPasswordField.clear();
            confirmPasswordField.clear();
        }
    }

    /**
     * Updates the status label with the supplied message.
     *
     * @param message message to display
     */
    private void showStatus(String message) {
        statusLabel.setText(message);
    }

    /**
     * Returns the application service currently assigned to the controller.
     *
     * @return configured vault service
     * @throws IllegalStateException if the service has not been initialized
     */
    public VaultService getVaultService() {
        if (vaultService == null) {
            throw new IllegalStateException(
                    "VaultService has not been initialized."
            );
        }

        return vaultService;
    }

    /**
     * Sets the navigation action used to return to the main screen.
     *
     * @param cancelNavigation the action executed when cancellation is requested
     * @throws IllegalArgumentException if the navigation action is null
     */
    public void setCancelNavigation(Runnable cancelNavigation) {
        if (cancelNavigation == null) {
            throw new IllegalArgumentException(
                    "Cancel navigation must not be null."
            );
        }

        this.cancelNavigation = cancelNavigation;
    }

    /**
     * Handles the cancellation of vault creation.
     *
     * <p>Returns the user to the main screen without creating a vault.</p>
     *
     * @throws IllegalStateException if the navigation action has not been configured
     */
    @FXML
    private void handleCancel() {
        if (cancelNavigation == null) {
            throw new IllegalStateException(
                    "Cancel navigation has not been configured."
            );
        }

        cancelNavigation.run();
    }
}
