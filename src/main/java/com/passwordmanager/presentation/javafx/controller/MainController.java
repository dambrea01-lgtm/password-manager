
package com.passwordmanager.presentation.javafx.controller;

// Import JavaFX classes used by the controller.
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;

// Import the application service.
import com.passwordmanager.application.service.VaultService;

// Import the language enumeration.
import com.passwordmanager.domain.model.Language;

// Import localization components.
import com.passwordmanager.presentation.localization.LanguageManager;
import com.passwordmanager.presentation.localization.MessageProvider;

// Import Objects to validate injected dependencies.
import java.util.Objects;

/**
 * Controller responsible for handling interactions with the main view.
 *
 * <p>This class acts as the communication layer between the JavaFX
 * interface and the application layer.</p>
 *
 * <p>It delegates application operations to VaultService and must not
 * contain persistence or business rules.</p>
 *
 * <p>The application service and localization dependencies are provided
 * externally through dependency injection.</p>
 */
public class MainController {

    /**
     * Label displaying the main application title.
     */
    @FXML
    private Label applicationTitleLabel;

    /**
     * Label displaying the application subtitle.
     */
    @FXML
    private Label applicationSubtitleLabel;

    /**
     * Label displaying the welcome message.
     */
    @FXML
    private Label welcomeLabel;

    /**
     * Label used to display the application's status.
     */
    @FXML
    private Label statusLabel;

    /**
     * Button used to start the password space creation process.
     */
    @FXML
    private Button createVaultButton;

    /**
     * Button used to start the password space unlocking process.
     */
    @FXML
    private Button unlockVaultButton;

    /**
     * Button used to start the password space deletion process.
     */
    @FXML
    private Button deleteVaultButton;

    /**
     * Button used to close the application.
     */
    @FXML
    private Button exitButton;

    /**
     * ComboBox used to select the application language.
     */
    @FXML
    private ComboBox<Language> languageComboBox;

    /**
     * Application service used to access password space functionality.
     */
    private VaultService vaultService;

    /**
     * Provides translated messages to the JavaFX interface.
     */
    private MessageProvider messageProvider;

    /**
     * Manages the language currently selected in the application.
     */
    private LanguageManager languageManager;

    /**
     * Action used to navigate to the password space creation screen.
     */
    private Runnable createVaultNavigation;

    /**
     * Action used to navigate to the password space unlocking screen.
     */
    private Runnable unlockVaultNavigation;

    /**
     * Action used to navigate to the password space deletion screen.
     */
    private Runnable deleteVaultNavigation;

    /**
     * Initializes the controller after its FXML elements are injected.
     *
     * <p>JavaFX automatically invokes this method during FXML loading.</p>
     */
    @FXML
    private void initialize() {

        // Display a temporary message while the application is being configured.
        if (statusLabel != null) {
            statusLabel.setText("Initializing application...");
        }

        // Hide all password space action buttons until the status is checked.
        setButtonVisibility(false, false, false);
    }

    /**
     * Injects the application service into this controller.
     *
     * @param vaultService the configured application service
     * @throws IllegalArgumentException if vaultService is null
     */
    public void setVaultService(VaultService vaultService) {

        if (vaultService == null) {
            throw new IllegalArgumentException(
                    "VaultService must not be null."
            );
        }

        this.vaultService = vaultService;

        // Update the interface according to the current password space state.
        updateVaultStatus();
    }

    /**
     * Injects the message provider into this controller.
     *
     * @param messageProvider the shared localization component
     * @throws NullPointerException if messageProvider is null
     */
    public void setMessageProvider(MessageProvider messageProvider) {

        this.messageProvider = Objects.requireNonNull(
                messageProvider,
                "MessageProvider must not be null."
        );

        // Refresh all localized texts.
        updateLocalizedTexts();

        // Refresh the status message if the application service is ready.
        if (vaultService != null) {
            updateVaultStatus();
        }
    }

