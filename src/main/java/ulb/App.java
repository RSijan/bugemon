package ulb;

import com.google.inject.Guice;
import com.google.inject.Injector;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import ulb.config.Config;
import ulb.controllers.MetaController;
import ulb.controllers.Scenes;

import java.util.Objects;

public class App extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        stage.setTitle("Bugémon");
        stage.setResizable(false);

        Injector injector = Guice.createInjector(
            new AppModule(stage)
        );

        injector.getInstance(MetaController.class).switchScene(Scenes.TITLE_SCREEN);
    }
}
