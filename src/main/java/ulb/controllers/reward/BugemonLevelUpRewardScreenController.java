package ulb.controllers.reward;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.checkerframework.checker.nullness.qual.NonNull;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.models.StatReward;
import ulb.models.TargetedReward;
import ulb.models.attack.Stat;
import ulb.models.bugemon.Bugemon;
import ulb.services.PassiveSkillService;
import ulb.views.reward.BugemonLevelUpRewardScreenView;
import java.io.IOException;
import java.util.*;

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
    private List<List<TargetedReward>> chosenRewards;
    private final PassiveSkillService passiveSkillService;

    /**
     * Constructs a bugemon level-up reward screen controller by injecting the necessary dependencies.
     * Initializes the view, player state, and prepares the queue for pending Bugémons.
     *
     * @param metaController the meta controller for managing scene transitions and game flow
     * @param playerState the player's state, including team information
     * @throws IOException if an error occurs during view initialization
     */
    @Inject
    public BugemonLevelUpRewardScreenController(IMetaController metaController, PlayerState playerState, PassiveSkillService passiveSkillService) throws IOException {
        super(metaController, new BugemonLevelUpRewardScreenView());
        this.playerState = playerState;
        this.view.setListener(this);
        this.pendingBugemons = new LinkedList<>();
        this.passiveSkillService = passiveSkillService;
    }

    /**
     * Generates a random combination of stat rewards totaling 10 points distributed across stats.
     * HP and Initiative rewards are doubled (x2 multiplier), while Attack and Defense are single value.
     *
     * @return a list of randomly allocated stat rewards
     */
    @NonNull
    private List<TargetedReward> generateRandomComboReward() {
        Random random = new Random();
        int hpPointsAllocated = 0, attackPointsAllocated = 0, defensePointsAllocated = 0, initiativePointsAllocated = 0;
        for (int i = 0; i < 10; i++) {
            int randomStatChoice = random.nextInt(4);
            if (randomStatChoice == 0)
                hpPointsAllocated++;
            else if (randomStatChoice == 1)
                attackPointsAllocated++;
            else if (randomStatChoice == 2)
                defensePointsAllocated++;
            else
                initiativePointsAllocated++;
        }
        List<TargetedReward> randomComboReward = new ArrayList<>();
        if (hpPointsAllocated > 0)
            randomComboReward.add(new StatReward(Stat.HP, hpPointsAllocated * 2));
        if (attackPointsAllocated > 0)
            randomComboReward.add(new StatReward(Stat.ATTACK, attackPointsAllocated));
        if (defensePointsAllocated > 0)
            randomComboReward.add(new StatReward(Stat.DEFENSE, defensePointsAllocated));
        if (initiativePointsAllocated > 0)
            randomComboReward.add(new StatReward(Stat.INITIATIVE, initiativePointsAllocated * 2));
        return randomComboReward;
    }

    /**
     * Displays the reward selection for the next pending Bugémon in the queue.
     * If no Bugémons are pending, continues the game.
     */
    private void showNextBugemonReward() {
        if (!this.pendingBugemons.isEmpty()) {
            this.currentBugemon = this.pendingBugemons.poll();
            this.chosenRewards = generateRewards();
            this.view.loadData(this.currentBugemon, this.chosenRewards);
        } else {
            continueGame();
        }
    }

    /**
     * Generates randomly shuffled rewards options for a leveled-up Bugémon.
     * Includes predefined stat rewards and one random combo reward.
     *
     * @return a list of rewards option lists to display to the player
     */
    private List<List<TargetedReward>> generateRewards() {
        List<List<TargetedReward>> generatedRewards = new ArrayList<>();
        generatedRewards.add(List.of(new StatReward(Stat.HP, 20)));
        generatedRewards.add(List.of(new StatReward(Stat.ATTACK, 10)));
        generatedRewards.add(List.of(new StatReward(Stat.DEFENSE, 10)));
        generatedRewards.add(List.of(new StatReward(Stat.INITIATIVE, 20)));

        List<TargetedReward> randomComboReward = generateRandomComboReward();
        generatedRewards.add(randomComboReward);

        Collections.shuffle(generatedRewards);

        int numChoices = 3 + passiveSkillService.getExtraChoiceRewards();
        numChoices = Math.min(numChoices, generatedRewards.size());
        return generatedRewards.subList(0, numChoices);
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
        List<TargetedReward> chosenRewards = this.chosenRewards.get(i);
        this.currentBugemon.resetLeveledUp();
        this.currentBugemon.restoreFullHP();
        for (TargetedReward reward : chosenRewards) {
            reward.apply(this.currentBugemon);
        }
        showNextBugemonReward();
    }
}
