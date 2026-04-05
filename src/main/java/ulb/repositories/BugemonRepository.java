package ulb.repositories;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.json.JSONArray;
import org.json.JSONObject;
import ulb.config.Config;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.utils.Log;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static ulb.config.Config.ATTACKS_JSON_PATH;

@Singleton
public class BugemonRepository {
    private final AttackRepository attackRepository;

    @Inject
    public BugemonRepository(AttackRepository attackRepository) {
        this.attackRepository = attackRepository;
    }

    /**
     * Reads all bugemons from persistence.
     *
     * @return list of all bugemons available in the bugedex source file
     */
    public List<Bugemon> findAll() {
        URL url = BugemonRepository.class.getResource(ATTACKS_JSON_PATH);
        List<Attack> attacks = attackRepository.findAll(url);
        Map<String, Attack> allAttacks = new HashMap<>();
        for (Attack attack : attacks) {
            allAttacks.put(attack.getId(), attack);
        }

        List<Bugemon> bugedex = new ArrayList<>();

        try {
            String filePath = "src/main/resources/ulb/assets/json/bugemons.json";
            String content = new String(Files.readAllBytes(Paths.get(filePath)));

            JSONObject root = new JSONObject(content);
            JSONArray jsonArray = root.getJSONArray("bugemons");

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                JSONObject stats = obj.getJSONObject("stats");

                String spriteName = obj.getString("sprite");
                String fullPath = Config.BUGEMON_SPRITES_PATH + spriteName;

                Bugemon bugemon = new Bugemon(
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
                            bugemon.learnAttack(attack);
                        } catch (Exception e) {
                            Log.error("Impossible d'apprendre l'attaque", e);
                        }
                    } else {
                        Log.warn("Attaque inconnue dans le JSON : " + attackId);
                    }
                }

                bugedex.add(bugemon);

                if (Objects.equals(bugemon.getName(), "Florachu")) {
                    Bugemon duplicate = new Bugemon(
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
                                duplicate.learnAttack(attack);
                            } catch (Exception e) {
                                Log.error("Impossible d'apprendre l'attaque", e);
                            }
                        } else {
                            Log.warn("Attaque inconnue dans le JSON : " + attackId);
                        }
                    }

                    bugedex.add(duplicate);
                }
            }
        } catch (Exception e) {
            Log.error("Error while reading bugemons.json", e);
        }

        return bugedex;
    }

    /**
     * Checks whether a bugemon already exists by name.
     *
     * <p>The match is case-insensitive and ignores leading/trailing spaces.</p>
     *
     * @param name bugemon name to search
     * @return true when a bugemon with the same normalized name exists
     */
    public boolean existsByName(String name) {
        if (name == null) {
            return false;
        }
        String normalizedName = name.trim();
        return findAll().stream().anyMatch(b -> b.getName().trim().equalsIgnoreCase(normalizedName));
    }

    /**
     * Saves a new bugemon in persistence.
     *
     * @param name bugemon name
     * @param type bugemon elemental type
     * @param hp health points
     * @param attack attack stat value
     * @param defence defense stat value
     * @param initiative initiative stat value
     * @param attacks selected attacks
     * @param sprite sprite resource path
     * @param isStarter starter flag
     * @throws Exception when a bugemon with same name exists or write fails
     */
    public void save(String name, Type type, int hp, int attack,
                     int defence, int initiative,
                     List<Attack> attacks, String sprite, boolean isStarter) throws Exception {

        String filePath = "src/main/resources/ulb/assets/json/bugemons.json";

        ObjectMapper mapper = new ObjectMapper();
        ObjectNode root = (ObjectNode) mapper.readTree(new java.io.File(filePath));
        ArrayNode bugemons = (ArrayNode) root.get("bugemons");

        for (JsonNode bugemon : bugemons) {
            if (bugemon.get("nom").asText().equalsIgnoreCase(name)) {
                throw new Exception("Ce Bugemon existe deja");
            }
        }

        String id = name.toLowerCase().replaceAll(" ", "_");
        String spriteFileName = sprite.substring(sprite.indexOf(Config.BUGEMON_SPRITES_PATH) + Config.BUGEMON_SPRITES_PATH.length());

        ObjectNode newBugemonToAdd = mapper.createObjectNode();
        newBugemonToAdd.put("id", id);
        newBugemonToAdd.put("nom", name);
        newBugemonToAdd.put("type", type.name().charAt(0) + type.name().substring(1).toLowerCase());

        ObjectNode stats = mapper.createObjectNode();
        stats.put("pv", hp);
        stats.put("attaque", attack);
        stats.put("defense", defence);
        stats.put("initiative", initiative);
        newBugemonToAdd.set("stats", stats);

        ArrayNode attaquesJson = mapper.createArrayNode();
        for (Attack attackValue : attacks) {
            attaquesJson.add(attackValue.getName().toLowerCase().replace(" ", "_").replace("-", "_"));
        }

        newBugemonToAdd.set("attaques", attaquesJson);
        newBugemonToAdd.put("sprite", spriteFileName);
        newBugemonToAdd.put("starter", isStarter);

        bugemons.add(newBugemonToAdd);

        mapper.writerWithDefaultPrettyPrinter().writeValue(new java.io.File(filePath), root);
    }
}
