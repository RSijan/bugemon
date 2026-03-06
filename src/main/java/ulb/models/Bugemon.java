package ulb.models;

public class Bugemon {
    private final String imagePath;
    private final Type type;
    private final int maxHP;
    private final int defaultAttack;
    private final int defaultDefence;
    private final int defaultInitiative;

    private int currentHP;
    private int attack;
    private int defence;
    private  int initiative;

    public Bugemon(String imagePath, Type type, int attack, int defence, int initiative, int maxHP) {
        this.imagePath = imagePath;
        this.type = type;
        this.attack = attack;
        this.defence = defence;
        this.initiative = initiative;
        this.maxHP = maxHP;
        this.currentHP = maxHP;
        this.defaultAttack = attack;
        this.defaultDefence = defence;
        this.defaultInitiative = initiative;
    }

    public String getImagePath() {
        return imagePath;
    }

    public Type getType() {
        return type;
    }

    public int getAttack() {
        return attack;
    }

    public int getDefence() {
        return defence;
    }

    public int getInitiative() {
        return initiative;
    }

    public int getCurrentHP() {
        return currentHP;
    }

    public int getMaxHP() {
        return maxHP;
    }

    public int setCurrentHP(int value) {
        return currentHP = value;
    }

    /**
     * Heals the entity by a given amount without exceeding the maximum HP.
     * @param value the amount of HP to restore (must be non-negative)
     */
    public void heal(int value) {
        if (value < 0) {
            throw new IllegalArgumentException("Heal amount cannot be negative");
        }
        if (currentHP + value >= maxHP) {
            currentHP = maxHP;
            return;
        }
        currentHP = currentHP + value;
    }

    /**
     * Updates the value of the specified stat by adding the given value.
     * @param stat the stat to update (ATTACK, DEFENSE, or INITIATIVE)
     * @param value the value to add to the selected stat
     */
    public void updateStat(Stat stat, int value) {
        switch (stat) {
            case ATTACK -> attack += value;
            case DEFENSE -> defence += value;
            case INITIATIVE -> initiative += value;
        }
    }

    /**
     * Resets all stats to their default values.
     */
    public void resetMalus() {
        attack = defaultAttack;
        defence = defaultDefence;
        initiative = defaultInitiative;
    }
}