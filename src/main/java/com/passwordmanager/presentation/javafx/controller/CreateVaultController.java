
package com.passwordmanager.presentation.javafx.controller;

// Import JavaFX components used by the controller.
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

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
 *
 * <p>It also manages the independent visibility of the master
 * password and its confirmation.</p>
 */
public class CreateVaultController {

    /**
     * Password field used to enter the new master password.
     */
    @FXML
    private PasswordField masterPasswordField;

    /**
     * Text field used to display the master password when visible.
     */
    @FXML
    private TextField masterPasswordVisibleField;

    /**
     * Password field used to confirm the new master password.
     */
    @FXML
    private PasswordField confirmPasswordField;

    /**
     * Text field used to display the confirmation password when visible.
     */
    @FXML
    private TextField confirmPasswordVisibleField;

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
     * Button used to toggle master password visibility.
     */
    @FXML
    private Button toggleMasterPasswordButton;

    /**
     * Button used to toggle confirmation password visibility.
     */
    @FXML
    private Button toggleConfirmPasswordButton;

    /**
     * Stores the action used to return to the main screen.
     */
    private Runnable cancelNavigation;

    /**
     * Application service responsible for vault operations.
     */
    private VaultService vaultService;

    /**
     * Indicates whether the master password is currently visible.
     */
    private boolean masterPasswordVisible;

    /**
     * Indicates whether the confirmation password is currently visible.
     */
    private boolean confirmPasswordVisible;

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
     * Toggles the visibility of the master password.
     *
     * <p>The password is copied between the hidden and visible
     * fields without changing its value.</p>
     */
    @FXML
    private void handleToggleMasterPasswordVisibility() {

        if (masterPasswordVisible) {

            // Restore the password to the hidden field.
            masterPasswordField.setText(
                    masterPasswordVisibleField.getText()
            );

            // Show the password field.
            masterPasswordField.setVisible(true);
            masterPasswordField.setManaged(true);

            // Hide the text field.
            masterPasswordVisibleField.setVisible(false);
            masterPasswordVisibleField.setManaged(false);

            // Update the visibility state.
            masterPasswordVisible = false;

            // Restore the initial button symbol.
            toggleMasterPasswordButton.setText("◉");

        } else {

            // Copy the password into the visible text field.
            masterPasswordVisibleField.setText(
                    masterPasswordField.getText()
            );

            // Show the text field.
            masterPasswordVisibleField.setVisible(true);
            masterPasswordVisibleField.setManaged(true);

            // Hide the password field.
            masterPasswordField.setVisible(false);
            masterPasswordField.setManaged(false);

            // Update the visibility state.
            masterPasswordVisible = true;

            // Change the button symbol.
            toggleMasterPasswordButton.setText("◎");
        }
    }

    /**
     * Toggles the visibility of the confirmation password.
     *
     * <p>This operation is independent from the master password
     * visibility state.</p>
     */
    @FXML
    private void handleToggleConfirmPasswordVisibility() {

        if (confirmPasswordVisible) {

            // Restore the confirmation to the hidden field.
            confirmPasswordField.setText(
                    confirmPasswordVisibleField.getText()
            );

            // Show the password field.
            confirmPasswordField.setVisible(true);
            confirmPasswordField.setManaged(true);

            // Hide the text field.
            confirmPasswordVisibleField.setVisible(false);
            confirmPasswordVisibleField.setManaged(false);

            // Update the visibility state.
            confirmPasswordVisible = false;

            // Restore the initial button symbol.
            toggleConfirmPasswordButton.setText("◉");

        } else {

            // Copy the confirmation into the visible text field.
            confirmPasswordVisibleField.setText(
                    confirmPasswordField.getText()
            );

            // Show the text field.
            confirmPasswordVisibleField.setVisible(true);
            confirmPasswordVisibleField.setManaged(true);

            // Hide the password field.
            confirmPasswordField.setVisible(false);
            confirmPasswordField.setManaged(false);

            // Update the visibility state.
            confirmPasswordVisible = true;

            // Change the button symbol.
            toggleConfirmPasswordButton.setText("◎");
        }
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

        // Ensure that the application service has been configured.
        if (vaultService == null) {
            showStatus("Application service is not initialized.");
            return;
        }

        // Retrieve the master password from the active input field.
        String passwordText = masterPasswordVisible
                ? masterPasswordVisibleField.getText()
                : masterPasswordField.getText();

        // Retrieve the confirmation from the active input field.
        String confirmationText = confirmPasswordVisible
                ? confirmPasswordVisibleField.getText()
                : confirmPasswordField.getText();

        // Ensure that both password fields contain a value.
        if (passwordText == null || passwordText.isEmpty()
                || confirmationText == null || confirmationText.isEmpty()) {

            showStatus("Please complete both password fields.");
            return;
        }

        // Ensure that both entered passwords match.
        if (!passwordText.equals(confirmationText)) {
            showStatus("The passwords do not match.");
            return;
        }

        // Convert the master password into a temporary character array.
        char[] masterPassword = passwordText.toCharArray();

        try {

            // Delegate password validation and vault creation
            // to the application service.
            vaultService.createVault(masterPassword);

            // Inform the user that the operation was successful.
            showStatus("Vault created successfully.");

            // Prevent accidental repeated creation.
            createButton.setDisable(true);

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

            // Clear all password fields and restore hidden visibility.
            clearPasswordFields();
        }
    }

    /**
     * Clears all password fields and restores their initial visibility.
     *
     * <p>Both password representations are cleared to prevent
     * sensitive values from remaining in the interface.</p>
     */
    private void clearPasswordFields() {

        // Clear the master password representations.
        masterPasswordField.clear();
        masterPasswordVisibleField.clear();

        // Clear the confirmation password representations.
        confirmPasswordField.clear();
        confirmPasswordVisibleField.clear();

        // Reset the visibility states.
        masterPasswordVisible = false;
        confirmPasswordVisible = false;

        // Restore the hidden master password field.
        masterPasswordField.setVisible(true);
        masterPasswordField.setManaged(true);

        // Hide the visible master password field.
        masterPasswordVisibleField.setVisible(false);
        masterPasswordVisibleField.setManaged(false);

        // Restore the hidden confirmation field.
        confirmPasswordField.setVisible(true);
        confirmPasswordField.setManaged(true);

        // Hide the visible confirmation field.
        confirmPasswordVisibleField.setVisible(false);
        confirmPasswordVisibleField.setManaged(false);

        // Restore both visibility button symbols.
        toggleMasterPasswordButton.setText("◉");
        toggleConfirmPasswordButton.setText("◉");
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
