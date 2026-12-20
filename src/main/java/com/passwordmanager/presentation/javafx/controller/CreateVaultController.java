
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
import java.util.List;
import java.util.Objects;

/**
 * Controller responsible for managing the password space creation screen.
 *
 * <p>This controller coordinates the user interface interactions required
 * to create a password space. It manages password input, confirmation,
 * visibility toggles, password requirement indicators and validation
 * feedback.</p>
 *
 * <p>Business validation rules are delegated to {@link VaultService},
 * keeping the presentation layer independent of the validation
 * implementation.</p>
 *
 * <p>User-facing messages are retrieved through {@link MessageProvider}
 * so that the screen can display the currently selected language.</p>
 */
public class CreateVaultController {

    @FXML
    private Label titleLabel;

    @FXML
    private Label descriptionLabel;

    @FXML
    private Label requirementsTitleLabel;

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

    @FXML
    private Tooltip masterPasswordTooltip;

    @FXML
    private Tooltip confirmPasswordTooltip;

    /**
     * Application service responsible for password space operations
     * and master password validation.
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
     * Navigation callback used to open the newly created password space.
     */
    private Runnable vaultNavigation;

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

        // Initialize the requirement indicators.
        resetPasswordRequirements();

        // Display the initial eye icons.
        updateVisibilityIcons();
    }

    /**
     * Configures the application service used by this controller.
     *
     * @param vaultService service responsible for password space operations
     * @throws IllegalArgumentException if the supplied service is null
     */
    public void setVaultService(VaultService vaultService) {

        // Reject null dependencies to prevent an invalid controller state.
        if (vaultService == null) {
            throw new IllegalArgumentException(
                    "Vault service must not be null."
            );
        }

        this.vaultService = vaultService;

        // Refresh the indicators after the service becomes available.
        updatePasswordRequirements();
    }

    /**
     * Configures the message provider used by this controller.
     *
     * @param messageProvider provider responsible for retrieving translations
     * @throws NullPointerException if the supplied provider is null
     */
    public void setMessageProvider(MessageProvider messageProvider) {

        // Store the shared localization component.
        this.messageProvider = Objects.requireNonNull(
                messageProvider,
                "Message provider must not be null."
        );

        // Refresh all localized texts.
        updateLocalizedTexts();
    }

    /**
     * Configures the shared language manager.
     *
     * <p>A listener is registered so that all visible texts are refreshed
     * whenever the selected language changes.</p>
     *
     * @param languageManager shared application language manager
     * @throws NullPointerException if the supplied manager is null
     */
    public void setLanguageManager(LanguageManager languageManager) {

        this.languageManager = Objects.requireNonNull(
                languageManager,
                "Language manager must not be null."
        );

        // Refresh the screen using the currently selected language.
        updateLocalizedTexts();

        // Observe future language changes.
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

        // Validate the callback before storing it.
        if (cancelNavigation == null) {
            throw new IllegalArgumentException(
                    "Cancel navigation must not be null."
            );
        }

        this.cancelNavigation = cancelNavigation;
    }

    /**
     * Configures the navigation callback used after successful vault creation.
     *
     * @param vaultNavigation action that opens the password space screen
     * @throws IllegalArgumentException if the callback is null
     */
    public void setVaultNavigation(Runnable vaultNavigation) {

        // Validate the callback before storing it.
        if (vaultNavigation == null) {
            throw new IllegalArgumentException(
                    "Vault navigation must not be null."
            );
        }

        this.vaultNavigation = vaultNavigation;
    }

    /**
     * Updates all visible screen texts using the currently selected language.
     *
     * <p>Password requirement indicators retain their current validation
     * state and colors while their descriptions are translated.</p>
     */
    private void updateLocalizedTexts() {

        // Update the screen title and description.
        if (titleLabel != null) {
            titleLabel.setText(getMessage("create_vault.title"));
        }

        if (descriptionLabel != null) {
            descriptionLabel.setText(
                    getMessage("create_vault.description")
            );
        }

        // Update the password requirements section title.
        if (requirementsTitleLabel != null) {
            requirementsTitleLabel.setText(
                    getMessage("create_vault.requirements_title")
            );
        }

        // Update password input placeholders when the controls are available.
        String masterPasswordPrompt =
                getMessage("create_vault.master_password");

        if (masterPasswordField != null) {
            masterPasswordField.setPromptText(masterPasswordPrompt);
        }

        if (masterPasswordVisibleField != null) {
            masterPasswordVisibleField.setPromptText(masterPasswordPrompt);
        }

        String confirmPasswordPrompt =
                getMessage("create_vault.confirm_password");

        if (confirmPasswordField != null) {
            confirmPasswordField.setPromptText(confirmPasswordPrompt);
        }

        if (confirmPasswordVisibleField != null) {
            confirmPasswordVisibleField.setPromptText(confirmPasswordPrompt);
        }

        // Update the password visibility tooltips.
        if (masterPasswordTooltip != null) {
            masterPasswordTooltip.setText(
                    getMessage("create_vault.master_password_tooltip")
            );
        }

        if (confirmPasswordTooltip != null) {
            confirmPasswordTooltip.setText(
                    getMessage("create_vault.confirm_password_tooltip")
            );
        }

        // Update the action buttons.
        if (createButton != null) {
            createButton.setText(
                    getMessage("create_vault.create_button")
            );
        }

        if (cancelButton != null) {
            cancelButton.setText(
                    getMessage("create_vault.cancel_button")
            );
        }

        // Refresh requirement descriptions only when the application service
        // is available. Otherwise, preserve the current indicator state.
        if (vaultService != null) {
            updatePasswordRequirements();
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

        // Refresh the icons and password requirement indicators.
        updateVisibilityIcons();
        updatePasswordRequirements();
    }

    /**
     * Toggles the visibility of the password confirmation.
     */
    @FXML
    private void handleToggleConfirmPasswordVisibility() {

        if (confirmPasswordVisible) {

            // Restore the masked confirmation field.
            confirmPasswordField.setText(
                    confirmPasswordVisibleField.getText()
            );

            confirmPasswordField.setVisible(true);
            confirmPasswordField.setManaged(true);

            confirmPasswordVisibleField.setVisible(false);
            confirmPasswordVisibleField.setManaged(false);

            confirmPasswordVisible = false;

        } else {

            // Copy the confirmation value into the visible text field.
            confirmPasswordVisibleField.setText(
                    confirmPasswordField.getText()
            );

            confirmPasswordVisibleField.setVisible(true);
            confirmPasswordVisibleField.setManaged(true);

            confirmPasswordField.setVisible(false);
            confirmPasswordField.setManaged(false);

            confirmPasswordVisible = true;
        }

        // Update the confirmation visibility icon.
        updateVisibilityIcons();
    }

    /**
     * Updates the visibility icons according to the current password
     * visibility states.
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
     * compares the original validation messages, independently of the
     * language displayed to the user.</p>
     */
    private void updatePasswordRequirements() {

        // Do not validate until the application service is available.
        if (vaultService == null) {
            return;
        }

        // Use a temporary character array instead of retaining password data.
        char[] password = getMasterPasswordText().toCharArray();

        try {

            // Retrieve validation errors from the application layer.
            List<String> errors =
                    vaultService.getMasterPasswordValidationErrors(password);

            // Update the minimum length requirement.
            updateRequirement(
                    lengthRequirementLabel,
                    errors,
                    "Master password must contain at least 16 characters.",
                    "create_vault.requirement_length"
            );

            // Update the uppercase letter requirement.
            updateRequirement(
                    uppercaseRequirementLabel,
                    errors,
                    "Master password must contain at least one uppercase letter (A-Z).",
                    "create_vault.requirement_uppercase"
            );

            // Update the lowercase letter requirement.
            updateRequirement(
                    lowercaseRequirementLabel,
                    errors,
                    "Master password must contain at least one lowercase letter (a-z).",
                    "create_vault.requirement_lowercase"
            );

            // Update the numeric character requirement.
            updateRequirement(
                    digitRequirementLabel,
                    errors,
                    "Master password must contain at least one digit (0-9).",
                    "create_vault.requirement_digit"
            );

            // Update the symbol requirement.
            updateRequirement(
                    symbolRequirementLabel,
                    errors,
                    "Master password must contain at least one symbol (e.g. @, _, !, #, $, %, &, *).",
                    "create_vault.requirement_symbol"
            );

            // Update the whitespace requirement.
            updateRequirement(
                    whitespaceRequirementLabel,
                    errors,
                    "Master password must not start or end with whitespace.",
                    "create_vault.requirement_whitespace"
            );

        } finally {

            // Clear the temporary password array after validation.
            Arrays.fill(password, '\0');
        }
    }

    /**
     * Updates the visual state of an individual password requirement.
     *
     * @param label label associated with the requirement
     * @param errors validation errors returned by the application service
     * @param errorMessage original validation message
     * @param translationKey key used to retrieve the translated description
     */
    private void updateRequirement(
            Label label,
            List<String> errors,
            String errorMessage,
            String translationKey
    ) {

        // Ignore components that have not been injected.
        if (label == null) {
            return;
        }

        // A requirement is fulfilled when its error is absent.
        boolean fulfilled = !errors.contains(errorMessage);

        // Retrieve the translated description or its English fallback.
        String description = getMessage(translationKey);

        if (fulfilled) {

            // Display fulfilled requirements in green.
            label.setText("✓ " + description);
            label.setStyle("-fx-text-fill: green;");

        } else if (failedPasswordValidationAttempts >= 1) {

            // Display unmet requirements in red after the first attempt.
            label.setText("✗ " + description);
            label.setStyle("-fx-text-fill: red;");

        } else {

            // Keep unmet requirements neutral before the first attempt.
            label.setText("○ " + description);
            label.setStyle("-fx-text-fill: grey;");
        }
    }

    /**
     * Resets all password requirement indicators to their neutral state.
     */
    private void resetPasswordRequirements() {

        // Reset the minimum length requirement.
        resetRequirement(
                lengthRequirementLabel,
                "create_vault.requirement_length",
                "At least 16 characters."
        );

        // Reset the uppercase requirement.
        resetRequirement(
                uppercaseRequirementLabel,
                "create_vault.requirement_uppercase",
                "At least one uppercase letter (A-Z)."
        );

        // Reset the lowercase requirement.
        resetRequirement(
                lowercaseRequirementLabel,
                "create_vault.requirement_lowercase",
                "At least one lowercase letter (a-z)."
        );

        // Reset the numeric character requirement.
        resetRequirement(
                digitRequirementLabel,
                "create_vault.requirement_digit",
                "At least one digit (0-9)."
        );

        // Reset the symbol requirement.
        resetRequirement(
                symbolRequirementLabel,
                "create_vault.requirement_symbol",
                "At least one symbol."
        );

        // Reset the whitespace requirement.
        resetRequirement(
                whitespaceRequirementLabel,
                "create_vault.requirement_whitespace",
                "No whitespace at the beginning or end."
        );
    }

    /**
     * Resets an individual requirement label.
     *
     * @param label requirement label to reset
     * @param translationKey translation key for the requirement
     * @param fallbackDescription English description used before injection
     */
    private void resetRequirement(
            Label label,
            String translationKey,
            String fallbackDescription
    ) {

        // Ignore components that have not been injected.
        if (label == null) {
            return;
        }

        // Use the fallback description until localization is available.
        String description = messageProvider == null
                ? fallbackDescription
                : getMessage(translationKey);

        // Restore the neutral indicator state.
        label.setText("○ " + description);
        label.setStyle("-fx-text-fill: grey;");
    }

    /**
     * Handles the password space creation action.
     */
    @FXML
    private void handleCreateVault() {

        // Verify that the application service has been initialized.
        if (vaultService == null) {
            showStatus(getMessage("create_vault.service_error"));
            return;
        }

        // Activate validation feedback from the first creation attempt.
        failedPasswordValidationAttempts++;

        updatePasswordRequirements();

        // Retrieve the values from the currently active input controls.
        String masterPasswordText = getMasterPasswordText();
        String confirmationPasswordText = getConfirmPasswordText();

        // Reject empty password fields.
        if (masterPasswordText.isEmpty()
                || confirmationPasswordText.isEmpty()) {

            showStatus(getMessage("create_vault.empty_fields"));
            return;
        }

        // Ensure that both password values match.
        if (!masterPasswordText.equals(confirmationPasswordText)) {

            showStatus(getMessage("create_vault.password_mismatch"));
            return;
        }

        // Convert the master password into a temporary character array.
        char[] masterPassword = masterPasswordText.toCharArray();

        try {

            // Retrieve password validation errors.
            List<String> errors =
                    vaultService.getMasterPasswordValidationErrors(
                            masterPassword
                    );

            if (!errors.isEmpty()) {

                // Refresh the requirement indicators after validation fails.
                updatePasswordRequirements();

                // Preserve the original validation messages for diagnosis.
                showStatus(String.join(" ", errors));

                return;
            }

            // Delegate password space creation to the application service.
            vaultService.createVault(masterPassword);

            // Unlock the newly created vault using the shared session.
            vaultService.unlockVault(masterPassword);

            // Clear password inputs and restore their initial visibility.
            clearPasswordFields();

            // Navigate to the password space screen when navigation
            // has been configured by the application.
            if (vaultNavigation != null) {
                vaultNavigation.run();
            } else {
                // Preserve standalone controller behavior during unit tests.
                showStatus(getMessage("create_vault.success"));
            }

        } catch (UncheckedIOException exception) {

            // Display a user-friendly persistence error.
            showStatus(getMessage("create_vault.persistence_error"));

        } catch (IllegalArgumentException | IllegalStateException exception) {

            // Display the application validation or state error.
            showStatus(exception.getMessage());

        } finally {

            // Clear the temporary password array from memory.
            Arrays.fill(masterPassword, '\0');
        }
    }

    /**
     * Clears all password fields and restores their initial visibility state.
     */
    private void clearPasswordFields() {

        // Clear both master password controls.
        masterPasswordField.clear();
        masterPasswordVisibleField.clear();

        // Clear both confirmation controls.
        confirmPasswordField.clear();
        confirmPasswordVisibleField.clear();

        // Restore the initial visibility states.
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

        // Restore the initial visibility icons.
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

        // Update the label only when the FXML component is available.
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }

    /**
     * Retrieves a translated message or an English fallback.
     *
     * <p>When the message provider has not yet been injected, this method
     * returns the corresponding English message. This also allows the
     * controller to operate correctly in isolated unit tests.</p>
     *
     * @param key translation key
     * @return translated message or English fallback
     */
    private String getMessage(String key) {

        // Use English fallback messages when localization is unavailable.
        if (messageProvider == null) {

            return switch (key) {

                // Screen texts.
                case "create_vault.title" ->
                        "Password Space Creation";

                case "create_vault.description" ->
                        "Choose a master password to protect your password space.";

                case "create_vault.requirements_title" ->
                        "PASSWORD REQUIREMENTS";

                case "create_vault.master_password" ->
                        "Master Password";

                case "create_vault.confirm_password" ->
                        "Confirm Master Password";

                case "create_vault.master_password_tooltip" ->
                        "Show or hide master password.";

                case "create_vault.confirm_password_tooltip" ->
                        "Show or hide confirmation password.";

                case "create_vault.create_button" ->
                        "Create Password Space";

                case "create_vault.cancel_button" ->
                        "Cancel";

                // Password requirement descriptions.
                case "create_vault.requirement_length" ->
                        "At least 16 characters";

                case "create_vault.requirement_uppercase" ->
                        "At least one uppercase letter (A-Z)";

                case "create_vault.requirement_lowercase" ->
                        "At least one lowercase letter (a-z)";

                case "create_vault.requirement_digit" ->
                        "At least one digit (0-9)";

                case "create_vault.requirement_symbol" ->
                        "At least one symbol";

                case "create_vault.requirement_whitespace" ->
                        "No whitespace at the beginning or end";

                // Password space creation messages.
                case "create_vault.empty_fields" ->
                        "Please complete both password fields.";

                case "create_vault.password_mismatch" ->
                        "The passwords do not match.";

                case "create_vault.success" ->
                        "Vault created successfully.";

                case "create_vault.service_error" ->
                        "Application service is not initialized.";

                case "create_vault.persistence_error" ->
                        "Unable to create the vault. Please try again.";

                // Unknown keys must not silently return incorrect messages.
                default -> throw new IllegalArgumentException(
                        "Unknown message key: " + key
                );
            };
        }

        // Delegate translation to the shared localization component.
        return messageProvider.getMessage(key);
    }

    /**
     * Handles cancellation and returns to the main application screen.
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
