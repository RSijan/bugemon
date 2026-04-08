package ulb.models;

import javafx.scene.image.Image;
import ulb.config.Config;
import ulb.repositories.GameObjectRepository;
import ulb.services.GameObjectService;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Model representing a reward that grants a specific item to the player's inventory.
 * <p>
 * This class extends the base {@link Reward} and wraps a {@link GameObject}
 * (such as a potion or a buff item). It handles the logic for randomly selecting
 * an item from the game's data files using {@link GameObjectService} and provides
 * the necessary metadata for displaying the reward in the UI, including its
 * descriptive text and visual icon.
 * </p>
 */
public class GameObjectReward extends Reward {

    private final GameObjectService gameObjectService = new GameObjectService(new GameObjectRepository());
    final GameObject object;

    /**
     * Constructs a GameObjectReward with the specified game object.
     *
     * @param object the game object to be awarded.
     */
    public GameObjectReward(final GameObject object) {
        this.object = object;
    }

    /**
     * Generates a random GameObjectReward by retrieving all available objects
     * and selecting one at random.
     *
     * @return a new Reward instance containing a random game object.
     */
    public Reward getRandom() {
        // this is what java wants me to do
        // FIXME: Consider caching the parsed full item list Somewhere at least
        List<GameObject> itemList = new java.util.ArrayList<>(gameObjectService.getAllGameObjects(Objects.requireNonNull(GameObjectReward.class.getResource(Config.OBJECT_LIST_PATH))).values().stream().toList());
        Collections.shuffle(itemList);
        return new GameObjectReward(itemList.getFirst());
    }

    /**
     * Gets the display name of the reward, prefixed with "Objet :".
     *
     * @return the formatted name of the reward.
     */
    @Override
    public String getName() {
        return "Objet : " + object.getName();
    }

    /**
     * Gets the description of the reward based on the underlying object's details.
     *
     * @return the object's description string.
     */
    @Override
    public String getDesc() {
        return object.getDescription();
    }

    /**
     * Retrieves the visual representation of the reward.
     *
     * @return an {@code Image} object loaded from the game object's sprite path.
     */
    @Override
    public Image getImage() {
        // allocation in a getter is very funny but a more robust asset management system is work
        return new Image(object.getSpritePath());
    }

    /**
     * Returns the raw game object associated with this reward.
     *
     * @return the {@code GameObject} instance.
     */
    public GameObject getObject() {
        return object;
    }
}