    /**
     * Injects the shared language manager into this controller.
     *
     * <p>The language selector is initialized after receiving
     * the shared language manager.</p>
     *
     * @param languageManager the shared application language manager
     * @throws NullPointerException if languageManager is null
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

                    if (vaultService != null) {
                        updateVaultStatus();
                    }
                }
        );

        // Initialize the language selector using the shared manager.
        initializeLanguageSelector();

        // Apply the currently selected language.
        updateLocalizedTexts();
    }

    /**
     * Initializes the language selector and its available options.
     *
     * <p>The currently selected language is obtained from the shared
     * LanguageManager. When the user selects another language,
     * the manager is updated immediately.</p>
     */
    private void initializeLanguageSelector() {

        // Stop if the ComboBox has not been injected by FXML.
        if (languageComboBox == null) {
            return;
        }

        // Populate the selector with all supported languages.
        languageComboBox.setItems(
                FXCollections.observableArrayList(Language.values())
        );

        // Configure the language names displayed in the dropdown.
        languageComboBox.setCellFactory(listView -> new ListCell<>() {

            @Override
            protected void updateItem(Language language, boolean empty) {
                super.updateItem(language, empty);

                if (empty || language == null) {
                    setText(null);
                } else {
                    setText(getLanguageDisplayName(language));
                }
            }
        });

        // Configure the selected language display.
        languageComboBox.setButtonCell(new ListCell<>() {

            @Override
            protected void updateItem(Language language, boolean empty) {
                super.updateItem(language, empty);

                if (empty || language == null) {
                    setText(null);
                } else {
                    setText(getLanguageDisplayName(language));
                }
            }
        });

        // Display the language currently configured in the application.
        languageComboBox.setValue(
                languageManager.getCurrentLanguage()
        );

        // Listen for changes made by the user.
        languageComboBox.valueProperty().addListener(
                (observable, oldLanguage, newLanguage) -> {

                    if (newLanguage == null) {
                        return;
                    }

                    // Update the shared application language.
                    languageManager.setLanguage(newLanguage);
                }
        );
    }

    /**
     * Returns the display name associated with a language.
     *
     * @param language the language to display
     * @return the readable language name
     */
    private String getLanguageDisplayName(Language language) {

        return switch (language) {
            case ENGLISH -> "English";
            case SPANISH -> "Español";
        };
    }

    /**
     * Updates all static texts displayed on the main screen.
     *
     * <p>Each text is retrieved using its corresponding localization key.</p>
     */
    private void updateLocalizedTexts() {

        if (messageProvider == null) {
            return;
        }

        if (applicationTitleLabel != null) {
            applicationTitleLabel.setText(
                    getMessage("main.title")
            );
        }

        if (applicationSubtitleLabel != null) {
            applicationSubtitleLabel.setText(
                    getMessage("main.subtitle")
            );
        }

        if (welcomeLabel != null) {
            welcomeLabel.setText(
                    getMessage("main.welcome")
            );
        }

        if (createVaultButton != null) {
            createVaultButton.setText(
                    getMessage("main.create_button")
            );
        }

        if (unlockVaultButton != null) {
            unlockVaultButton.setText(
                    getMessage("main.unlock_button")
            );
        }

        if (deleteVaultButton != null) {
            deleteVaultButton.setText(
                    getMessage("main.delete_button")
            );
        }

        if (exitButton != null) {
            exitButton.setText(
                    getMessage("main.exit_button")
            );
        }

        if (languageComboBox != null) {
            languageComboBox.setPromptText(
                    getMessage("main.language_prompt")
            );
        }
    }

    /**
     * Injects the navigation action used to open the password space creation screen.
     *
     * @param createVaultNavigation the navigation action
     * @throws NullPointerException if the action is null
     */
    public void setCreateVaultNavigation(Runnable createVaultNavigation) {

        this.createVaultNavigation = Objects.requireNonNull(
                createVaultNavigation,
                "Create password space navigation action must not be null."
        );
    }

    /**
     * Injects the navigation action used to open the password space unlocking screen.
     *
     * @param unlockVaultNavigation the navigation action
     * @throws NullPointerException if the action is null
     */
    public void setUnlockVaultNavigation(Runnable unlockVaultNavigation) {

        this.unlockVaultNavigation = Objects.requireNonNull(
                unlockVaultNavigation,
                "Unlock password space navigation action must not be null."
        );
    }

    /**
     * Injects the navigation action used to open the password space deletion screen.
     *
     * @param deleteVaultNavigation the navigation action
     * @throws NullPointerException if the action is null
     */
    public void setDeleteVaultNavigation(Runnable deleteVaultNavigation) {

        this.deleteVaultNavigation = Objects.requireNonNull(
                deleteVaultNavigation,
                "Delete password space navigation action must not be null."
        );
    }

