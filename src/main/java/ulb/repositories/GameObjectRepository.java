package ulb.repositories;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Singleton;
import ulb.models.EffectDuration;
import ulb.models.GameObject;
import ulb.models.GameObjectEffect;
import ulb.models.attack.EffectType;
import ulb.models.attack.Stat;
import ulb.models.attack.TargetType;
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
    private final static Log LOG = new Log(GameObjectRepository.class);
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Maps an effect type string from the JSON (in French) to an {@link EffectType} enum.
     *
     * @param s the raw effect type string ("soin", "stat_modifier")
     * @return the corresponding {@code EffectType}
     */
    private static EffectType parseEffectType(final String s) {
        return switch (s) {
            case "soin" -> EffectType.HEAL;
            case "stat_modifier" -> EffectType.STAT_MODIFIER;
            case "reset_malus" -> EffectType.RESET_MALUS;
            default -> throw new IllegalArgumentException("Type inconnu: " + s);
        };
    }

    /**
     * Maps a target type string from the JSON (in French) to a {@link TargetType} enum.
     *
     * @param s the raw target string ("lanceur", "adversaire")
     * @return the corresponding {@code TargetType}
     */
    private TargetType parseTargetType(final String s) {
        return switch (s) {
            case "lanceur" -> TargetType.SELF;
            case "adversaire" -> TargetType.ENEMY;
            default -> throw new IllegalArgumentException("Cible inconnue: " + s);
        };
    }

    /**
     * Maps a statistic name string from the JSON (in French) to a {@link Stat} enum.
     *
     * @param effectNode the JSON node containing effect details
     * @return the corresponding {@code Stat}
     */
    private Stat parseStat(final JsonNode effectNode) {
        if (!effectNode.has("stat")) {
            return null;
        }
        return switch (effectNode.get("stat").asText()) {
            case "attaque" -> Stat.ATTACK;
            case "defense" -> Stat.DEFENSE;
            case "initiative" -> Stat.INITIATIVE;
            default -> throw new IllegalArgumentException("Stat inconnue: " + effectNode.get("stat").asText()); //todo clean ici
        };
    }

    /**
     * Maps a duration string from the JSON  to an {@link EffectDuration} enum.
     *
     * @param effectNode the JSON node containing the duration field
     * @return the corresponding {@code EffectDuration}
     */
    private EffectDuration parseEffectDuration(JsonNode effectNode) {
        if (!effectNode.has("duree")) {
            return null;
        }
        return switch (effectNode.get("duree").asText()) {
            case "permanent" -> EffectDuration.PERMANENT;
            default -> throw new IllegalArgumentException("Duree inconnue: " + effectNode.get("duree").asText()); //todo clean ici
        };
    }

    /**
     * Reads all game objects from the provided JSON resource.
     *
     * @param filePath URL pointing to the objects JSON file
     * @return map keyed by object id containing parsed game objects
     */
    public Map<String, GameObject> findAll(URL filePath) {

        final Map<String, GameObject> objects = new HashMap<>();

        try {
            final JsonNode root = mapper.readTree(filePath.openStream());
            final JsonNode objetsNode = root.get("objets");

            for (JsonNode node : objetsNode) {
                GameObject gameObject = parseGameObject(node);
                objects.put(node.get("id").asText(), gameObject);
            }

        } catch (IOException e) {
            LOG.error("Unable to parse game objects from " + filePath, e);
        }

        return objects;
    }

    /**
     * Reads the starting inventory from JSON using a preloaded object registry.
     *
     * @param filePath   URL pointing to the inventory JSON file
     * @param allObjects map of all known game objects keyed by id
     * @return inventory map containing object quantities
     */
    public Map<GameObject, Integer> findStartingInventory(URL filePath, Map<String, GameObject> allObjects) {

        final Map<GameObject, Integer> inventory = new HashMap<>();

        try {
            final JsonNode root = mapper.readTree(filePath.openStream());
            final JsonNode inventoryNode = root.get("inventaire_depart");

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
     *
     * @param filePath URL pointing to a JSON file containing both objects and starting inventory
     * @return inventory map containing object quantities
     */
    public Map<GameObject, Integer> findStartingInventory(URL filePath) {
        return findStartingInventory(filePath, findAll(filePath));
    }

    /**
     * Parses a single JSON node into a {@link GameObject}.
     *
     * @param node the JSON node representing a game object
     * @return a new {@code GameObject} instance with initialized properties and effects
     * @throws IllegalArgumentException if the node is missing a required effect definition
     */
    private GameObject parseGameObject(JsonNode node) {
        final String id = node.get("id").asText();
        final String name = node.get("nom").asText();
        final String description = node.get("description").asText();
        final String category = node.get("categorie").asText();
        final String sprite = node.get("sprite").asText();

        JsonNode effectNode = node.get("effet");
        if (effectNode == null) {
            throw new IllegalArgumentException("Objet sans effet: " + id);
        }

        final GameObjectEffect effect = parseGameObjectEffect(effectNode);
        return new GameObject(id, name, description, category, effect, sprite);
    }

    /**
     * Parses the effect-specific details from a JSON node into a {@link GameObjectEffect}.
     *
     * @param effectNode the JSON node containing effect parameters like value, stat, and duration
     * @return a populated {@code GameObjectEffect} instance
     */
    private GameObjectEffect parseGameObjectEffect(final JsonNode effectNode) {
        final EffectType effectType = parseEffectType(effectNode.get("type").asText());
        final TargetType targetType = parseTargetType(effectNode.get("cible").asText());
        final int value = effectNode.has("valeur") ? effectNode.get("valeur").asInt() : 0;
        final Stat stat = parseStat(effectNode);
        final int modifier = effectNode.has("modificateur") ? effectNode.get("modificateur").asInt() : 0;
        final EffectDuration effectDuration = parseEffectDuration(effectNode);

        return new GameObjectEffect(effectType, targetType, value, stat, modifier, effectDuration);
    }

    /**
     * Resolves a single inventory entry and adds it to the inventory map.
     *
     * @param entry      the JSON property entry consisting of an object ID and its quantity
     * @param allObjects the registry of all known game objects to resolve the ID against
     * @param inventory  the target map where the resolved object and quantity will be stored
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