
package com.passwordmanager.presentation.javafx.controller;

import com.passwordmanager.application.service.CreateCredentialService;
import com.passwordmanager.domain.model.Credential;
import com.passwordmanager.presentation.localization.LanguageManager;
import com.passwordmanager.presentation.localization.MessageProvider;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.Duration;

import java.util.Objects;

/**
 * Controller responsible for managing the credential creation screen.
 *
 * <p>This controller coordinates the user interface interactions
 * required to create and save a new credential.</p>
 *
 * <p>Credential creation is delegated to {@link CreateCredentialService},
 * while domain validation remains the responsibility of the
 * {@link Credential} entity.</p>
 *
 * <p>Visible messages are retrieved through {@link MessageProvider}
 * so that the screen supports the application's selected language.</p>
 */
public class CreateCredentialController {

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
    private TextArea notesArea;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    /**
     * Application service responsible for creating credentials.
     */
    private CreateCredentialService createCredentialService;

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

        // Clear any initial status message.
        clearStatus();

        // Initialize all visible texts.
        updateLocalizedTexts();
    }

    /**
     * Configures the application service used by this controller.
     *
     * @param createCredentialService service responsible for credential creation
     * @throws NullPointerException if the supplied service is null
     */
    public void setCreateCredentialService(
            CreateCredentialService createCredentialService
    ) {

        this.createCredentialService = Objects.requireNonNull(
                createCredentialService,
                "Create credential service must not be null."
        );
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
     * Configures the navigation callback used to return to the password space.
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
            titleLabel.setText(getMessage("create_credential.title"));
        }

        if (descriptionLabel != null) {
            descriptionLabel.setText(
                    getMessage("create_credential.description")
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
                    getMessage("create_credential.password_prompt")
            );
        }

        if (notesArea != null) {
            notesArea.setPromptText(
                    getMessage("create_credential.notes_prompt")
            );
        }

        if (saveButton != null) {
            saveButton.setText(
                    getMessage("create_credential.save_button")
            );
        }

        if (cancelButton != null) {
            cancelButton.setText(
                    getMessage("create_credential.cancel_button")
            );
        }
    }

    /**
     * Handles the credential creation action.
     *
     * <p>Required input fields are checked before delegating the operation
     * to the application service.</p>
     *
     * <p>After successful creation, a green confirmation message is displayed
     * briefly before returning to the password space screen.</p>
     */
    @FXML
    private void handleSaveCredential() {

        // Prevent additional operations if the service is unavailable.
        if (createCredentialService == null) {
            showStatus(getMessage("create_credential.service_error"), false);
            return;
        }

        // Retrieve the entered information.
        String service = serviceField.getText();
        String username = usernameField.getText();
        String password = passwordField.getText();
        String notes = notesArea.getText();

        // Reject missing required information.
        if (service == null || service.isBlank()
                || username == null || username.isBlank()
                || password == null || password.isBlank()) {

            showStatus(getMessage("create_credential.empty_fields"), false);
            return;
        }

        try {

            // Delegate credential creation and persistence
            // to the application service.
            createCredentialService.execute(
                    service,
                    username,
                    password,
                    notes
            );

            // Clear sensitive and non-sensitive form information.
            clearFields();

            // Display the success message using the success color.
            showStatus(getMessage("create_credential.success"), true);

            // Disable the save button to prevent duplicate submissions.
            saveButton.setDisable(true);

            // Wait briefly so the user can read the confirmation message.
            PauseTransition pause = new PauseTransition(
                    Duration.seconds(1.2)
            );

            pause.setOnFinished(event -> {

                // Restore the button state before leaving the screen.
                saveButton.setDisable(false);

                // Return to the password space screen.
                if (cancelNavigation != null) {
                    cancelNavigation.run();
                }
            });

            pause.play();

        } catch (IllegalArgumentException exception) {

            // Display domain validation errors.
            showStatus(exception.getMessage(), false);

        } catch (RuntimeException exception) {

            // Display a generic message for unexpected persistence errors.
            showStatus(
                    getMessage("create_credential.persistence_error"),
                    false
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

        // Clear the service name.
        serviceField.clear();

        // Clear the username.
        usernameField.clear();

        // Clear the password.
        passwordField.clear();

        // Clear the optional description.
        notesArea.clear();
    }

    /**
     * Clears the status message and its inline color.
     */
    private void clearStatus() {

        if (statusLabel != null) {
            statusLabel.setText("");
            statusLabel.setStyle("");
        }
    }

    /**
     * Displays a message using a color that indicates its result.
     *
     * @param message message to display
     * @param success true for success messages, false for error messages
     */
    private void showStatus(String message, boolean success) {

        if (statusLabel != null) {

            statusLabel.setText(message);

            // Use green for successful operations and red for errors.
            statusLabel.setStyle(
                    success
                            ? "-fx-text-fill: #2e7d32;"
                            : "-fx-text-fill: #c62828;"
            );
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

                case "create_credential.title" ->
                        "Add Credential";

                case "create_credential.description" ->
                        "Enter the account information you want to save.";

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

                case "create_credential.password_prompt" ->
                        "Enter password";

                case "create_credential.notes_prompt" ->
                        "Optional notes...";

                case "create_credential.save_button" ->
                        "Save Credential";

                case "create_credential.cancel_button" ->
                        "Cancel";

                case "create_credential.empty_fields" ->
                        "Please complete all required fields.";

                case "create_credential.success" ->
                        "Credential saved successfully.";

                case "create_credential.service_error" ->
                        "Application service is not initialized.";

                case "create_credential.persistence_error" ->
                        "Unable to save the credential. Please try again.";

                default -> throw new IllegalArgumentException(
                        "Unknown message key: " + key
                );
            };
        }

        return messageProvider.getMessage(key);
    }
}
