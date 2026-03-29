package ulb.controllers.reward;

import com.google.inject.Inject;
import org.checkerframework.checker.nullness.qual.NonNull;
import ulb.models.StatReward;
import ulb.models.TargetedReward;
import ulb.models.bugemon.Bugemon;
import com.google.inject.Singleton;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.views.reward.BugemonLevelUpRewardScreenView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Singleton
public class BugemonLevelUpRewardScreenController extends Controller<BugemonLevelUpRewardScreenView> {
    final PlayerState playerState;
    private Bugemon bugemon;
    private List<List<TargetedReward>> rewards;
    private List<TargetedReward> chosenRewards;

    @Inject
    public BugemonLevelUpRewardScreenController(IMetaController metaController, PlayerState playerState) throws IOException {
        super(metaController, new BugemonLevelUpRewardScreenView());
        this.playerState = playerState;
        this.view.setController(this);
    }

    @Override
    public void beforeShow() {
        boolean bugemonLeveledUp = false;
        for (Bugemon bugemon : playerState.getPlayerTeam().getMembers()) {
            if (bugemon.hasLeveledUp()) {
                bugemonLeveledUp = true;
                this.bugemon = bugemon;
                this.rewards = generateRewards();
                this.view.loadData(bugemon, rewards);
                break;
            }
        }
        if (!bugemonLeveledUp) {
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

    private static @NonNull List<TargetedReward> generateRandomComboReward() {
        Random random = new Random();
        int hpPointsAllocated = 0, attackPointsAllocated = 0, defensePointsAllocated = 0, initiativePointsAllocated = 0;
        for (int i = 0; i < 10; i++) {
            int randomStatChoice = random.nextInt(4);
            if (randomStatChoice == 0) hpPointsAllocated++;
            else if (randomStatChoice == 1) attackPointsAllocated++;
            else if (randomStatChoice == 2) defensePointsAllocated++;
            else initiativePointsAllocated++;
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


    public void continueGame() throws Exception {
        this.metaController.onCombatFinished(true);
    }

    public void applyReward() {
        this.bugemon.resetLeveledUp();
        this.bugemon.restoreFullHP();
        if (chosenRewards != null) {
            for (TargetedReward reward : chosenRewards) {
                reward.apply(bugemon);
            }
        }
        this.metaController.handleBugemonLevelUpRewards();
    }

    public void setAndApplyReward(int i) {
        this.chosenRewards = rewards.get(i);
        applyReward();
    }
}