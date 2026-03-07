package ulb.models.bugemon;

public class Attack {

    String name;
    int power;
    BugemonType type;
    AttackEffect effect;

    public Attack(String name, int power, BugemonType type, AttackEffect effect) {
        this.name = name;
        this.power = power;
        this.type = type;
        this.effect = effect;
    }


    public String getName() {return name;}
    public int getPower() {return power;}
    public BugemonType getType() {return type;}
    public AttackEffect getEffect() {return effect;}

}

