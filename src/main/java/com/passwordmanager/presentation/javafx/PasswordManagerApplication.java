
package com.passwordmanager.presentation.javafx;

// Import the JavaFX Application class.
import javafx.application.Application;

// Import Image to load the application window icon.
import javafx.scene.image.Image;

// Import FXMLLoader to load interfaces defined in FXML files.
import javafx.fxml.FXMLLoader;

// Import Parent to represent the root node of a loaded interface.
import javafx.scene.Parent;

// Import Scene to represent the visual contents of a JavaFX window.
import javafx.scene.Scene;

// Import Stage to represent the main application window.
import javafx.stage.Stage;

// Import URL to locate FXML resources.
import java.net.URL;

// Import IOException to handle FXML loading errors.
import java.io.IOException;

// Import the application factory and dependency container.
import com.passwordmanager.config.ApplicationFactory;
import com.passwordmanager.config.ApplicationDependencies;

// Import the application service.
import com.passwordmanager.application.service.VaultService;

// Import the domain model used when editing a credential.
import com.passwordmanager.domain.model.Credential;

// Import the language enumeration.
import com.passwordmanager.domain.model.Language;

// Import the controllers responsible for managing JavaFX screens.
import com.passwordmanager.presentation.javafx.controller.MainController;
import com.passwordmanager.presentation.javafx.controller.CreateVaultController;
import com.passwordmanager.presentation.javafx.controller.UnlockVaultController;
import com.passwordmanager.presentation.javafx.controller.DeleteVaultController;
import com.passwordmanager.presentation.javafx.controller.VaultController;
import com.passwordmanager.presentation.javafx.controller.CreateCredentialController;
import com.passwordmanager.presentation.javafx.controller.EditCredentialController;

// Import the shared localization components.
import com.passwordmanager.presentation.localization.LanguageManager;
import com.passwordmanager.presentation.localization.MessageProvider;

/**
 * Main entry point of the JavaFX desktop application.
 *
 * <p>This class is responsible for starting the JavaFX runtime,
 * creating the main application window and managing screen navigation.</p>
 *
 * <p>Application dependencies are created through
 * {@link ApplicationFactory}. This ensures that application services
 * and infrastructure components share the same dependencies.</p>
 *
 * <p>The class also initializes and shares the localization components
 * used by the JavaFX presentation layer.</p>
 *
 * <p>This class must not contain business rules or persistence logic.
 * Those responsibilities belong to the application and infrastructure
 * layers respectively.</p>
 */
public class PasswordManagerApplication extends Application {

    /**
     * Initial width of the main application window.
     */
    private static final double WINDOW_WIDTH = 1000;

    /**
     * Initial height of the main application window.
     */
    private static final double WINDOW_HEIGHT = 700;

    /**
     * Stores all application dependencies.
     *
     * <p>The dependency container is created once during application
     * initialization. Keeping it allows every screen to use the same
     * services and shared vault session.</p>
     */
    private ApplicationDependencies applicationDependencies;

    /**
     * Application service shared with the presentation layer.
     */
    private VaultService vaultService;

    /**
     * Stores the main application scene for navigation.
     */
    private Scene mainScene;

    /**
     * Manages the language currently selected in the application.
     */
    private LanguageManager languageManager;

    /**
     * Provides translated messages to the JavaFX presentation layer.
     */
    private MessageProvider messageProvider;

    /**
     * Initializes the application before the main window is displayed.
     *
     * <p>JavaFX calls this method once during application startup.
     * It creates the application dependency container and initializes
     * the language management components.</p>
     */
    @Override
    public void init() {

        // Create the complete application dependency container once.
        applicationDependencies = createApplicationDependencies();

        // Retrieve the VaultService from the shared dependency container.
        vaultService = applicationDependencies.vaultService();

        // Set English as the initial application language.
        languageManager = new LanguageManager(Language.ENGLISH);

        // Create the message provider using the shared language manager.
        messageProvider = new MessageProvider(languageManager);
    }

    /**
     * Creates the application dependency container.
     *
     * <p>This method can be overridden in tests to provide
     * test-specific application dependencies.</p>
     *
     * @return the configured application dependencies
     */
    protected ApplicationDependencies createApplicationDependencies() {
        return ApplicationFactory.createApplicationDependencies();
    }

