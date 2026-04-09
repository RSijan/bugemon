package ulb.models.attack;

import ulb.models.EffectDuration;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;

/**
 * Represents the effect of an attack, which can target either the user, the enemy, or an area. The effect can be a stat modifier, a heal, or damage. If it's a stat modifier, it specifies which stat is affected and for how long (in turns).
 */
public class AttackEffect {

    private final EffectType effectType;
    private final TargetType targetType;

    // Only relevant for STAT_MODIFIER
    private final Stat affectedStat;

    private final EffectDuration duration;

    /**
     * Creates a default effect:
     * target = SELF, effect = STAT_MODIFIER, stat = ATTACK, duration = PERMANENT.
     */
    public AttackEffect() {
        this(TargetType.SELF, EffectType.STAT_MODIFIER, Stat.ATTACK, EffectDuration.PERMANENT);
    }

    /**
     * Creates a new AttackEffect with the specified target type, effect type, affected stat, and duration.
     *
     * @param targetType
     * @param effectType
     * @param affectedStat
     * @param duration
     */ //todo arranger l'ordre dans le constructeur
    public AttackEffect(TargetType targetType, EffectType effectType, Stat affectedStat, EffectDuration duration) {
        this.targetType = targetType;
        this.effectType = effectType;
        this.affectedStat = affectedStat;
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
        }
    }

    /**
     * Applies the game object effect to the correct target.
     *
     * @param ally  the allied Bugemon
     * @param enemy the enemy Bugemon
     */
    public void applyGameObjectEffect(final Bugemon ally, final Bugemon enemy, final Team allyTeam) {
        switch(targetType) {
            case SELF ->
                    applyEffect(ally);
            case ENEMY ->
                    applyEffect(enemy);
            case TEAM ->
                applyEffect(allyTeam);
        }
    }



    /**
     * Checks if this AttackEffect is equal to another object. Two AttackEffects are considered equal if they have the same target type, effect type, affected stat, and duration.
     */
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof AttackEffect))
            return false;
        AttackEffect other = (AttackEffect) obj;
        return this.targetType == other.targetType && this.effectType == other.effectType && this.affectedStat == other.affectedStat && this.duration == other.duration;
    }

    // Getters
    /**
     * Returns the target type of the attack effect.
     *
     * @return the target type
     */
    public TargetType getTargetType() {
        return targetType;
    }

    /**
     * Returns the effect type of the attack effect.
     *
     * @return the effect type
     */
    public EffectType getEffectType() {
        return effectType;
    }

    /**
     * Returns the stat affected by the attack effect, if the effect type is STAT_MODIFIER. Otherwise, returns null.
     *
     * @return the affected stat, or null if not a stat modifier
     */
    public Stat getAffectedStat() {
        return affectedStat;
    }

    /**
     * Returns the duration of the attack effect in turns.
     *
     * @return the duration of the effect in turns
     */
    public EffectDuration getDuration() {
        return duration;
    }
}
