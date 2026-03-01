package ulb.models;

public class Attack {
    private final String nom;
    private final int puissance;
    private final String type;

    public Attack(String nom, int puissance, String type){
        this.nom = nom;
        this.puissance = puissance;
        this.type = type;
    }

    public String getNom() {return nom;}
    public int getPuissance() {return puissance;}
    public String getType() {return type;}
}
