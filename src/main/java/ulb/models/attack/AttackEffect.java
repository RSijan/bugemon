package ulb.models.attack;

/**
 * Represents the effect of an attack, which can target either the user, the enemy, or an area. The effect can be a stat modifier, a heal, or damage. If it's a stat modifier, it specifies which stat is affected and for how long (in turns).
 */
public class AttackEffect {
    private final TargetType targetType;
    private final EffectType effectType;
    private final Stat affectedStat; // Only relevant for STAT_MODIFIER
    private final int duration; // in turns, 0-> Permanent, >1 -> Temporary for that amoutn of turns


    /**
     * Creates a default effect:
     * target = SELF, effect = STAT_MODIFIER, stat = ATTACK, duration = 0.
     */
    public AttackEffect() {
        this(TargetType.SELF, EffectType.STAT_MODIFIER, Stat.ATTACK, 0);
    }

    /**
     * Creates a new AttackEffect with the specified target type, effect type, affected stat, and duration.
     *
     * @param targetType
     * @param effectType
     * @param affectedStat
     * @param duration
     */
    public AttackEffect(TargetType targetType, EffectType effectType, Stat affectedStat, int duration) {
        this.targetType = targetType;
        this.effectType = effectType;
        this.affectedStat = affectedStat;
        this.duration = duration;
    }

    /**
     * Checks if this AttackEffect is equal to another object. Two AttackEffects are considered equal if they have the same target type, effect type, affected stat, and duration.
     */
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof AttackEffect))
            return false;
        AttackEffect other = (AttackEffect) obj;
        return this.targetType == other.targetType &&
                this.effectType == other.effectType &&
                this.affectedStat == other.affectedStat &&
                this.duration == other.duration;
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
     * Returns the duration of the attack effect in turns. A duration of 0 means the effect is permanent, while a duration greater than 0 means the effect lasts for that many turns.
     *
     * @return the duration of the effect in turns
     */
    public int getDuration() {
        return duration;
    }
}
