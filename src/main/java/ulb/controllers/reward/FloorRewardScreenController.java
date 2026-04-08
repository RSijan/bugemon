package ulb.controllers.reward;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.controllers.Scenes;
import ulb.models.GameObjectReward;
import ulb.models.Reward;
import ulb.models.TargetedReward;
import ulb.views.reward.FloorRewardSelectionScreenView;

import java.io.IOException;
import java.util.List;

/**
 * Controller responsible for the floor completion reward selection screen.
 * <p>
 * This class manages the logic for choosing between multiple rewards at the end of a floor.
 * It determines whether a selected reward can be applied directly to the player's
 * inventory (in the case of a {@link GameObjectReward}) or if it requires further
 * interaction via the {@link BugemonRewardScreenController} (in the case of a
 * {@link TargetedReward}).
 * </p>
 */
@Singleton
public class FloorRewardScreenController extends Controller<FloorRewardSelectionScreenView> implements FloorRewardSelectionScreenView.Listener {
    final PlayerState playerState;
    final BugemonRewardScreenController bugemonRewardScreenController;
    List<Reward> rewards;

    /**
     * Constructs a floor reward screen controller by injecting the necessary dependencies.
     * Initializes the view, player state, and the bugemon reward screen controller.
     *
     * @param metaController the meta controller for managing scene transitions and game flow
     * @param playerState the player's state, including inventory and team information
     * @param bugemonRewardScreenController the controller for handling bugemon reward screens
     * @throws IOException if an error occurs during view initialization
     */
    @Inject
    public FloorRewardScreenController(IMetaController metaController, PlayerState playerState, BugemonRewardScreenController bugemonRewardScreenController) throws IOException {
        super(metaController, new FloorRewardSelectionScreenView());
        this.playerState = playerState;
        this.bugemonRewardScreenController = bugemonRewardScreenController;
        this.view.setListener(this);
    }

    /**
     * Sets the list of available rewards and updates the view with the reward choices.
     *
     * @param rewards the list of rewards to display
     */
    public void setRewards(List<Reward> rewards) {
        this.rewards = rewards;
        view.setRewards(rewards);
    }

    /**
     * Handles the selection of a reward from the available options.
     * If the reward is a game object, adds it to the inventory and proceeds to the next step.
     * If the reward is targeted (for a Bugémon), transitions to the bugemon reward screen.
     *
     * @param rewardIndex the index of the chosen reward in the rewards list
     * @throws Exception if an error occurs during reward application or scene transition
     * @throws IllegalStateException if the reward is of an unknown type
     */
    public void chooseReward(int rewardIndex) throws Exception {
        var reward = rewards.get(rewardIndex);
        if (reward instanceof GameObjectReward gameObjectReward) {
            playerState.getInventory().addGameObject(gameObjectReward.getObject());
            metaController.nextStep();
        } else if (reward instanceof TargetedReward targetedReward) {
            bugemonRewardScreenController.setReward(targetedReward);
            metaController.switchScene(Scenes.BUGEMON_REWARD_SCREEN);
        } else {
            throw new IllegalStateException("Reward is of unknown type");
        }
    }
}
