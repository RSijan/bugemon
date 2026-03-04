package ulb.models;

import java.util.List;
import java.util.Map;

public class Bugemon {
    private final String imagePath;
    private final String type;
    private final int initiative;
    private final int maxPV;
    private final int defaultAttack;
    private final int defaultDefence;

    private int currentPV;
    private int attack;
    private int defence;

//    private final List<Attack> attacks;

    public Bugemon(String imagePath, String type, int attack, int defence, int initiative, int maxPV) {
        this.imagePath = imagePath;
        this.type = type;
        this.attack = attack;
        this.defence = defence;
        this.initiative = initiative;
//        this.attacks = attacks;
        this.maxPV = maxPV;
        this.currentPV = maxPV;
        this.defaultAttack = attack;
        this.defaultDefence = defence;
    }

    public String getImagePath() {
        return imagePath;
    }
    public String getType(){return type;}
    public int getAttack(){return attack;}
    public int getDefence(){return defence;}
    public int getInitiative() {return initiative;}

    public void heal(int value) {
        if (currentPV + value >= maxPV) {
            currentPV = maxPV;
            return;
        }
        currentPV = currentPV + value;
    }

    public void increaseStat(String stat, int valeur) {
        switch(stat.toLowerCase()) {
            case "attaque" -> attack += valeur;
            case "defense" -> defence += valeur;
        }
    }

    public void resetMalus() {
        attack = defaultAttack;
        defence = defaultDefence;
    }
}