    /**
     * Creates and displays the main application window.
     *
     * <p>JavaFX invokes this method after init().
     * The supplied Stage represents the primary desktop window.</p>
     *
     * @param primaryStage the primary application window
     * @throws Exception if the FXML interface cannot be loaded
     */
    @Override
    public void start(Stage primaryStage) throws Exception {

        // Locate the main FXML resource.
        URL fxmlResource = getClass().getResource(
                "/com/passwordmanager/presentation/javafx/view/main-view.fxml"
        );

        // Stop startup with a clear error if the FXML file cannot be found.
        if (fxmlResource == null) {
            throw new IllegalStateException(
                    "Main FXML view could not be found."
            );
        }

        // Create an FXMLLoader responsible for reading the FXML definition.
        FXMLLoader loader = new FXMLLoader(fxmlResource);

        // Load the FXML file and create the JavaFX component hierarchy.
        Parent root = loader.load();

        // Retrieve the controller associated with the loaded FXML file.
        MainController controller = loader.getController();

        // Configure the main screen controller and its navigation callbacks.
        configureMainController(controller, primaryStage);

        // Create and store the main scene.
        mainScene = new Scene(root);

        // Configure the main application window.
        primaryStage.setTitle("Password Manager");

        // Load and configure the application window icon.
        URL iconResource = getClass().getResource("/images/fingerprint.png");

        if (iconResource == null) {
            throw new IllegalStateException(
                    "Application icon could not be found."
            );
        }

        primaryStage.getIcons().add(
                new Image(iconResource.toExternalForm())
        );

        primaryStage.setScene(mainScene);

        // Set the initial window dimensions.
        primaryStage.setWidth(WINDOW_WIDTH);
        primaryStage.setHeight(WINDOW_HEIGHT);

        // Allow the user to resize the application window.
        primaryStage.setResizable(true);

        // Display the application window.
        primaryStage.show();
    }

    /**
     * Configures the main screen controller.
     *
     * <p>The application service and localization components are injected
     * into the controller. Navigation callbacks are also configured
     * for vault creation, unlocking and deletion.</p>
     *
     * @param controller main screen controller
     * @param primaryStage main application window
     */
    private void configureMainController(
            MainController controller,
            Stage primaryStage
    ) {

        // Inject the application service into the controller.
        controller.setVaultService(vaultService);

        // Inject the shared localization components.
        controller.setMessageProvider(messageProvider);
        controller.setLanguageManager(languageManager);

        // Configure navigation to the vault creation screen.
        controller.setCreateVaultNavigation(
                () -> {
                    try {
                        showCreateVaultScreen(primaryStage);
                    } catch (IOException exception) {
                        throw new IllegalStateException(
                                "Unable to open the vault creation screen.",
                                exception
                        );
                    }
                }
        );

        // Configure navigation to the vault unlocking screen.
        controller.setUnlockVaultNavigation(
                () -> {
                    try {
                        showUnlockVaultScreen(primaryStage);
                    } catch (IOException exception) {
                        throw new IllegalStateException(
                                "Unable to open the vault unlocking screen.",
                                exception
                        );
                    }
                }
        );

        // Configure navigation to the vault deletion screen.
        controller.setDeleteVaultNavigation(
                () -> {
                    try {
                        showDeleteVaultScreen(primaryStage);
                    } catch (IOException exception) {
                        throw new IllegalStateException(
                                "Unable to open the vault deletion screen.",
                                exception
                        );
                    }
                }
        );
    }

    /**
     * Returns the application service.
     *
     * @return the configured VaultService
     */
    public VaultService getVaultService() {
        return vaultService;
    }

    /**
     * Returns the language manager shared by the application.
     *
     * @return the application language manager
     */
    public LanguageManager getLanguageManager() {
        return languageManager;
    }

    /**
     * Returns the message provider used by the JavaFX interface.
     *
     * @return the application message provider
     */
    public MessageProvider getMessageProvider() {
        return messageProvider;
    }

    /**
     * Returns the application dependency container.
     *
     * @return the configured application dependencies
     */
    public ApplicationDependencies getApplicationDependencies() {
        return applicationDependencies;
    }

