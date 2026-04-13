package ulb.controllers.reward;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.controllers.Scenes;
import ulb.models.reward.AttackReward;
import ulb.models.reward.StatReward;
import ulb.models.reward.TargetedReward;
import ulb.models.reward.TargetedRewardVisitor;
import ulb.models.bugemon.Bugemon;
import ulb.views.reward.BugemonRewardScreenView;
import java.io.IOException;
import java.util.stream.Stream;

/**
 * Controller responsible for the screen where a player assigns a specific reward
 * to a member of their team.
 * <p>
 * This controller manages the logic for "targeted" rewards—items or bonuses that
 * require the player to choose a recipient Bugémon. It specifically handles the
 * branch in logic where if a reward is an {@link AttackReward}, it delegates to the
 * {@link ReplaceAttackScreenController} to manage the moveset replacement process.
 * </p>
 */
@Singleton
public class BugemonRewardScreenController extends Controller<BugemonRewardScreenView> implements BugemonRewardScreenView.Listener {

    final PlayerState playerState;
    final ReplaceAttackScreenController replaceAttackScreenController;
    TargetedReward reward;

    /**
     * Constructs a bugemon reward screen controller by injecting the necessary dependencies.
     * Initializes the view, player state, and the replace attack screen controller.
     *
     * @param metaController the meta controller for managing scene transitions and game flow
     * @param playerState the player's state, including team information
     * @param replaceAttackScreenController the controller for handling attack replacement screens
     * @throws IOException if an error occurs during view initialization
     */
    @Inject
    public BugemonRewardScreenController(IMetaController metaController, PlayerState playerState, ReplaceAttackScreenController replaceAttackScreenController) throws IOException {
        super(metaController, new BugemonRewardScreenView());
        this.playerState = playerState;
        this.replaceAttackScreenController = replaceAttackScreenController;
        this.view.setListener(this);
    }

    /**
     * Handles the selection of a Bugémon to apply the reward to.
     * If the reward is an attack, transitions to the replace attack screen;
     * otherwise applies the reward directly and proceeds to the next step.
     *
     * @param bugemon the selected Bugémon to receive the reward
     */
    public void onBugemonSelected(Bugemon bugemon) {
        if (reward == null) {
            return;
        }

        reward.accept(new TargetedRewardVisitor() {
            @Override
            public void visit(AttackReward attackReward) {
                replaceAttackScreenController.setReward(attackReward);
                replaceAttackScreenController.setTargetedBugemon(bugemon);
                metaController.switchScene(Scenes.REPLACE_ATTACK_SCREEN);
            }

            @Override
            public void visit(StatReward statReward) {
                statReward.apply(bugemon);
                metaController.nextStep();
            }
        });
    }

    /**
     * Called before the view is displayed.
     * Loads the necessary data for the reward screen.
     */
    @Override
    public void beforeShow() {
        this.view.loadData();
    }

    /**
     * Retrieves the current reward.
     *
     * @return the targeted reward to be applied
     */
    public TargetedReward getReward() {
        return reward;
    }

    /**
     * Retrieves the display name of the current reward.
     *
     * @return the name of the reward
     */
    public String getRewardName(){
        return reward.getName();
    }

    /**
     * Retrieves the description of the current reward.
     *
     * @return the description of the reward
     */
    public String getRewardDesc(){
        return reward.getDesc();
    }

    /**
     * Sets the reward to be applied to a Bugémon.
     *
     * @param reward the targeted reward to set
     */
    public void setReward(TargetedReward reward) {
        this.reward = reward;
    }

    /**
     * Retrieves a stream of all Bugémons in the player's team.
     *
     * @return a stream of the player's team members
     */
    public Stream<Bugemon> getBugemons() {
        return playerState.streamBugemon();
    }
}
