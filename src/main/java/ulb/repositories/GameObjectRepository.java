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
import java.util.Iterator;
import java.util.Map;

@Singleton
public class GameObjectRepository {
    private static final ObjectMapper mapper = new ObjectMapper();

    public Map<String, GameObject> findAll(URL filePath) {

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
                GameObject item = new GameObject(id, name, description, category, effect, sprite);
                objects.put(id, item);
            }

        } catch (IOException e) {
            Log.error("Unable to parse game objects from " + filePath, e);
        }

        return objects;
    }

    public Map<GameObject, Integer> findStartingInventory(URL filePath, Map<String, GameObject> allObjects) {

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

                    GameObject item = allObjects.get(gameObjectId);
                    if (item != null) {
                        inventory.put(item, quantity);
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

    public Map<GameObject, Integer> findStartingInventory(URL filePath) {
        return findStartingInventory(filePath, findAll(filePath));
    }

    private static EffectType parseEffectType(String s) {
        return switch (s) {
            case "soin" -> EffectType.HEAL;
            case "stat_modifier" -> EffectType.STAT_MODIFIER;
            case "reset_malus" -> EffectType.RESET_MALUS;
            default -> throw new IllegalArgumentException("Type inconnu: " + s);
        };
    }

    private static TargetType parseTargetType(String s) {
        return switch (s) {
            case "lanceur" -> TargetType.SELF;
            case "adversaire" -> TargetType.ENEMY;
            default -> throw new IllegalArgumentException("Cible inconnue: " + s);
        };
    }

    private static Stat parseStat(String s) {
        return switch (s) {
            case "attaque" -> Stat.ATTACK;
            case "defense" -> Stat.DEFENSE;
            case "initiative" -> Stat.INITIATIVE;
            default -> throw new IllegalArgumentException("Stat inconnue: " + s);
        };
    }

    private static EffectDuration parseEffectDuration(String s) {
        return switch (s) {
            case "permanent" -> EffectDuration.PERMANENT;
            default -> throw new IllegalArgumentException("Duree inconnue: " + s);
        };
    }
}
