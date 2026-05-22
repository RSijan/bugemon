package ulb.models.combat;

import ulb.models.effect.EffectDuration;
import ulb.models.effect.Stat;
import ulb.models.bugemon.Bugemon;

/**
 * Represents a temporary effect applied to a Bugemon during combat.
 * <p>
 * This class is mainly used for stat modifiers that last a limited number of turns.
 * It keeps track of the affected stat, the modifier value, the remaining duration,
 * and the target Bugemon.
 * </p>
 */
public class ActiveEffect {

    private final Stat stat;
    private final int modifier;
    private int remainingTurns;
    private final Bugemon target;

    private boolean removed = false;
    /**
     * Creates a new active effect applied to a target.
     *
     * @param stat     the stat affected (e.g. ATTACK, DEFENSE)
     * @param modifier the value applied to the stat (positive or negative)
     * @param duration the duration of the effect
     * @param target   the Bugemon receiving the effect
     */
    public ActiveEffect(Stat stat, int modifier, EffectDuration duration, Bugemon target) {
        this.stat = stat;
        this.modifier = modifier;
        this.target = target;

        this.remainingTurns = (duration == EffectDuration.ONE_TURN) ? 1 : -1;
    }

    /**
     * Updates the effect at the start of a turn.
     * Infinite effects (remainingTurns = -1) are not affected.
     */
    public void tick() {
        if (remainingTurns > 0) {
            remainingTurns--;
        }
    }

    /**
     * Checks whether the effect duration has ended.
     */
    public boolean isExpired() {
        return remainingTurns == 0;
    }

    /**
     * This method reverts the stat modification previously applied.
     */
    public void remove() {
        if (removed) return;
        target.updateStatTemporarily(stat, -modifier);
        removed = true;
    }

    public Stat getStat() {
        return stat;
    }

    public Bugemon getTarget() {
        return target;
    }
}