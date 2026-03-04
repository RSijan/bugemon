package ulb.models;

import java.util.List;

public class Bugemon {
    private final String imagePath;
    private final String type;

    private final int attack;
    private final int defence;
    private final int initiative;

    private final List<Attack> attacks;

    public Bugemon(String imagePath, String type, int attack, int defence, int initiative, List<Attack> attacks) {
        this.imagePath = imagePath;
        this.type = type;
        this.attack = attack;
        this.defence = defence;
        this.initiative = initiative;
        this.attacks = attacks;
    }

    public String getImagePath() {
        return imagePath;
    }
    public String getType(){return type;}
    public int getAttack(){return attack;}
    public int getDefence(){return defence;}
    public int getInitiative() {return initiative;}

    public void replaceAttack(int i, Attack attack) {
        attacks.set(i, attack);
    }
}
