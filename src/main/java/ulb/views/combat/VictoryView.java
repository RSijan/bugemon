package ulb.views.combat;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import ulb.controllers.combat.VictoryController;
import ulb.views.View;

import java.io.IOException;

import static ulb.config.Config.VICTORY_SCREEN_FXML_PATH;

public class VictoryView extends View {

    private VictoryController victoryController;

    @FXML
    private Button continueButton;

    public VictoryView() throws IOException {
        super(VICTORY_SCREEN_FXML_PATH);
    }

    public void setVictoryController(VictoryController victoryController) {
        this.victoryController = victoryController;
        this.continueButton.setOnAction(e -> {
            try {
                victoryController.continueGame();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });
    }

    @Override
    protected String getTitle() {
        return "Victory";
    }
}
