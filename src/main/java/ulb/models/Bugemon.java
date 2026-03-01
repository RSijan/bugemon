package ulb.models;

public class Bugemon {
    private final String imagePath;
    private final String type;
    private final int attack;
    private final int defence;
    private final int initiative;

    public Bugemon(String imagePath, String type, int attack, int defence, int initiative) {
        this.imagePath = imagePath;
        this.type = type;
        this.attack = attack;
        this.defence = defence;
        this.initiative = initiative;

    }

    public String getImagePath() {
        return imagePath;
    }
    public String getType(){return type;}
    public int getAttack(){return attack;}
    public int getDefence(){return defence;}
    public int getInitiative() {return initiative;}
}