    /**
     * Standard Java application entry point.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Opens the main application screen.
     *
     * <p>The main interface is loaded again so that its button visibility
     * reflects the current vault state after an operation such as deletion.</p>
     *
     * @param primaryStage main application window
     * @throws IOException if the FXML view cannot be loaded
     */
    private void showMainScreen(Stage primaryStage) throws IOException {

        // Locate the main FXML resource.
        URL fxmlResource = getClass().getResource(
                "/com/passwordmanager/presentation/javafx/view/main-view.fxml"
        );

        // Stop navigation if the FXML file cannot be found.
        if (fxmlResource == null) {
            throw new IllegalStateException(
                    "Main FXML view could not be found."
            );
        }

        // Load a fresh instance of the main interface.
        FXMLLoader loader = new FXMLLoader(fxmlResource);
        Parent root = loader.load();

        // Retrieve the new main screen controller.
        MainController controller = loader.getController();

        // Configure its dependencies and navigation callbacks.
        configureMainController(controller, primaryStage);

        // Replace the stored main scene with the refreshed scene.
        mainScene = new Scene(root);

        // Display the refreshed main application screen.
        primaryStage.setTitle("Password Manager");
        primaryStage.setScene(mainScene);
    }

    /**
     * Opens the vault creation screen.
     *
     * <p>The existing VaultService instance is injected into the controller.
     * Navigation callbacks are configured to allow returning to the main
     * screen or opening the newly created password space.</p>
     *
     * @param primaryStage main application window
     * @throws IOException if the FXML view cannot be loaded
     */
    public void showCreateVaultScreen(Stage primaryStage) throws IOException {

        // Locate the vault creation FXML resource.
        URL fxmlResource = getClass().getResource(
                "/com/passwordmanager/presentation/javafx/view/create-vault-view.fxml"
        );

        // Stop navigation if the FXML file cannot be found.
        if (fxmlResource == null) {
            throw new IllegalStateException(
                    "Create vault FXML view could not be found."
            );
        }

        // Load the vault creation interface.
        FXMLLoader loader = new FXMLLoader(fxmlResource);
        Parent root = loader.load();

        // Retrieve the controller associated with the FXML view.
        CreateVaultController controller = loader.getController();

        // Inject the existing application service.
        controller.setVaultService(vaultService);

        // Inject the shared localization components.
        controller.setMessageProvider(messageProvider);
        controller.setLanguageManager(languageManager);

        // Configure the action used by the Cancel button.
        controller.setCancelNavigation(() -> {
            primaryStage.setTitle("Password Manager");
            primaryStage.setScene(mainScene);
        });

        // Configure navigation after successful vault creation.
        controller.setVaultNavigation(() -> {
            try {
                showVaultScreen(primaryStage);
            } catch (IOException exception) {
                throw new IllegalStateException(
                        "Unable to open the password space screen.",
                        exception
                );
            }
        });

        // Create the scene for the vault creation interface.
        Scene scene = new Scene(root);

        // Display the vault creation screen.
        primaryStage.setTitle("Create Password Vault");
        primaryStage.setScene(scene);
    }

    /**
     * Opens the vault unlocking screen.
     *
     * <p>The existing VaultService and shared localization components
     * are injected into the unlocking controller.</p>
     *
     * <p>Navigation callbacks allow the user to return to the main
     * screen or open the password space after successful authentication.</p>
     *
     * @param primaryStage main application window
     * @throws IOException if the FXML view cannot be loaded
     */
    public void showUnlockVaultScreen(Stage primaryStage) throws IOException {

        // Locate the vault unlocking FXML resource.
        URL fxmlResource = getClass().getResource(
                "/com/passwordmanager/presentation/javafx/view/unlock-vault-view.fxml"
        );

        // Stop navigation if the FXML file cannot be found.
        if (fxmlResource == null) {
            throw new IllegalStateException(
                    "Unlock vault FXML view could not be found."
            );
        }

        // Load the vault unlocking interface.
        FXMLLoader loader = new FXMLLoader(fxmlResource);
        Parent root = loader.load();

        // Retrieve the controller associated with the FXML view.
        UnlockVaultController controller = loader.getController();

        // Inject the existing application service.
        controller.setVaultService(vaultService);

        // Inject the shared localization components.
        controller.setMessageProvider(messageProvider);
        controller.setLanguageManager(languageManager);

        // Configure the action used by the Cancel button.
        controller.setCancelNavigation(() -> {
            primaryStage.setTitle("Password Manager");
            primaryStage.setScene(mainScene);
        });

        // Configure navigation after successful vault unlocking.
        controller.setVaultNavigation(() -> {
            try {
                showVaultScreen(primaryStage);
            } catch (IOException exception) {
                throw new IllegalStateException(
                        "Unable to open the password space screen.",
                        exception
                );
            }
        });

        // Create the scene for the vault unlocking interface.
        Scene scene = new Scene(root);

        // Display the vault unlocking screen.
        primaryStage.setTitle("Unlock Password Vault");
        primaryStage.setScene(scene);
    }

