package ulb.views.reward;

import com.google.inject.Inject;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import ulb.models.reward.StatReward;
import ulb.models.reward.TargetedReward;
import ulb.models.bugemon.Bugemon;
import ulb.views.View;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import ulb.config.Config;

/**
 * View class responsible for displaying the reward selection interface when a Bugémon levels up.
 * <p>
 * This class serves as the UI controller for the level-up bonus screen, presenting the
 * player with three distinct reward options (such as stat boosts or new moves).
 * It handles the dynamic formatting of reward data into human-readable text, displays
 * the leveling Bugémon's visual asset, and utilizes a listener pattern to relay
 * the player's choice back to the reward application logic.
 * </p>
 */
public class BugemonLevelUpRewardScreenView extends View implements Initializable {

    private Listener listener;

    @FXML
    private Label bugemonInfoLabel;

    @FXML
    private Button firstRewardButton;

    @FXML
    private Button secondRewardButton;

    @FXML
    private Button thirdRewardButton;

    @FXML
    private Button fourthRewardButton;

    @FXML
    private ImageView bugemonSprite;

    /**
     * Constructs the level-up reward view by loading the FXML layout.
     *
     * @throws IOException if the FXML resource cannot be loaded.
     */
    @Inject
    public BugemonLevelUpRewardScreenView() throws IOException {
        super(Config.BUGEMON_LEVELUP_REWARDS_FXML_PATH);
        this.listener = null;
    }

    /**
     * Retrieves the window title for this view.
     *
     * @return the localized string "Choisissez une récompense".
     */
    @Override
    protected String getTitle() {
        return "Choisissez une récompense";
    }

    /**
     * Called to initialize the controller after its root element has been processed.
     *
     * @param url            the location used to resolve relative paths for the root object.
     * @param resourceBundle the resources used to localize the root object.
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // No initialization needed: the view is fully configured after FXML loading.
    }

    /**
     * Sets the event listener and binds the UI buttons to the reward selection logic.
     *
     * @param listener the listener that handles the reward application.
     */
    public void setListener(Listener listener) {
        this.listener = listener;
        this.firstRewardButton.setOnAction(e -> this.listener.setAndApplyReward(0));
        this.secondRewardButton.setOnAction(e -> this.listener.setAndApplyReward(1));
        this.thirdRewardButton.setOnAction(e -> this.listener.setAndApplyReward(2));

        if (this.fourthRewardButton != null) {
            this.fourthRewardButton.setOnAction(e -> this.listener.setAndApplyReward(3));
        }
    }

    /**
     * Populates the UI with the Bugemon's information and the available rewards.
     *
     * @param bugemon the Bugemon that leveled up.
     * @param rewards the list of reward choices (each choice being a list of rewards).
     */
    public void loadData(final Bugemon bugemon, final List<List<StatReward>> rewards) {
        bugemonInfoLabel.setText(bugemon.getName() + " a atteint le niveau " + bugemon.getLevel() + " !");
        bugemonSprite.setImage(new Image(bugemon.getImagePath()));

        firstRewardButton.setText(formatRewardText(rewards.get(0)));
        secondRewardButton.setText(formatRewardText(rewards.get(1)));
        thirdRewardButton.setText(formatRewardText(rewards.get(2)));

        if (this.fourthRewardButton != null) {
            if (rewards.size() > 3) {
                fourthRewardButton.setText(formatRewardText(rewards.get(3)));
                fourthRewardButton.setVisible(true);
                fourthRewardButton.setManaged(true);
            } else {
                fourthRewardButton.setVisible(false);
                fourthRewardButton.setManaged(false);
            }
        }
    }

    /**
     * Formats a list of rewards into a human-readable string for display on buttons.
     *
     * @param rewards the list of rewards to format.
     * @return a concatenated string describing the rewards.
     */
    private String formatRewardText(final List<? extends TargetedReward> rewards) {
        final StringBuilder stringBuilder = new StringBuilder();
        for (TargetedReward reward : rewards) {
            if (reward instanceof StatReward statReward) {
                if (!stringBuilder.isEmpty()) {
                    stringBuilder.append(" ");
                }
                stringBuilder.append("+").append(statReward.getModifier()).append(" ");
                switch (statReward.getStat()) {
                    case HP -> stringBuilder.append("HP");
                    case ATTACK -> stringBuilder.append("Attaque");
                    case DEFENSE -> stringBuilder.append("Défense");
                    case INITIATIVE -> stringBuilder.append("Initiative");
                }
            } else {
                if (!stringBuilder.isEmpty()) {
                    stringBuilder.append(" ");
                }
                stringBuilder.append(reward.getName());
            }
        }
        return stringBuilder.toString();
    }

    /**
     * Interface defining the callback for when a reward is selected.
     */
    public interface Listener {

        /**
         * Applies the selected reward based on its index.
         *
         * @param i the index (0-2) of the chosen reward.
         */
        void setAndApplyReward(int i);
    }
}