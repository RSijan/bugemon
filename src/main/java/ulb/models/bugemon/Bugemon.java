package ulb.models.bugemon;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.attack.MoveSetFullException;
import ulb.models.attack.Stat;
import ulb.models.bugemonlevel.BugemonLevel;

/**
 * Represents a Bugemon. Each Bugemon has a name, HP, attack, defense, speed, type, and a set of attacks it can use in battle.
 */
public class Bugemon {
    private final String imagePath;
    private final int defaultAttack;
    private final int defaultDefense;
    private final int defaultInitiative;
    private String name;
    private int maxHP;
    private int currentHP;
    private int attack;
    private int defense;
    private int initiative;
    private Type type;
    private List<Attack> moveSet;
    private BugemonLevel level;
    private boolean hasFought;

    public Bugemon(String name, int maxHP, int attack, int defense, int initiative, Type type, String imagePath) {
        this.name = name;
        this.maxHP = maxHP;
        this.currentHP = maxHP; // Start at full health
        this.attack = attack;
        this.defense = defense;
        this.initiative = initiative;
        this.type = type;
        this.moveSet = new ArrayList<>();
        this.imagePath = imagePath;

        this.currentHP = maxHP;
        this.defaultAttack = attack;
        this.defaultDefense = defense;
        this.defaultInitiative = initiative;
        this.level = new BugemonLevel();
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

        this.defaultAttack = 50;
        this.defaultDefense = 30;
        this.defaultInitiative = 20;
        this.level = new BugemonLevel();
    }

    public String getImagePath() {
        return imagePath;
    }

    public boolean isAlive() {
        return this.currentHP > 0;
    }

    public void takeDamage(int damage) {
        if (damage < 0) {
            throw new IllegalArgumentException("Damage cannot be negative");
        }
        this.currentHP -= damage;
        if (this.currentHP < 0) {
            this.currentHP = 0;
        }
    }

    public void heal(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Heal amount cannot be negative");
        }
        this.currentHP += amount;
        if (this.currentHP > this.maxHP) {
            this.currentHP = this.maxHP;
        }
    }

    public void learnAttack(Attack newAttack) throws MoveSetFullException {
        //3 is the maximum number of attacks the bugemon can have
        if (!this.moveSet.contains(newAttack) && this.moveSet.size() < 3) {
            moveSet.add(newAttack);
        } else if (this.moveSet.size() >= 3) {
            throw new MoveSetFullException(this.name + " has reached the limit of moves.");
        }
    }

    public void replaceAttack(int i, Attack attack) {
        moveSet.set(i, attack);
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Bugemon bugemon = (Bugemon) o;
        return Objects.equals(this.name, bugemon.name);
    }

    public double getEffectivenessAgainst(Type otherType) {

        double effectiveness = 1;
        switch (this.type) {
            case AQUA:
                if (otherType == Type.FLORA) {
                    effectiveness = 0.75;
                } else if (otherType == Type.PYRO) {
                    effectiveness = 1.5;
                }
                break;
            case PYRO:
                if (otherType == Type.AQUA) {
                    effectiveness = 0.75;
                } else if (otherType == Type.LITHO) {
                    effectiveness = 1.5;
                }
                break;
            case LITHO:
                if (otherType == Type.PYRO) {
                    effectiveness = 0.75;
                } else if (otherType == Type.FLORA) {
                    effectiveness = 1.5;
                }
                break;
            case FLORA:
                if (otherType == Type.LITHO) {
                    effectiveness = 0.75;
                } else if (otherType == Type.AQUA) {
                    effectiveness = 1.5;
                }
                break;
        }
        return effectiveness;
    }

    /**
     * Updates the value of the specified stat by adding the given value.
     *
     * @param stat  the stat to update (ATTACK, DEFENSE, or INITIATIVE)
     * @param value the value to add to the selected stat
     */
    public void updateStat(Stat stat, int value) {
        switch (stat) {
            case ATTACK -> attack += value;
            case DEFENSE -> defense += value;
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
        defense = defaultDefense;
        initiative = defaultInitiative;
    }

    public void restoreFullHP() {
        this.currentHP = this.maxHP;
    }

    public void earnXp(int floorNumber, int enemyNumber, boolean isBossFight, int totalParticipated){
        System.out.println(this.name + " earned " + this.level.calculateXpForLevel(floorNumber, enemyNumber, isBossFight)/totalParticipated + " XP");
        this.level.earnXp(floorNumber, enemyNumber, isBossFight, totalParticipated);
    }

    @Override
    public String toString() {
        return getName();
    }


    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCurrentHP() {
        return this.currentHP;
    }

    public int getMaxHP() {
        return this.maxHP;
    }

    public int getAttack() {
        return this.attack;
    }

    public int getDefense() {
        return this.defense;
    }

    public int getInitiative() {
        return this.initiative;
    }

    public Type getType() {
        return this.type;
    }

    public List<Attack> getMoveSet() {
        return this.moveSet;
    }

    public BugemonLevel getLevel() {
        return this.level;
    }

    public void resetCombatParticipation(){ this.hasFought = false;}

    public void markCombatParticipation(){this.hasFought = true;}

    public boolean hasParticipated(){return this.hasFought;}
}

