package ulb.controllers;


import javafx.application.Platform;
import javafx.stage.Stage;
import ulb.controllers.tower.FloorController;


import java.io.IOException;

public class MetaController {

    public enum Scenes {
        TITLE_SCREEN,
        FLOOR_TEXT_SCREEN
    }

    private final Stage stage;

    private final FloorController floorController;
    private final TitleScreenController titleScreenController;

    public MetaController(Stage stage) throws IOException {
        this.stage = stage;
        this.titleScreenController = new TitleScreenController(this);
        this.floorController = new FloorController(this);

    }

    public final void switchScene(Scenes scene) {
        switch (scene) {
            case Scenes.TITLE_SCREEN ->
                this.titleScreenController.show(this.stage);
            case Scenes.FLOOR_TEXT_SCREEN ->
                this.floorController.show(this.stage);
            default ->
                throw new IllegalArgumentException("Invalid scene");
        }
    }

    public void startNewGame(){
        this.switchScene(Scenes.FLOOR_TEXT_SCREEN); //TODO: change to team selection screen instead
    }

    public void quit(){
        Platform.exit();
        System.exit(0);
    }

}
