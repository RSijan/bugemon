package ulb.controllers.reward;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.models.reward.StatReward;
import ulb.models.reward.TargetedReward;
import ulb.models.bugemon.Bugemon;
import ulb.services.BugemonLevelUpRewardService;
import ulb.views.reward.BugemonLevelUpRewardScreenView;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Controller responsible for managing the level-up reward flow for Bugémons.
 * <p>
 * This class identifies all team members that have leveled up, queues them,
 * and presents the player with a selection of randomized stat-based rewards
 * for each Bugémon in sequence. It handles the logic for generating reward
 * combinations and applying them to the Bugémon's permanent statistics.
 * </p>
 */
@Singleton
public class BugemonLevelUpRewardScreenController extends Controller<BugemonLevelUpRewardScreenView> implements BugemonLevelUpRewardScreenView.Listener {

    private final PlayerState playerState;
    private final Queue<Bugemon> pendingBugemons;
    private Bugemon currentBugemon;
    private List<List<StatReward>> chosenRewards;
    private final BugemonLevelUpRewardService bugemonLevelUpRewardService;

    /**
     * Constructs a bugemon level-up reward screen controller by injecting the necessary dependencies.
     * Initializes the view, player state, and prepares the queue for pending Bugémons.
     *
     * @param metaController the meta controller for managing scene transitions and game flow
     * @param playerState the player's state, including team information
     * @throws IOException if an error occurs during view initialization
     */
    @Inject
    public BugemonLevelUpRewardScreenController(
            IMetaController metaController,
            PlayerState playerState,
            BugemonLevelUpRewardService bugemonLevelUpRewardService
    ) throws IOException {
        super(metaController, new BugemonLevelUpRewardScreenView());
        this.playerState = playerState;
        this.view.setListener(this);
        this.pendingBugemons = new LinkedList<>();
        this.bugemonLevelUpRewardService = bugemonLevelUpRewardService;
    }

    /**
     * Displays the reward selection for the next pending Bugémon in the queue.
     * If no Bugémons are pending, continues the game.
     */
    private void showNextBugemonReward() {
        if (!this.pendingBugemons.isEmpty()) {
            this.currentBugemon = this.pendingBugemons.poll();
            this.chosenRewards = bugemonLevelUpRewardService.generateRewards();
            this.view.loadData(this.currentBugemon, this.chosenRewards);
        } else {
            continueGame();
        }
    }

    /**
     * Continues the game after all Bugémon level-up rewards have been distributed.
     * Notifies the meta controller that combat has finished successfully.
     */
    public void continueGame() {
        this.metaController.onCombatFinished(true);
    }

    /**
     * Called before the view is displayed. Populates the pending Bugémons queue with all
     * team members that have leveled up and displays the first reward screen.
     */
    @Override
    public void beforeShow() {
        this.pendingBugemons.clear();
        for (Bugemon bugemon : playerState.getPlayerTeamMembers()) {
            if (bugemon.hasLeveledUp()) {
                this.pendingBugemons.add(bugemon);
            }
        }
        showNextBugemonReward();
    }

    /**
     * Applies the selected reward to the current Bugémon and displays the next reward screen.
     * Resets the level-up flag and restores full HP after applying the reward.
     *
     * @param i the index of the chosen reward option (0-2)
     */
    public void setAndApplyReward(int i) {
        bugemonLevelUpRewardService.setAndApplyReward(this.currentBugemon, this.chosenRewards, i);
        showNextBugemonReward();
    }
}
