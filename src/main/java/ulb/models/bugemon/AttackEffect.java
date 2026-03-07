package ulb.models.bugemon;


public class AttackEffect {
    TargetType targetType;
    EffectType effectType;
    Stat affectedStat; // Only relevant for STAT_MODIFIER
    int duration; // in turns, 0-> Permanent, >1 -> Temporary

    public AttackEffect() {
        this.targetType = TargetType.SELF;
        this.effectType = EffectType.STAT_MODIFIER;
        this.affectedStat = Stat.ATTACK;
        this.duration = 0;
    }

    public AttackEffect(TargetType targetType, EffectType effectType, Stat affectedStat, int duration) {
        this.targetType = targetType;
        this.effectType = effectType;
        this.affectedStat = affectedStat;
        this.duration = duration;
    }
}
