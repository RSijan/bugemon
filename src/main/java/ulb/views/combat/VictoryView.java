package ulb.views.combat;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import ulb.views.View;

import java.io.IOException;

import ulb.config.Config;

/**
 * View class responsible for displaying the post-combat victory results and rewards.
 * <p>
 * This class serves as the UI controller for the victory screen, presenting summarized
 * battle statistics such as total experience points earned and individual Bugémon
 * performance. It dynamically populates the interface with data provided by the
 * combat engine and utilizes a listener pattern to notify the application when
 * the player is ready to transition back to the main game flow.
 * </p>
 */
public class VictoryView extends View {

    private Listener listener;

    @FXML
    private Button continueButton;

    @FXML
    private Label totalXpLabel;

    @FXML
    private VBox bugemonListFighter;

    /**
     * Constructs a new VictoryView by loading the corresponding FXML layout.
     *
     * @throws IOException if the FXML file for the victory screen cannot be loaded.
     */
    public VictoryView() throws IOException {
        super(Config.VICTORY_SCREEN_FXML_PATH);
    }

    /**
     * Updates the interface with the statistics and details from the completed battle.
     *
     * @param totalXp      the total amount of experience points earned.
     * @param bugemonLines a list of strings containing summary info for each Bugemon.
     */
    public void displayStats(final int totalXp, final java.util.List<String> bugemonLines) {
        totalXpLabel.setText("XP gagnée : +" + totalXp);
        bugemonListFighter.getChildren().clear();
        for (String line : bugemonLines) {
            Label lbl = new Label(line);
            lbl.setStyle("-fx-font-size: 18;");
            bugemonListFighter.getChildren().add(lbl);
        }
    }

    /**
     * Retrieves the window title for this view.
     *
     * @return the localized string for "Victory".
     */
    @Override
    protected String getTitle() {
        return "Victoire";
    }

    /**
     * Sets the event listener for this view and initializes the button action.
     *
     * @param listener the listener that handles the post-victory logic.
     */
    public void setListener(Listener listener) {
        this.listener = listener;
        this.continueButton.setOnAction(e -> {
            try {
                this.listener.continueGame();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });
    }

    /**
     * Interface defining the actions to be handled when interacting with the VictoryView.
     */
    public interface Listener {
            /**
             * Triggered when the player chooses to continue after viewing the victory results.
             *
             * @throws Exception if an error occurs during the transition logic.
             */
            void continueGame() throws Exception;
    }
}
