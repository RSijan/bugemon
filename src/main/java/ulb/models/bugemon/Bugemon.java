package ulb.models.bugemon;

import ulb.exceptions.MoveSetFullException;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.effect.Stat;
import ulb.models.bugemonlevel.BugemonLevel;
import ulb.utils.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a Bugemon.
 */
public class Bugemon {
    private static final Log LOG = new Log(Bugemon.class);

    // Immutable data
    private final BugemonData baseData;

    // Mutable data
    private int currentHP;
    private boolean hasFought;

    // Handled by BugemonStat class
    private final BugemonStat maxHP;
    private final BugemonStat attack;
    private final BugemonStat defense;
    private final BugemonStat initiative;

    private final List<Attack> moveSet;
    private final BugemonLevel levelData;

    public Bugemon(BugemonData data) {
        this.baseData = data;

        this.maxHP = new BugemonStat(data.maxHP());
        this.attack = new BugemonStat(data.attack());
        this.defense = new BugemonStat(data.defense());
        this.initiative = new BugemonStat(data.initiative());

        this.currentHP = this.maxHP.getPermanentValue();
        this.moveSet = new ArrayList<>();
        this.levelData = new BugemonLevel();
        this.hasFought = false;
    }

    /**
     * Reduces the damage taken from the current HP
     */
    public void takeDamage(int damage) throws IllegalArgumentException {
        if (damage < 0) throw new IllegalArgumentException("Damage cannot be negative");
        this.currentHP = Math.max(0, this.currentHP - damage);
    }

    /**
     * Heals the amount to the current HP
     */
    public void heal(int amount) throws IllegalArgumentException {
        if (amount < 0) throw new IllegalArgumentException("Heal amount cannot be negative");
        this.currentHP = Math.min(this.maxHP.getCurrentValue(), this.currentHP + amount);
    }

    /**
     * Adds an attack to the current move set
     */
    public void learnAttack(Attack newAttack) throws MoveSetFullException {
        if (!this.moveSet.contains(newAttack) && this.moveSet.size() < 3) {
            moveSet.add(newAttack);
        } else if (this.moveSet.size() >= 3) {
            throw new MoveSetFullException(this.baseData.name() + " has reached the limit of moves.");
        }
    }

    /**
     * Replaces an attack currently in the moveset by a new one
     * @param i the index of the attack to be replaced
     * @param attack the new attack to be learned
     */
    public void replaceAttack(int i, Attack attack) {
        moveSet.set(i, attack);
    }

    /**
     * Updates the value of the specified stat by adding the given value.
     *
     * @param stat  the stat to update (HP, ATTACK, DEFENSE, or INITIATIVE)
     * @param value the value to add to the selected stat
     */
    public void updateStatTemporarily(Stat stat, int value) {
        switch (stat) {
            case HP -> increaseMaxHP(value, false);
            case ATTACK     -> attack.boostTemporarily(value);
            case DEFENSE    -> defense.boostTemporarily(value);
            case INITIATIVE -> initiative.boostTemporarily(value);
        }
    }

    /**
     * Updates the value of the specified stat by adding the given value permanently.
     * @param stat  the stat to update (HP, ATTACK, DEFENSE, or INITIATIVE)
     * @param value the value to add to the selected stat
     */
    public void updateStatPermanently(Stat stat, int value) {
        switch (stat) {
            case HP -> increaseMaxHP(value, true);
            case ATTACK     -> attack.boostPermanently(value);
            case DEFENSE    -> defense.boostPermanently(value);
            case INITIATIVE -> initiative.boostPermanently(value);
        }
    }

    private void increaseMaxHP(int value, boolean isPermanent) {
        if (isPermanent) { maxHP.boostPermanently(value); }
        else             { maxHP.boostTemporarily(value); }
        this.currentHP += value;
    }

    public void resetStatToBase() {
        maxHP.resetToPermanent();
        attack.resetToPermanent();
        defense.resetToPermanent();
        initiative.resetToPermanent();
        currentHP = Math.min(currentHP, maxHP.getCurrentValue());
    }

    public void earnXp(int floorNumber, int enemyNumber, boolean isBossFight, int totalParticipated, double xpMultiplier) {
        LOG.log(this.baseData.name() + " earned XP with multiplier " + xpMultiplier);
        this.levelData.earnXp(floorNumber, enemyNumber, isBossFight, totalParticipated, xpMultiplier);
    }

    /**
     * Restores the Bugemon's level to a previously known value, as received over the network.
     * XP within the restored level is set to zero (only level is transmitted in the DTO).
     *
     * @param level the level to restore; must be >= 1
     */
    public void restoreLevel(int level) { levelData.restoreLevel(level); }

    public void resetLeveledUp()  { levelData.resetLeveledUp(); }
    public void markLeveledUp()   { levelData.markLeveledUp(); }
    public boolean hasLeveledUp() { return levelData.hasLeveledUp(); }
    public int getLevel()         { return this.levelData.getLevel(); }
    public int getXp()            { return this.levelData.getXp(); }

    public void restoreFullHP() { this.currentHP = this.maxHP.getCurrentValue(); }
    public void resetCombatParticipation() { this.hasFought = false; }
    public void markCombatParticipation() { this.hasFought = true; }
    public boolean hasParticipated() { return this.hasFought; }
    public boolean isAlive() { return this.currentHP > 0; }

    // Getters

    public BugemonData getBaseData() { return this.baseData; }
    public String getName() { return this.baseData.name(); }
    public String getId() { return baseData.id(); }
    public String getImagePath() { return baseData.imagePath(); }
    public Type getType() { return baseData.type(); }

    public int getCurrentHP()  { return this.currentHP; }
    public int getMaxHP()      { return this.maxHP.getCurrentValue(); }
    public int getAttack()     { return this.attack.getCurrentValue(); }
    public int getDefense()    { return this.defense.getCurrentValue(); }
    public int getInitiative() { return this.initiative.getCurrentValue(); }

    public float getAttackFactor()  { return (this.attack.getCurrentValue() + 100f) / 100f; }
    public float getDefenseFactor() {
        float divisor = 100f + this.defense.getCurrentValue();

        // Prevent division by zero OR negative defense resulting in weird buffs
        if (divisor <= 0) {
            return 0.001f; // Return a near-zero value or a capped minimum
        }

        return 100f / divisor;
    }
    public List<Attack> getMoveSet() { return Collections.unmodifiableList(this.moveSet); }
    public int getIndexOfAttack(Attack attack) { return this.moveSet.indexOf(attack); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Bugemon bugemon = (Bugemon) o;
        return Objects.equals(this.baseData.name(), bugemon.baseData.name());
    }

    @Override
    public int hashCode() { return Objects.hash(this.baseData.name()); }

    @Override
    public String toString() { return getName() + " (Lv." + getLevel() + ")"; }
}