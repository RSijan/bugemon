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

    public Map<String, GameObject> getAllGameObjects(URL filePath) {
        return gameObjectRepository.findAll(filePath);
    }

    public Map<GameObject, Integer> getStartingInventory(URL filePath) {
        return gameObjectRepository.findStartingInventory(filePath);
    }

    public Map<GameObject, Integer> getStartingInventory(URL filePath, Map<String, GameObject> allObjects) {
        return gameObjectRepository.findStartingInventory(filePath, allObjects);
    }
}
