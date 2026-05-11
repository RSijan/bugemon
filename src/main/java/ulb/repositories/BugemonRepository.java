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
import ulb.config.JsonKeys;
import ulb.exceptions.BugemonNameUsedException;
import ulb.exceptions.MoveSetFullException;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.bugedex.BugemonMasterEntry;
import ulb.models.bugedex.BugemonStats;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonCreationRequest;
import ulb.models.bugemon.BugemonData;
import ulb.utils.Log;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/**
 * Repository class responsible for the persistence and retrieval of Bugémon data.
 * <p>
 * This class handles CRUD operations (specifically Read and Create) for {@link Bugemon} entities
 * by interfacing with a JSON-based flat-file database. It manages the complex deserialization
 * process, which includes rebuilding Bugémon stats and linking them to their respective
 * {@link Attack} objects via the {@link AttackRepository}. Additionally, it ensures data
 * integrity by validating name uniqueness before saving new custom-created Bugémons to
 * the permanent storage.
 * </p>
 */
@Singleton
public class BugemonRepository {
    private static final Log LOG = new Log(BugemonRepository.class);
    private final AttackRepository attackRepository;

    @Inject
    public BugemonRepository(final AttackRepository attackRepository) {
        this.attackRepository = attackRepository;
    }

    /**
     * Retrieves all available Bugemons by combining
     * both default and custom Bugemons.
     *
     * @return the merged list of all Bugemons
     */
    public List<Bugemon> findAll() {

        List<Bugemon> all = new ArrayList<>();

        all.addAll(findBaseBugemons());
        all.addAll(findCustomBugemons());

        return all;
    }

    /**
     * Retrieves all default Bugemons available in the main game assets.
     *
     * @return the list of base Bugemons loaded from the default JSON file
     */
    public List<Bugemon> findBaseBugemons() {
        return readBugemonsFromFile(Config.BUGEMONS_JSON_PATH);
    }

    /**
     * Retrieves all custom Bugemons created by players.
     *
     * @return the list of custom Bugemons loaded from the additional JSON file
     */
    public List<Bugemon> findCustomBugemons() {
        return readBugemonsFromFile(
                Config.ADD_BUGEMONS_JSON_PATH
        );
    }

    /**
     * Checks whether a bugemon already exists by name.
     */
    public boolean existsByName(String name) {
        if (name == null) {
            return false;
        }
        final String normalizedName = name.trim();
        return findAll().stream().anyMatch(b -> b.getName().trim().equalsIgnoreCase(normalizedName));
    }

    /**
     * Finds a {@link Bugemon} by its ID
     */
    public Bugemon getByID(String id) {
        return findAll().stream().filter(b -> b.getId().equals(id)).findFirst().orElse(null);
    }

    /**
     * Saves a new bugemon in persistence.
     */
    public void save(BugemonCreationRequest request) throws IOException, BugemonNameUsedException {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode root = (ObjectNode) mapper.readTree(new java.io.File(Config.ADD_BUGEMONS_JSON_PATH));
        ArrayNode bugemons = (ArrayNode) root.get(JsonKeys.BUGEMONS);

        ensureNameIsAvailable(request.name(), bugemons);
        bugemons.add(buildBugemonNode(mapper, request));
        mapper.writerWithDefaultPrettyPrinter().writeValue(new java.io.File(Config.ADD_BUGEMONS_JSON_PATH), root);
    }

    /**
     * Reads the Bugemon JSON files (default and added) and merges their data.
     */
    private JSONArray readBugemonArray() throws IOException {
        String contentMain = new String(Files.readAllBytes(Paths.get(Config.BUGEMONS_JSON_PATH)));
        JSONObject rootMain = new JSONObject(contentMain);
        JSONArray mainArray = rootMain.getJSONArray(JsonKeys.BUGEMONS);

        JSONArray addedArray = new JSONArray();

        if (Files.exists(Paths.get(Config.ADD_BUGEMONS_JSON_PATH))) {
            String contentAdded = new String(Files.readAllBytes(Paths.get(Config.ADD_BUGEMONS_JSON_PATH)));
            JSONObject rootAdded = new JSONObject(contentAdded);
            addedArray = rootAdded.getJSONArray(JsonKeys.BUGEMONS);
        }

        JSONArray mergedArray = new JSONArray();

        for (int i = 0; i < mainArray.length(); i++) {
            mergedArray.put(mainArray.get(i));
        }

        for (int i = 0; i < addedArray.length(); i++) {
            mergedArray.put(addedArray.get(i));
        }

        return mergedArray;
    }