    /**
     * Updates the status label and button visibility according
     * to the password space's existence.
     */
    private void updateVaultStatus() {

        boolean vaultExists = vaultService.vaultExists();

        if (vaultExists) {

            if (statusLabel != null) {
                statusLabel.setText(getMessage("main.vault_found"));
            }

            // Show the unlock and delete buttons when a vault exists.
            setButtonVisibility(false, true, true);

        } else {

            if (statusLabel != null) {
                statusLabel.setText(getMessage("main.vault_not_found"));
            }

            // Show only the creation button when no vault exists.
            setButtonVisibility(true, false, false);
        }
    }

    /**
     * Retrieves a translated message.
     *
     * <p>If localization has not yet been initialized, the corresponding
     * English fallback message is returned.</p>
     *
     * @param key the message resource key
     * @return the translated message or a fallback message
     */
    private String getMessage(String key) {

        if (messageProvider == null) {

            return switch (key) {
                case "main.title" ->
                        "Password Manager";
                case "main.subtitle" ->
                        "Securely manage your passwords and credentials.";
                case "main.welcome" ->
                        "Welcome to Password Manager";
                case "main.create_button" ->
                        "Create Password Space";
                case "main.unlock_button" ->
                        "Unlock Password Space";
                case "main.delete_button" ->
                        "Delete Password Space";
                case "main.exit_button" ->
                        "Exit";
                case "main.language_prompt" ->
                        "Language";
                case "main.vault_found" ->
                        "An existing password vault was found. Unlock it to continue.";
                case "main.vault_not_found" ->
                        "No password vault found. Create a new vault to get started.";
                default -> throw new IllegalArgumentException(
                        "Unknown message key: " + key
                );
            };
        }

        return messageProvider.getMessage(key);
    }

    /**
     * Handles the action triggered by the password space creation button.
     *
     * @throws IllegalStateException if the navigation action is not initialized
     */
    @FXML
    private void handleCreateVault() {

        if (createVaultNavigation == null) {
            throw new IllegalStateException(
                    "Password space navigation has not been initialized."
            );
        }

        createVaultNavigation.run();
    }

    /**
     * Handles the action triggered by the password space unlocking button.
     *
     * @throws IllegalStateException if the navigation action is not initialized
     */
    @FXML
    private void handleUnlockVault() {

        if (unlockVaultNavigation == null) {
            throw new IllegalStateException(
                    "Password space unlocking navigation has not been initialized."
            );
        }

        unlockVaultNavigation.run();
    }

    /**
     * Handles the action triggered by the password space deletion button.
     *
     * @throws IllegalStateException if the navigation action is not initialized
     */
    @FXML
    private void handleDeleteVault() {

        if (deleteVaultNavigation == null) {
            throw new IllegalStateException(
                    "Password space deletion navigation has not been initialized."
            );
        }

        deleteVaultNavigation.run();
    }

    /**
     * Handles the action triggered by the application exit button.
     *
     * <p>Terminates the JavaFX application through its lifecycle API.</p>
     */
    @FXML
    private void handleExit() {
        Platform.exit();
    }

    /**
     * Updates the visibility and layout management of all password space buttons.
     *
     * @param showCreateButton whether the creation button should be displayed
     * @param showUnlockButton whether the unlock button should be displayed
     * @param showDeleteButton whether the deletion button should be displayed
     */
    private void setButtonVisibility(
            boolean showCreateButton,
            boolean showUnlockButton,
            boolean showDeleteButton
    ) {

        if (createVaultButton != null) {
            createVaultButton.setVisible(showCreateButton);
            createVaultButton.setManaged(showCreateButton);
        }

        if (unlockVaultButton != null) {
            unlockVaultButton.setVisible(showUnlockButton);
            unlockVaultButton.setManaged(showUnlockButton);
        }

        if (deleteVaultButton != null) {
            deleteVaultButton.setVisible(showDeleteButton);
            deleteVaultButton.setManaged(showDeleteButton);
        }

        // The exit button is intentionally not affected by vault visibility.
    }

    /**
     * Returns the configured application service.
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

    /**
     * Returns the configured message provider.
     *
     * @return the configured MessageProvider
     * @throws IllegalStateException if the provider has not been injected
     */
    public MessageProvider getMessageProvider() {

        if (messageProvider == null) {
            throw new IllegalStateException(
                    "MessageProvider has not been initialized."
            );
        }

        return messageProvider;
    }

    /**
     * Returns the configured language manager.
     *
     * @return the configured LanguageManager
     * @throws IllegalStateException if the manager has not been injected
     */
    public LanguageManager getLanguageManager() {

        if (languageManager == null) {
            throw new IllegalStateException(
                    "LanguageManager has not been initialized."
            );
        }

        return languageManager;
    }
}
