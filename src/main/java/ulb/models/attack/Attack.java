package ulb.models.attack;


import ulb.models.Type;
import ulb.models.bugemon.Bugemon;

/**
 * Represents an attack that a Bugemon can use in battle. Each attack has an id, name, power, type, and an effect.
 */
public class Attack {
    private final String id;
    private final String name;
    private final int power;
    private final Type type;
    private final AttackEffect effect;

    /**
     * Creates a new Attack with the specified id, name, power, type, and effect.
     *
     * @param id
     * @param name
     * @param power
     * @param type
     * @param effect
     */
    public Attack(String id, String name, int power, Type type, AttackEffect effect) {
        this.id = id;
        this.name = name;
        this.power = power;
        this.type = type;
        this.effect = effect;
    }

    /**
     * Checks if this attack is equal to another object. Two attacks are considered equal if they have the same id.
     */
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Attack))
            return false;
        Attack other = (Attack) obj;
        return this.id.equals(other.id);
    }


    // Getters

    /**
     * Returns the id of the attack.
     *
     * @return the attack id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the name of the attack.
     *
     * @return the attack name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the power of the attack.
     *
     * @return the attack power
     */
    public int getPower() {
        return power;
    }

    /**
     * Returns the type of the attack.
     *
     * @return the attack type
     */
    public Type getType() {
        return type;
    }

    @Override
    public String toString() {
        return name + " (" + type + ", " + power + " de puissance)";
    }

    /**
     * Returns the effect of the attack.
     *
     * @return the attack effect
     */
    public AttackEffect getEffect() {
        return effect;
    }

    /**
     * @param defender the bugemon who takes the attack
     * @return the effectiveness damage factor
     */
    public float effectivenessAgainst(Bugemon defender) {
        return this.type.effectivenessAgainst(defender.getType());
    }

}