    /**
     * Reads and reconstructs Bugemons from the given JSON file.
     * <p>
     * The file must contain a JSON object with a {@code "bugemons"} array.
     * Each Bugemon is rebuilt from its base data and associated attacks.
     * </p>
     *
     * @param path the path of the JSON file to read
     * @return the list of reconstructed Bugemons
     */
    private List<Bugemon> readBugemonsFromFile(String path) {
        final List<Bugemon> bugemons = new ArrayList<>();

        try {
            String content =
                    new String(Files.readAllBytes(Paths.get(path)));

            JSONObject root = new JSONObject(content);

            JSONArray array = root.getJSONArray(JsonKeys.BUGEMONS);

            for (int i = 0; i < array.length(); i++) {

                JSONObject obj = array.getJSONObject(i);

                Bugemon bugemon =
                        createBugemonFromJson(obj);

                applyAttacks(
                        bugemon,
                        obj.getJSONArray(JsonKeys.ATTACKS)
                );

                bugemons.add(bugemon);
            }

        } catch (Exception e) {
            LOG.error("Error while reading bugemons", e);
        }

        return bugemons;
    }

    /**
     * Creates a {@link Bugemon} instance from a JSON object.
     */
    private Bugemon createBugemonFromJson(JSONObject obj) {
        final JSONObject stats = obj.getJSONObject(JsonKeys.STATS);
        final String fullPath = Config.BUGEMON_SPRITES_PATH + obj.getString(JsonKeys.SPRITE);

        BugemonData data = new BugemonData(
                obj.getString(JsonKeys.ID),
                obj.getString(JsonKeys.NAME),
                stats.getInt(JsonKeys.HP),
                stats.getInt(JsonKeys.ATTACK),
                stats.getInt(JsonKeys.DEFENSE),
                stats.getInt(JsonKeys.INITIATIVE),
                Type.valueOf(obj.getString(JsonKeys.TYPE).toUpperCase()),
                fullPath
        );
        return new Bugemon(data);
    }

    /**
     * Assigns a set of attacks to a Bugemon based on an array of attack IDs.
     *
     * @param bugemon     the Bugemon that will learn the attacks.
     * @param attacksJson a {@code JSONArray} of attack ID strings.
     */
    private void applyAttacks(final Bugemon bugemon, final JSONArray attacksJson) throws MoveSetFullException {
        for (int j = 0; j < attacksJson.length(); j++) {
            final String attackId = attacksJson.getString(j);
            final Attack attack = attackRepository.findById(attackId);

            if (attack == null) {
                LOG.warn("Attaque inconnue dans le JSON : " + attackId);
                continue;
            }

            bugemon.learnAttack(attack);
        }
    }

    /**
     * Validates that a Bugemon name is not already taken in the existing data.
     */
    private void ensureNameIsAvailable(String name, ArrayNode bugemons) throws BugemonNameUsedException {
        for (JsonNode bugemon : bugemons) {
            if (bugemon.get(JsonKeys.NAME).asText().equalsIgnoreCase(name)) {
                throw new BugemonNameUsedException(name);
            }
        }
    }

