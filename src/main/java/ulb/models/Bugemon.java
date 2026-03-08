package ulb.models;

import java.util.ArrayList;
import java.util.List;
import ulb.models.Type;
import ulb.models.Stat;

/**
 * Represents a Bugemon. Each Bugemon has a name, HP, attack, defense, speed, type, and a set of attacks it can use in battle.
 */
import java.util.List;

public class Bugemon {
    private final String name;
    private final Type type;
    private int maxHP;
    private final int defaultAttack;
    private final int defaultDefence;
    private final int defaultInitiative;
    private List<Attack> moveSet;
    private final String imagePath;

    private int currentHP;
    private int attack;
    private int defence;
    private  int initiative;

    public Bugemon(String name, Type type, int maxHP, int attack, int defence, int initiative, String imagePath) {
        this.name = name;
        this.type = type;
        this.maxHP = maxHP;
        this.attack = attack;
        this.defence = defence;
        this.initiative = initiative;
        this.moveSet = new ArrayList<>();
        this.imagePath = imagePath;

        this.currentHP = maxHP;
        this.defaultAttack = attack;
        this.defaultDefence = defence;
        this.defaultInitiative = initiative;
    }

    /**
     * Creates a new Bugemon with default stats and the specified type.
     * @param type The type of the Bugemon
     */
    public Bugemon(Type type){
        this.name = "Default Bugemon";
        this.type = type;
        this.maxHP = 100;
        this.attack = 50;
        this.defence = 30;
        this.initiative = 20;
        this.moveSet = new ArrayList<>();
        this.imagePath = "";
        this.currentHP = 100;
        this.defaultAttack = 50;
        this.defaultDefence = 30;
        this.defaultInitiative = 20;

    }
    public Bugemon(String imagePath) {
        this.name = "BugémonUnknown";
        this.type = null;
        this.maxHP = 100;
        this.moveSet = new ArrayList<>();
        this.imagePath = imagePath;
        this.currentHP = 100;
        this.defaultAttack = 50;
        this.defaultDefence = 30;
        this.defaultInitiative = 20;

    }

    public String getName() {return name;}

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

    public List<Attack> getMoveSet() {return this.moveSet;}


    /**
     * Checks if the Bugemon is still alive (current HP greater than 0).
     * @return true if the Bugemon is alive, false if it has fainted
     */
    public boolean isAlive() {
        return this.currentHP != 0 ;
    }

    /**
     * Reduces currentHP by damage. Clamps to 0.
     *
     * @param damage must be non-negative
     * @throws IllegalArgumentException if damage is negative
     */
    public void takeDamage(int damage) {
        if (damage < 0){
            throw new IllegalArgumentException("Damage cannot be negative");
        }
        this.currentHP -= damage;
        if (this.currentHP < 0){
            this.currentHP = 0;
        }
    }

    public void replaceAttack(int i, Attack attack) {
        moveSet.set(i, attack);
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
     * Adds an attack to the moveset if not already present and space available.
     *
     * @param newAttack must not be null
     * @throws MoveSetFullException if moveset already contains 3 attacks
     */
    public void learnAttack(Attack newAttack) throws MoveSetFullException{
        //3 is the maximum number of attacks the bugemon can have
        if (!this.moveSet.contains(newAttack) && this.moveSet.size() < 3){
            moveSet.add(newAttack);
        } else if (this.moveSet.size() >= 3) {
            throw new MoveSetFullException(this.name + " has reached the limit of moves");
        }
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

    public void increaseMaxHP(int value) {
        this.maxHP += value;
        this.currentHP += value;
    }

    /**
     * Resets all stats to their default values.
     */
    public void resetMalus() {
        attack = defaultAttack;
        defence = defaultDefence;
        initiative = defaultInitiative;
    }

    @Override
    public String toString() {
        return getName();
    }
}