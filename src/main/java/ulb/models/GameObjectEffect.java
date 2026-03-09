package ulb.models;

import ulb.models.attack.EffectType;
import ulb.models.attack.Stat;
import ulb.models.attack.TargetType;
import ulb.models.bugemon.Bugemon;

public class GameObjectEffect {
    private final EffectType type;
    private final TargetType target;
    private final int value;
    private final Stat stat;
    private final int modifier;
    private final String duration;

    /**
     * Creates a new game object effect with its characteristics.
     * @param type the type of effect (heal, stat modifier, reset malus)
     * @param target the target of the effect (self or enemy)
     * @param value the value used for effects like healing
     * @param stat the stat affected by the modifier
     * @param modifier the amount added or removed from the stat
     * @param duration the duration of the effect
     * @return none
     */
    public GameObjectEffect(EffectType type, TargetType target, int value, Stat stat, int modifier, String duration){
        this.type = type;
        this.target = target;
        this.value = value;
        this.stat = stat;
        this.modifier = modifier;
        this.duration = duration;
    }

    /**
     * @return the effect type
     */
    public EffectType getType() {
        return this.type;
    }

    /**
     * @return the stat concerned by the modifier
     */
    public Stat getStat() {
        return this.stat;
    }

    /**
     * @return the stat modifier
     */
    public int getModifier() {
        return this.modifier;
    }

    /**
     * Applies the game object effect to the correct target.
     * @param ally the allied Bugemon
     * @param enemy the enemy Bugemon
     */
    public void useGameObject(Bugemon ally, Bugemon enemy){
        if (target == TargetType.SELF) applyEffect(ally);
        if (target == TargetType.ENEMY) applyEffect(enemy);
    }

    /**
     * Applies the effect logic to the selected Bugemon.
     * @param target the Bugemon receiving the effect
     */
    public void applyEffect(Bugemon target) { //TODO : gérer temps des effets
        switch(type) {
            case HEAL -> target.heal(value);
            case STAT_MODIFIER -> target.updateStat(stat, modifier);
            case RESET_MALUS -> target.resetMalus();
        }
    }
}
