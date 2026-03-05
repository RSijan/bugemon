package ulb.models;

public class GameObjectEffect {
    private final String type;
    private final TargetType target;
    private final int value;
    private final Stat stat;
    private final int modifier;
    private final String duration;

    public GameObjectEffect(String type, TargetType target, int value, Stat stat, int modifier, String duration){
        this.type = type;
        this.target = target;
        this.value = value;
        this.stat = stat;
        this.modifier = modifier;
        this.duration = duration;
    }
    public void useGameObject(Bugemon ally, Bugemon ennemy){
        if (target == TargetType.SELF) applyGameObjectEffect(ally);
        if (target == TargetType.ENEMY) applyGameObjectEffect(ennemy);
    }

    public void applyGameObjectEffect(Bugemon cible) { //TODO : gérer temps des effets
        switch(type.toLowerCase()) {
            case "soin" -> cible.heal(value);
            case "stat_modifier" -> cible.updateStat(stat, modifier);
            case "reset_malus" -> cible.resetMalus();
        }
    }
}
