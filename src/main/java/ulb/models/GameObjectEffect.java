package ulb.models;

public class GameObjectEffect {
    private final EffectType type;
    private final TargetType target;
    private final int value;
    private final Stat stat;
    private final int modifier;
    private final String duration;

    public GameObjectEffect(EffectType type, TargetType target, int value, Stat stat, int modifier, String duration){
        this.type = type;
        this.target = target;
        this.value = value;
        this.stat = stat;
        this.modifier = modifier;
        this.duration = duration;
    }

    public EffectType getType() {
        return this.type;
    }

    public Stat getStat() {
        return this.stat;
    }

    public int getModifier() {
        return this.modifier;
    }

    public void useGameObject(Bugemon ally, Bugemon ennemy){
        if (target == TargetType.SELF) applyGameObjectEffect(ally);
        if (target == TargetType.ENEMY) applyGameObjectEffect(ennemy);
    }

    public void applyGameObjectEffect(Bugemon cible) { //TODO : gérer temps des effets
        switch(type) {
            case HEAL -> cible.heal(value);
            case STAT_MODIFIER -> cible.updateStat(stat, modifier);
            case RESET_MALUS -> cible.resetMalus();
        }
    }
}
