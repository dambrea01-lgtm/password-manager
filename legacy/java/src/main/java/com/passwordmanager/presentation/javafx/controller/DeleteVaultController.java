
package com.passwordmanager.presentation.javafx.controller;

import com.passwordmanager.application.service.VaultService;
import com.passwordmanager.presentation.localization.LanguageManager;
import com.passwordmanager.presentation.localization.MessageProvider;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;

import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

/**
 * Controller responsible for managing the password space deletion screen.
 *
 * <p>This controller handles master password input, password visibility,
 * deletion confirmation and deletion feedback. The actual authentication
 * and deletion operations are delegated to {@link VaultService}.</p>
 *
 * <p>User-facing messages are retrieved through {@link MessageProvider}
 * so that the screen supports the currently selected application language.</p>
 */
public class DeleteVaultController {

    @FXML
    private Label titleLabel;

    @FXML
    private Label descriptionLabel;

    @FXML
    private PasswordField masterPasswordField;

    @FXML
    private TextField masterPasswordVisibleField;

    @FXML
    private Label statusLabel;

    @FXML
    private Button deleteButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Button toggleMasterPasswordButton;

    @FXML
    private Tooltip masterPasswordTooltip;

    /**
     * Application service responsible for vault authentication and deletion.
     */
    private VaultService vaultService;

    /**
     * Provides localized messages according to the selected language.
     */
    private MessageProvider messageProvider;

    /**
     * Shared language manager responsible for notifying this controller
     * whenever the selected application language changes.
     */
    private LanguageManager languageManager;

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
     * Initializes the controller after its FXML components have been loaded.
     */
    @FXML
    private void initialize() {

        // Display the initial password visibility icon.
        updateVisibilityIcon();

        // Clear the status message whenever the password is modified.
        masterPasswordField.textProperty().addListener(
                (observable, oldValue, newValue) -> clearStatus()
        );

        masterPasswordVisibleField.textProperty().addListener(
                (observable, oldValue, newValue) -> clearStatus()
        );
    }

    /**
     * Configures the application service used by this controller.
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

        this.vaultService = vaultService;
    }

    /**
     * Configures the message provider used by this controller.
     *
     * @param messageProvider provider responsible for retrieving translations
     * @throws NullPointerException if the supplied provider is null
     */
    public void setMessageProvider(MessageProvider messageProvider) {

        this.messageProvider = Objects.requireNonNull(
                messageProvider,
                "Message provider must not be null."
        );

        updateLocalizedTexts();
    }

    /**
     * Configures the shared language manager.
     *
     * <p>A listener is registered so that visible texts are refreshed
     * whenever the selected application language changes.</p>
     *
     * @param languageManager shared application language manager
     * @throws NullPointerException if the supplied manager is null
     */
    public void setLanguageManager(LanguageManager languageManager) {

        this.languageManager = Objects.requireNonNull(
                languageManager,
                "Language manager must not be null."
        );

        updateLocalizedTexts();

        this.languageManager.currentLanguageProperty().addListener(
                (observable, oldLanguage, newLanguage) ->
                        updateLocalizedTexts()
        );
    }

    /**
     * Configures the navigation callback used by the Back button.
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

        this.cancelNavigation = cancelNavigation;
    }

    /**
     * Updates all visible screen texts using the currently selected language.
     */
    private void updateLocalizedTexts() {

        if (titleLabel != null) {
            titleLabel.setText(getMessage("delete_vault.title"));
        }

        if (descriptionLabel != null) {
            descriptionLabel.setText(
                    getMessage("delete_vault.description")
            );
        }

        // Use the password prompt translation for both input controls.
        String passwordPrompt =
                getMessage("delete_vault.password_prompt");

        if (masterPasswordField != null) {
            masterPasswordField.setPromptText(passwordPrompt);
        }

        if (masterPasswordVisibleField != null) {
            masterPasswordVisibleField.setPromptText(passwordPrompt);
        }

        if (masterPasswordTooltip != null) {
            masterPasswordTooltip.setText(
                    getMessage("delete_vault.password_tooltip")
            );
        }

        if (deleteButton != null) {
            deleteButton.setText(
                    getMessage("delete_vault.delete_button")
            );
        }

        if (cancelButton != null) {
            cancelButton.setText(
                    getMessage("delete_vault.cancel_button")
            );
        }
    }

