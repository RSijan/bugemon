package ulb.models.bugemon;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Bugemon {
    private String name;
    private int maxHP;
    private int currentHP;
    private int attack;
    private int defense;
    private int speed;
    private BugemonType type;
    private List<Attack> moveSet;
    private final String imagePath;

    public Bugemon(String name, int maxHP, int attack, int defense, int speed, BugemonType type, String imagePath){
        this.name = name;
        this.maxHP = maxHP;
        this.currentHP = maxHP; // Start at full health
        this.attack = attack;
        this.defense = defense;
        this.speed = speed;
        this.type = type;
        this.moveSet = new ArrayList<>();
        this.imagePath = imagePath;
    }

    public Bugemon(String imagePath) {
        this.imagePath = imagePath;
        this.name = "Inconnu"; // Valeur par défaut pour le menu
        this.maxHP = 100;
        this.currentHP = 100;
        this.attack = 10;
        this.defense = 10;
        this.speed = 10;
        this.type = null;
        this.moveSet = new ArrayList<>();
    }

    public String getImagePath() {
        return imagePath;
    }

    public boolean isAlive() {
        return this.currentHP > 0 ;
    }

    void takeDamage(int damage) {
        if (damage < 0){
            throw new IllegalArgumentException("Damage cannot be negative");
        }
        this.currentHP -= damage;
        if (this.currentHP < 0){
            this.currentHP = 0;
        }
    }

    void heal(int amount) {
        if (amount < 0){
            throw new IllegalArgumentException("Heal amount cannot be negative");
        }
        this.currentHP += amount;
        if (this.currentHP > this.maxHP){
            this.currentHP = this.maxHP;
        }
    }

    void learnAttack(Attack newAttack) throws MoveSetFullException{
        //3 is the maximum number of attacks the bugemon can have
        if (!this.moveSet.contains(newAttack) && this.moveSet.size() < 3) {
            moveSet.add(newAttack);
        } else if (this.moveSet.size() >= 3) {
            throw new MoveSetFullException(this.name + " has reached the limit of moves");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Bugemon bugemon = (Bugemon) o;
        return Objects.equals(this.name, bugemon.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    public String getName() { return this.name; }
    int getCurrentHP() { return this.currentHP; }
    int getMaxHP() { return this.maxHP; }
    int getAttack() { return this.attack; }
    int getDefense() { return this.defense; }
    int getSpeed() { return this.speed; }
    BugemonType getType() { return this.type; }
    List<Attack> getMoveSet() {return this.moveSet;}
}
