package ulb.models.parsers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ulb.models.*;
import ulb.models.attack.EffectType;
import ulb.models.attack.Stat;
import ulb.models.attack.TargetType;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class GameObjectParser {
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Parses a JSON file containing the game objects.
     * The function builds the corresponding GameObject and GameObjectEffect instances.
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

                // Effet
                JsonNode effetNode = node.get("effet");
                if (effetNode == null) {
                    throw new IllegalArgumentException("Objet sans effet: " + id);
                }

                String typeString = effetNode.get("type").asText();

                EffectType type = switch (typeString) {
                    case "soin" -> EffectType.HEAL;
                    case "stat_modifier" -> EffectType.STAT_MODIFIER;
                    case "reset_malus" -> EffectType.RESET_MALUS;
                    default -> throw new IllegalArgumentException("Type inconnu: " + typeString);
                };

                String targetString = effetNode.get("cible").asText();
                TargetType target = switch (targetString) {
                    case "lanceur" -> TargetType.SELF;
                    case "adversaire" -> TargetType.ENEMY;
                    default -> throw new IllegalArgumentException("Cible inconnue: " + targetString);
                };

                int value = 0;
                Stat stat = null;
                int modifier = 0;
                EffectDuration duration = null;
                if (effetNode.has("valeur"))
                    value = effetNode.get("valeur").asInt();

                if (effetNode.has("stat")) {
                    String statString = effetNode.get("stat").asText();
                    stat = switch (statString) {
                        case "attaque" -> Stat.ATTACK;
                        case "defense" -> Stat.DEFENSE;
                        case "initiative" -> Stat.INITIATIVE;
                        default -> throw new IllegalArgumentException("Stat inconnue: " + statString);
                    };
                }


                if (effetNode.has("modificateur"))
                    modifier = effetNode.get("modificateur").asInt();

                if (effetNode.has("duree")) {
                    String durationString = effetNode.get("duree").asText();
                    duration = switch (durationString){
                        case "permanent" -> EffectDuration.PERMANENT;
                        default -> throw new IllegalArgumentException("durée inconnue: " + durationString);
                    };
                }

                GameObjectEffect effect = new GameObjectEffect(type, target, value, stat, modifier, duration);
                GameObject gameObject = new GameObject(id, name, description, category, effect, sprite);
                objects.put(id, gameObject);
            }

        } catch (IOException e) {
            e.printStackTrace();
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
                        System.out.println("Objet inconnu dans inventaire_depart : " + gameObjectId);
                    }
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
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
}


