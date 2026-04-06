package ulb.models;

import ulb.config.Config;
import ulb.models.bugemon.Bugemon;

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
     *
     * @param id          the unique identifier of the object
     * @param name        the name of the object
     * @param description the description of the object
     * @param category    the category of the object
     * @param effect      the effect applied when the object is used
     * @param sprite      the sprite representing the object
     */
    public GameObject(String id, String name, String description, String category, GameObjectEffect effect, String sprite) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.effect = effect;
        this.sprite = sprite;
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

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof GameObject that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }


    /**
     * Applies the effect of this attack to the given Bugemons.
     *
     * @param ally  the Bugemon using the attack
     * @param enemy the target Bugemon
     */
    public void applyEffect(Bugemon ally, Bugemon enemy) {
        if (effect == null) return;
        effect.applyGameObjectEffect(ally, enemy);
    }
}

