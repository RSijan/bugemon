package ulb.controllers;


import javafx.application.Platform;
import javafx.stage.Stage;
import ulb.controllers.tower.FloorController;


import java.io.IOException;

public class MetaController {
    private final Stage stage;
    private final FloorController floorController;
    private final TitleScreenController titleScreenController;

    public BugemonRewardScreenController getBugemonRewardScreenController() {
        return bugemonRewardScreenController;
    }

    private final BugemonRewardScreenController bugemonRewardScreenController;

    public FloorRewardScreenController getFloorRewardScreenController() {
        return floorRewardScreenController;
    }

    private final FloorRewardScreenController floorRewardScreenController;
    public MetaController(Stage stage) throws IOException {
        this.stage = stage;
        this.titleScreenController = new TitleScreenController(this);
        this.floorController = new FloorController(this);
        this.bugemonRewardScreenController = new BugemonRewardScreenController(this);
        this.floorRewardScreenController = new FloorRewardScreenController(this);
    }

    public final void switchScene(Scenes scene) {
        switch (scene) {
            case Scenes.TITLE_SCREEN -> this.titleScreenController.show(this.stage);
            case Scenes.FLOOR_TEXT_SCREEN -> this.floorController.show(this.stage);
            case Scenes.BUGEMON_REWARD_SCREEN -> this.bugemonRewardScreenController.show(this.stage);
            case Scenes.FLOOR_REWARD_SCREEN -> this.floorRewardScreenController.show(this.stage);
            default -> throw new IllegalArgumentException("Invalid scene");
        }
    }

    public void startNewGame() {
        this.switchScene(Scenes.FLOOR_TEXT_SCREEN); //TODO: change to team selection screen instead
    }

    public void quit() {
        Platform.exit();
        System.exit(0);
    }

    public enum Scenes {
        TITLE_SCREEN,
        FLOOR_TEXT_SCREEN,
        FLOOR_REWARD_SCREEN,
        BUGEMON_REWARD_SCREEN
    }

}
