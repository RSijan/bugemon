package ulb.views.reward;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import ulb.models.TargetedReward;
import ulb.models.bugemon.Bugemon;
import ulb.views.View;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.stream.Stream;
import ulb.config.Config;

/**
 * View class responsible for the targeted assignment of rewards to specific Bugémons.
 * <p>
 * This class provides a selection interface (using a {@link javafx.scene.control.ChoiceBox})
 * that allows players to choose which Bugémon in their possession should receive a
 * particular {@link TargetedReward}. It manages the synchronization between the
 * selection state and the UI's confirmation button, ensuring a valid target is
 * chosen before proceeding. The class relies on a listener interface to bridge
 * the UI selection with the underlying game state and persistence logic.
 * </p>
 */
public class BugemonRewardScreenView extends View implements Initializable {

    private Listener listener;

    @FXML
    private ChoiceBox<Bugemon> choiceBox;

    @FXML
    private Label rewardNameText;

    @FXML
    private Label rewardDescText;

    @FXML
    private Button confirmButton;

    /**
     * Constructs the reward selection view and initializes UI behavior.
     * <p>
     * Sets up a listener on the choice box to toggle the confirm button's disabled state
     * and binds the confirmation action.
     * </p>
     *
     * @throws IOException if the FXML resource cannot be loaded.
     */
    public BugemonRewardScreenView() throws IOException {
        super(Config.BUGEMON_REWARD_SCREEN_FXML_PATH);
        this.listener = null;
        choiceBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> confirmButton.setDisable(newValue == null));
        confirmButton.setOnAction(e -> {
            try {
                onConfirm();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });
    }

    /**
     * Populates the choice box with available Bugemons and updates the reward display.
     * <p>
     * If the listener is not set, the confirm button is disabled to prevent interaction.
     * </p>
     */
    public void loadData() {
        choiceBox.getItems().clear();
        if (listener == null) {
            confirmButton.setDisable(true);
            return;
        }
        listener.getBugemons().forEach(x -> choiceBox.getItems().add(x));
        if (listener.getReward() != null) {
            rewardNameText.setText(listener.getRewardName());
            rewardDescText.setText(listener.getRewardDesc());
        }
        confirmButton.setDisable(true);
    }

    /**
     * Handles the confirmation logic when the player clicks the confirm button.
     * <p>
     * Retrieves the selected Bugemon and notifies the listener to process the selection.
     * </p>
     *
     * @throws Exception if the listener fails to process the selected Bugemon.
     */
    private void onConfirm() throws Exception {
        Bugemon selectedBugemon = choiceBox.getSelectionModel().getSelectedItem();
        if (selectedBugemon != null && listener != null) {
            listener.onBugemonSelected(selectedBugemon);
        }
    }

    /**
     * Initializes the controller class. Currently a placeholder for implementation logic
     * required by {@link Initializable}.
     *
     * @param url            The location used to resolve relative paths for the root object.
     * @param resourceBundle The resources used to localize the root object.
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
    }

    /**
     * Returns the title of the window for this view.
     *
     * @return a localized string prompting the player to choose a Bugemon.
     */
    @Override
    protected String getTitle() {
        return "Choisissez un Bugémon auquel attribuer la récompense.";
    }

    /**
     * Sets the listener for the view to handle data loading and user actions.
     *
     * @param listener The listener instance to be associated with this view.
     */
    public void setListener(Listener listener) {
        this.listener = listener;
    }

    /**
     * Interface defining the contract for the controller handling the reward selection logic.
     */
    public interface Listener {

        /**
         * Provides a stream of Bugemons eligible to receive the reward.
         * * @return a {@code Stream} of {@link Bugemon} objects.
         */
        Stream<Bugemon> getBugemons();

        /**
         * Retrieves the specific reward being offered.
         * * @return the {@link TargetedReward} instance.
         */
        TargetedReward getReward();

        /**
         * Callback triggered when a Bugemon is chosen to receive the reward.
         *
         * @param bugemon the Bugemon selected by the user.
         * @throws Exception if the reward application logic fails.
         */
        void onBugemonSelected(Bugemon bugemon) throws Exception;

        /**
         * Returns the display name of the reward.
         * @return a string representing the reward's name.
         */
        String getRewardName();

        /**
         * Returns a detailed description of the reward.
         * @return a string describing the reward's effects and benefits.
         */
        String getRewardDesc();
    }
}
