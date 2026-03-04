package ulb.models.parsers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ulb.models.GameObject;
import ulb.models.GameObjectEffect;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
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
                String target = effetNode.get("cible").asText();

                int value = 0;
                String stat = "";
                int modifier = 0;
                String duration = "";
                if (effetNode.has("valeur"))
                    value = effetNode.get("valeur").asInt();

                if (effetNode.has("stat"))
                    stat = effetNode.get("stat").asText();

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
}
