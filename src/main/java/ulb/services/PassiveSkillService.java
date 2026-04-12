package ulb.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.PlayerState;
import ulb.models.skilltree.Node;
import ulb.models.skilltree.NodeType;
import ulb.models.skills.*;
import ulb.models.attack.Stat;
import ulb.models.Type;

/**
 * Service responsible for calculating and retrieving passive bonuses
 * derived from the player's active skill tree nodes.
 */
@Singleton
public class PassiveSkillService {
    private final PlayerState playerState;

    /**
     * Constructs the PassiveSkillService.
     *
     * @param playerState the current state of the player containing the skill tree
     */
    @Inject
    public PassiveSkillService(PlayerState playerState) {
        this.playerState = playerState;
    }

    /**
     * Calculates the number of extra reward choices available upon leveling up.
     *
     * @return the additional number of reward choices
     */
    public int getExtraChoiceRewards() {
        int extraChoices = 0;
        for (Node node : playerState.getSkillTree().getAllNodes()) {
            if (node.getState() == NodeType.ACTIVE && node.getEffect() instanceof ChoiceRewardSkill choiceSkill) {
                extraChoices += (choiceSkill.getValue() - 3) * node.getCurrentLevel();
            }
        }
        return extraChoices;
    }

    /**
     * Calculates the percentage of maximum HP to regenerate after a combat.
     *
     * @return the post-combat health regeneration percentage
     */
    public int getPostCombatRegenPercentage() {
        int regen = 0;
        for (Node node : playerState.getSkillTree().getAllNodes()) {
            if (node.getState() == NodeType.ACTIVE && node.getEffect() instanceof PostCombatRegenSkill regenSkill) {
                regen += regenSkill.getValue() * node.getCurrentLevel();
            }
        }
        return regen;
    }

    /**
     * Retrieves the total experience (XP) multiplier from active skills.
     *
     * @return the XP multiplier (e.g., 1.2 for a 20% boost)
     */
    public double getXpMultiplier() {
        double multiplier = 1.0;
        for (Node node : playerState.getSkillTree().getAllNodes()) {
            if (node.getState() == NodeType.ACTIVE && node.getEffect() instanceof XpMultiplierSkill xpSkill) {
                multiplier += (xpSkill.getMultiplier() - 1.0) * node.getCurrentLevel();
            }
        }
        return multiplier;
    }

    /**
     * Calculates the damage multiplier for a specific attack type.
     *
     * @param attackType the elemental type of the attack
     * @return the damage multiplier for the given type
     */
    public double getTypeDamageMultiplier(Type attackType) {
        double multiplier = 1.0;
        for (Node node : playerState.getSkillTree().getAllNodes()) {
            if (node.getState() == NodeType.ACTIVE && node.getEffect() instanceof TypeMultiplierSkill typeSkill) {
                if (typeSkill.getTargetedType() == attackType) {
                    multiplier += (typeSkill.getModifier() - 1.0) * node.getCurrentLevel();
                }
            }
        }
        return multiplier;
    }

    /**
     * Retrieves the flat bonus added to the base critical hit chance.
     *
     * @return the critical hit chance bonus (in percentage points)
     */
    public int getCriticalHitChanceBonus() {
        int bonus = 0;
        for (Node node : playerState.getSkillTree().getAllNodes()) {
            if (node.getState() == NodeType.ACTIVE && node.getEffect() instanceof CriticalBonusSkill critSkill) {
                bonus += critSkill.getModifier() * node.getCurrentLevel();
            }
        }
        return bonus;
    }

    /**
     * Calculates the total flat bonus applied to a specific combat statistic.
     *
     * @param targetStat the stat to check (e.g., Attack, Defense, HP)
     * @return the total bonus value for the specified stat
     */
    public int getStatBonus(Stat targetStat) {
        int totalBonus = 0;
        for (Node node : playerState.getSkillTree().getAllNodes()) {
            if (node.getState() == NodeType.ACTIVE && node.getEffect() instanceof StatBonusSkill statSkill) {
                if (statSkill.getTargetedStat() == targetStat) {
                    totalBonus += statSkill.getModifier() * node.getCurrentLevel();
                }
            }
        }

        return totalBonus;
    }

    /**
     * Retrieves the number of extra starting items the player is allowed to choose.
     *
     * @return the quantity of bonus starting items
     */
    public int getBonusStartingItemsQuantity() {
        int quantity = 0;
        for (Node node : playerState.getSkillTree().getAllNodes()) {
            if (node.getState() == NodeType.ACTIVE && node.getEffect() instanceof BonusObjectSkill bonusSkill) {
                quantity += bonusSkill.getQuantity() * node.getCurrentLevel();
            }
        }

        return quantity;
    }
}