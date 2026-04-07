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

@Singleton
public class GameObjectRepository {
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Maps an effect type string from the JSON (in French) to an {@link EffectType} enum.
     *
     * @param s the raw effect type string (e.g., "soin", "stat_modifier")
     * @return the corresponding {@code EffectType}
     * @throws IllegalArgumentException if the provided string does not match a known type
     */
    private static EffectType parseEffectType(String s) {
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
     * @param s the raw target string (e.g., "lanceur", "adversaire")
     * @return the corresponding {@code TargetType}
     * @throws IllegalArgumentException if the provided string does not match a known target
     */
    private static TargetType parseTargetType(String s) {
        return switch (s) {
            case "lanceur" -> TargetType.SELF;
            case "adversaire" -> TargetType.ENEMY;
            default -> throw new IllegalArgumentException("Cible inconnue: " + s);
        };
    }

    /**
     * Maps a statistic name string from the JSON (in French) to a {@link Stat} enum.
     *
     * @param s the raw stat string (e.g., "attaque", "defense")
     * @return the corresponding {@code Stat}
     * @throws IllegalArgumentException if the provided string does not match a known statistic
     */
    private static Stat parseStat(String s) {
        return switch (s) {
            case "attaque" -> Stat.ATTACK;
            case "defense" -> Stat.DEFENSE;
            case "initiative" -> Stat.INITIATIVE;
            default -> throw new IllegalArgumentException("Stat inconnue: " + s);
        };
    }

    /**
     * Maps a duration string from the JSON (in French) to an {@link EffectDuration} enum.
     *
     * @param s the raw duration string (e.g., "permanent")
     * @return the corresponding {@code EffectDuration}
     * @throws IllegalArgumentException if the provided string does not match a known duration
     */
    private static EffectDuration parseEffectDuration(String s) {
        return switch (s) {
            case "permanent" -> EffectDuration.PERMANENT;
            default -> throw new IllegalArgumentException("Duree inconnue: " + s);
        };
    }

    /**
     * Reads all game objects from the provided JSON resource.
     *
     * @param filePath URL pointing to the objects JSON file
     * @return map keyed by object id containing parsed game objects
     */
    public Map<String, GameObject> findAll(URL filePath) {

        Map<String, GameObject> objects = new HashMap<>();

        try {
            JsonNode root = mapper.readTree(filePath.openStream());
            JsonNode objetsNode = root.get("objets");

            for (JsonNode node : objetsNode) {
                GameObject gameObject = parseGameObject(node);
                objects.put(node.get("id").asText(), gameObject);
            }

        } catch (IOException e) {
            Log.error("Unable to parse game objects from " + filePath, e);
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

        Map<GameObject, Integer> inventory = new HashMap<>();

        try {
            JsonNode root = mapper.readTree(filePath.openStream());
            JsonNode inventoryNode = root.get("inventaire_depart");

            if (inventoryNode != null && inventoryNode.isObject()) {
                for (Map.Entry<String, JsonNode> entry : inventoryNode.properties()) {
                    addInventoryEntry(entry, allObjects, inventory);
                }
            }

        } catch (IOException e) {
            Log.error("Impossible de parser l'inventaire : " + filePath, e);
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
        String id = node.get("id").asText();
        String name = node.get("nom").asText();
        String description = node.get("description").asText();
        String category = node.get("categorie").asText();
        String sprite = node.get("sprite").asText();

        JsonNode effectNode = node.get("effet");
        if (effectNode == null) {
            throw new IllegalArgumentException("Objet sans effet: " + id);
        }

        GameObjectEffect effect = parseGameObjectEffect(effectNode);
        return new GameObject(id, name, description, category, effect, sprite);
    }

    /**
     * Parses the effect-specific details from a JSON node into a {@link GameObjectEffect}.
     *
     * @param effectNode the JSON node containing effect parameters like value, stat, and duration
     * @return a populated {@code GameObjectEffect} instance
     */
    private GameObjectEffect parseGameObjectEffect(JsonNode effectNode) {
        EffectType effectType = parseEffectType(effectNode.get("type").asText());
        TargetType targetType = parseTargetType(effectNode.get("cible").asText());
        int value = effectNode.has("valeur") ? effectNode.get("valeur").asInt() : 0;
        Stat stat = effectNode.has("stat") ? parseStat(effectNode.get("stat").asText()) : null;
        int modifier = effectNode.has("modificateur") ? effectNode.get("modificateur").asInt() : 0;
        EffectDuration effectDuration = effectNode.has("duree") ? parseEffectDuration(effectNode.get("duree").asText()) : null;

        return new GameObjectEffect(effectType, targetType, value, stat, modifier, effectDuration);
    }

    /**
     * Resolves a single inventory entry and adds it to the inventory map.
     *
     * @param entry      the JSON property entry consisting of an object ID and its quantity
     * @param allObjects the registry of all known game objects to resolve the ID against
     * @param inventory  the target map where the resolved object and quantity will be stored
     */
    private void addInventoryEntry(Map.Entry<String, JsonNode> entry,
                                   Map<String, GameObject> allObjects,
                                   Map<GameObject, Integer> inventory) {
        String gameObjectId = entry.getKey();
        int quantity = entry.getValue().asInt();

        GameObject gameObject = allObjects.get(gameObjectId);
        if (gameObject != null) {
            inventory.put(gameObject, quantity);
        } else {
            Log.warn("Objet inconnu dans inventaire_depart : " + gameObjectId);
        }
    }
}
