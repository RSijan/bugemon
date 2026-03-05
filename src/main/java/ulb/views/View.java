package ulb.views;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import ulb.config.Config;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

public abstract class View {

    protected final AnchorPane root;
    protected final Scene scene;

    public View(String fxmlPath) throws IOException {
        URL url = View.class.getResource(fxmlPath);
        FXMLLoader loader = new FXMLLoader(Objects.requireNonNull(url));

        //AnchorPane root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(Config.TITLE_SCREEN_FXML_PATH)));

        // Casting `this` to get rid of the warning "Leaking `this` in constructor"
        loader.setController((Object) this);
        this.root = loader.load();
        this.scene = new Scene(root);
    }

    public void show(Stage stage) {
        stage.setScene(this.scene);
        stage.setTitle(this.getTitle());
        stage.show();

        stage.setMinWidth(stage.getWidth());
        stage.setMinHeight(stage.getHeight());
    }

    protected abstract String getTitle();

    protected void setFieldValidity(TextField field, boolean isValid) {
        if (isValid) {
            field.getStyleClass().remove("error");
        } else {
            field.getStyleClass().add("error");
        }
    }
}