    /**
     * Toggles the visibility of the master password.
     *
     * <p>The password is transferred between the masked and visible
     * controls without changing its value.</p>
     */
    @FXML
    private void handleToggleMasterPasswordVisibility() {

        if (masterPasswordVisible) {

            // Restore the masked field with the current password value.
            masterPasswordField.setText(
                    masterPasswordVisibleField.getText()
            );

            masterPasswordField.setVisible(true);
            masterPasswordField.setManaged(true);

            masterPasswordVisibleField.setVisible(false);
            masterPasswordVisibleField.setManaged(false);

            masterPasswordVisible = false;

        } else {

            // Copy the password into the visible text field.
            masterPasswordVisibleField.setText(
                    masterPasswordField.getText()
            );

            masterPasswordVisibleField.setVisible(true);
            masterPasswordVisibleField.setManaged(true);

            masterPasswordField.setVisible(false);
            masterPasswordField.setManaged(false);

            masterPasswordVisible = true;
        }

        updateVisibilityIcon();
    }

    /**
     * Updates the password visibility icon.
     */
    private void updateVisibilityIcon() {

        if (toggleMasterPasswordButton != null) {
            toggleMasterPasswordButton.setText(
                    masterPasswordVisible ? "◉" : "◎"
            );
        }
    }

    /**
     * Returns the master password currently entered by the user.
     *
     * @return current master password text
     */
    private String getMasterPasswordText() {

        return masterPasswordVisible
                ? masterPasswordVisibleField.getText()
                : masterPasswordField.getText();
    }

    /**
     * Handles the password space deletion action.
     */
    @FXML
    private void handleDeleteVault() {

        // Verify that the application service has been initialized.
        if (vaultService == null) {
            showStatus(getMessage("delete_vault.service_error"));
            return;
        }

        // Retrieve the password from the active input control.
        String masterPasswordText = getMasterPasswordText();

        // Reject null, empty or blank passwords.
        if (masterPasswordText == null || masterPasswordText.isBlank()) {
            showStatus(getMessage("delete_vault.empty_password"));
            return;
        }

        // Create a temporary character array for authentication.
        char[] masterPassword = masterPasswordText.toCharArray();

        try {

            // Authenticate the master password before showing the confirmation.
            // Immediately lock the returned session to avoid leaving the vault unlocked.
            vaultService.unlockVault(masterPassword).lock();

            // Ask the user to confirm the permanent deletion only after authentication.
            if (!showDeletionConfirmation()) {
                clearPasswordField();
                return;
            }

            // Authenticate again and permanently delete the password space.
            vaultService.deleteVault(masterPassword);

            // Clear password input after successful deletion.
            clearPasswordField();

            // Display successful deletion feedback.
            showStatus(getMessage("delete_vault.success"));

            // Return to the main screen after successful deletion.
            if (cancelNavigation != null) {
                cancelNavigation.run();
            }

        } catch (IllegalStateException exception) {

            // Distinguish an incorrect password from other application errors.
            if ("Incorrect master password.".equals(exception.getMessage())) {
                showStatus(
                        getMessage("delete_vault.incorrect_password")
                );
            } else {
                showStatus(
                        getMessage("delete_vault.general_error")
                );
            }

        } catch (IllegalArgumentException exception) {

            // Display the appropriate password validation feedback.
            showStatus(
                    getMessage("delete_vault.empty_password")
            );

        } catch (UncheckedIOException exception) {

            // Display a user-friendly persistence error.
            showStatus(
                    getMessage("delete_vault.persistence_error")
            );

        } finally {

            // Clear the temporary password array from memory.
            Arrays.fill(masterPassword, '\0');
        }
    }

