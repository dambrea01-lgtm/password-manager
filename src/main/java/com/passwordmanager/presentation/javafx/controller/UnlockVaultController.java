
package com.passwordmanager.presentation.javafx.controller;

import com.passwordmanager.application.service.VaultService;
import com.passwordmanager.presentation.localization.LanguageManager;
import com.passwordmanager.presentation.localization.MessageProvider;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;

import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Objects;

/**
 * Controller responsible for managing the password space unlocking screen.
 *
 * <p>This controller handles master password input, password visibility
 * and authentication feedback. The actual password verification and
 * vault unlocking operations are delegated to {@link VaultService}.</p>
 *
 * <p>User-facing messages are retrieved through {@link MessageProvider}
 * so that the screen supports the currently selected application language.</p>
 */
public class UnlockVaultController {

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
    private Button unlockButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Button toggleMasterPasswordButton;

    @FXML
    private Tooltip masterPasswordTooltip;

    /**
     * Application service responsible for vault authentication and unlocking.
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
     * Navigation callback used to open the unlocked password space.
     */
    private Runnable vaultNavigation;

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

        this.cancelNavigation = cancelNavigation;
    }

    /**
     * Configures the navigation callback used after successful unlocking.
     *
     * @param vaultNavigation action that opens the password space screen
     * @throws IllegalArgumentException if the callback is null
     */
    public void setVaultNavigation(Runnable vaultNavigation) {

        if (vaultNavigation == null) {
            throw new IllegalArgumentException(
                    "Vault navigation must not be null."
            );
        }

        this.vaultNavigation = vaultNavigation;
    }

    /**
     * Updates all visible screen texts using the currently selected language.
     */
    private void updateLocalizedTexts() {

        if (titleLabel != null) {
            titleLabel.setText(getMessage("unlock_vault.title"));
        }

        if (descriptionLabel != null) {
            descriptionLabel.setText(
                    getMessage("unlock_vault.description")
            );
        }

        // Use the password prompt translation for both input controls.
        String passwordPrompt =
                getMessage("unlock_vault.password_prompt");

        if (masterPasswordField != null) {
            masterPasswordField.setPromptText(passwordPrompt);
        }

        if (masterPasswordVisibleField != null) {
            masterPasswordVisibleField.setPromptText(passwordPrompt);
        }

        if (masterPasswordTooltip != null) {
            masterPasswordTooltip.setText(
                    getMessage("unlock_vault.password_tooltip")
            );
        }

        if (unlockButton != null) {
            unlockButton.setText(
                    getMessage("unlock_vault.unlock_button")
            );
        }

        if (cancelButton != null) {
            cancelButton.setText(
                    getMessage("unlock_vault.cancel_button")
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
     * Handles the password space unlocking action.
     */
    @FXML
    private void handleUnlockVault() {

        // Verify that the application service has been initialized.
        if (vaultService == null) {
            showStatus(getMessage("unlock_vault.service_error"));
            return;
        }

        // Retrieve the password from the active input control.
        String masterPasswordText = getMasterPasswordText();

        // Reject an empty password before calling the application service.
        if (masterPasswordText == null || masterPasswordText.isEmpty()) {
            showStatus(getMessage("unlock_vault.empty_password"));
            return;
        }

        // Create a temporary character array for authentication.
        char[] masterPassword = masterPasswordText.toCharArray();

        try {

            // Delegate password verification and vault unlocking.
            vaultService.unlockVault(masterPassword);

            // Clear password input before navigating away.
            clearPasswordField();

            // Navigate to the password space screen after successful unlocking.
            if (vaultNavigation != null) {
                vaultNavigation.run();
            } else {
                showStatus(getMessage("unlock_vault.success"));
            }

        } catch (IllegalStateException exception) {

            // Distinguish an incorrect password from other application errors.
            if ("Incorrect master password.".equals(exception.getMessage())) {
                showStatus(
                        getMessage("unlock_vault.incorrect_password")
                );
            } else {
                showStatus(
                        getMessage("unlock_vault.general_error")
                );
            }

        } catch (IllegalArgumentException exception) {

            // Display the appropriate validation feedback.
            showStatus(
                    getMessage("unlock_vault.empty_password")
            );

        } catch (UncheckedIOException exception) {

            // Display a user-friendly metadata persistence error.
            showStatus(
                    getMessage("unlock_vault.persistence_error")
            );

        } finally {

            // Clear the temporary password array from memory.
            Arrays.fill(masterPassword, '\0');
        }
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

                case "unlock_vault.title" ->
                        "Open Password Space";

                case "unlock_vault.description" ->
                        "Enter your master password to continue.";

                case "unlock_vault.password_prompt" ->
                        "Enter your master password";

                case "unlock_vault.master_password" ->
                        "Master Password";

                case "unlock_vault.password_tooltip" ->
                        "Show or hide master password.";

                case "unlock_vault.unlock_button" ->
                        "Unlock Password Space";

                case "unlock_vault.cancel_button" ->
                        "Back to Main Menu";

                case "unlock_vault.empty_password" ->
                        "Please enter your master password.";

                case "unlock_vault.incorrect_password" ->
                        "Incorrect master password. Please try again.";

                case "unlock_vault.general_error" ->
                        "An unexpected error occurred. Please try again.";

                case "unlock_vault.persistence_error" ->
                        "Unable to open the password space. Please try again.";

                case "unlock_vault.service_error" ->
                        "Application service is not initialized.";

                case "unlock_vault.success" ->
                        "Password space opened successfully.";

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
