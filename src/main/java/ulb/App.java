package ulb;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import ulb.config.Config;
import ulb.controllers.MetaController;

import java.util.Objects;

public class App extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        stage.setTitle("Bugémon");

        MetaController metaController = new MetaController(stage);
        metaController.switchScene(MetaController.Scenes.BUGEMON_REWARD_SCREEN);
        //AnchorPane root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(Config.TITLE_SCREEN_FXML_PATH)));
    }
}
