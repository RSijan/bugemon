package ulb.models;

public class Bugemon {
    private final String imagePath;
    private final Type type;
    private final int maxHP;
    private final int defaultAttack;
    private final int defaultDefence;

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

    public void updateStat(Stat stat, int value) {
        switch (stat) {
            case ATTACK -> attack += value;
            case DEFENSE -> defence += value;
            case INITIATIVE -> initiative += value;
        }
    }

    public void resetMalus() {
        attack = defaultAttack;
        defence = defaultDefence;
    }
}