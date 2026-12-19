
package com.passwordmanager.presentation.javafx;

// Import the JavaFX Application class.
// Every JavaFX desktop application must provide a class
// that extends Application.
import javafx.application.Application;

// Import FXMLLoader to load the interface defined in an FXML file.
import javafx.fxml.FXMLLoader;

// Import Parent to represent the root node of the loaded interface.
import javafx.scene.Parent;

// Import Scene to represent the visual contents of a JavaFX window.
import javafx.scene.Scene;

// Import Stage to represent the main application window.
import javafx.stage.Stage;

// Import URL to locate the FXML resource.
import java.net.URL;

// Import IOException to handle errors when loading FXML resources.
import java.io.IOException;

// Import the application factory.
import com.passwordmanager.config.ApplicationFactory;

// Import the application service used by the presentation layer.
import com.passwordmanager.application.service.VaultService;

// Import the language enumeration shared across the application.
import com.passwordmanager.domain.model.Language;

// Import the controller responsible for managing the main interface.
import com.passwordmanager.presentation.javafx.controller.MainController;

// Import the controller responsible for managing vault creation.
import com.passwordmanager.presentation.javafx.controller.CreateVaultController;

// Import the language manager shared by JavaFX screens.
import com.passwordmanager.presentation.localization.LanguageManager;

// Import the message provider used to retrieve translated messages.
import com.passwordmanager.presentation.localization.MessageProvider;

/**
 * Main entry point of the JavaFX desktop application.
 *
 * <p>This class is responsible for starting the JavaFX runtime,
 * creating the main application window and loading the initial
 * user interface.</p>
 *
 * <p>Application dependencies are created through
 * {@link ApplicationFactory}. This keeps infrastructure construction
 * outside the presentation layer.</p>
 *
 * <p>The class also initializes and shares the language management
 * components used by the JavaFX presentation layer.</p>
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
     * Application service shared with the presentation layer.
     *
     * <p>The controller and other presentation components will use
     * this service to interact with the application's functionality.</p>
     */
    private VaultService vaultService;

    /**
     * Stores the main application scene for navigation.
     *
     * <p>This allows the application to return to the main screen
     * without loading the FXML file again.</p>
     */
    private Scene mainScene;

    /**
     * Manages the language currently selected in the application.
     *
     * <p>This instance is shared across JavaFX screens so that
     * every presentation component uses the same language.</p>
     */
    private LanguageManager languageManager;

    /**
     * Provides translated messages to the JavaFX presentation layer.
     *
     * <p>The provider uses the shared LanguageManager to retrieve
     * messages in the currently selected language.</p>
     */
    private MessageProvider messageProvider;

    /**
     * Initializes the application before the main window is displayed.
     *
     * <p>JavaFX calls this method once during application startup.
     * It creates the application services and initializes the
     * language management components.</p>
     */
    @Override
    public void init() {

        // Create the application service and all its dependencies.
        // The factory centralizes this construction process.
        vaultService = createVaultService();

        // Set English as the initial application language.
        languageManager = new LanguageManager(Language.ENGLISH);

        // Create the message provider using the shared language manager.
        messageProvider = new MessageProvider(languageManager);
    }

    /**
     * Creates the application service.
     *
     * <p>This method can be overridden in tests to provide
     * a test-specific VaultService without creating real
     * infrastructure dependencies.</p>
     *
     * @return the configured VaultService
     */
    protected VaultService createVaultService() {
        return ApplicationFactory.createVaultService();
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

        // Locate the FXML resource relative to this class.
        // The FXML file is stored in the application's resources.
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
        // Parent represents the root element of the loaded interface.
        Parent root = loader.load();

        // Retrieve the controller associated with the loaded FXML file.
        // The controller is automatically instantiated by FXMLLoader
        // using the fx:controller declaration in main-view.fxml.
        MainController controller = loader.getController();

        // Inject the application service into the controller.
        // This allows the presentation layer to use application services
        // without creating infrastructure dependencies itself.
        controller.setVaultService(vaultService);

        // Inject the shared message provider into the controller.
        controller.setMessageProvider(messageProvider);

        // Inject the shared language manager to keep this screen synchronized
        // with the language selected in the main application screen.
        controller.setLanguageManager(languageManager);

        // Inject the navigation action used to open the vault creation screen.
        // The lambda delegates navigation to this application class.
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

        // Create and store the main scene.
        // It will be reused when the user cancels vault creation.
        mainScene = new Scene(root);

        // Configure the main application window.
        primaryStage.setTitle("Password Manager");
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
     * Returns the application service.
     *
     * <p>This method allows presentation components to obtain the
     * configured VaultService without constructing infrastructure
     * dependencies themselves.</p>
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
     * Standard Java application entry point.
     *
     * <p>The launch() method initializes the JavaFX runtime and
     * delegates application startup to the lifecycle methods.</p>
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Opens the vault creation screen.
     *
     * <p>The existing VaultService instance is injected into the new
     * controller to preserve the application's dependency configuration.</p>
     *
     * @param primaryStage main application window
     * @throws IOException if the FXML view cannot be loaded
     */
    public void showCreateVaultScreen(Stage primaryStage) throws IOException {

        // Locate the vault creation FXML resource.
        URL fxmlResource = getClass().getResource(
                "/com/passwordmanager/presentation/javafx/view/create-vault-view.fxml"
        );

        // Stop navigation with a clear error if the FXML file cannot be found.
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

        // Inject the shared message provider.
        controller.setMessageProvider(messageProvider);

        // Inject the shared language manager.
        // This keeps the creation screen synchronized with the
        // language selected on the main application screen.
        controller.setLanguageManager(languageManager);

        // Configure the action used by the Cancel button.
        // It restores the previously stored main scene.
        controller.setCancelNavigation(() -> {
            primaryStage.setTitle("Password Manager");
            primaryStage.setScene(mainScene);
        });

        // Create the scene for the vault creation interface.
        Scene scene = new Scene(root);

        // Display the vault creation screen.
        primaryStage.setTitle("Create Password Vault");
        primaryStage.setScene(scene);
    }
}
