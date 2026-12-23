
package com.passwordmanager.presentation.javafx.controller;

import com.passwordmanager.application.service.CreateCredentialService;
import com.passwordmanager.application.service.DeleteCredentialService;
import com.passwordmanager.application.service.FindAllCredentialsService;
import com.passwordmanager.application.service.UpdateCredentialService;
import com.passwordmanager.application.service.VaultSession;
import com.passwordmanager.domain.model.Credential;
import com.passwordmanager.presentation.localization.LanguageManager;
import com.passwordmanager.presentation.localization.MessageProvider;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Controller responsible for managing the password space screen.
 *
 * <p>This controller represents the main workspace displayed after
 * the user successfully creates and unlocks a password vault.</p>
 *
 * <p>The controller receives the shared vault session, application
 * services and localization components through dependency injection.</p>
 *
 * <p>Credential passwords are never displayed directly in the list.</p>
 */
public class VaultController {

    /**
     * Label displaying the password space title.
     */
    @FXML
    private Label titleLabel;

    /**
     * Label displayed when no credentials are stored.
     */
    @FXML
    private Label emptyMessageLabel;

    /**
     * Label displaying the credentials section title.
     */
    @FXML
    private Label credentialsTitleLabel;

    /**
     * List displaying all stored credentials.
     */
    @FXML
    private ListView<Credential> credentialListView;

    /**
     * Button used to add a new credential.
     */
    @FXML
    private Button addCredentialButton;

    /**
     * Button used to edit the selected credential.
     */
    @FXML
    private Button editCredentialButton;

    /**
     * Button used to delete the selected credential.
     */
    @FXML
    private Button deleteCredentialButton;

    /**
     * Button used to reveal the selected credential password.
     */
    @FXML
    private Button viewPasswordButton;

    /**
     * Button used to return to the main application menu.
     */
    @FXML
    private Button backToMainMenuButton;

    /**
     * Shared session containing the unlocked vault state.
     */
    private VaultSession vaultSession;

    /**
     * Application service responsible for retrieving credentials.
     */
    private FindAllCredentialsService findAllCredentialsService;

    /**
     * Application service responsible for creating and saving credentials.
     */
    private CreateCredentialService createCredentialService;

    /**
     * Application service responsible for updating existing credentials.
     */
    private UpdateCredentialService updateCredentialService;

    /**
     * Application service responsible for deleting credentials.
     */
    private DeleteCredentialService deleteCredentialService;

    /**
     * Provides translated messages to the JavaFX interface.
     */
    private MessageProvider messageProvider;

    /**
     * Manages the language currently selected in the application.
     */
    private LanguageManager languageManager;

    /**
     * Action used to navigate back to the main application menu.
     */
    private Runnable mainMenuNavigation;

    /**
     * Action used to navigate to the credential creation screen.
     */
    private Runnable createCredentialNavigation;

    /**
     * Action used to navigate to the credential editing screen.
     *
     * <p>The selected credential is passed to the navigation action
     * so that the editing screen can display its current information.</p>
     */
    private Consumer<Credential> editCredentialNavigation;

    /**
     * Initializes the controller after its FXML components are loaded.
     */
    @FXML
    private void initialize() {

        // Configure the visual representation of each credential.
        configureCredentialList();

        // Configure the initial state of the action buttons.
        updateSelectionButtons();

        // Apply localized texts when the message provider is available.
        updateLocalizedTexts();

        // Update the screen according to the current vault session.
        updateScreen();
    }

    /**
     * Configures the shared vault session.
     *
     * @param vaultSession application-wide vault session
     * @throws NullPointerException if the supplied session is null
     */
    public void setVaultSession(VaultSession vaultSession) {

        this.vaultSession = Objects.requireNonNull(
                vaultSession,
                "Vault session must not be null."
        );

        updateScreen();
    }

    /**
     * Configures the application service used to retrieve credentials.
     *
     * @param findAllCredentialsService service used to retrieve credentials
     * @throws NullPointerException if the supplied service is null
     */
    public void setFindAllCredentialsService(
            FindAllCredentialsService findAllCredentialsService
    ) {

        this.findAllCredentialsService = Objects.requireNonNull(
                findAllCredentialsService,
                "Find all credentials service must not be null."
        );

        updateScreen();
    }