    /**
     * Opens the vault deletion screen.
     *
     * <p>The existing VaultService and shared localization components
     * are injected into the deletion controller.</p>
     *
     * <p>After cancellation or successful deletion, the main screen
     * is reloaded to reflect the current vault state.</p>
     *
     * @param primaryStage main application window
     * @throws IOException if the FXML view cannot be loaded
     */
    public void showDeleteVaultScreen(Stage primaryStage) throws IOException {

        // Locate the vault deletion FXML resource.
        URL fxmlResource = getClass().getResource(
                "/com/passwordmanager/presentation/javafx/view/delete-vault-view.fxml"
        );

        // Stop navigation if the FXML file cannot be found.
        if (fxmlResource == null) {
            throw new IllegalStateException(
                    "Delete vault FXML view could not be found."
            );
        }

        // Load the vault deletion interface.
        FXMLLoader loader = new FXMLLoader(fxmlResource);
        Parent root = loader.load();

        // Retrieve the controller associated with the FXML view.
        DeleteVaultController controller = loader.getController();

        // Inject the existing application service.
        controller.setVaultService(vaultService);

        // Inject the shared localization components.
        controller.setMessageProvider(messageProvider);
        controller.setLanguageManager(languageManager);

        // Configure navigation back to the refreshed main screen.
        controller.setCancelNavigation(() -> {
            try {
                showMainScreen(primaryStage);
            } catch (IOException exception) {
                throw new IllegalStateException(
                        "Unable to return to the main application screen.",
                        exception
                );
            }
        });

        // Create the scene for the vault deletion interface.
        Scene scene = new Scene(root);

        // Display the vault deletion screen.
        primaryStage.setTitle("Delete Password Vault");
        primaryStage.setScene(scene);
    }

    /**
     * Opens the password space screen.
     *
     * <p>The shared vault session, credential retrieval service,
     * credential creation service, credential update service,
     * credential deletion service and localization components
     * are injected into VaultController.</p>
     *
     * <p>Navigation callbacks are configured to open the credential
     * creation and editing screens or return to the main screen
     * after locking the vault session.</p>
     *
     * @param primaryStage main application window
     * @throws IOException if the FXML view cannot be loaded
     */
    public void showVaultScreen(Stage primaryStage) throws IOException {

        // Locate the password space FXML resource.
        URL fxmlResource = getClass().getResource(
                "/com/passwordmanager/presentation/javafx/view/vault-view.fxml"
        );

        // Stop navigation if the FXML file cannot be found.
        if (fxmlResource == null) {
            throw new IllegalStateException(
                    "Vault FXML view could not be found."
            );
        }

        // Load the password space interface.
        FXMLLoader loader = new FXMLLoader(fxmlResource);
        Parent root = loader.load();

        // Retrieve the controller associated with the FXML view.
        VaultController controller = loader.getController();

        // Inject the shared vault session from the dependency container.
        controller.setVaultSession(
                applicationDependencies.vaultSession()
        );

        // Inject the existing service used to retrieve saved credentials.
        controller.setFindAllCredentialsService(
                applicationDependencies.findAllCredentialsService()
        );

        // Inject the application service used to create credentials.
        controller.setCreateCredentialService(
                applicationDependencies.createCredentialService()
        );

        // Inject the application service used to update credentials.
        controller.setUpdateCredentialService(
                applicationDependencies.updateCredentialService()
        );

        // Inject the application service used to delete credentials.
        controller.setDeleteCredentialService(
                applicationDependencies.deleteCredentialService()
        );

        // Inject the shared localization components.
        controller.setMessageProvider(messageProvider);
        controller.setLanguageManager(languageManager);

        // Configure navigation back to the main application screen.
        controller.setMainMenuNavigation(() -> {
            try {
                showMainScreen(primaryStage);
            } catch (IOException exception) {
                throw new IllegalStateException(
                        "Unable to return to the main application screen.",
                        exception
                );
            }
        });

        // Configure navigation to the credential creation screen.
        controller.setCreateCredentialNavigation(() -> {
            try {
                showCreateCredentialScreen(primaryStage);
            } catch (IOException exception) {
                throw new IllegalStateException(
                        "Unable to open the credential creation screen.",
                        exception
                );
            }
        });

        // Configure navigation to the credential editing screen.
        controller.setEditCredentialNavigation(credential -> {
            try {
                showEditCredentialScreen(primaryStage, credential);
            } catch (IOException exception) {
                throw new IllegalStateException(
                        "Unable to open the credential editing screen.",
                        exception
                );
            }
        });

        // Create the scene for the password space.
        Scene scene = new Scene(root);

        // Display the password space screen.
        primaryStage.setTitle("My Password Space");
        primaryStage.setScene(scene);
    }

