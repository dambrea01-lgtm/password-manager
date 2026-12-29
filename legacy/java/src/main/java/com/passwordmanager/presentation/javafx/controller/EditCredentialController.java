
package com.passwordmanager.presentation.javafx.controller;

import com.passwordmanager.application.service.UpdateCredentialService;
import com.passwordmanager.domain.model.Credential;
import com.passwordmanager.presentation.localization.LanguageManager;
import com.passwordmanager.presentation.localization.MessageProvider;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;

import java.util.Objects;

/**
 * Controller responsible for managing the credential editing screen.
 *
 * <p>This controller loads an existing credential into the form and
 * delegates its modification to {@link UpdateCredentialService}.</p>
 *
 * <p>The original credential identifier and creation timestamp are
 * preserved by the application service.</p>
 *
 * @author Miguel Brea
 * @version 1.0
 */
public class EditCredentialController {

    @FXML
    private Label titleLabel;

    @FXML
    private Label descriptionLabel;

    @FXML
    private Label serviceLabel;

    @FXML
    private Label usernameLabel;

    @FXML
    private Label passwordLabel;

    @FXML
    private Label notesLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private TextField serviceField;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField passwordVisibleField;

    @FXML
    private Button togglePasswordVisibilityButton;

    @FXML
    private Tooltip passwordTooltip;

    @FXML
    private TextArea notesArea;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    /**
     * Application service responsible for updating credentials.
     */
    private UpdateCredentialService updateCredentialService;

    /**
     * Credential currently being edited.
     */
    private Credential credential;

    /**
     * Provider responsible for retrieving localized messages.
     */
    private MessageProvider messageProvider;

    /**
     * Shared language manager responsible for notifying this controller
     * whenever the selected application language changes.
     */
    private LanguageManager languageManager;

    /**
     * Navigation callback used to return to the password space screen.
     */
    private Runnable cancelNavigation;

    /**
     * Initializes the controller after its FXML components have been loaded.
     */
    @FXML
    private void initialize() {

        // Hide the visible password field when the screen is initialized.
        if (passwordField != null && passwordVisibleField != null) {
            passwordField.setVisible(true);
            passwordField.setManaged(true);

            passwordVisibleField.setVisible(false);
            passwordVisibleField.setManaged(false);
        }

        // Clear any initial status message.
        clearStatus();

        // Initialize all visible texts.
        updateLocalizedTexts();
    }

    /**
     * Configures the application service used to update credentials.
     *
     * @param updateCredentialService service responsible for updating credentials
     * @throws NullPointerException if the supplied service is null
     */
    public void setUpdateCredentialService(
            UpdateCredentialService updateCredentialService
    ) {

        this.updateCredentialService = Objects.requireNonNull(
                updateCredentialService,
                "Update credential service must not be null."
        );
    }

