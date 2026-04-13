package ulb.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.models.gameobject.GameObject;
import ulb.repositories.GameObjectRepository;
import java.net.URL;
import java.util.Map;

/**
 * Service class that handles the business logic for items and player resource initialization.
 * <p>
 * This class coordinates access to item data by interfacing with the {@link GameObjectRepository}.
 * It provides high-level methods to fetch the complete registry of {@link GameObject} instances
 * and facilitates the setup of the player's initial inventory. By acting as a service layer,
 * it abstracts the underlying data parsing and retrieval logic, offering a clean interface
 * for the application to manage consumable assets and their starting distributions.
 * </p>
 */
@Singleton
public class GameObjectService {

    private final GameObjectRepository gameObjectRepository;

    @Inject
    public GameObjectService(final GameObjectRepository gameObjectRepository) {
        this.gameObjectRepository = gameObjectRepository;
    }

    /**
     * Returns all game objects available from the provided JSON resource.
     *
     * @param filePath URL pointing to the game objects JSON file
     * @return map keyed by object id containing parsed game objects
     */
    public Map<String, GameObject> getAllGameObjects(final URL filePath) {
        return gameObjectRepository.findAll(filePath);
    }

    /**
     * Returns the starting inventory by resolving objects from the same JSON resource.
     *
     * @param filePath URL pointing to the objects/inventory JSON file
     * @return map of game objects to starting quantities
     */
    public Map<GameObject, Integer> getStartingInventory(final URL filePath) {
        return gameObjectRepository.findStartingInventory(filePath);
    }

}
