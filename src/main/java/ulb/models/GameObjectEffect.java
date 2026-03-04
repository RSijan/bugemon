package ulb.models;

public class GameObjectEffect {
    private final String type;
    private final String target;
    private final int value;
    private final String stat;
    private final int modifier;
    private final String duration;

    public GameObjectEffect(String type, String target, int value, String stat, int modifier, String duration){
        this.type = type;
        this.target = target;
        this.value = value;
        this.stat = stat;
        this.modifier = modifier;
        this.duration = duration;
    }
}
