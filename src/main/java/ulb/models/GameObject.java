package ulb.models;

import java.util.Objects;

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

    public String getDescription() {
        return this.description;
    }

    public String getSpritePath() {
        // The assets folder we were actually given DOES NOT INCLUDE THE SPRITES FOR ITEMS!!
        return Objects.requireNonNull(getClass().getResource("/ulb/assets/png/crasheon.png")).toString();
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
