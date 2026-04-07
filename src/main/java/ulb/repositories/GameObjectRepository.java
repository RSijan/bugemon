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
    private final static Log LOG = new Log(GameObjectRepository.class);
    private final ObjectMapper mapper = new ObjectMapper();

    private EffectType parseEffectType(String s) {
        return switch (s) {
            case "soin" -> EffectType.HEAL;
            case "stat_modifier" -> EffectType.STAT_MODIFIER;
            case "reset_malus" -> EffectType.RESET_MALUS;
            default -> throw new IllegalArgumentException("Type inconnu: " + s);
        };
    }

    private TargetType parseTargetType(String s) {
        return switch (s) {
            case "lanceur" -> TargetType.SELF;
            case "adversaire" -> TargetType.ENEMY;
            default -> throw new IllegalArgumentException("Cible inconnue: " + s);
        };
    }

    private Stat parseStat(String s) {
        return switch (s) {
            case "attaque" -> Stat.ATTACK;
            case "defense" -> Stat.DEFENSE;
            case "initiative" -> Stat.INITIATIVE;
            default -> throw new IllegalArgumentException("Stat inconnue: " + s);
        };
    }

    private EffectDuration parseEffectDuration(String s) {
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

    private GameObjectEffect parseGameObjectEffect(JsonNode effectNode) {
        EffectType effectType = parseEffectType(effectNode.get("type").asText());
        TargetType targetType = parseTargetType(effectNode.get("cible").asText());
        int value = effectNode.has("valeur") ? effectNode.get("valeur").asInt() : 0;
        Stat stat = effectNode.has("stat") ? parseStat(effectNode.get("stat").asText()) : null;
        int modifier = effectNode.has("modificateur") ? effectNode.get("modificateur").asInt() : 0;
        EffectDuration effectDuration = effectNode.has("duree") ? parseEffectDuration(effectNode.get("duree").asText()) : null;

        return new GameObjectEffect(effectType, targetType, value, stat, modifier, effectDuration);
    }

    private void addInventoryEntry(Map.Entry<String, JsonNode> entry,
                                   Map<String, GameObject> allObjects,
                                   Map<GameObject, Integer> inventory) {
        String gameObjectId = entry.getKey();
        int quantity = entry.getValue().asInt();

        GameObject gameObject = allObjects.get(gameObjectId);
        if (gameObject != null) {
            inventory.put(gameObject, quantity);
        } else {
            LOG.warn("Objet inconnu dans inventaire_depart : " + gameObjectId);
        }
    }
}
