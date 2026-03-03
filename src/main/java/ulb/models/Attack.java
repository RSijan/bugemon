package ulb.models;

public class Attack {
    private final String name;
    private final int power;
    private final String type;

    public Attack(String nom, int puissance, String type){
        this.name = nom;
        this.power = puissance;
        this.type = type;
    }

    public String getName() {return name;}
    public int getPower() {return power;}
    public String getType() {return type;}
}
