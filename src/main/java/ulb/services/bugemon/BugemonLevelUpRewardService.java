package ulb.services.bugemon;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.checkerframework.checker.nullness.qual.NonNull;
import ulb.annotations.BugemonLevelUpRewardRandom;
import ulb.models.bugemon.Bugemon;
import ulb.models.effect.Stat;
import ulb.models.reward.StatReward;
import ulb.models.reward.TargetedReward;
import ulb.services.skilltree.PassiveSkillService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Service containing level-up reward generation and application logic for Bugemon.
 */
@Singleton
public class BugemonLevelUpRewardService {

    private final Random random;
    private final PassiveSkillService passiveSkillService;

    @Inject
    public BugemonLevelUpRewardService(@BugemonLevelUpRewardRandom Random random, PassiveSkillService passiveSkillService) {
        this.random = random;
        this.passiveSkillService = passiveSkillService;
    }

    /**
     * Generates a random combination of stat rewards totaling 10 points distributed across stats.
     * HP and Initiative rewards are doubled (x2 multiplier), while Attack and Defense are single value.
     *
     * @return a list of randomly allocated stat rewards
     */
    @NonNull
    public List<StatReward> generateRandomComboReward() {
        int hpPointsAllocated = 0;
        int attackPointsAllocated = 0;
        int defensePointsAllocated = 0;
        int initiativePointsAllocated = 0;
        for (int i = 0; i < 10; i++) {
            int chosenStat = switch (random.nextInt(4)) {
                case 0 -> 0;
                case 1 -> 1;
                case 2 -> 2;
                default -> 3;
            };
            switch (chosenStat) {
                case 0 -> hpPointsAllocated++;
                case 1 -> attackPointsAllocated++;
                case 2 -> defensePointsAllocated++;
                case 3 -> initiativePointsAllocated++;
                default -> throw new IllegalStateException("Unexpected stat choice: " + chosenStat);
            }
        }

        List<StatReward> randomComboReward = new ArrayList<>();
        if (hpPointsAllocated > 0) {
            randomComboReward.add(new StatReward(Stat.HP, hpPointsAllocated * 2));
        }
        if (attackPointsAllocated > 0) {
            randomComboReward.add(new StatReward(Stat.ATTACK, attackPointsAllocated));
        }
        if (defensePointsAllocated > 0) {
            randomComboReward.add(new StatReward(Stat.DEFENSE, defensePointsAllocated));
        }
        if (initiativePointsAllocated > 0) {
            randomComboReward.add(new StatReward(Stat.INITIATIVE, initiativePointsAllocated * 2));
        }
        return randomComboReward;
    }

    /**
     * Generates randomly shuffled reward options for a leveled-up Bugemon.
     * Includes predefined stat rewards and one random combo reward.
     *
     * @return a list of reward option lists to display to the player
     */
    public List<List<StatReward>> generateRewards() {
        List<List<StatReward>> generatedRewards = new ArrayList<>();
        generatedRewards.add(List.of(new StatReward(Stat.HP, 20)));
        generatedRewards.add(List.of(new StatReward(Stat.ATTACK, 10)));
        generatedRewards.add(List.of(new StatReward(Stat.DEFENSE, 10)));
        generatedRewards.add(List.of(new StatReward(Stat.INITIATIVE, 20)));
        generatedRewards.add(generateRandomComboReward());

        Collections.shuffle(generatedRewards);

        int numChoices = 3 + passiveSkillService.getExtraChoiceRewards();
        numChoices = Math.min(numChoices, generatedRewards.size());
        return generatedRewards.subList(0, numChoices);
    }

    /**
     * Applies the selected reward option to the provided bugemon.
     * Resets the level-up flag and restores full HP before applying rewards.
     *
     * @param bugemon bugemon receiving rewards
     * @param chosenRewards available reward options
     * @param rewardIndex selected option index
     */
    public void setAndApplyReward(Bugemon bugemon, List<? extends List<? extends TargetedReward>> chosenRewards, int rewardIndex) {
        List<? extends TargetedReward> selectedRewards = chosenRewards.get(rewardIndex);
        bugemon.resetLeveledUp();
        bugemon.restoreFullHP();
        for (TargetedReward reward : selectedRewards) {
            reward.apply(bugemon);
        }
    }
}

