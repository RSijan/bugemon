package ulb.models.parsers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ulb.models.*;
import ulb.models.attack.EffectType;
import ulb.models.attack.Stat;
import ulb.models.attack.TargetType;
import ulb.models.GameObject;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import ulb.utils.Log;

public class GameObjectParser {
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Parses a JSON file containing the game objects.
     * The function builds the corresponding GameObject and GameObjectEffect instances.
     *
     * @param filePath path to the JSON file containing the game objects
     * @return a Map associating each object's id (String) with the corresponding GameObject
     */
    public static Map<String, GameObject> parseGameObjects(URL filePath) {

        Map<String, GameObject> objects = new HashMap<>();

        try {
            JsonNode root = mapper.readTree(filePath.openStream());
            JsonNode objetsNode = root.get("objets");

            for (JsonNode node : objetsNode) {

                String id = node.get("id").asText();
                String name = node.get("nom").asText();
                String description = node.get("description").asText();
                String category = node.get("categorie").asText();
                String sprite = node.get("sprite").asText();

                JsonNode effectNode = node.get("effet");
                if (effectNode == null) {
                    throw new IllegalArgumentException("Objet sans effet: " + id);
                }

                EffectType effectType = parseEffectType(effectNode.get("type").asText());
                TargetType targetType = parseTargetType(effectNode.get("cible").asText());
                int value = effectNode.has("valeur") ? effectNode.get("valeur").asInt() : 0;
                Stat stat = effectNode.has("stat") ? parseStat(effectNode.get("stat").asText()) : null;
                int modifier = effectNode.has("modificateur") ? effectNode.get("modificateur").asInt() : 0;
                EffectDuration effectDuration = effectNode.has("duree") ? parseEffectDuration(effectNode.get("duree").asText()) : null;

                GameObjectEffect effect = new GameObjectEffect(effectType, targetType, value, stat, modifier, effectDuration);
                GameObject gameObject = new GameObject(id, name, description, category, effect, sprite);
                objects.put(id, gameObject);
            }

        } catch (IOException e) {
            Log.error("Unable to parse game objects from " + filePath, e);
        }

        return objects;
    }

    /**
     * Parses a JSON file containing the player's starting inventory (object id and quantity).
     *
     * @param filePath   path to the JSON file containing the starting inventory
     * @param allObjects Map containing all game objects indexed by their id
     * @return a Map associating each GameObject present in the inventory with its quantity
     */
    public static Map<GameObject, Integer> parseStartingInventory(
            URL filePath,
            Map<String, GameObject> allObjects) {

        Map<GameObject, Integer> inventory = new HashMap<>();

        try {
            JsonNode root = mapper.readTree(filePath.openStream());
            JsonNode inventoryNode = root.get("inventaire_depart");

            if (inventoryNode != null && inventoryNode.isObject()) {

                Iterator<Map.Entry<String, JsonNode>> fields = inventoryNode.fields();

                while (fields.hasNext()) {

                    Map.Entry<String, JsonNode> entry = fields.next();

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

        } catch (IOException e) {
            throw new RuntimeException("Impossible de parser l'inventaire : " + filePath);
        }

        return inventory;
    }

    /**
     * Parses a JSON file containing all items and the player's starting inventory
     *
     * @param filePath path to the JSON file including all items
     * @return the player's starting inventory according to the JSON
     */
    public static Map<GameObject, Integer> parseStartingInventory(URL filePath) {
        return parseStartingInventory(filePath, parseGameObjects(filePath));
    }

    /**
     * Converts a string into an EffectType enum.
     * @param s string representation of the effect type
     * @return corresponding EffectType
     * @throws IllegalArgumentException if the type is unknown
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
     * Converts a string into a TargetType enum.
     * @param s string representation of the target type
     * @return corresponding TargetType
     * @throws IllegalArgumentException if the target is unknown
     */
    private static TargetType parseTargetType(String s) {
        return switch (s) {
            case "lanceur" -> TargetType.SELF;
            case "adversaire" -> TargetType.ENEMY;
            default -> throw new IllegalArgumentException("Cible inconnue: " + s);
        };
    }

    /**
     * Converts a string into a Stat enum.
     * @param s string representation of the stat
     * @return corresponding Stat
     * @throws IllegalArgumentException if the stat is unknown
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
     * Converts a string into an EffectDuration enum.
     * @param s string representation of the duration
     * @return corresponding EffectDuration
     * @throws IllegalArgumentException if the duration is unknown
     */
    private static EffectDuration parseEffectDuration(String s) {
        return switch (s) {
            case "permanent" -> EffectDuration.PERMANENT;
            default -> throw new IllegalArgumentException("Durée inconnue: " + s);
        };
    }
}


