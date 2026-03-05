package ulb.models;

public class Attack {
    private final String name;
    private final int power;
    private final Type type;

    public Attack(String name, int power, Type type){
        this.name = name;
        this.power = power;
        this.type = type;
    }

    public String getName() {return name;}
    public int getPower() {return power;}
    public Type getType() {return type;}
}
