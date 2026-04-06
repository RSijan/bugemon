package ulb.controllers.reward;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.checkerframework.checker.nullness.qual.NonNull;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.models.StatReward;
import ulb.models.TargetedReward;
import ulb.models.bugemon.Bugemon;
import ulb.views.reward.BugemonLevelUpRewardScreenView;
import java.io.IOException;
import java.util.*;

@Singleton
public class BugemonLevelUpRewardScreenController extends Controller<BugemonLevelUpRewardScreenView> implements BugemonLevelUpRewardScreenView.Listener {

    final PlayerState playerState;
    private final Queue<Bugemon> pendingBugemons;
    private Bugemon currentBugemon;
    private List<List<TargetedReward>> chosenRewards;

    @Inject
    public BugemonLevelUpRewardScreenController(IMetaController metaController, PlayerState playerState) throws IOException {
        super(metaController, new BugemonLevelUpRewardScreenView());
        this.playerState = playerState;
        this.view.setListener(this);
        this.pendingBugemons = new LinkedList<>();
    }

    public void continueGame() throws Exception {
        this.metaController.onCombatFinished(true);
    }

    @NonNull
    private static List<TargetedReward> generateRandomComboReward() {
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
            randomComboReward.add(new StatReward(StatReward.Statistic.HP, hpPointsAllocated * 2));
        if (attackPointsAllocated > 0)
            randomComboReward.add(new StatReward(StatReward.Statistic.ATTACK, attackPointsAllocated));
        if (defensePointsAllocated > 0)
            randomComboReward.add(new StatReward(StatReward.Statistic.DEFENSE, defensePointsAllocated));
        if (initiativePointsAllocated > 0)
            randomComboReward.add(new StatReward(StatReward.Statistic.INITIATIVE, initiativePointsAllocated * 2));
        return randomComboReward;
    }

    private void showNextBugemonReward() {
        if (!this.pendingBugemons.isEmpty()) {
            this.currentBugemon = this.pendingBugemons.poll();
            this.chosenRewards = generateRewards();
            this.view.loadData(this.currentBugemon, this.chosenRewards);
        } else {
            try {
                continueGame();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    private List<List<TargetedReward>> generateRewards() {
        List<List<TargetedReward>> generatedRewards = new ArrayList<>();
        generatedRewards.add(List.of(new StatReward(StatReward.Statistic.HP, 20)));
        generatedRewards.add(List.of(new StatReward(StatReward.Statistic.ATTACK, 10)));
        generatedRewards.add(List.of(new StatReward(StatReward.Statistic.DEFENSE, 10)));
        generatedRewards.add(List.of(new StatReward(StatReward.Statistic.INITIATIVE, 20)));
        List<TargetedReward> randomComboReward = generateRandomComboReward();
        generatedRewards.add(randomComboReward);
        Collections.shuffle(generatedRewards);
        return generatedRewards.subList(0, 3);
    }

    @Override
    public void beforeShow() {
        this.pendingBugemons.clear();
        for (Bugemon bugemon : playerState.getPlayerTeam().getMembers()) {
            if (bugemon.hasLeveledUp()) {
                this.pendingBugemons.add(bugemon);
            }
        }
        showNextBugemonReward();
    }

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