    /**
     * Displays a styled confirmation dialog before permanently deleting the vault.
     *
     * @return true if the user confirms the deletion; false otherwise
     */
    private boolean showDeletionConfirmation() {

        // Create the warning dialog.
        Alert confirmationAlert = new Alert(Alert.AlertType.WARNING);

        // Load the shared application dialog stylesheet.
        String stylesheet = Objects.requireNonNull(
                getClass().getResource(
                        "/com/passwordmanager/presentation/javafx/view/dialogs.css"
                ),
                "Dialog stylesheet could not be found."
        ).toExternalForm();

        // Apply the stylesheet directly to the dialog.
        confirmationAlert.getDialogPane()
                .getStylesheets()
                .add(stylesheet);

        // Configure localized dialog texts.
        confirmationAlert.setTitle(
                getMessage("delete_vault.confirmation_title")
        );

        confirmationAlert.setHeaderText(
                getMessage("delete_vault.confirmation_header")
        );

        confirmationAlert.setContentText(
                getMessage("delete_vault.confirmation_message")
        );

        // Create localized confirmation buttons.
        ButtonType yesButton = new ButtonType(
                getMessage("delete_vault.confirmation_yes")
        );

        ButtonType noButton = new ButtonType(
                getMessage("delete_vault.confirmation_no")
        );

        confirmationAlert.getButtonTypes().setAll(
                yesButton,
                noButton
        );

        // Display the dialog and wait for the user's decision.
        Optional<ButtonType> result = confirmationAlert.showAndWait();

        return result.isPresent() && result.get() == yesButton;
    }

    /**
     * Clears the password input and restores its initial visibility state.
     */
    private void clearPasswordField() {

        masterPasswordField.clear();
        masterPasswordVisibleField.clear();

        masterPasswordVisible = false;

        masterPasswordField.setVisible(true);
        masterPasswordField.setManaged(true);

        masterPasswordVisibleField.setVisible(false);
        masterPasswordVisibleField.setManaged(false);

        updateVisibilityIcon();
        clearStatus();
    }

    /**
     * Displays a message in the status label.
     *
     * @param message message to display
     */
    private void showStatus(String message) {

        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }

    /**
     * Clears the current status message.
     */
    private void clearStatus() {

        if (statusLabel != null) {
            statusLabel.setText("");
        }
    }

    /**
     * Retrieves a translated message or an English fallback.
     *
     * @param key translation key
     * @return translated message or English fallback
     */
    private String getMessage(String key) {

        if (messageProvider == null) {

            return switch (key) {

                case "delete_vault.title" ->
                        "Delete Password Space";

                case "delete_vault.description" ->
                        "Enter your master password to permanently delete your password space.";

                case "delete_vault.password_prompt" ->
                        "Enter your master password";

                case "delete_vault.password_tooltip" ->
                        "Show or hide master password.";

                case "delete_vault.delete_button" ->
                        "Delete Password Space";

                case "delete_vault.cancel_button" ->
                        "Back to Main Menu";

                case "delete_vault.empty_password" ->
                        "Please enter your master password.";

                case "delete_vault.incorrect_password" ->
                        "Incorrect master password. Please try again.";

                case "delete_vault.general_error" ->
                        "An unexpected error occurred. Please try again.";

                case "delete_vault.persistence_error" ->
                        "Unable to delete the password space. Please try again.";

                case "delete_vault.service_error" ->
                        "Application service is not initialized.";

                case "delete_vault.success" ->
                        "Password space deleted successfully.";

                case "delete_vault.confirmation_title" ->
                        "Confirm Password Space Deletion";

                case "delete_vault.confirmation_header" ->
                        "Permanent deletion warning";

                case "delete_vault.confirmation_message" ->
                        "Are you sure you want to permanently delete your entire password space and all your saved passwords?";

                case "delete_vault.confirmation_yes" ->
                        "Yes";

                case "delete_vault.confirmation_no" ->
                        "No";

                default -> throw new IllegalArgumentException(
                        "Unknown message key: " + key
                );
            };
        }

        return messageProvider.getMessage(key);
    }

    /**
     * Handles cancellation and returns to the main application screen.
     */
    @FXML
    private void handleCancel() {

        // Clear the password before leaving the screen.
        clearPasswordField();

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

        if (vaultService == null) {
            throw new IllegalStateException(
                    "Application service is not initialized."
            );
        }

        return vaultService;
    }
}