    /**
     * Injects the application service used to create credentials.
     *
     * @param createCredentialService service responsible for creating credentials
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
     * Injects the application service used to update credentials.
     *
     * @param updateCredentialService service responsible for updating credentials
     * @throws NullPointerException if the supplied service is null
     */
    public void setUpdateCredentialService(
            UpdateCredentialService updateCredentialService
    ) {

        this.updateCredentialService = Objects.requireNonNull(
                updateCredentialService,
                "UpdateCredentialService cannot be null."
        );
    }

    /**
     * Injects the application service used to delete credentials.
     *
     * @param deleteCredentialService service responsible for deleting credentials
     * @throws NullPointerException if the supplied service is null
     */
    public void setDeleteCredentialService(
            DeleteCredentialService deleteCredentialService
    ) {

        this.deleteCredentialService = Objects.requireNonNull(
                deleteCredentialService,
                "DeleteCredentialService cannot be null."
        );
    }

    /**
     * Injects the message provider into this controller.
     *
     * @param messageProvider shared localization component
     * @throws NullPointerException if the provider is null
     */
    public void setMessageProvider(MessageProvider messageProvider) {

        this.messageProvider = Objects.requireNonNull(
                messageProvider,
                "MessageProvider must not be null."
        );

        updateLocalizedTexts();
        updateScreen();
    }

    /**
     * Injects the shared language manager into this controller.
     *
     * <p>The controller listens for language changes and refreshes
     * all visible texts when another language is selected.</p>
     *
     * @param languageManager shared application language manager
     * @throws NullPointerException if the manager is null
     */
    public void setLanguageManager(LanguageManager languageManager) {

        this.languageManager = Objects.requireNonNull(
                languageManager,
                "LanguageManager must not be null."
        );

        // Listen for language changes across the application.
        this.languageManager.currentLanguageProperty().addListener(
                (observable, oldLanguage, newLanguage) -> {
                    updateLocalizedTexts();
                    updateScreen();
                }
        );

        // Apply the currently selected language.
        updateLocalizedTexts();
    }

    /**
     * Injects the navigation action used to return to the main menu.
     *
     * @param mainMenuNavigation navigation action
     * @throws NullPointerException if the action is null
     */
    public void setMainMenuNavigation(Runnable mainMenuNavigation) {

        this.mainMenuNavigation = Objects.requireNonNull(
                mainMenuNavigation,
                "Main menu navigation action must not be null."
        );
    }

    /**
     * Injects the navigation action used to open the credential creation screen.
     *
     * @param createCredentialNavigation navigation action
     * @throws NullPointerException if the action is null
     */
    public void setCreateCredentialNavigation(
            Runnable createCredentialNavigation
    ) {

        this.createCredentialNavigation = Objects.requireNonNull(
                createCredentialNavigation,
                "Create credential navigation action must not be null."
        );
    }

    /**
     * Injects the navigation action used to open the credential editing screen.
     *
     * @param editCredentialNavigation navigation action receiving the selected credential
     * @throws NullPointerException if the action is null
     */
    public void setEditCredentialNavigation(
            Consumer<Credential> editCredentialNavigation
    ) {

        this.editCredentialNavigation = Objects.requireNonNull(
                editCredentialNavigation,
                "Edit credential navigation action must not be null."
        );
    }