    /**
     * Opens the credential creation screen.
     *
     * <p>The credential creation service and shared localization
     * components are injected into CreateCredentialController.</p>
     *
     * <p>The Cancel button returns the user to the password space.</p>
     *
     * @param primaryStage main application window
     * @throws IOException if the FXML view cannot be loaded
     */
    public void showCreateCredentialScreen(Stage primaryStage) throws IOException {

        // Locate the credential creation FXML resource.
        URL fxmlResource = getClass().getResource(
                "/com/passwordmanager/presentation/javafx/view/create-credential-view.fxml"
        );

        // Stop navigation if the FXML file cannot be found.
        if (fxmlResource == null) {
            throw new IllegalStateException(
                    "Create credential FXML view could not be found."
            );
        }

        // Load the credential creation interface.
        FXMLLoader loader = new FXMLLoader(fxmlResource);
        Parent root = loader.load();

        // Retrieve the controller associated with the FXML view.
        CreateCredentialController controller = loader.getController();

        // Inject the existing credential creation service.
        controller.setCreateCredentialService(
                applicationDependencies.createCredentialService()
        );

        // Inject the shared localization components.
        controller.setMessageProvider(messageProvider);
        controller.setLanguageManager(languageManager);

        // Configure navigation back to the password space.
        controller.setCancelNavigation(() -> {
            try {
                showVaultScreen(primaryStage);
            } catch (IOException exception) {
                throw new IllegalStateException(
                        "Unable to return to the password space.",
                        exception
                );
            }
        });

        // Create the scene for the credential creation interface.
        Scene scene = new Scene(root);

        // Display the credential creation screen.
        primaryStage.setTitle("Add Credential");
        primaryStage.setScene(scene);
    }

    /**
     * Opens the credential editing screen.
     *
     * <p>The selected credential is passed to the controller so that
     * its current information can be displayed in the editing form.</p>
     *
     * <p>The update service and shared localization components are
     * injected into the controller.</p>
     *
     * <p>After saving or cancelling, the user returns to the password
     * space and the credential list is loaded again.</p>
     *
     * @param primaryStage main application window
     * @param credential credential selected for editing
     * @throws IOException if the FXML view cannot be loaded
     */
    private void showEditCredentialScreen(
            Stage primaryStage,
            Credential credential
    ) throws IOException {

        // Locate the credential editing FXML resource.
        URL fxmlResource = getClass().getResource(
                "/com/passwordmanager/presentation/javafx/view/edit-credential-view.fxml"
        );

        // Stop navigation if the FXML file cannot be found.
        if (fxmlResource == null) {
            throw new IllegalStateException(
                    "Edit credential FXML view could not be found."
            );
        }

        // Load the credential editing interface.
        FXMLLoader loader = new FXMLLoader(fxmlResource);
        Parent root = loader.load();

        // Retrieve the controller associated with the FXML view.
        EditCredentialController controller = loader.getController();

        // Inject the application service used to update credentials.
        controller.setUpdateCredentialService(
                applicationDependencies.updateCredentialService()
        );

        // Inject the shared localization components.
        controller.setMessageProvider(messageProvider);
        controller.setLanguageManager(languageManager);

        // Provide the credential selected by the user.
        controller.setCredential(credential);

        // Configure navigation back to the password space.
        controller.setCancelNavigation(() -> {
            try {
                showVaultScreen(primaryStage);
            } catch (IOException exception) {
                throw new IllegalStateException(
                        "Unable to return to the password space.",
                        exception
                );
            }
        });

        // Create the scene for the credential editing interface.
        Scene scene = new Scene(root);

        // Display the credential editing screen.
        primaryStage.setTitle(
                messageProvider.getMessage("edit_credential.title")
        );
        primaryStage.setScene(scene);
    }
}
