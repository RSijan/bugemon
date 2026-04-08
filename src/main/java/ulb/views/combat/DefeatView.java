package ulb.views.combat;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import ulb.views.View;
import java.io.IOException;
import ulb.config.Config;

/**
 * View class responsible for displaying the game-over or defeat screen.
 * <p>
 * This class acts as the UI controller for the defeat layout, managing the transition
 * out of a failed combat state. It follows the listener pattern to decouple UI
 * interaction (clicking the continue button) from the navigation logic, which typically
 * involves returning the player to a main menu or a previous save state. It utilizes
 * JavaFX FXML for its visual structure as defined in the global configuration.
 * </p>
 */
public class DefeatView extends View {

    private Listener listener;

    @FXML
    private Button continueButton;

    /**
     * Constructs a new DefeatView by loading the corresponding FXML layout.
     *
     * @throws IOException if the FXML file for the defeat screen cannot be loaded.
     */
    public DefeatView() throws IOException {
        super(Config.DEFEAT_SCREEN_FXML_PATH);
    }

    /**
     * Retrieves the window title for this view.
     *
     * @return the string "Defeat".
     */
    @Override
    protected String getTitle() {
        return "Defeat";
    }

    /**
     * Sets the event listener for this view and initializes the continue button's action.
     *
     * @param listener the listener that handles the transition after defeat.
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
     * Interface defining the actions to be handled when interacting with the DefeatView.
     */
    public interface Listener {

        /**
         * Triggered when the player chooses to continue after a defeat.
         *
         * @throws Exception if an error occurs during the transition logic.
         */
        void continueGame() throws Exception;
    }
}
