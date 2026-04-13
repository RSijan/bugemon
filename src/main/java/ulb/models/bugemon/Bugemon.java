package ulb.models.bugemon;

import ulb.exceptions.MoveSetFullException;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.attack.Stat;
import ulb.models.bugemonlevel.BugemonLevel;
import ulb.utils.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a Bugemon. Each Bugemon has a name, HP, attack, defense, speed, type, and a set of attacks it can use in battle.
 */
public class Bugemon {
    private static final Log LOG = new Log(Bugemon.class);

    private final String imagePath;
    private String id;
    private int baseHP;
    private int baseAttack;
    private int baseDefense;
    private int baseInitiative;
    private String name;
    private int maxHP;
    private int currentHP;
    private int attack;
    private int defense;
    private int initiative;
    private final Type type;
    private final List<Attack> moveSet;
    private final BugemonLevel levelData;
    private boolean hasFought;



    /**
     * Constructs a Bugemon with the specified attributes.
     *
     * @param name the name of the Bugemon
     * @param maxHP the maximum HP of the Bugemon
     * @param attack the attack stat of the Bugemon
     * @param defense the defense stat of the Bugemon
     * @param initiative the initiative stat of the Bugemon
     * @param type the type of the Bugemon
     * @param imagePath the path to the Bugemon's image
     */
    public Bugemon(String id, String name, int maxHP, int attack, int defense, int initiative, Type type, String imagePath) {
        this.id = id;
        this.name = name;
        this.maxHP = maxHP;
        // Start at full health
        this.currentHP = maxHP;
        this.attack = attack;
        this.defense = defense;
        this.initiative = initiative;
        this.type = type;
        this.moveSet = new ArrayList<>();
        this.imagePath = imagePath;
        this.baseHP = maxHP;
        this.baseAttack = attack;
        this.baseDefense = defense;
        this.baseInitiative = initiative;
        this.levelData = new BugemonLevel();
        this.hasFought = false;
    }

    public Bugemon(String imagePath) {
        this.imagePath = imagePath;
        this.name = "Inconnu"; // Valeur par défaut pour le menu
        this.maxHP = 100;
        this.currentHP = 100;
        this.attack = 10;
        this.defense = 10;
        this.initiative = 10;
        this.type = null;
        this.moveSet = new ArrayList<>();

        this.baseHP = 100;
        this.baseAttack = 50;
        this.baseDefense = 30;
        this.baseInitiative = 20;
        this.levelData = new BugemonLevel();

    }

    /**
     * Reduces the Bugemon's current HP by the specified damage amount.
     * Ensures HP does not go below 0.
     *
     * @param damage the amount of damage to take
     * @throws IllegalArgumentException if damage is negative
     */
    public void takeDamage(int damage) throws IllegalArgumentException {
        if (damage < 0) {
            throw new IllegalArgumentException("Damage cannot be negative");
        }
        this.currentHP -= damage;
        if (this.currentHP < 0) {
            this.currentHP = 0;
        }
    }

    /**
     * Increases the Bugemon's current HP by the specified amount.
     * Ensures HP does not exceed max HP.
     *
     * @param amount the amount of HP to heal
     * @throws IllegalArgumentException if amount is negative
     */
    public void heal(int amount) throws IllegalArgumentException {
        if (amount < 0) {
            throw new IllegalArgumentException("Heal amount cannot be negative");
        }
        this.currentHP += amount;
        if (this.currentHP > this.maxHP) {
            this.currentHP = this.maxHP;
        }
    }

    /**
     * Attempts to teach a new attack to the Bugemon.
     * Adds the attack if the move set is not full and the attack is not already known.
     *
     * @param newAttack the attack to learn
     * @throws MoveSetFullException if the move set is already full
     */
    public void learnAttack(Attack newAttack) throws MoveSetFullException {
        //3 is the maximum number of attacks the bugemon can have
        if (!this.moveSet.contains(newAttack) && this.moveSet.size() < 3) {
            moveSet.add(newAttack);
        } else if (this.moveSet.size() >= 3) {
            throw new MoveSetFullException(this.name + " has reached the limit of moves.");
        }
    }

    /**
     * Replaces an attack in the move set at the specified index with a new attack.
     *
     * @param i the index of the attack to replace
     * @param attack the new attack to set
     */
    public void replaceAttack(int i, Attack attack) {
        moveSet.set(i, attack);
    }

    /**
     * Checks if the Bugemon has leveled up.
     *
     * @return true if the Bugemon has leveled up, false otherwise
     */
    public boolean hasLeveledUp() {
        return levelData.hasLeveledUp();
    }

    /**
     * Resets the leveled-up flag for the Bugemon.
     */
    public void resetLeveledUp() {
        levelData.resetLeveledUp();
    }

    /**
     * Marks the Bugemon as having leveled up.
     */
    public void markLeveledUp() {
        levelData.markLeveledUp();
    }

    /**
     * Updates the value of the specified stat by adding the given value.
     *
     * @param stat  the stat to update (ATTACK, DEFENSE, or INITIATIVE)
     * @param value the value to add to the selected stat
     */
    public void updateStat(Stat stat, int value) {
        switch (stat) {
            case ATTACK -> attack = verifyValue(attack + value);
            case DEFENSE -> defense = verifyValue(defense + value);
            case INITIATIVE -> initiative = verifyValue(initiative + value);
            case HP -> increaseMaxHP(value);
        }
    }

