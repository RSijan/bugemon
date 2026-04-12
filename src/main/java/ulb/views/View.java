package ulb.views;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ulb.config.Config;
import java.io.IOException;
import java.net.URL;
import java.util.Objects;

/**
 * Base abstract class for all UI views in the application.
 * <p>
 * This class serves as a wrapper around JavaFX FXML loading logic. It automatically
 * links the FXML file to the implementing class as its controller and manages
 * the creation of the {@link Scene}.
 * </p>
 */
public abstract class View {

    protected final Parent root;
    protected final Scene scene;

    /**
     * Constructs a new View by loading an FXML layout.
     * <p>
     * This constructor initializes the {@link FXMLLoader}, sets the current instance
     * as the controller for the FXML, and creates a scene with the dimensions
     * defined in {@link Config}.
     * </p>
     *
     * @param fxmlPath the path to the FXML resource file relative to the View class.
     * @throws IOException if the FXML file cannot be found or loaded.
     * @throws NullPointerException if the provided path results in a null URL.
     */
    public View(String fxmlPath) throws IOException {
        URL url = View.class.getResource(fxmlPath);
        FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(url));
        loader.setController((Object) this);
        this.root = loader.load();
        this.scene = new Scene(root, Config.WINDOW_WIDTH, Config.WINDOW_HEIGHT);

        // Ensure every scene has the shared app stylesheet (some FXML files do not declare it).
        URL appCssUrl = View.class.getResource(Config.CSS_STYLE_PATH);
        if (appCssUrl != null) {
            String appCss = appCssUrl.toExternalForm();
            if (!this.scene.getStylesheets().contains(appCss)) {
                this.scene.getStylesheets().add(appCss);
            }
        }
    }

    /**
     * Displays this view on the provided JavaFX Stage.
     * <p>
     * This method sets the scene, applies the title returned by {@link #getTitle()},
     * and configures the minimum window dimensions based on the initial render size.
     * </p>
     *
     * @param stage the primary or secondary stage where the view should be shown.
     */
    public void show(Stage stage) {
        stage.setScene(this.scene);
        stage.setTitle(this.getTitle());
        stage.show();
        stage.setMinWidth(stage.getWidth());
        stage.setMinHeight(stage.getHeight());
    }

    protected abstract String getTitle();

}
