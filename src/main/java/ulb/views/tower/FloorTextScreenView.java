package ulb.views.tower;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import ulb.controllers.tower.FloorController;
import ulb.models.tower.Floor;
import ulb.config.Config;
import ulb.views.View;

import java.io.IOException;

import static ulb.config.Config.TOWER_FLOOR_FXML_PATH;

public class FloorTextScreenView extends View {
    private FloorController controller;

    @FXML
    private Label floorLabel;

    @FXML
    private Button skipButton;

    public FloorTextScreenView() throws Exception {
        super(TOWER_FLOOR_FXML_PATH);
        this.controller = null;
        this.skipButton.setOnAction((e -> {
            try {
                this.controller.skipFloorScreen();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }));
        //this.floorLabel.setText(this.controller.getFloorName());
    }

    public void setController(FloorController controller) {
        this.controller = controller;
    }

    @Override
    protected String getTitle() {
        return "";
    }

    public void setNextFloorText(){
        this.floorLabel.setText(this.controller.getFloorName());
    }
}
