package ulb.models;

import ulb.config.Config;
import ulb.models.bugemon.Bugemon;

import java.util.Objects;

/**
 * Model class representing a usable item or consumable within the game world.
 * <p>
 * This class encapsulates all metadata associated with an item, including its
 * visual representation (sprite), descriptive text, and a unique identifier
 * for inventory management. Most importantly, it links the object to a
 * {@link GameObjectEffect}, allowing the item to modify the state of Bugémons
 * (such as healing allies or debuffing enemies) when utilized during combat
 * or exploration.
 * </p>
 */
public class GameObject {
    private final String id;
    private final String name;
    private final String description;
    private final String category;
    private final GameObjectEffect effect;
    private final String sprite;

    /**
     * Creates a game object with its properties and associated effect.
     *
     * @param id          the unique identifier of the object
     * @param name        the name of the object
     * @param description the description of the object
     * @param category    the category of the object
     * @param effect      the effect applied when the object is used
     * @param sprite      the sprite representing the object
     */
    public GameObject(final String id, final String name, final String description, final String category, final GameObjectEffect effect, final String sprite) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.effect = effect;
        this.sprite = sprite;
    }

    /**
     * Retrieves the description of the game object.
     *
     * @return a string representing the object's description.
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * Returns the file path for the object's visual sprite.
     * <p>
     * Note: Currently defaults to a placeholder path due to missing assets.
     * </p>
     *
     * @return the string representation of the sprite's resource URL.
     */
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

    public String getCategory() { return this.category; }

    /**
     * Compares this object with the specified object for equality based on their unique identifier.
     *
     * @param o the object to be compared for equality with this instance.
     * @return {@code true} if the specified object is a GameObject with the same ID;
     * {@code false} otherwise.
     */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof GameObject that)) return false;
        return Objects.equals(id, that.id);
    }

    /**
     * Returns a hash code value for the object, derived from its unique identifier.
     *
     * @return a hash code value for this object.
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }


    /**
     * Applies the effect of this GameObject to the given Bugemons.
     *
     * @param ally  the Bugemon using the GameObject
     * @param enemy the target Bugemon
     */
    public void applyEffect(final Bugemon ally, final Bugemon enemy) {
        if (effect == null) return;
        effect.applyGameObjectEffect(ally, enemy);
    }
}

