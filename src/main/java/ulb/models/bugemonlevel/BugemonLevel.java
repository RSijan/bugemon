package ulb.models.bugemonlevel;

import ulb.utils.Log;

/**
 * Model class responsible for managing the experience (XP) and level progression of a Bugémon.
 * <p>
 * This class handles the logic for calculating XP gains from battles, determining level-up
 * thresholds, and maintaining the state of a Bugémon's current growth. It uses a linear
 * progression formula for level requirements and supports scaling XP rewards based on
 * dungeon depth, encounter difficulty (bosses), and team participation.
 * </p>
 */
public class BugemonLevel {

    private int level;
    private int xp;
    private boolean hasLeveledUp;
    private static final Log LOG = new Log(BugemonLevel.class);

    /**
     * Constructs a BugemonLevel with default values: level 1, 0 XP, and not leveled up.
     */
    public BugemonLevel() {
        this.level = 1;
        this.xp = 0;
        this.hasLeveledUp = false;
    }

    /**
     * Restores this instance to a previously known level, as received over the network.
     * <p>
     * XP within the restored level is set to zero, since only the level itself is
     * transmitted via the DTO. This is acceptable for network play where level is
     * used for display and XP gain calculations, not stat scaling.
     * </p>
     *
     * @param level the level to restore; must be >= 1
     * @throws IllegalArgumentException if {@code level} is less than 1
     */
    public void restoreLevel(int level) {
        if (level < 1) throw new IllegalArgumentException("Level must be >= 1, got: " + level);
        this.level = level;
        this.xp = 0;
    }

    /**
     * Checks if the Bugemon has leveled up.
     *
     * @return true if the Bugemon has leveled up, false otherwise
     */
    public boolean hasLeveledUp() {
        return hasLeveledUp;
    }

    /**
     * Resets the leveled-up flag to false.
     */
    public void resetLeveledUp() {
        this.hasLeveledUp = false;
    }

    /**
     * Marks the Bugemon as having leveled up.
     */
    public void markLeveledUp() {
        this.hasLeveledUp = true;
    }

    /**
     * Processes the Bugemon's accumulated experience to determine if any level-ups have occurred.
     * <p>
     * This method uses a loop to handle cases where the Bugemon gains enough XP to
     * increase multiple levels at once. For each level gained, the required XP
     * for that specific level is subtracted from the total, and the threshold
     * is recalculated for the next level.
     * </p>
     *
     * @see #getLevelUpXpRequired()
     */
    public void updateLevel() {
        int xpRequired = this.getLevelUpXpRequired();
        while (this.xp >= xpRequired) {
            this.level++;
            this.xp -= xpRequired;
            xpRequired = this.getLevelUpXpRequired();
            markLeveledUp();
        }
    }

    /**
     * Calculates the total experience points earned for completing a battle.
     * The formula scales linearly with the floor depth and the number of enemies.
     *
     * @param floorNumber the current floor level in the dungeon (higher floors yield more XP)
     * @param enemyNumber the total count of enemies defeated during the encounter
     * @param isBossFight true if the encounter is a boss fight, false for standard encounters
     * @return the total calculated XP (Base 30 * floor * multiplier * enemy count)
     */
    public int calculateXpForLevel(int floorNumber, int enemyNumber, boolean isBossFight) {
        return 30 * floorNumber * this.getBattleTypeXpMultiplier(isBossFight) * enemyNumber;
    }

    /**
     * Calculates and grants experience points (XP) to the Bugemon after a victorious battle.
     * <p>
     * The XP gain is based on the floor level, the number of enemies, and whether
     * the encounter was a boss fight. It automatically triggers a level check
     * once the XP is added.
     * </p>
     *
     * @param floorNumber      the current floor number where the battle took place
     * @param enemyNumber      the total number of opponents faced during the encounter
     * @param isBossFight      true if the battle was against a boss (doubles the XP)
     * @param totalParticipated the number of Bugemons that participated (XP is split equally)
     * @param xpMultiplier     an additional multiplier applied to the total XP
     * @see #getBattleTypeXpMultiplier(boolean)
     * @see #updateLevel()
     */
    public void earnXp(final int floorNumber, final int enemyNumber, final boolean isBossFight,
                       final int totalParticipated, double xpMultiplier) {
        try {
            final int xpTotal = (int) (calculateXpForLevel(floorNumber, enemyNumber, isBossFight) * xpMultiplier);

            this.xp += xpTotal / totalParticipated;
            this.updateLevel();

        } catch (ArithmeticException e) {
            // Handle the case where 0 Bugemons participated (prevents crash)
            LOG.log("Warning: XP distribution skipped. Reason: totalParticipated was 0.");
        }
    }

    /**
     * Calculates the amount of experience points required to reach the next level.
     * <p>
     * This follows the linear progression formula: 50 + 50 * (n - 1),
     * where 'n' is the current level of the Bugemon.
     * </p>
     *
     * @return the total XP threshold required to level up from the current level
     */
    public int getLevelUpXpRequired() {
        return (50 + 50 * (this.level - 1));
    }

    /**
     * @param isBossFight true if the fight is a boss fight, false otherwise
     * @return the xp multiplier for the battle type (2 for boss fights, 1 otherwise)
     */
    public int getBattleTypeXpMultiplier(boolean isBossFight) {
        return isBossFight ? 2 : 1;
    }

    /**
     * Retrieves the current level of the Bugemon.
     *
     * @return the current level
     */
    public int getLevel() {
        return level;
    }

    /**
     * Retrieves the current XP of the Bugemon.
     *
     * @return the current XP
     */
    public int getXp() {
        return xp;
    }
}