    /**
     * Constructs a Jackson {@link ObjectNode} representing a Bugemon for JSON storage.
     */
    private ObjectNode buildBugemonNode(final ObjectMapper mapper, final BugemonCreationRequest request) {

        final ObjectNode newBugemonToAdd = mapper.createObjectNode();
        newBugemonToAdd.put(JsonKeys.ID, request.name().toLowerCase().replace(" ", "_"));
        newBugemonToAdd.put(JsonKeys.NAME, request.name());
        newBugemonToAdd.put(JsonKeys.TYPE, request.type().name().charAt(0) + request.type().name().substring(1).toLowerCase());
        final ObjectNode stats = mapper.createObjectNode();
        stats.put(JsonKeys.HP, request.hp());
        stats.put(JsonKeys.ATTACK, request.attack());
        stats.put(JsonKeys.DEFENSE, request.defense());
        stats.put(JsonKeys.INITIATIVE, request.initiative());
        newBugemonToAdd.set(JsonKeys.STATS, stats);
        newBugemonToAdd.set(JsonKeys.ATTACKS, buildAttackArray(mapper, request.attacks()));
        newBugemonToAdd.put(JsonKeys.SPRITE, extractSpriteFileName(request.spritePath()));
        newBugemonToAdd.put(JsonKeys.STARTER, request.starter());
        return newBugemonToAdd;
    }

    /**
     * Converts a list of {@link Attack} objects into a JSON array of normalized attack IDs.
     */
    private ArrayNode buildAttackArray(final ObjectMapper mapper, final List<Attack> attacks) {
        final ArrayNode attacksJson = mapper.createArrayNode();
        for (final Attack attackValue : attacks) {
            attacksJson.add(attackValue.getName().toLowerCase().replace(" ", "_").replace("-", "_"));
        }
        return attacksJson;
    }

    /**
     * Extracts the file name from a full sprite path by removing the base directory prefix.
     */
    private String extractSpriteFileName(final String sprite) {
        return sprite.substring(sprite.indexOf(Config.BUGEMON_SPRITES_PATH) + Config.BUGEMON_SPRITES_PATH.length());
    }

    public List<BugemonMasterEntry> findAllMasterEntries() {
        final List<BugemonMasterEntry> entries = new ArrayList<>();
        try {
            final JSONArray jsonArray = readBugemonArray();
            for (int i = 0; i < jsonArray.length(); i++) {
                final JSONObject obj = jsonArray.getJSONObject(i);
                final BugemonMasterEntry entry = createMasterEntryFromJson(obj);
                entries.add(entry);
            }
        } catch (Exception e) {
            LOG.error("Error while reading bugemons.json (master entries)", e);
        }
        return entries;
    }

    public List<BugemonMasterEntry> findStarterMasterEntries() {
        return findAllMasterEntries().stream().filter(BugemonMasterEntry::isStarter).toList();
    }

    public Optional<BugemonMasterEntry> findMasterEntryByName(String name) {

        if (name == null) {
            return Optional.empty();
        }

        return findAllMasterEntries().stream().filter(e -> e.getName().equalsIgnoreCase(name)).findFirst();
    }

    private BugemonMasterEntry createMasterEntryFromJson(JSONObject obj) {

        final JSONObject stats = obj.getJSONObject(JsonKeys.STATS);
        final BugemonStats bugemonStats = new BugemonStats(
                stats.getInt(JsonKeys.HP),
                stats.getInt(JsonKeys.ATTACK),
                stats.getInt(JsonKeys.DEFENSE),
                stats.getInt(JsonKeys.INITIATIVE)
        );

        final JSONArray attacksJson = obj.getJSONArray(JsonKeys.ATTACKS);
        final List<String> attackIds = new ArrayList<>();
        for (int i = 0; i < attacksJson.length(); i++) {
            attackIds.add(attacksJson.getString(i));
        }

        final boolean starter = obj.has(JsonKeys.STARTER) && obj.getBoolean(JsonKeys.STARTER);

        return new BugemonMasterEntry(
                obj.getString(JsonKeys.ID),
                obj.getString(JsonKeys.NAME),
                Type.fromString(obj.getString(JsonKeys.TYPE)),
                bugemonStats,
                attackIds,
                obj.getString(JsonKeys.SPRITE),
                starter
        );
    }
}