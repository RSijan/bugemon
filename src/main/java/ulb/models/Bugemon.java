package ulb.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Bugemon. Each Bugemon has a name, HP, attack, defense, speed, type, and a set of attacks it can use in battle.
 */
public class Bugemon {
    private final String imagePath;
    private final String name;
    private int maxHP;
    private int currentHP;
    private int attack;
    private int defense;
    private int speed;
    private final BugemonType type;
    private List<Attack> moveSet;

    /**
     * Creates a new Bugemon with the specified name, stats, and type.
     * @param name
     * @param maxHP
     * @param attack
     * @param defense
     * @param speed
     * @param type
     */
    public Bugemon(String name, int maxHP, int attack, int defense, int speed, BugemonType type){
        this.name = name;
        this.maxHP = maxHP;
        this.currentHP = maxHP; // Start at full health
        this.attack = attack;
        this.defense = defense;
        this.speed = speed;
        this.type = type;
        this.moveSet = new ArrayList<>();
        this.imagePath = "";
    }

    /**
     * Creates a new Bugemon with default stats and the specified type.
     * @param type The type of the Bugemon
     */
    public Bugemon(BugemonType type){
        this.name = "Default Bugemon";
        this.maxHP = 100;
        this.currentHP = 100;
        this.attack = 50;
        this.defense = 30;
        this.speed = 20;
        this.type = type;
        this.moveSet = new ArrayList<>();
        this.imagePath = ""; 
    }

    
    public Bugemon(String imagePath) {
        this.imagePath = imagePath;
        this.name = "BugémonUnknown";
        this.maxHP = 100;
        this.currentHP = 100;
        this.type = null;
        this.moveSet = new ArrayList<>();
    }

    public String getImagePath() {
        return imagePath;
    }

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

    /**
     * Increases currentHP by amount. Clamps to maxHP.
     * 
     * @param amount must be non-negative
     * @throws IllegalArgumentException if amount is negative
     */
    public void heal(int amount) {
        if (amount < 0){
            throw new IllegalArgumentException("Heal amount cannot be negative");
        }
        this.currentHP += amount;
        if (this.currentHP > this.maxHP){
            this.currentHP = this.maxHP;
        }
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

    public double getEffectivenessAgainst(BugemonType otherType) {

        double effectiveness = 1;
        switch (this.type) {
            case AQUA:
                if (otherType == BugemonType.FLORA) {
                    effectiveness = 0.75;
                } else if (otherType == BugemonType.PYRO) {
                    effectiveness = 1.5;
                }
                break;
            case PYRO:
                if (otherType == BugemonType.AQUA) {
                    effectiveness = 0.75;
                } else if (otherType == BugemonType.LITHO) {
                    effectiveness = 1.5;
                }
                break;
            case LITHO:
                if (otherType == BugemonType.PYRO) {
                    effectiveness = 0.75;
                } else if (otherType == BugemonType.FLORA) {
                    effectiveness = 1.5;
                }
                break;
            case FLORA:
                if (otherType == BugemonType.LITHO) {
                    effectiveness = 0.75;
                } else if (otherType == BugemonType.AQUA) {
                    effectiveness = 1.5;
                }
                break;
        }
        return effectiveness;
    }

    // Getters

    public String getName() { return this.name; }

    public int getCurrentHP() { return this.currentHP; }

    public int getMaxHP() { return this.maxHP; }

    public int getAttack() { return this.attack; }

    public int getDefense() { return this.defense; }

    public int getSpeed() { return this.speed; }

    public BugemonType getType() { return this.type; }

    public List<Attack> getMoveSet() {return this.moveSet;}

}
