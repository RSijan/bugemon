package ulb.models;

import ulb.config.Config;

import java.util.Objects;

public class GameObject {
    private final String id;
    private final String name;
    private final String description;
    private final String category;
    private final GameObjectEffect effect;
    private final String sprite;

    /**
     * Creates a game object with its properties and associated effect.
     * @param id the unique identifier of the object
     * @param name the name of the object
     * @param description the description of the object
     * @param category the category of the object
     * @param effect the effect applied when the object is used
     * @param sprite the sprite representing the object
     */
    public GameObject(String id, String name, String description, String category, GameObjectEffect effect , String sprite){
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.effect = effect;
        this.sprite = sprite;
    }

    /**
     * @return the object id
     */
    public String getID() {
        return this.id;
    }

    public String getDescription() {
        return this.description;
    }

    public String getSpritePath() {
        // The assets folder we were actually given DOES NOT INCLUDE THE SPRITES FOR ITEMS!!
        return Objects.requireNonNull(getClass().getResource(Config.CRASHEON_SPRITE_PATH)).toString();
    }

    /**
     * @return the object name
     */
    public String getName() {
        return this.name;
    }

    /**
     * @return the GameObjectEffect of the object
     */
    public GameObjectEffect getEffect() {
        return this.effect;
    }

    /**
     * @return the object category
     */
    public String getCategory() {
        return this.category;
    }

    /**
     * @return a formatted string describing the object
     */
    @Override
    public String toString() {
        return "GameObject{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", sprite='" + sprite + '\'' +
                '}';
    }


    @Override
    public boolean equals(Object o) {
        if (!(o instanceof GameObject that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
