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

/**
 * View responsible for displaying the floor introduction screen.
 *
 * <p>This view shows the current floor information and allows the player
 * to skip the introduction to proceed to the next room.
 *
 * <p>It interacts with the {@link FloorController} to trigger actions
 * based on user input.
 */

public class FloorTextScreenView extends View {
    private FloorController controller;

    @FXML
    private Label floorLabel;

    @FXML
    private Button skipButton;


    /**
     * Creates the floor text screen view and initializes its layout.
     *
     * <p>Loads the associated FXML file and sets up user interactions,
     * such as the skip button action.
     *
     * @throws Exception if the FXML loading fails
     */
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

    /**
     * Sets the controller associated with this view.
     *
     * @param controller the floor controller
     */
    public void setController(FloorController controller) {
        this.controller = controller;
    }

    /**
     * Returns the title of the window.
     *
     * @return the window title
     */
    @Override
    protected String getTitle() {
        return "";
    }

    /**
     * Updates the displayed floor name.
     *
     * <p>This method retrieves the floor name from the controller and
     * updates the label accordingly.
     */
    public void setNextFloorText(){
        this.floorLabel.setText(this.controller.getFloorName());
    }
}
