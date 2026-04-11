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
import java.util.*;

import static ulb.config.Config.ATTACKS_JSON_PATH;

@Singleton
public class BugemonRepository {
    private static final String BUGEMONS_JSON_FILE = "src/main/resources/ulb/assets/json/bugemons.json";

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
        List<Bugemon> bugedex = new ArrayList<>();
        Map<String, Attack> allAttacks = loadAttacksById();

        try {
            JSONArray jsonArray = readBugemonArray();

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                Bugemon bugemon = createBugemonFromJson(obj);
                applyAttacks(bugemon, obj.getJSONArray("attaques"), allAttacks);

                bugedex.add(bugemon);

                if (Objects.equals(bugemon.getName(), "Florachu")) {
                    Bugemon duplicate = createBugemonFromJson(obj);
                    applyAttacks(duplicate, obj.getJSONArray("attaques"), allAttacks);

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
     * Finds a {@link Bugemon} by its ID
     * @param id ID of the Bugemon
     * @return {@link Bugemon} with that ID, or {@code null} if there is none.
     */
    public Bugemon getByID(String id) {
        // Really mediocre way to do this, we need to refactor this class
        return findAll().stream().filter(b -> b.getId().equals(id)).findFirst().orElse(null);
    }

    /**
     * Saves a new bugemon in persistence.
     *
     * @param name       bugemon name
     * @param type       bugemon elemental type
     * @param hp         health points
     * @param attack     attack stat value
     * @param defence    defense stat value
     * @param initiative initiative stat value
     * @param attacks    selected attacks
     * @param sprite     sprite resource path
     * @param isStarter  starter flag
     * @throws Exception when a bugemon with same name exists or write fails
     */
    public void save(String name, Type type, int hp, int attack,
                     int defence, int initiative,
                     List<Attack> attacks, String sprite, boolean isStarter) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode root = (ObjectNode) mapper.readTree(new java.io.File(BUGEMONS_JSON_FILE));
        ArrayNode bugemons = (ArrayNode) root.get("bugemons");

        ensureNameIsAvailable(name, bugemons);
        bugemons.add(buildBugemonNode(mapper, name, type, hp, attack, defence, initiative, attacks, sprite, isStarter));
        mapper.writerWithDefaultPrettyPrinter().writeValue(new java.io.File(BUGEMONS_JSON_FILE), root);
    }

    private Map<String, Attack> loadAttacksById() {
        URL attacksUrl = BugemonRepository.class.getResource(ATTACKS_JSON_PATH);
        List<Attack> attacks = attackRepository.findAll(attacksUrl);
        Map<String, Attack> allAttacks = new HashMap<>();
        for (Attack attack : attacks) {
            allAttacks.put(attack.getId(), attack);
        }
        return allAttacks;
    }

    private JSONArray readBugemonArray() throws Exception {
        String content = new String(Files.readAllBytes(Paths.get(BUGEMONS_JSON_FILE)));
        JSONObject root = new JSONObject(content);
        return root.getJSONArray("bugemons");
    }

    private Bugemon createBugemonFromJson(JSONObject obj) {
        JSONObject stats = obj.getJSONObject("stats");
        String fullPath = Config.BUGEMON_SPRITES_PATH + obj.getString("sprite");

        return new Bugemon(
                obj.getString("id"),
                obj.getString("nom"),
                stats.getInt("pv"),
                stats.getInt("attaque"),
                stats.getInt("defense"),
                stats.getInt("initiative"),
                Type.valueOf(obj.getString("type").toUpperCase()),
                fullPath
        );
    }

    private void applyAttacks(Bugemon bugemon, JSONArray attacksJson, Map<String, Attack> allAttacks) {
        for (int j = 0; j < attacksJson.length(); j++) {
            String attackId = attacksJson.getString(j);
            Attack attack = allAttacks.get(attackId);

            if (attack == null) {
                Log.warn("Attaque inconnue dans le JSON : " + attackId);
                continue;
            }

            try {
                bugemon.learnAttack(attack);
            } catch (Exception e) {
                Log.error("Impossible d'apprendre l'attaque", e);
            }
        }
    }

    private void ensureNameIsAvailable(String name, ArrayNode bugemons) throws Exception {
        for (JsonNode bugemon : bugemons) {
            if (bugemon.get("nom").asText().equalsIgnoreCase(name)) {
                throw new Exception("Ce Bugemon existe deja");
            }
        }
    }

    private ObjectNode buildBugemonNode(ObjectMapper mapper,
                                        String name,
                                        Type type,
                                        int hp,
                                        int attack,
                                        int defence,
                                        int initiative,
                                        List<Attack> attacks,
                                        String sprite,
                                        boolean isStarter) {
        ObjectNode newBugemonToAdd = mapper.createObjectNode();
        newBugemonToAdd.put("id", name.toLowerCase().replaceAll(" ", "_"));
        newBugemonToAdd.put("nom", name);
        newBugemonToAdd.put("type", type.name().charAt(0) + type.name().substring(1).toLowerCase());

        ObjectNode stats = mapper.createObjectNode();
        stats.put("pv", hp);
        stats.put("attaque", attack);
        stats.put("defense", defence);
        stats.put("initiative", initiative);
        newBugemonToAdd.set("stats", stats);

        newBugemonToAdd.set("attaques", buildAttackArray(mapper, attacks));
        newBugemonToAdd.put("sprite", extractSpriteFileName(sprite));
        newBugemonToAdd.put("starter", isStarter);

        return newBugemonToAdd;
    }

    private ArrayNode buildAttackArray(ObjectMapper mapper, List<Attack> attacks) {
        ArrayNode attacksJson = mapper.createArrayNode();
        for (Attack attackValue : attacks) {
            attacksJson.add(attackValue.getName().toLowerCase().replace(" ", "_").replace("-", "_"));
        }
        return attacksJson;
    }

    private String extractSpriteFileName(String sprite) {
        return sprite.substring(sprite.indexOf(Config.BUGEMON_SPRITES_PATH) + Config.BUGEMON_SPRITES_PATH.length());
    }
}
