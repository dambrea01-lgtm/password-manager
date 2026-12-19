
package com.passwordmanager.presentation.javafx.controller;

// Import JavaFX components used by the controller.
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

// Import the application service.
import com.passwordmanager.application.service.VaultService;

/**
 * Controller responsible for handling interactions with the main view.
 *
 * <p>This class acts as the communication layer between the JavaFX
 * interface and the application layer.</p>
 *
 * <p>It delegates application operations to VaultService and must not
 * contain persistence or business rules.</p>
 *
 * <p>The application service is provided externally through dependency
 * injection. The controller does not create its own dependencies.</p>
 */
public class MainController {

    /**
     * Label used to display the application's status.
     *
     * <p>The field is injected by JavaFX when the FXML document
     * is loaded.</p>
     */
    @FXML
    private Label statusLabel;

    /**
     * Button used to start the vault creation process.
     *
     * <p>This button is displayed when no complete vault exists.</p>
     */
    @FXML
    private Button createVaultButton;

    /**
     * Button used to start the vault unlocking process.
     *
     * <p>This button is displayed when a complete vault exists.</p>
     */
    @FXML
    private Button unlockVaultButton;

    /**
     * Application service used to access vault functionality.
     *
     * <p>This dependency is assigned by PasswordManagerApplication
     * after the FXML controller has been created.</p>
     */
    private VaultService vaultService;

    /**
     * Initializes the controller after its FXML elements are injected.
     *
     * <p>JavaFX automatically invokes this method during FXML loading.
     * The application service is not available at this stage yet.</p>
     */
    @FXML
    private void initialize() {

        // Display a temporary message while the application is being configured.
        if (statusLabel != null) {
            statusLabel.setText("Initializing application...");
        }

        // Hide both buttons until the vault status has been checked.
        setButtonVisibility(false, false);
    }

    /**
     * Injects the application service into this controller.
     *
     * <p>After receiving the service, the controller checks whether
     * a complete password vault exists and updates the view.</p>
     *
     * @param vaultService the configured application service
     * @throws IllegalArgumentException if vaultService is null
     */
    public void setVaultService(VaultService vaultService) {

        // Reject null dependencies to prevent invalid controller state.
        if (vaultService == null) {
            throw new IllegalArgumentException(
                    "VaultService must not be null."
            );
        }

        // Store the application service for future user interactions.
        this.vaultService = vaultService;

        // Update the interface according to the current vault state.
        updateVaultStatus();
    }

    /**
     * Updates the status label and button visibility according
     * to the vault's existence.
     *
     * <p>The controller delegates the existence check to VaultService.
     * It does not access files or persistence components directly.</p>
     */
    private void updateVaultStatus() {

        // Check whether both the vault file and its metadata exist.
        boolean vaultExists = vaultService.vaultExists();

        // Display the appropriate message and action.
        if (vaultExists) {

            // Display the message for an existing vault.
            if (statusLabel != null) {
                statusLabel.setText(
                        "An existing password vault was found. Unlock it to continue."
                );
            }

            // Show the unlock button and hide the creation button.
            setButtonVisibility(false, true);

        } else {

            // Display the message when no complete vault exists.
            if (statusLabel != null) {
                statusLabel.setText(
                        "No password vault found. Create a new vault to get started."
                );
            }

            // Show the creation button and hide the unlock button.
            setButtonVisibility(true, false);
        }
    }

    /**
     * Updates the visibility and layout management of both action buttons.
     *
     * <p>When a button is not visible, it is also removed from the layout
     * calculation to prevent it from occupying empty space.</p>
     *
     * @param showCreateButton whether the creation button should be displayed
     * @param showUnlockButton whether the unlock button should be displayed
     */
    private void setButtonVisibility(
            boolean showCreateButton,
            boolean showUnlockButton
    ) {

        // Update the creation button when it has been injected by FXML.
        if (createVaultButton != null) {
            createVaultButton.setVisible(showCreateButton);
            createVaultButton.setManaged(showCreateButton);
        }

        // Update the unlock button when it has been injected by FXML.
        if (unlockVaultButton != null) {
            unlockVaultButton.setVisible(showUnlockButton);
            unlockVaultButton.setManaged(showUnlockButton);
        }
    }

    /**
     * Returns the configured application service.
     *
     * <p>This method is useful when verifying that dependency injection
     * has been performed correctly.</p>
     *
     * @return the configured VaultService
     * @throws IllegalStateException if the service has not been injected
     */
    public VaultService getVaultService() {

        if (vaultService == null) {
            throw new IllegalStateException(
                    "VaultService has not been initialized."
            );
        }

        return vaultService;
    }
}
