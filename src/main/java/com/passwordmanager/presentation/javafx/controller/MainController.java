
package com.passwordmanager.presentation.javafx.controller;

// Import JavaFX components used by the controller.
import javafx.fxml.FXML;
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
     * Label used to display the application's initial status.
     *
     * <p>The field is injected by JavaFX when the FXML document
     * is loaded. Its fx:id must match the name of this field.</p>
     */
    @FXML
    private Label statusLabel;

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
     * <p>JavaFX automatically invokes this method during FXML loading.</p>
     */
    @FXML
    private void initialize() {

        // Display an initial message when the main view is loaded.
        if (statusLabel != null) {
            statusLabel.setText("Password Manager is ready.");
        }
    }

    /**
     * Injects the application service into this controller.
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