    /**
     * Configures how each credential is displayed in the list.
     *
     * <p>Each list item displays the service name, username and
     * optional notes. The credential password is never included.</p>
     *
     * <p>Text colors are updated according to the selection state.</p>
     */
    private void configureCredentialList() {

        if (credentialListView == null) {
            return;
        }

        // Configure the visual representation of each list item.
        credentialListView.setCellFactory(listView ->
                new ListCell<>() {

                    // Reusable components for each credential cell.
                    private final VBox credentialContainer = new VBox(5);

                    private final Label serviceLabel = new Label();

                    private final Label usernameLabel = new Label();

                    private final Label descriptionLabel = new Label();

                    {
                        // Configure the credential container.
                        credentialContainer.setSpacing(5);

                        // Configure the service name.
                        serviceLabel.setStyle(
                                "-fx-font-size: 16px; " +
                                        "-fx-font-weight: bold;"
                        );

                        // Configure the username.
                        usernameLabel.setStyle(
                                "-fx-font-size: 13px;"
                        );

                        // Configure optional notes.
                        descriptionLabel.setStyle(
                                "-fx-font-size: 12px;"
                        );

                        descriptionLabel.setWrapText(true);

                        // Add all labels to the credential container.
                        credentialContainer.getChildren().addAll(
                                serviceLabel,
                                usernameLabel,
                                descriptionLabel
                        );
                    }

                    @Override
                    protected void updateItem(
                            Credential credential,
                            boolean empty
                    ) {

                        super.updateItem(credential, empty);

                        // Clear the cell when it has no credential.
                        if (empty || credential == null) {
                            setText(null);
                            setGraphic(null);
                            setBackground(null);
                            return;
                        }

                        // Display the service name.
                        serviceLabel.setText(
                                credential.getService()
                        );

                        // Display the associated username.
                        usernameLabel.setText(
                                getMessage("vault.username")
                                        + ": "
                                        + credential.getUsername()
                        );

                        // Display optional notes when available.
                        boolean hasNotes = credential.getNotes() != null
                                && !credential.getNotes().isBlank();

                        descriptionLabel.setVisible(hasNotes);
                        descriptionLabel.setManaged(hasNotes);

                        if (hasNotes) {
                            descriptionLabel.setText(
                                    getMessage("vault.notes")
                                            + ": "
                                            + credential.getNotes()
                            );
                        } else {
                            descriptionLabel.setText("");
                        }

                        // Use the custom container as the list item graphic.
                        setText(null);
                        setGraphic(credentialContainer);

                        // Apply the appropriate text colors.
                        updateCredentialCellStyle();
                    }

                    /**
                     * Updates credential text colors according
                     * to the current selection state.
                     */
                    private void updateCredentialCellStyle() {

                        if (isSelected()) {

                            // Use dark orange for selected credentials.
                            serviceLabel.setTextFill(
                                    Color.web("#8C3B08")
                            );

                            usernameLabel.setTextFill(
                                    Color.web("#8C3B08")
                            );

                            descriptionLabel.setTextFill(
                                    Color.web("#8C3B08")
                            );

                        } else {

                            // Restore the default credential colors.
                            serviceLabel.setTextFill(
                                    Color.web("#0B2454")
                            );

                            usernameLabel.setTextFill(
                                    Color.web("#64748B")
                            );

                            descriptionLabel.setTextFill(
                                    Color.web("#64748B")
                            );
                        }
                    }

                    @Override
                    public void updateSelected(boolean selected) {

                        super.updateSelected(selected);

                        // Refresh the text colors when selection changes.
                        if (!isEmpty() && getItem() != null) {
                            updateCredentialCellStyle();
                        }
                    }
                }
        );

        // Listen for changes in the selected credential.
        credentialListView.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (observable, oldCredential, newCredential) ->
                                updateSelectionButtons()
                );
    }

    /**
     * Updates the screen according to the current vault session.
     *
     * <p>Credentials are retrieved only when the vault is unlocked
     * and the application service has been configured.</p>
     */
    private void updateScreen() {

        if (vaultSession != null && vaultSession.isUnlocked()) {
            loadCredentials();
        } else {
            clearCredentialList();
        }
    }

    /**
     * Retrieves all stored credentials and updates the list.
     */
    private void loadCredentials() {

        if (credentialListView == null
                || findAllCredentialsService == null
                || vaultSession == null
                || !vaultSession.isUnlocked()) {
            return;
        }

        List<Credential> credentials =
                findAllCredentialsService.execute();

        // Replace the current list with the retrieved credentials.
        credentialListView.setItems(
                FXCollections.observableArrayList(credentials)
        );

        boolean hasCredentials = !credentials.isEmpty();

        // Display the empty-state message when the list is empty.
        if (emptyMessageLabel != null) {
            emptyMessageLabel.setVisible(!hasCredentials);
            emptyMessageLabel.setManaged(!hasCredentials);
        }

        // Hide the list when there are no credentials to display.
        credentialListView.setVisible(hasCredentials);
        credentialListView.setManaged(hasCredentials);

        // Update the action buttons according to the selection.
        updateSelectionButtons();
    }

    /**
     * Clears the credential list when the vault is locked.
     */
    private void clearCredentialList() {

        if (credentialListView != null) {
            credentialListView.getItems().clear();
            credentialListView.setVisible(false);
            credentialListView.setManaged(false);
        }

        if (emptyMessageLabel != null) {
            emptyMessageLabel.setVisible(false);
            emptyMessageLabel.setManaged(false);
        }

        updateSelectionButtons();
    }

    /**
     * Enables or disables credential action buttons according
     * to whether a credential is currently selected.
     */
    private void updateSelectionButtons() {

        boolean credentialSelected =
                credentialListView != null
                        && credentialListView.getSelectionModel()
                        .getSelectedItem() != null;

        if (editCredentialButton != null) {
            editCredentialButton.setDisable(!credentialSelected);
        }

        if (deleteCredentialButton != null) {
            deleteCredentialButton.setDisable(!credentialSelected);
        }

        if (viewPasswordButton != null) {
            viewPasswordButton.setDisable(!credentialSelected);
        }
    }

    /**
     * Updates all static texts displayed on the password space screen.
     *
     * <p>Each text is retrieved using its corresponding localization key.</p>
     */
    private void updateLocalizedTexts() {

        if (titleLabel != null) {
            titleLabel.setText(
                    getMessage("vault.title")
            );
        }

        if (credentialsTitleLabel != null) {
            credentialsTitleLabel.setText(
                    getMessage("vault.credentials_title")
            );
        }

        if (emptyMessageLabel != null) {
            emptyMessageLabel.setText(
                    getMessage("vault.empty_message")
            );
        }

        if (addCredentialButton != null) {
            addCredentialButton.setText(
                    getMessage("vault.add_button")
            );
        }

        if (editCredentialButton != null) {
            editCredentialButton.setText(
                    getMessage("vault.edit_button")
            );
        }

        if (deleteCredentialButton != null) {
            deleteCredentialButton.setText(
                    getMessage("vault.delete_button")
            );
        }

        if (viewPasswordButton != null) {
            viewPasswordButton.setText(
                    getMessage("vault.view_password_button")
            );
        }

        if (backToMainMenuButton != null) {
            backToMainMenuButton.setText(
                    getMessage("vault.back_button")
            );
        }

        // Refresh list cells so their labels use the selected language.
        if (credentialListView != null) {
            credentialListView.refresh();
        }
    }

    /**
     * Retrieves a translated message.
     *
     * <p>If localization has not yet been initialized, the corresponding
     * English fallback message is returned.</p>
     *
     * @param key message resource key
     * @return translated message or fallback message
     */
    private String getMessage(String key) {

        if (messageProvider == null) {

            return switch (key) {
                case "vault.title" ->
                        "My Password Space";
                case "vault.credentials_title" ->
                        "Saved Credentials";
                case "vault.empty_message" ->
                        "No credentials saved yet.";
                case "vault.username" ->
                        "Username";
                case "vault.notes" ->
                        "Description";
                case "vault.add_button" ->
                        "Add Credential";
                case "vault.edit_button" ->
                        "Edit Credential";
                case "vault.delete_button" ->
                        "Delete Credential";
                case "vault.view_password_button" ->
                        "View Password";
                case "vault.back_button" ->
                        "Back to Main Menu";
                case "vault.password_dialog_title" ->
                        "Credential Password";
                case "vault.password_dialog_header" ->
                        "Saved password";
                case "vault.delete_confirmation_title" ->
                        "Delete Credential";
                case "vault.delete_confirmation_header" ->
                        "Are you sure you want to delete this credential?";
                case "vault.delete_confirmation_content" ->
                        "This action cannot be undone.";
                case "vault.delete_success" ->
                        "Credential deleted successfully.";
                case "vault.delete_error" ->
                        "Unable to delete the credential. Please try again.";
                default -> throw new IllegalArgumentException(
                        "Unknown message key: " + key
                );
            };
        }

        return messageProvider.getMessage(key);
    }

    /**
     * Handles the action triggered by the add credential button.
     *
     * @throws IllegalStateException if the required dependencies are missing
     */
    @FXML
    private void handleAddCredential() {

        if (createCredentialService == null) {
            throw new IllegalStateException(
                    "Create credential service has not been initialized."
            );
        }

        if (createCredentialNavigation == null) {
            throw new IllegalStateException(
                    "Create credential navigation has not been initialized."
            );
        }

        // Open the credential creation screen.
        createCredentialNavigation.run();
    }

    /**
     * Handles the action triggered by the edit credential button.
     *
     * @throws IllegalStateException if a required dependency is missing
     */
    @FXML
    private void handleEditCredential() {

        // Retrieve the credential currently selected in the list.
        Credential selectedCredential = credentialListView
                .getSelectionModel()
                .getSelectedItem();

        // Ensure that a credential has been selected.
        if (selectedCredential == null) {
            return;
        }

        // Ensure that the update service has been configured.
        if (updateCredentialService == null) {
            throw new IllegalStateException(
                    "Update credential service has not been initialized."
            );
        }

        // Ensure that the navigation action has been configured.
        if (editCredentialNavigation == null) {
            throw new IllegalStateException(
                    "Edit credential navigation has not been initialized."
            );
        }

        // Open the editing screen and pass the selected credential.
        editCredentialNavigation.accept(selectedCredential);
    }

    /**
     * Handles the action triggered by the delete credential button.
     *
     * <p>The user must confirm the deletion before the credential
     * is removed from persistent storage.</p>
     */
    @FXML
    private void handleDeleteCredential() {

        // Retrieve the credential currently selected in the list.
        Credential selectedCredential = credentialListView
                .getSelectionModel()
                .getSelectedItem();

        // Stop if no credential is selected.
        if (selectedCredential == null) {
            return;
        }

        // Ensure that the deletion service has been configured.
        if (deleteCredentialService == null) {
            throw new IllegalStateException(
                    "Delete credential service has not been initialized."
            );
        }

        // Ask the user to confirm the deletion.
        Alert confirmationDialog = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmationDialog.setTitle(
                getMessage("vault.delete_confirmation_title")
        );

        confirmationDialog.setHeaderText(
                getMessage("vault.delete_confirmation_header")
        );

        confirmationDialog.setContentText(
                getMessage("vault.delete_confirmation_content")
        );

        // Wait for the user's decision.
        Optional<ButtonType> result = confirmationDialog.showAndWait();

        // Stop when the user cancels or closes the dialog.
        if (result.isEmpty()
                || result.get() != ButtonType.OK) {
            return;
        }

        try {

            // Delete the selected credential through the application service.
            deleteCredentialService.execute(
                    selectedCredential.getId()
            );

            // Reload the list to reflect the deletion.
            loadCredentials();

            // Inform the user that the operation was successful.
            Alert successDialog = new Alert(
                    Alert.AlertType.INFORMATION
            );

            successDialog.setTitle(
                    getMessage("vault.delete_confirmation_title")
            );

            successDialog.setHeaderText(null);

            successDialog.setContentText(
                    getMessage("vault.delete_success")
            );

            successDialog.showAndWait();

        } catch (RuntimeException exception) {

            // Display a localized error if the deletion fails.
            Alert errorDialog = new Alert(
                    Alert.AlertType.ERROR
            );

            errorDialog.setTitle(
                    getMessage("vault.delete_confirmation_title")
            );

            errorDialog.setHeaderText(null);

            errorDialog.setContentText(
                    getMessage("vault.delete_error")
            );

            errorDialog.showAndWait();
        }
    }

    /**
     * Handles the action triggered by the view password button.
     *
     * <p>The selected credential password is displayed in a separate
     * information dialog and is not added to the credential list.</p>
     */
    @FXML
    private void handleViewPassword() {

        // Retrieve the credential currently selected in the list.
        Credential selectedCredential = credentialListView
                .getSelectionModel()
                .getSelectedItem();

        // Stop if no credential is selected.
        if (selectedCredential == null) {
            return;
        }

        // Create an information dialog to display the selected password.
        Alert passwordDialog = new Alert(Alert.AlertType.INFORMATION);

        // Configure the dialog texts.
        passwordDialog.setTitle(
                getMessage("vault.password_dialog_title")
        );

        passwordDialog.setHeaderText(
                getMessage("vault.password_dialog_header")
        );

        // Display the selected password.
        passwordDialog.setContentText(
                selectedCredential.getPassword()
        );

        // Show the dialog and wait until the user closes it.
        passwordDialog.showAndWait();
    }

    /**
     * Handles the action triggered by the back to main menu button.
     *
     * <p>The vault session is locked before navigating away from
     * the password space.</p>
     *
     * @throws IllegalStateException if navigation has not been initialized
     */
    @FXML
    private void handleBackToMainMenu() {

        if (vaultSession != null) {
            vaultSession.lock();
        }

        if (mainMenuNavigation == null) {
            throw new IllegalStateException(
                    "Main menu navigation has not been initialized."
            );
        }

        mainMenuNavigation.run();
    }
}
