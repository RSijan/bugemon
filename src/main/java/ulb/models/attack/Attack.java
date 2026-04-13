package ulb.models.attack;

import ulb.models.effect.Effect;
import ulb.models.Type;
import ulb.models.bugemon.Bugemon;
import ulb.models.effect.EffectType;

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
     * @param id
     * @param name
     * @param type
     * @param description
     * @param power
     * @param effect
     */
    public Attack(String id, String name, Type type,String description, int power, Effect effect) {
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
        return id.hashCode();
    }

    @Override
    public String toString() {
        return name + " (" + type + ", " + power + " de puissance)";
    }

    // Getters
    /**
     * @return the attack id
     */
    public String getId() {
        return id;
    }

    /**
     * @return the attack name
     */
    public String getName() {
        return name;
    }

    /**

     * @return the attack power
     */
    public int getPower() {
        return power;
    }

    /**
     * @return the attack type
     */
    public Type getType() {
        return type;
    }

    /**
     * @return the attack effect
     */
    public Effect getEffect() {
        return effect;
    }

    /**
     * @return the typr of the effect of the attack
     */
    public EffectType getEffectType() {
        return effect.getEffectType();
    }
}
