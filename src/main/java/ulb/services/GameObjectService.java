package ulb.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.models.GameObject;
import ulb.repositories.GameObjectRepository;

import java.net.URL;
import java.util.Map;

@Singleton
public class GameObjectService {
    private final GameObjectRepository gameObjectRepository;

    @Inject
    public GameObjectService(GameObjectRepository gameObjectRepository) {
        this.gameObjectRepository = gameObjectRepository;
    }

    /**
     * Returns all game objects available from the provided JSON resource.
     *
     * @param filePath URL pointing to the game objects JSON file
     * @return map keyed by object id containing parsed game objects
     */
    public Map<String, GameObject> getAllGameObjects(URL filePath) {
        return gameObjectRepository.findAll(filePath);
    }

    /**
     * Returns the starting inventory by resolving objects from the same JSON resource.
     *
     * @param filePath URL pointing to the objects/inventory JSON file
     * @return map of game objects to starting quantities
     */
    public Map<GameObject, Integer> getStartingInventory(URL filePath) {
        return gameObjectRepository.findStartingInventory(filePath);
    }

    /**
     * Returns the starting inventory using a preloaded object map.
     *
     * @param filePath   URL pointing to the inventory JSON file
     * @param allObjects map keyed by object id containing known game objects
     * @return map of game objects to starting quantities
     */
    public Map<GameObject, Integer> getStartingInventory(URL filePath, Map<String, GameObject> allObjects) {
        return gameObjectRepository.findStartingInventory(filePath, allObjects);
    }
}
