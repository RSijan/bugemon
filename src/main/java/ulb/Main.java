package ulb;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.util.Objects;

/**
 * Hello world!
 *
 */
public class Main extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        stage.setTitle("Bugémon");

        AnchorPane root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("views/TitleScreen.fxml")));
        Scene scene = new Scene(root);
        stage.setScene(scene);

        stage.show();

        // can't be done before showing the scene
        stage.setMinWidth(stage.getWidth());
        stage.setMinHeight(stage.getHeight());
    }
}