    /**
     * update the value of the specified stat by adding the given value permanently.
     * @param stat  the stat to update (ATTACK, DEFENSE, or INITIATIVE)
     * @param value the value to add to the selected stat
     */
    public void updateStatPermanently(Stat stat, int value) {
        switch(stat) {
            case ATTACK -> {
                baseAttack = verifyValue(baseAttack + value);
                attack = verifyValue(attack + value);
            }
            case DEFENSE -> {
                baseDefense = verifyValue(baseDefense + value);
                defense = verifyValue(defense + value);
            }
            case INITIATIVE -> {
                baseInitiative = verifyValue(baseInitiative + value);
                initiative = verifyValue(initiative + value);
            }
            case HP -> {
                baseHP += value;
                increaseMaxHP(value);
            }
        }
    }


    /**
     * Increases the maximum HP of the Bugemon and restores the current HP accordingly.
     *
     * @param value the amount to increase max HP by
     */
    public void increaseMaxHP(int value) {
        this.maxHP += value;
        this.currentHP += value;
    }

    /**
     * Resets all stats to their default values.
     */
    public void resetStatToBase() {
        maxHP = baseHP;
        attack = baseAttack;
        defense = baseDefense;
        initiative = baseInitiative;
        currentHP = Math.min(currentHP, maxHP);
    }

    /**
     * Awards XP to the Bugemon based on the floor number, enemy number, boss fight status, and participation.
     *
     * @param floorNumber the current floor number
     * @param enemyNumber the number of enemies
     * @param isBossFight true if it was a boss fight, false otherwise
     * @param totalParticipated the total number of participating Bugémons
     */
    public void earnXp(int floorNumber, int enemyNumber, boolean isBossFight, int totalParticipated, double xpMultiplier) {
        LOG.log(this.name + " earned XP with multiplier " + xpMultiplier);
        this.levelData.earnXp(floorNumber, enemyNumber, isBossFight, totalParticipated, xpMultiplier);
    }

    /**
     * Restores the Bugemon's current HP to its maximum value.
     */
    public void restoreFullHP() {
        this.currentHP = this.maxHP;
    }

    /**
     * Resets the combat participation flag for the Bugemon.
     */
    public void resetCombatParticipation() {
        this.hasFought = false;
    }

    /**
     * Marks the Bugemon as having participated in combat.
     */
    public void markCombatParticipation() {
        this.hasFought = true;
    }

    /**
     * Checks if the Bugemon has participated in combat.
     *
     * @return true if the Bugemon has participated, false otherwise
     */
    public boolean hasParticipated() {
        return this.hasFought;
    }

    /**
     * Compares this Bugemon to another object for equality.
     * Two Bugémons are equal if they have the same name.
     *
     * @param o the object to compare to
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Bugemon bugemon = (Bugemon) o;
        return Objects.equals(this.name, bugemon.name);
    }

    /**
     * Returns a string representation of the Bugemon, including name and level.
     *
     * @return a string representation of the Bugemon
     */
    @Override
    public String toString() {
        return getName() + " (Lv." + getLevel() + ")";
    }

    /**
     * Returns the hash code for this Bugemon, based on its name.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    /**
     * Retrieves the image path for the Bugemon.
     *
     * @return the image path
     */
    public String getImagePath() {
        return imagePath;
    }

    /**
     * Checks if the Bugemon is alive (has HP greater than 0).
     *
     * @return true if the Bugemon is alive, false otherwise
     */
    public boolean isAlive() {
        return this.currentHP > 0;
    }

    /**
     * @return the valid value (>0)
     */
    private int verifyValue(int value) {
        return Math.max(value, 0);
    }

    /**
     * Retrieves the name of the Bugemon.
     *
     * @return the name
     */
    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCurrentHP() {
        return this.currentHP;
    }

    /**
     * Retrieves the maximum HP of the Bugemon.
     *
     * @return the max HP
     */
    public int getMaxHP() {
        return this.maxHP;
    }

    /**
     * Retrieves the attack stat of the Bugemon.
     *
     * @return the attack stat
     */
    public int getAttack() {
        return this.attack;
    }

    /**
     * Retrieves the defense stat of the Bugemon.
     *
     * @return the defense stat
     */
    public int getDefense() {
        return this.defense;
    }

    /**
     * Retrieves the initiative stat of the Bugemon.
     *
     * @return the initiative stat
     */
    public int getInitiative() {
        return this.initiative;
    }

    /**
     * Retrieves the type of the Bugemon.
     *
     * @return the type
     */
    public Type getType() {
        return this.type;
    }

    /**
     * Retrieves an unmodifiable list of the Bugemon's move set.
     *
     * @return the move set
     */
    public List<Attack> getMoveSet() {
        return Collections.unmodifiableList(this.moveSet);
    }

    /**
     * Calculates the attack factor based on the attack stat.
     *
     * @return the attack factor
     */
    public float getAttackFactor() {
        return (this.attack + 100f) / 100f;
    }

    /**
     * Calculates the defense factor based on the defense stat.
     *
     * @return the defense factor
     */
    public float getDefenseFactor() {
        return 100f / (100f + this.defense);
    }

    /**
     * Retrieves the current level of the Bugemon.
     *
     * @return the level
     */
    public int getLevel() {
        return this.levelData.getLevel();
    }

    /**
     * Retrieves the current XP of the Bugemon.
     *
     * @return the XP
     */
    public int getXp() {
        return this.levelData.getXp();
    }

    /**
     * Finds the index of the specified attack in the move set.
     *
     * @param attack the attack to find
     * @return the index of the attack, or -1 if not found
     */
    public int getIndexOfAttack(Attack attack){
        return this.moveSet.indexOf(attack);
    }

    public String getId() {
        return id;
    }
}




