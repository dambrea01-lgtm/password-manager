
package com.passwordmanager.presentation.javafx.controller;

import com.passwordmanager.application.service.VaultService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.List;

/**
 * Controller responsible for managing the password vault creation screen.
 *
 * <p>This controller coordinates the user interface interactions required
 * to create a password vault. It manages password input, confirmation,
 * visibility toggles, password requirement indicators and validation
 * feedback.</p>
 *
 * <p>Business validation rules are delegated to {@link VaultService},
 * keeping the presentation layer independent of the validation
 * implementation.</p>
 */
public class CreateVaultController {

    @FXML
    private PasswordField masterPasswordField;

    @FXML
    private TextField masterPasswordVisibleField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private TextField confirmPasswordVisibleField;

    @FXML
    private Label statusLabel;

    @FXML
    private Label lengthRequirementLabel;

    @FXML
    private Label uppercaseRequirementLabel;

    @FXML
    private Label lowercaseRequirementLabel;

    @FXML
    private Label digitRequirementLabel;

    @FXML
    private Label symbolRequirementLabel;

    @FXML
    private Label whitespaceRequirementLabel;

    @FXML
    private Button createButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Button toggleMasterPasswordButton;

    @FXML
    private Button toggleConfirmPasswordButton;

    /**
     * Application service responsible for vault creation and password
     * validation.
     */
    private VaultService vaultService;

    /**
     * Navigation callback used to return to the main application screen.
     */
    private Runnable cancelNavigation;

    /**
     * Indicates whether the master password is currently displayed
     * as readable text.
     */
    private boolean masterPasswordVisible;

    /**
     * Indicates whether the confirmation password is currently displayed
     * as readable text.
     */
    private boolean confirmPasswordVisible;

    /**
     * Tracks password creation attempts.
     *
     * <p>Before the first attempt, unmet requirements remain neutral.
     * After the first attempt, unmet requirements are displayed in red.</p>
     */
    private int failedPasswordValidationAttempts;

    /**
     * Initializes the controller after its FXML components have been loaded.
     *
     * <p>Registers listeners on both master password input controls so that
     * password requirements are updated whenever the user changes the
     * password.</p>
     *
     * <p>Also initializes the requirement indicators and visibility icons.</p>
     */
    @FXML
    private void initialize() {

        // Observe changes in the masked master password field.
        masterPasswordField.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        updatePasswordRequirements()
        );

