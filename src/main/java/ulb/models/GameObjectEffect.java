package ulb.models;

import ulb.models.attack.EffectType;
import ulb.models.attack.Stat;
import ulb.models.attack.TargetType;
import ulb.models.bugemon.Bugemon;

/**
 * Model class defining the functional logic and target parameters of a {@link GameObject}.
 * <p>
 * This class acts as a data container and execution engine for item effects. It
 * specifies what happens when an item is used—such as healing HP, modifying
 * specific stats, or clearing negative status effects—and determines who
 * receives these changes (either the user or the opponent). By decoupling the
 * effect from the item itself, the system allows for diverse and reusable
 * behaviors across different game objects.
 * </p>
 */
public class GameObjectEffect {

    private final EffectType effectType;
    private final TargetType targetType;
    private final Stat stat;
    private final int value;
    private final int modifier;
    private final EffectDuration duration;

    /**
     * Creates a new game object effect with its characteristics.
     *
     * @param effectType     the type of effect (heal, stat modifier, reset malus)
     * @param target   the target of the effect (self or enemy)
     * @param value    the value used for effects like healing
     * @param stat     the stat affected by the modifier
     * @param modifier the amount added or removed from the stat
     * @param duration the duration of the effect
     */
    public GameObjectEffect(final EffectType effectType, final TargetType target, final Stat stat, final int value, final int modifier, final EffectDuration duration) {
        this.effectType = effectType;
        this.targetType = target;
        this.stat = stat;
        this.value = value;
        this.modifier = modifier;
        this.duration = duration;
    }

    /**
     * Applies the effect logic to the selected Bugemon.
     *
     * @param target the Bugemon receiving the effect
     */
    public void applyEffect(final Bugemon target) {
        if (target == null)
            return;
        switch(effectType) {
            case HEAL ->
                target.heal(value);
            case STAT_MODIFIER ->
                target.updateStat(stat, modifier);
            case RESET_MALUS ->
                target.resetStatsToDefault();
        }
    }

    /**
     * Applies the game object effect to the correct target.
     *
     * @param ally  the allied Bugemon
     * @param enemy the enemy Bugemon
     */
    public void applyGameObjectEffect(final Bugemon ally, final Bugemon enemy) {
        switch(targetType) {
            case SELF ->
                applyEffect(ally);
            case ENEMY ->
                applyEffect(enemy);
        }
    }

    /**
     * @return the effect type
     */
    public EffectType getEffectType() {
        return this.effectType;
    }

    /**
     * @return the Target type
     */
    public TargetType getTargetType() {
        return targetType;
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
}
