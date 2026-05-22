package ulb.models.effect;

import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;

import java.util.Objects;

/**
 * Represents the effect of an attack or an GameObject, which can target either the user, the enemy, or  the allyTeam (only for attack). The effect can be a stat modifier, a heal, or damage. If it's a stat modifier, it specifies which stat is affected and for how long.
 */
public class Effect {

    private final EffectType effectType;
    private final TargetType targetType;
    private final Stat stat;
    private final int value;
    private final int modifier;
    private final EffectDuration duration;

    /**
     * Creates a new AttackEffect with the specified target type, effect type, affected stat, and duration.
     *
     * @param effectType
     * @param targetType
     * @param stat
     * @param value
     * @param modifier
     * @param duration
     */
    public Effect(EffectType effectType,
                  TargetType targetType,
                  Stat stat,
                  int value,
                  int modifier,
                  EffectDuration duration) {
        this.effectType = effectType;
        this.targetType = targetType;
        this.stat = stat;
        this.value = value;
        this.modifier = modifier;
        this.duration = duration;
    }

    /**
     * Applies the effect to the correct target.
     * @param attacker
     * @param defender
     * @param attackerTeam
     */
    public void apply(Bugemon attacker, Bugemon defender, Team attackerTeam) {
        if (targetType == TargetType.TEAM && attackerTeam == null) {
            throw new IllegalStateException("Team target requires a non-null team");
        }
        switch (targetType) {
            case SELF -> applyEffect(attacker);
            case ENEMY -> applyEffect(defender);
            case TEAM -> applyToTeam(attackerTeam);
        }
    }

    /**
     * Applies the effect logic to the selected Bugemon.
     * @param target the Bugemon receiving the effect
     */
    @SuppressWarnings("java:S6916")
    private void applyEffect(Bugemon target) {
        if (target == null)
            return;

        switch (effectType) {
            case HEAL -> target.heal(value);

            case STAT_MODIFIER -> {
                if (stat != null) {
                    target.updateStatTemporarily(stat, modifier);
                }
            }

            case RESET_MALUS -> target.resetStatToBase();
        }
    }

    /**
     * Applies the effect logic to the selected Team.
     * @param team the team receiving the effect
     */
    private void applyToTeam(Team team) {
        if (team == null) return;

        for (Bugemon member : team.getMembers()) {
            applyEffect(member);
        }
    }

    /**
     * Checks if this Effect is equal to another object. Two Effect are considered equal if they have the same target type, effect type, affected stat, and duration.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;

        if (!(obj instanceof Effect other))
            return false;

        return effectType == other.effectType
                && targetType == other.targetType
                && stat == other.stat
                && value == other.value
                && modifier == other.modifier
                && duration == other.duration;
    }

    /**
     * Returns a hash code value for this Effect based on all its fields.
     * Consistent with {@link #equals(Object)} to maintain the equals-hashCode contract.
     */
    @Override
    public int hashCode() {
        return Objects.hash(effectType, targetType, stat, value, modifier, duration);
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

    /**
     * @return the value of to heal
     */
    public int getValue() {
        return this.value;
    }

    /**
     * @return the duration of the effect
     */
    public EffectDuration getDuration() {
        return duration;
    }
}