package ulb.views.combat;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import ulb.controllers.combat.DefeatController;
import ulb.views.View;

import java.io.IOException;

import static ulb.config.Config.DEFEAT_SCREEN_FXML_PATH;

public class DefeatView extends View {

    private DefeatController defeatController;

    @FXML
    private Button continueButton;

    public DefeatView() throws IOException {
        super(DEFEAT_SCREEN_FXML_PATH);
    }

    public void setDefeatController(DefeatController defeatController) {
        this.defeatController = defeatController;
        this.continueButton.setOnAction(e -> {
            try {
                defeatController.continueGame();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });
    }

    @Override
    protected String getTitle() {
        return "Defeat";
    }
}
