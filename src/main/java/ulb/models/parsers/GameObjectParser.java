package ulb.models.parsers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ulb.models.*;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class GameObjectParser {
    public static Map<String, GameObject> parse(String filePath) {

        Map<String, GameObject> objects = new HashMap<>();
        ObjectMapper mapper = new ObjectMapper();

        try {
            JsonNode root = mapper.readTree(new File(filePath));
            JsonNode objetsNode = root.get("objets");

            for (JsonNode node : objetsNode) {

                String id = node.get("id").asText();
                String name = node.get("nom").asText();
                String description = node.get("description").asText();
                String category = node.get("categorie").asText();
                String sprite = node.get("sprite").asText();

                // Effet
                JsonNode effetNode = node.get("effet");

                String type = effetNode.get("type").asText();

                String targetString = effetNode.get("cible").asText();
                TargetType target;
                if (targetString == "Lanceur") target = TargetType.SELF;
                else target = TargetType.ENEMY;

                int value = 0;
                Stat stat = null;
                int modifier = 0;
                String duration = "";
                if (effetNode.has("valeur"))
                    value = effetNode.get("valeur").asInt();

                if (effetNode.has("stat")) {
                    String statString = effetNode.get("stat").asText();
                    if (statString == "attaque") stat = Stat.ATTACK;
                    if (statString == "defense") stat = Stat.DEFENSE;
                    if (statString == "initiative") stat = Stat.INITIATIVE;
                }



                if (effetNode.has("modificateur"))
                    modifier = effetNode.get("modificateur").asInt();

                if (effetNode.has("duree"))
                    duration = effetNode.get("duree").asText();

                GameObjectEffect effect = new GameObjectEffect(type, target, value,stat,modifier,duration);
                GameObject gameObject = new GameObject(id,name,description, category,effect,sprite);
                objects.put(id,gameObject);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return objects;
    }

    public static Map<GameObject, Integer> parseStartingInventory(
            String filePath,
            Map<String, GameObject> allObjects) {

        Map<GameObject, Integer> inventory = new HashMap<>();
        ObjectMapper mapper = new ObjectMapper();

        try {
            JsonNode root = mapper.readTree(new File(filePath));
            JsonNode inventoryNode = root.get("inventaire_depart");

            if (inventoryNode != null && inventoryNode.isObject()) {

                Iterator<Map.Entry<String, JsonNode>> fields = inventoryNode.fields();

                while (fields.hasNext()) {

                    Map.Entry<String, JsonNode> entry = fields.next();

                    String gameObjectId = entry.getKey();
                    int quantity = entry.getValue().asInt();

                    if (allObjects.containsKey(gameObjectId)) {

                        GameObject gameObject = allObjects.get(gameObjectId);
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
}