    /**
     * Sets the credential to be edited and populates the form.
     *
     * <p>The existing password is loaded into the password field.
     * JavaFX displays it as masked characters by default.</p>
     *
     * @param credential credential selected for editing
     * @throws NullPointerException if the credential is null
     */
    public void setCredential(Credential credential) {

        // Store the selected credential for the update operation.
        this.credential = Objects.requireNonNull(
                credential,
                "Credential must not be null."
        );

        // Populate the form with the existing credential information.
        serviceField.setText(credential.getService());
        usernameField.setText(credential.getUsername());
        notesArea.setText(
                credential.getNotes() == null
                        ? ""
                        : credential.getNotes()
        );

        // Load the existing password into the masked password field.
        passwordField.setText(credential.getPassword());

        // Clear the visible password field.
        passwordVisibleField.clear();

        // Ensure that the password is initially hidden.
        passwordField.setVisible(true);
        passwordField.setManaged(true);

        passwordVisibleField.setVisible(false);
        passwordVisibleField.setManaged(false);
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
     * @param cancelNavigation action that returns to the password space screen
     * @throws NullPointerException if the supplied callback is null
     */
    public void setCancelNavigation(Runnable cancelNavigation) {

        this.cancelNavigation = Objects.requireNonNull(
                cancelNavigation,
                "Cancel navigation must not be null."
        );
    }

    /**
     * Updates all visible screen texts using the currently selected language.
     */
    private void updateLocalizedTexts() {

        if (titleLabel != null) {
            titleLabel.setText(
                    getMessage("edit_credential.title")
            );
        }

        if (descriptionLabel != null) {
            descriptionLabel.setText(
                    getMessage("edit_credential.description")
            );
        }

        if (serviceLabel != null) {
            serviceLabel.setText(
                    getMessage("create_credential.service")
            );
        }

        if (usernameLabel != null) {
            usernameLabel.setText(
                    getMessage("create_credential.username")
            );
        }

        if (passwordLabel != null) {
            passwordLabel.setText(
                    getMessage("create_credential.password")
            );
        }

        if (notesLabel != null) {
            notesLabel.setText(
                    getMessage("create_credential.notes")
            );
        }

        if (serviceField != null) {
            serviceField.setPromptText(
                    getMessage("create_credential.service_prompt")
            );
        }

        if (usernameField != null) {
            usernameField.setPromptText(
                    getMessage("create_credential.username_prompt")
            );
        }

        if (passwordField != null) {
            passwordField.setPromptText(
                    getMessage("edit_credential.password_prompt")
            );
        }

        if (passwordVisibleField != null) {
            passwordVisibleField.setPromptText(
                    getMessage("edit_credential.password_prompt")
            );
        }

        if (passwordTooltip != null) {
            passwordTooltip.setText(
                    getMessage("edit_credential.password_tooltip")
            );
        }

        if (notesArea != null) {
            notesArea.setPromptText(
                    getMessage("create_credential.notes_prompt")
            );
        }

        if (saveButton != null) {
            saveButton.setText(
                    getMessage("edit_credential.save_button")
            );
        }

        if (cancelButton != null) {
            cancelButton.setText(
                    getMessage("create_credential.cancel_button")
            );
        }
    }

    /**
     * Toggles password visibility between the masked and visible fields.
     *
     * <p>The text is synchronized before changing visibility so that
     * switching between the two fields does not lose user input.</p>
     */
    @FXML
    private void handleTogglePasswordVisibility() {

        if (passwordField == null || passwordVisibleField == null) {
            return;
        }

        boolean currentlyVisible = passwordVisibleField.isVisible();

        if (currentlyVisible) {

            // Copy the visible password back into the masked field.
            passwordField.setText(passwordVisibleField.getText());

            // Hide the visible field.
            passwordVisibleField.setVisible(false);
            passwordVisibleField.setManaged(false);

            // Display the masked field.
            passwordField.setVisible(true);
            passwordField.setManaged(true);

            // Update the tooltip.
            if (passwordTooltip != null) {
                passwordTooltip.setText(
                        getMessage("edit_credential.password_tooltip")
                );
            }

        } else {

            // Copy the masked password into the visible field.
            passwordVisibleField.setText(passwordField.getText());

            // Hide the masked field.
            passwordField.setVisible(false);
            passwordField.setManaged(false);

            // Display the visible field.
            passwordVisibleField.setVisible(true);
            passwordVisibleField.setManaged(true);

            // Update the tooltip.
            if (passwordTooltip != null) {
                passwordTooltip.setText(
                        getMessage("edit_credential.password_tooltip")
                );
            }
        }
    }

    /**
     * Handles the credential update action.
     *
     * <p>If the password field is empty, the existing password is preserved.
     * Otherwise, the newly entered password replaces the original one.</p>
     */
    @FXML
    private void handleSaveChanges() {

        // Verify that the application service has been initialized.
        if (updateCredentialService == null) {
            showStatus(
                    getMessage("edit_credential.service_error")
            );
            return;
        }

        // Verify that a credential has been selected.
        if (credential == null) {
            showStatus(
                    getMessage("edit_credential.credential_error")
            );
            return;
        }

        // Retrieve the edited information.
        String service = serviceField.getText();
        String username = usernameField.getText();

        // Read the password from whichever field is currently active.
        String newPassword = passwordVisibleField.isVisible()
                ? passwordVisibleField.getText()
                : passwordField.getText();

        String notes = notesArea.getText();

        // Validate the required fields.
        if (service == null || service.isBlank()
                || username == null || username.isBlank()) {

            showStatus(
                    getMessage("create_credential.empty_fields")
            );
            return;
        }

        // Preserve the original password when no new password is provided.
        String password = newPassword == null || newPassword.isBlank()
                ? credential.getPassword()
                : newPassword;

        try {

            // Delegate the credential update to the application service.
            updateCredentialService.execute(
                    credential.getId(),
                    service,
                    username,
                    password,
                    notes
            );

            // Clear the form after a successful update.
            clearFields();

            // Return to the password space screen.
            if (cancelNavigation != null) {
                cancelNavigation.run();
            }

        } catch (IllegalArgumentException exception) {

            // Display validation errors.
            showStatus(exception.getMessage());

        } catch (RuntimeException exception) {

            // Display a generic message for unexpected update errors.
            showStatus(
                    getMessage("edit_credential.persistence_error")
            );
        }
    }

    /**
     * Handles cancellation and returns to the password space screen.
     */
    @FXML
    private void handleCancel() {

        // Clear all form information before leaving the screen.
        clearFields();

        // Execute the navigation callback when configured.
        if (cancelNavigation != null) {
            cancelNavigation.run();
        }
    }

    /**
     * Clears all input fields.
     */
    private void clearFields() {

        if (serviceField != null) {
            serviceField.clear();
        }

        if (usernameField != null) {
            usernameField.clear();
        }

        if (passwordField != null) {
            passwordField.clear();
        }

        if (passwordVisibleField != null) {
            passwordVisibleField.clear();
        }

        if (notesArea != null) {
            notesArea.clear();
        }
    }

    /**
     * Clears the status message.
     */
    private void clearStatus() {

        if (statusLabel != null) {
            statusLabel.setText("");
        }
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
     * Retrieves a translated message or an English fallback.
     *
     * @param key translation key
     * @return translated message
     */
    private String getMessage(String key) {

        if (messageProvider == null) {

            return switch (key) {

                case "edit_credential.title" ->
                        "Edit Credential";

                case "edit_credential.description" ->
                        "Update the information associated with this account.";

                case "edit_credential.save_button" ->
                        "Save Changes";

                case "edit_credential.password_prompt" ->
                        "Leave blank to keep the current password.";

                case "edit_credential.password_tooltip" ->
                        "Show or hide password";

                case "edit_credential.service_error" ->
                        "Application service is not initialized.";

                case "edit_credential.credential_error" ->
                        "No credential has been selected.";

                case "edit_credential.persistence_error" ->
                        "Unable to update the credential. Please try again.";

                case "create_credential.service" ->
                        "Service";

                case "create_credential.username" ->
                        "Username";

                case "create_credential.password" ->
                        "Password";

                case "create_credential.notes" ->
                        "Description";

                case "create_credential.service_prompt" ->
                        "Enter service name";

                case "create_credential.username_prompt" ->
                        "Enter username";

                case "create_credential.notes_prompt" ->
                        "Optional notes...";

                case "create_credential.cancel_button" ->
                        "Cancel";

                case "create_credential.empty_fields" ->
                        "Please complete all required fields.";

                default -> throw new IllegalArgumentException(
                        "Unknown message key: " + key
                );
            };
        }

        return messageProvider.getMessage(key);
    }
}
