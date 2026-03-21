package ulb;

import com.google.inject.Guice;
import com.google.inject.Injector;
import javafx.application.Application;
import javafx.stage.Stage;
import ulb.controllers.MetaController;
import ulb.controllers.Scenes;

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
