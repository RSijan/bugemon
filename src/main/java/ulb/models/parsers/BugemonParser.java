package ulb.models.parsers;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import ulb.config.Config;
import ulb.models.bugemon.Bugemon;
import ulb.models.attack.Attack;
import ulb.models.Type;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import ulb.utils.Log;

import static ulb.config.Config.ATTACKS_JSON_PATH;

public class BugemonParser {

    /**
     * Reads the bugemons.json file and returns a list of all Bugemons.
     * Florachu is duplicated as required for the client demo.
     *
     * @return a list of all Bugemons from the JSON file
     */
    public static List<Bugemon> extractBugedex() {
        URL url = BugemonParser.class.getResource(ATTACKS_JSON_PATH);
        List<Attack> attacks = AttackParser.parseAttacks(url);
        Map<String, Attack> allAttacks = new HashMap<>();
        for (Attack a : attacks) {
            allAttacks.put(a.getId(), a);
        }
        List<Bugemon> bugedex = new ArrayList<>();

        try {
            String filePath = "src/main/resources/ulb/assets/json/bugemons.json";
            String content = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(filePath)));

            JSONObject root = new JSONObject(content);
            JSONArray jsonArray = root.getJSONArray("bugemons");

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                JSONObject stats = obj.getJSONObject("stats");

                String spriteName = obj.getString("sprite");
                String fullPath = Config.BUGEMON_SPRITES_PATH + spriteName;

                Bugemon b = new Bugemon(
                        obj.getString("nom"),
                        stats.getInt("pv"),
                        stats.getInt("attaque"),
                        stats.getInt("defense"),
                        stats.getInt("initiative"),
                        Type.valueOf(obj.getString("type").toUpperCase()),
                        fullPath
                );

                JSONArray attaquesJson = obj.getJSONArray("attaques");
                for (int j = 0; j < attaquesJson.length(); j++) {
                    String attackId = attaquesJson.getString(j);
                    Attack attack = allAttacks.get(attackId);

                    if (attack != null) {
                        try {
                            b.learnAttack(attack);
                        } catch (Exception e) {
                            Log.error("Impossible d'apprendre l'attaque", e);
                        }
                    } else {
                        Log.warn("Attaque inconnue dans le JSON : " + attackId);
                    }
                }

                bugedex.add(b);

                // NÉCESSAIRE POUR DÉMO HISTOIRE 1 AU CLIENT
                if (Objects.equals(b.getName(), "Florachu")) {
                    Bugemon bDuplicate = new Bugemon(
                            obj.getString("nom"),
                            stats.getInt("pv"),
                            stats.getInt("attaque"),
                            stats.getInt("defense"),
                            stats.getInt("initiative"),
                            Type.valueOf(obj.getString("type").toUpperCase()),
                            fullPath
                    );

                    for (int j = 0; j < attaquesJson.length(); j++) {
                        String attackId = attaquesJson.getString(j);
                        Attack attack = allAttacks.get(attackId);

                        if (attack != null) {
                            try {
                                bDuplicate.learnAttack(attack);
                            } catch (Exception e) {
                                Log.error("Impossible d'apprendre l'attaque", e);
                            }
                        } else {
                            Log.warn("Attaque inconnue dans le JSON : " + attackId);
                        }
                    }

                    bugedex.add(bDuplicate);
                }
                // NÉCESSAIRE POUR DÉMO HISTOIRE 1 AU CLIENT
            }
        } catch (Exception e) {
            Log.error("Error while reading bugemons.json", e);
        }

        return bugedex;
    }

    /**
     * Saves a new Bugemon to the bugemons.json file.
     * Throws an exception if a Bugemon with the same name already exists.
     *
     * @param name       the name of the Bugemon
     * @param type       the type of the Bugemon (FLORA, PYRO, AQUA, LITHO)
     * @param hp         the health points of the Bugemon
     * @param attack     the attack stat of the Bugemon
     * @param defence    the defence stat of the Bugemon
     * @param initiative the initiative stat of the Bugemon
     * @param attacks    the list of attacks the Bugemon knows
     * @param sprite     the absolute path to the sprite image
     * @param isStarter  whether the Bugemon is a starter
     * @throws Exception if the Bugemon already exists or if the file cannot be written
     */
    public static void saveBugemon(String name, Type type, int hp, int attack,
                                   int defence, int initiative,
                                   List<Attack> attacks, String sprite, boolean isStarter) throws Exception {

        String filePath = "src/main/resources/ulb/assets/json/bugemons.json";

        ObjectMapper mapper = new ObjectMapper();
        ObjectNode root = (ObjectNode) mapper.readTree(new java.io.File(filePath));
        ArrayNode bugemons = (ArrayNode) root.get("bugemons");

        for (JsonNode bugemon : bugemons) {
            if (bugemon.get("nom").asText().equalsIgnoreCase(name)) {
                throw new Exception("Ce Bugemon existe déjà");
            }
        }

        String id = name.toLowerCase().replaceAll(" ", "_");
        String spriteFileName = sprite.substring(sprite.indexOf(Config.BUGEMON_SPRITES_PATH) + Config.BUGEMON_SPRITES_PATH.length());

        ObjectNode newBugmnToAdd = mapper.createObjectNode();
        newBugmnToAdd.put("id", id);
        newBugmnToAdd.put("nom", name);
        newBugmnToAdd.put("type", type.name().charAt(0) + type.name().substring(1).toLowerCase());

        ObjectNode stats = mapper.createObjectNode();
        stats.put("pv", hp);
        stats.put("attaque", attack);
        stats.put("defense", defence);
        stats.put("initiative", initiative);
        newBugmnToAdd.set("stats", stats);

        ArrayNode attaquesJson = mapper.createArrayNode();
        for (Attack a : attacks) {
            attaquesJson.add(a.getName().toLowerCase().replace(" ", "_").replace("-", "_"));
        }

        newBugmnToAdd.set("attaques", attaquesJson);
        newBugmnToAdd.put("sprite", spriteFileName);
        newBugmnToAdd.put("starter", isStarter);

        bugemons.add(newBugmnToAdd);

        mapper.writerWithDefaultPrettyPrinter().writeValue(new java.io.File(filePath), root);
    }
}