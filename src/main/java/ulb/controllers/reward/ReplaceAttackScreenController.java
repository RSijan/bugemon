package ulb.controllers.reward;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.models.AttackReward;
import ulb.models.TargetedReward;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.views.reward.ReplaceAttackScreenView;
import java.io.IOException;

/**
 * Controller responsible for the interface where a player chooses which existing
 * attack to discard in favor of a new one.
 * <p>
 * This controller is activated when a {@link AttackReward} is applied to a Bugémon
 * that already has a full moveset. It manages the communication between the
 * {@link ReplaceAttackScreenView} and the domain logic to ensure the correct
 * attack index is overwritten during the reward application process.
 * </p>
 */
@Singleton
public class ReplaceAttackScreenController extends Controller<ReplaceAttackScreenView> implements ReplaceAttackScreenView.Listener {

    TargetedReward reward;
    Bugemon targetedBugemon;

    /**
     * Constructs a replace attack screen controller by injecting the necessary dependencies.
     * Initializes the view and sets up the listener for handling attack replacement interactions.
     *
     * @param metaController the meta controller for managing scene transitions and game flow
     * @throws IOException if an error occurs during view initialization
     */
    @Inject
    public ReplaceAttackScreenController(IMetaController metaController) throws IOException {
        super(metaController, new ReplaceAttackScreenView());
        this.view.setListener(this);
    }

    /**
     * Handles the replacement of an attack for the targeted Bugémon.
     * Replaces the specified attack with the reward attack and applies the reward.
     *
     * @param attackToReplace the attack to be replaced by the reward
     */
    public void onReplace(Attack attackToReplace) {
        if (reward instanceof AttackReward && targetedBugemon != null) {
            int index = targetedBugemon.getIndexOfAttack(attackToReplace);
            if (index != -1) {
                ((AttackReward) reward).setIndexToReplace(index);
                reward.apply(targetedBugemon);
                metaController.nextStep();
            }
        }
    }

    /**
     * Called before the view is displayed.
     * Loads the necessary data for the replace attack screen.
     */
    @Override
    public void beforeShow() {
        this.view.loadData();
    }

    /**
     * Retrieves the current targeted reward to be applied.
     *
     * @return the targeted reward
     */
    public TargetedReward getReward() {
        return reward;
    }

    /**
     * Sets the reward to be applied as an attack replacement.
     *
     * @param reward the targeted reward to set
     */
    public void setReward(TargetedReward reward) {
        this.reward = reward;
    }

    /**
     * Retrieves the Bugémon targeted for the attack replacement reward.
     *
     * @return the targeted Bugémon
     */
    public Bugemon getTargetedBugemon() {
        return targetedBugemon;
    }

    /**
     * Sets the Bugémon that will receive the attack replacement reward.
     *
     * @param targetedBugemon the Bugémon to target for the reward
     */
    public void setTargetedBugemon(Bugemon targetedBugemon) {
        this.targetedBugemon = targetedBugemon;
    }

    public void onReplace(Attack attackToReplace) {
        if (reward instanceof AttackReward && targetedBugemon != null) {
            int index = targetedBugemon.getMoveSet().indexOf(attackToReplace);
            if (index != -1) {
                ((AttackReward) reward).setIndexToReplace(index);
                reward.apply(targetedBugemon);
                metaController.nextStep();
            }
        }
    }
}
