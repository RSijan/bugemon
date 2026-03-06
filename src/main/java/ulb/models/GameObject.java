package ulb.models;

public class GameObject {
    private final String id;
    private final String name;
    private final String description;
    private final String category;
    private final GameObjectEffect effect;
    private final String sprite;

    public GameObject(String id, String name, String description, String category, GameObjectEffect effect , String sprite){
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.effect = effect;
        this.sprite = sprite;
    }

    public String getID() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public GameObjectEffect getEffect() {
        return this.effect;
    }

    public String getCategory() {
        return this.category;
    }

    @Override
    public String toString() {
        return "GameObject{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", sprite='" + sprite + '\'' +
                '}';
    }

}
