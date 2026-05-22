package ulb.repositories;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Singleton;
import ulb.config.Config;
import ulb.config.JsonKeys;
import ulb.models.effect.Effect;
import ulb.models.effect.EffectSource;
import ulb.models.gameobject.GameObject;
import ulb.utils.Log;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Repository class responsible for loading and managing item data and starting inventories.
 * <p>
 * This class serves as the data access layer for {@link GameObject} entities, parsing JSON
 * configuration files to populate the game's item registry. It handles complex
 * deserialization logic, including the translation of localized French strings into
 * internal enums for effect types, targets, and statistics. Additionally, it provides
 * functionality to resolve and construct the initial player inventory by linking
 * raw item IDs to their fully instantiated object counterparts.
 * </p>
 */
@Singleton
public class GameObjectRepository {
    private static final Log LOG = new Log(GameObjectRepository.class);
    private final ObjectMapper mapper = new ObjectMapper();
    private final EffectRepository effectRepository = new EffectRepository();

    private Map<String, GameObject> objectsCache = null;

    /**
     * Reads all game objects from the provided JSON resource.
     */
    public Map<String, GameObject> findAll(URL filePath) {
        final Map<String, GameObject> objects = new HashMap<>();

        try {
            final JsonNode root = mapper.readTree(filePath.openStream());
            final JsonNode objetsNode = root.get(JsonKeys.OBJECTS);

            for (JsonNode node : objetsNode) {
                GameObject gameObject = parseGameObject(node);
                objects.put(node.get(JsonKeys.ID).asText(), gameObject);
            }

        } catch (IOException e) {
            LOG.error("Unable to parse game objects from " + filePath, e);
        }

        return objects;
    }

    /**
     * Trouve un objet par son ID en utilisant le cache pour éviter les lectures disques.
     *
     * @param id L'identifiant de l'objet
     * @return L'objet correspondant, ou null si introuvable
     */
    public GameObject findById(String id) {
        if (objectsCache == null) {
            initializeCache();
        }
        return objectsCache.get(id);
    }

    /**
     * Initialise le cache des objets.
     */
    private void initializeCache() {
        final URL objectsUrl = GameObjectRepository.class.getResource(Config.OBJECT_LIST_PATH);

        if (objectsUrl != null) {
            objectsCache = findAll(objectsUrl);
        } else {
            LOG.error("Fichier JSON des objets introuvable.", new IllegalStateException("Ressource introuvable"));
        }
    }

    /**
     * Reads the starting inventory from JSON using a preloaded object registry.
     */
    public Map<GameObject, Integer> findStartingInventory(URL filePath, Map<String, GameObject> allObjects) {

        final Map<GameObject, Integer> inventory = new HashMap<>();

        try {
            final JsonNode root = mapper.readTree(filePath.openStream());
            final JsonNode inventoryNode = root.get(JsonKeys.STARTING_INVENTORY);

            if (inventoryNode != null && inventoryNode.isObject()) {
                for (Map.Entry<String, JsonNode> entry : inventoryNode.properties()) {
                    addInventoryEntry(entry, allObjects, inventory);
                }
            }

        } catch (IOException e) {
            LOG.error("Impossible de parser l'inventaire : " + filePath, e);
        }

        return inventory;
    }

    /**
     * Reads the starting inventory from JSON and resolves objects from the same file.
     */
    public Map<GameObject, Integer> findStartingInventory(URL filePath) {
        if (objectsCache == null) {
            objectsCache = findAll(filePath);
        }
        return findStartingInventory(filePath, objectsCache);
    }

    /**
     * Parses a single JSON node into a {@link GameObject}.
     */
    private GameObject parseGameObject(JsonNode node) {
        final String id = node.get(JsonKeys.ID).asText();
        final String name = node.get(JsonKeys.NAME).asText();
        final String description = node.get(JsonKeys.DESCRIPTION).asText();
        final String category = node.get(JsonKeys.CATEGORY).asText();

        JsonNode effectNode = node.get(JsonKeys.EFFECT);
        if (effectNode == null) {
            throw new IllegalArgumentException("Objet sans effet: " + id);
        }

        final Effect effect = effectRepository.parseEffect(effectNode, EffectSource.ITEM);
        return new GameObject(id, name, description, category, effect);
    }

    /**
     * Resolves a single inventory entry and adds it to the inventory map.
     */
    private void addInventoryEntry(final Map.Entry<String, JsonNode> entry,
                                   final Map<String, GameObject> allObjects,
                                   final Map<GameObject, Integer> inventory) {
        final String gameObjectId = entry.getKey();
        final int quantity = entry.getValue().asInt();

        final GameObject gameObject = allObjects.get(gameObjectId);
        if (gameObject != null) {
            inventory.put(gameObject, quantity);
        } else {
            LOG.warn("Objet inconnu dans inventaire_depart : " + gameObjectId);
        }
    }
}