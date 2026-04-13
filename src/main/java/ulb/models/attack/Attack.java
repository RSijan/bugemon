package ulb.models.attack;

import ulb.models.Effect;
import ulb.models.Type;
import ulb.models.bugemon.Bugemon;

/**
 * Represents an attack that a Bugemon can use in battle. Each attack has an id, name, power, type, and an effect.
 */
public class Attack {

    private final String id;
    private final String name;
    private final Type type;
    private final String description;
    private final int power;
    private final Effect effect;

    /**
     * Creates a new Attack with the specified id, name, power, type, and effect.
     *
     * @param id the attack id
     * @param name the attack name
     * @param type the attack type
     * @param description the attack description
     * @param power the attack power
     * @param effect the attack effect
     */
    public Attack(String id, String name, Type type, String description, int power, Effect effect) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.description = description;
        this.power = power;
        this.effect = effect;
    }

    /**
     * @param defender the bugemon who takes the attack
     * @return the effectiveness damage factor
     */
    public float effectivenessAgainst(Bugemon defender) {
        return this.type.effectivenessAgainst(defender.getType());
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

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public String toString() {
        return name + " (" + type + ", " + power + " de puissance)";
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

    /**
     * Returns the effect of the attack.
     *
     * @return the attack effect
     */
    public Effect getEffect() {
        return effect;
    }

    public EffectType getEffectType() {
        return effect.getEffectType();
    }
}