        // Observe changes in the visible master password field.
        masterPasswordVisibleField.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        updatePasswordRequirements()
        );

        // Initialize the requirement indicators before user interaction.
        resetPasswordRequirements();

        // Display the initial eye icons.
        updateVisibilityIcons();
    }

    /**
     * Configures the application service used by this controller.
     *
     * <p>The service is injected by the application when the creation
     * screen is initialized.</p>
     *
     * @param vaultService service responsible for vault operations
     * @throws IllegalArgumentException if the supplied service is null
     */
    public void setVaultService(VaultService vaultService) {

        if (vaultService == null) {
            throw new IllegalArgumentException(
                    "Vault service must not be null."
            );
        }

        // Store the application service for subsequent operations.
        this.vaultService = vaultService;

        // Refresh the indicators after the service becomes available.
        updatePasswordRequirements();
    }

    /**
     * Configures the navigation callback used by the Cancel button.
     *
     * @param cancelNavigation action that returns to the main screen
     * @throws IllegalArgumentException if the callback is null
     */
    public void setCancelNavigation(Runnable cancelNavigation) {

        if (cancelNavigation == null) {
            throw new IllegalArgumentException(
                    "Cancel navigation must not be null."
            );
        }

        // Store the callback without coupling this controller
        // to the application's navigation implementation.
        this.cancelNavigation = cancelNavigation;
    }

    /**
     * Toggles the visibility of the master password.
     *
     * <p>The password is transferred between the masked and visible
     * controls without changing its value.</p>
     *
     * <p>The requirement indicators are refreshed after the transition
     * to ensure they always reflect the current password.</p>
     */
    @FXML
    private void handleToggleMasterPasswordVisibility() {

        if (masterPasswordVisible) {

            // Copy the readable value back into the masked field.
            masterPasswordField.setText(
                    masterPasswordVisibleField.getText()
            );

            // Display the masked field and remove the visible field
            // from the layout.
            masterPasswordField.setVisible(true);
            masterPasswordField.setManaged(true);

            masterPasswordVisibleField.setVisible(false);
            masterPasswordVisibleField.setManaged(false);

            masterPasswordVisible = false;

        } else {

            // Copy the masked field value into the readable field.
            masterPasswordVisibleField.setText(
                    masterPasswordField.getText()
            );

            // Display the readable field and remove the masked field
            // from the layout.
            masterPasswordVisibleField.setVisible(true);
            masterPasswordVisibleField.setManaged(true);

            masterPasswordField.setVisible(false);
            masterPasswordField.setManaged(false);

            masterPasswordVisible = true;
        }

        // Synchronize the eye icon with the current visibility state.
        updateVisibilityIcons();

        // Refresh the requirements using the active password field.
        updatePasswordRequirements();
    }

    /**
     * Toggles the visibility of the password confirmation.
     *
     * <p>The entered value is preserved when switching between
     * the masked and visible controls.</p>
     */
    @FXML
    private void handleToggleConfirmPasswordVisibility() {

        if (confirmPasswordVisible) {

            // Restore the confirmation value to the masked field.
            confirmPasswordField.setText(
                    confirmPasswordVisibleField.getText()
            );

            // Show the masked field.
            confirmPasswordField.setVisible(true);
            confirmPasswordField.setManaged(true);

            // Hide the readable field.
            confirmPasswordVisibleField.setVisible(false);
            confirmPasswordVisibleField.setManaged(false);

            confirmPasswordVisible = false;

        } else {

            // Copy the confirmation value into the readable field.
            confirmPasswordVisibleField.setText(
                    confirmPasswordField.getText()
            );

            // Show the readable field.
            confirmPasswordVisibleField.setVisible(true);
            confirmPasswordVisibleField.setManaged(true);

            // Hide the masked field.
            confirmPasswordField.setVisible(false);
            confirmPasswordField.setManaged(false);

            confirmPasswordVisible = true;
        }

        // Update both visibility icons after the transition.
        updateVisibilityIcons();
    }

    /**
     * Updates the visibility icons according to the current password
     * visibility states.
     *
     * <p>The button text is used as a temporary visual indicator.
     * It can be replaced by graphical eye icons through the FXML
     * configuration without changing the visibility logic.</p>
     */
    private void updateVisibilityIcons() {

        if (toggleMasterPasswordButton != null) {
            toggleMasterPasswordButton.setText(
                    masterPasswordVisible ? "◉" : "◎"
            );
        }

        if (toggleConfirmPasswordButton != null) {
            toggleConfirmPasswordButton.setText(
                    confirmPasswordVisible ? "◉" : "◎"
            );
        }
    }

    /**
     * Returns the master password currently entered by the user.
     *
     * <p>Only the active input control is read, avoiding the use of
     * an outdated value from the inactive control.</p>
     *
     * @return current master password text
     */
    private String getMasterPasswordText() {

        return masterPasswordVisible
                ? masterPasswordVisibleField.getText()
                : masterPasswordField.getText();
    }

    /**
     * Returns the confirmation password currently entered by the user.
     *
     * @return current confirmation password text
     */
    private String getConfirmPasswordText() {

        return confirmPasswordVisible
                ? confirmPasswordVisibleField.getText()
                : confirmPasswordField.getText();
    }

    /**
     * Updates all password requirement indicators.
     *
     * <p>Validation is delegated to the application service. The controller
     * only translates the returned validation errors into visual feedback.</p>
     *
     * <p>A temporary character array is used for validation and cleared
     * afterwards to reduce the time that an additional password copy
     * remains in memory.</p>
     */
    private void updatePasswordRequirements() {

        // The controller cannot validate the password before service
        // initialization.
        if (vaultService == null) {
            return;
        }

        // Convert the active password value into a temporary character array.
        char[] password = getMasterPasswordText().toCharArray();

        try {

            // Retrieve all validation errors from the application service.
            List<String> errors =
                    vaultService.getMasterPasswordValidationErrors(password);

            // Update the minimum password length requirement.
            updateRequirement(
                    lengthRequirementLabel,
                    errors,
                    "Master password must contain at least 16 characters."
            );

            // Update the uppercase character requirement.
            updateRequirement(
                    uppercaseRequirementLabel,
                    errors,
                    "Master password must contain at least one uppercase letter (A-Z)."
            );

            // Update the lowercase character requirement.
            updateRequirement(
                    lowercaseRequirementLabel,
                    errors,
                    "Master password must contain at least one lowercase letter (a-z)."
            );

            // Update the numeric character requirement.
            updateRequirement(
                    digitRequirementLabel,
                    errors,
                    "Master password must contain at least one digit (0-9)."
            );

            // Update the special character requirement.
            updateRequirement(
                    symbolRequirementLabel,
                    errors,
                    "Master password must contain at least one symbol (e.g. @, _, !, #, $, %, &, *)."
            );

            // Update the leading and trailing whitespace requirement.
            updateRequirement(
                    whitespaceRequirementLabel,
                    errors,
                    "Master password must not start or end with whitespace."
            );

        } finally {

            // Clear the temporary password array even if validation fails.
            Arrays.fill(password, '\0');
        }
    }

    /**
     * Updates the visual state of an individual password requirement.
     *
     * <p>Fulfilled requirements are always green. Unmet requirements
     * remain grey before the first creation attempt and become red
     * afterwards.</p>
     *
     * @param label label associated with the requirement
     * @param errors validation errors returned by the application service
     * @param errorMessage exact validation message associated with the label
     */
    private void updateRequirement(
            Label label,
            List<String> errors,
            String errorMessage
    ) {

        // Ignore missing FXML components.
        if (label == null) {
            return;
        }

        // A requirement is fulfilled when its error is absent.
        boolean fulfilled = !errors.contains(errorMessage);

        if (fulfilled) {

            // Display a green check mark for fulfilled requirements.
            label.setText("✓ " + getRequirementText(label));
            label.setStyle("-fx-text-fill: green;");

        } else if (failedPasswordValidationAttempts >= 1) {

            // Display a red cross after the first creation attempt.
            label.setText("✗ " + getRequirementText(label));
            label.setStyle("-fx-text-fill: red;");

        } else {

            // Keep unmet requirements neutral before the first attempt.
            label.setText("○ " + getRequirementText(label));
            label.setStyle("-fx-text-fill: grey;");
        }
    }

    /**
     * Extracts the descriptive text from a requirement label.
     *
     * <p>The current status symbol is removed to prevent multiple
     * symbols from accumulating when the indicator is refreshed.</p>
     *
     * @param label requirement label
     * @return requirement description without its status symbol
     */
    private String getRequirementText(Label label) {

        String text = label.getText();

        // Remove the existing two-character status prefix.
        if (text.startsWith("✓ ")
                || text.startsWith("✗ ")
                || text.startsWith("○ ")) {

            return text.substring(2);
        }

        return text;
    }

    /**
     * Resets all password requirement indicators to their neutral state.
     *
     * <p>This method is used when the screen is initialized and after
     * a vault has been created successfully.</p>
     */
    private void resetPasswordRequirements() {

        resetRequirement(
                lengthRequirementLabel,
                "At least 16 characters."
        );

        resetRequirement(
                uppercaseRequirementLabel,
                "At least one uppercase letter (A-Z)."
        );

        resetRequirement(
                lowercaseRequirementLabel,
                "At least one lowercase letter (a-z)."
        );

        resetRequirement(
                digitRequirementLabel,
                "At least one digit (0-9)."
        );

        resetRequirement(
                symbolRequirementLabel,
                "At least one symbol."
        );

        resetRequirement(
                whitespaceRequirementLabel,
                "Must not start or end with whitespace."
        );
    }

    /**
     * Resets an individual requirement label.
     *
     * @param label requirement label to reset
     * @param description original requirement description
     */
    private void resetRequirement(Label label, String description) {

        // Ignore labels that have not been injected by FXML.
        if (label == null) {
            return;
        }

        // Restore the neutral status symbol and grey text.
        label.setText("○ " + description);
        label.setStyle("-fx-text-fill: grey;");
    }

    /**
     * Handles the vault creation action.
     *
     * <p>The method checks that both password fields are completed,
     * verifies that their values match and delegates password validation
     * and vault creation to the application service.</p>
     *
     * <p>Validation indicators become active from the first creation
     * attempt. Password fields are preserved when validation fails.</p>
     */
    @FXML
    private void handleCreateVault() {

        // Prevent operations when the application service is unavailable.
        if (vaultService == null) {

            showStatus("Application service is not initialized.");
            return;
        }

        // Activate red indicators from the first creation attempt.
        failedPasswordValidationAttempts++;

        // Refresh the indicators before checking the other form fields.
        updatePasswordRequirements();

        // Retrieve the values from the currently active input controls.
        String masterPasswordText = getMasterPasswordText();
        String confirmationPasswordText = getConfirmPasswordText();

        // Both password fields must contain a value.
        if (masterPasswordText.isEmpty()
                || confirmationPasswordText.isEmpty()) {

            showStatus("Please complete both password fields.");
            return;
        }

        // The confirmation must match the master password exactly.
        if (!masterPasswordText.equals(confirmationPasswordText)) {

            showStatus("The passwords do not match.");
            return;
        }

        // Create a temporary character array for the application service.
        char[] masterPassword = masterPasswordText.toCharArray();

        try {

            // Retrieve validation errors before attempting vault creation.
            List<String> errors =
                    vaultService.getMasterPasswordValidationErrors(
                            masterPassword
                    );

            // Stop the operation if any password requirement is unmet.
            if (!errors.isEmpty()) {

                updatePasswordRequirements();

                showStatus(String.join(" ", errors));

                return;
            }

            // Delegate vault creation to the application service.
            vaultService.createVault(masterPassword);

            // Inform the user that the operation completed successfully.
            showStatus("Vault created successfully.");

            // Prevent repeated submissions after successful creation.
            if (createButton != null) {
                createButton.setDisable(true);
            }

            // Clear the input controls and restore their initial state.
            clearPasswordFields();

        } catch (UncheckedIOException exception) {

            // Display a safe message when a persistence operation fails.
            showStatus("Unable to create the vault. Please try again.");

        } catch (IllegalArgumentException | IllegalStateException exception) {

            // Display application validation or state-related errors.
            showStatus(exception.getMessage());

        } finally {

            // Clear the temporary password array regardless of the outcome.
            Arrays.fill(masterPassword, '\0');
        }
    }

    /**
     * Clears all password fields and restores their initial visibility state.
     *
     * <p>Also resets the creation attempt counter and password requirement
     * indicators.</p>
     */
    private void clearPasswordFields() {

        // Clear both master password controls.
        masterPasswordField.clear();
        masterPasswordVisibleField.clear();

        // Clear both confirmation controls.
        confirmPasswordField.clear();
        confirmPasswordVisibleField.clear();

        // Restore the default masked visibility state.
        masterPasswordVisible = false;
        confirmPasswordVisible = false;

        masterPasswordField.setVisible(true);
        masterPasswordField.setManaged(true);

        masterPasswordVisibleField.setVisible(false);
        masterPasswordVisibleField.setManaged(false);

        confirmPasswordField.setVisible(true);
        confirmPasswordField.setManaged(true);

        confirmPasswordVisibleField.setVisible(false);
        confirmPasswordVisibleField.setManaged(false);

        // Restore the initial eye icon states.
        updateVisibilityIcons();

        // Reset the validation attempt counter.
        failedPasswordValidationAttempts = 0;

        // Restore neutral requirement indicators.
        resetPasswordRequirements();
    }

    /**
     * Displays a message in the status label.
     *
     * @param message message to display
     */
    private void showStatus(String message) {

        // Update the label only when it is available.
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }

    /**
     * Handles cancellation and returns to the main application screen.
     *
     * <p>Navigation is delegated to the callback configured by the
     * application.</p>
     */
    @FXML
    private void handleCancel() {

        // Execute the navigation callback when it has been configured.
        if (cancelNavigation != null) {
            cancelNavigation.run();
        }
    }

    /**
     * Returns the configured application service.
     *
     * @return configured vault service
     * @throws IllegalStateException if the service has not been initialized
     */
    public VaultService getVaultService() {

        // Prevent access to an uninitialized application service.
        if (vaultService == null) {
            throw new IllegalStateException(
                    "Application service is not initialized."
            );
        }

        return vaultService;
    }
}
