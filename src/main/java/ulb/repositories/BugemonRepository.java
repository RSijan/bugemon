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
import java.net.URL;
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
    private static final String BUGEMONS_JSON_FILE = "src/main/resources/ulb/assets/json/bugemons.json";
    private static final String ADD_BUGEMONS_JSON_FILE = "src/main/resources/ulb/assets/json/add_bugemons.json";
    private static final String BUGEMONS_KEY = "bugemons";
    private static final String ATTACKS_KEY = "attaques";
    private static final String STATS_KEY = "stats";
    private static final String SPRITE_KEY = "sprite";
    private static final String ATTACK_KEY = "attaque";
    private static final String DEFENSE_KEY = "defense";
    private static final String INITIATIVE_KEY = "initiative";
    private static final String STARTER_KEY = "starter";
    private static final String ID_KEY = "id";
    private static final String NAME_KEY = "nom";
    private static final String TYPE_KEY = "type";
    private static final String HP_KEY = "pv";
    private final AttackRepository attackRepository;

    @Inject
    public BugemonRepository(final AttackRepository attackRepository) {
        this.attackRepository = attackRepository;
    }

    /**
     * Reads all bugemons from persistence.
     *
     * @return list of all bugemons available in the bugedex source file
     */
    public List<Bugemon> findAll() {
        final List<Bugemon> bugedex = new ArrayList<>();
        final Map<String, Attack> allAttacks = loadAttacksById();
        try {
            final JSONArray jsonArray = readBugemonArray();
            for (int i = 0; i < jsonArray.length(); i++) {
                final JSONObject obj = jsonArray.getJSONObject(i);
                final Bugemon bugemon = createBugemonFromJson(obj);
                applyAttacks(bugemon, obj.getJSONArray(ATTACKS_KEY), allAttacks);
                bugedex.add(bugemon);
            }
        } catch (Exception e) {
            LOG.error("Error while reading bugemons.json", e);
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
        final String normalizedName = name.trim();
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
     * @param request immutable payload describing the bugemon to create
     * @throws IOException if writing the file fails
     * @throws BugemonNameUsedException if a bugemon with this name already exists
     */
    public void save(BugemonCreationRequest request) throws IOException, BugemonNameUsedException {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode root = (ObjectNode) mapper.readTree(new java.io.File(ADD_BUGEMONS_JSON_FILE));
        ArrayNode bugemons = (ArrayNode) root.get(BUGEMONS_KEY);

        ensureNameIsAvailable(request.name(), bugemons);
        bugemons.add(buildBugemonNode(mapper, request));
        mapper.writerWithDefaultPrettyPrinter().writeValue(new java.io.File(ADD_BUGEMONS_JSON_FILE), root);
    }

    /**
     * Loads all available attacks and maps them by their unique ID for quick lookup.
     *
     * @return a {@code Map} where keys are attack IDs and values are {@link Attack} objects.
     */
    private Map<String, Attack> loadAttacksById() {
        final URL attacksUrl = Objects.requireNonNull(BugemonRepository.class.getResource(Config.ATTACKS_JSON_PATH));
        final List<Attack> attacks = attackRepository.findAll(attacksUrl);
        final Map<String, Attack> allAttacks = new HashMap<>();
        for (final Attack attack : attacks) {
            allAttacks.put(attack.getId(), attack);
        }
        return allAttacks;
    }

    /**
     * Reads the Bugemon JSON files (default and added) and merges their data.
     *
     * <p>This method loads the main Bugemon file and, if it exists, an additional
     * file containing user-added Bugemons. The two arrays are then combined into
     * a single {@code JSONArray}.
     *
     * @return a {@code JSONArray} containing all Bugemon definitions from both files
     * @throws IOException if the main file cannot be read
     */
    private JSONArray readBugemonArray() throws IOException {
        String contentMain = new String(Files.readAllBytes(Paths.get(BUGEMONS_JSON_FILE)));
        JSONObject rootMain = new JSONObject(contentMain);
        JSONArray mainArray = rootMain.getJSONArray(BUGEMONS_KEY);

        JSONArray addedArray = new JSONArray();

        if (Files.exists(Paths.get(ADD_BUGEMONS_JSON_FILE))) {
            String contentAdded = new String(Files.readAllBytes(Paths.get(ADD_BUGEMONS_JSON_FILE)));
            JSONObject rootAdded = new JSONObject(contentAdded);
            addedArray = rootAdded.getJSONArray(BUGEMONS_KEY);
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
     * Creates a {@link Bugemon} instance from a JSON object.
     *
     * @param obj the {@code JSONObject} containing Bugemon properties and stats.
     * @return a new {@code Bugemon} initialized with data from the JSON.
     */
    private Bugemon createBugemonFromJson(JSONObject obj) {
        final JSONObject stats = obj.getJSONObject(STATS_KEY);
        final String fullPath = Config.BUGEMON_SPRITES_PATH + obj.getString(SPRITE_KEY);

        BugemonData data = new BugemonData(
                obj.getString(ID_KEY),
                obj.getString(NAME_KEY),
                stats.getInt(HP_KEY),
                stats.getInt(ATTACK_KEY),
                stats.getInt(DEFENSE_KEY),
                stats.getInt(INITIATIVE_KEY),
                Type.valueOf(obj.getString(TYPE_KEY).toUpperCase()),
                fullPath
        );
        return new Bugemon(data);
    }

    /**
     * Assigns a set of attacks to a Bugemon based on an array of attack IDs.
     *
     * @param bugemon     the Bugemon that will learn the attacks.
     * @param attacksJson a {@code JSONArray} of attack ID strings.
     * @param allAttacks  a map of all known attacks for looking up IDs.
     */
    private void applyAttacks(final Bugemon bugemon, final JSONArray attacksJson, final Map<String, Attack> allAttacks) throws MoveSetFullException {
        for (int j = 0; j < attacksJson.length(); j++) {
            final String attackId = attacksJson.getString(j);
            final Attack attack = allAttacks.get(attackId);
            if (attack == null) {
                LOG.warn("Attaque inconnue dans le JSON : " + attackId);
                continue;
            }

            bugemon.learnAttack(attack);
        }
    }

    /**
     * Validates that a Bugemon name is not already taken in the existing data.
     *
     * @param name     the name to check.
     * @param bugemons an {@code ArrayNode} of existing Bugemons.
     * @throws BugemonNameUsedException if a Bugemon with the same name (case-insensitive) already exists.
     */
    private void ensureNameIsAvailable(String name, ArrayNode bugemons) throws BugemonNameUsedException {
        for (JsonNode bugemon : bugemons) {
            if (bugemon.get(NAME_KEY).asText().equalsIgnoreCase(name)) {
                throw new BugemonNameUsedException(name);
            }
        }
    }

    /**
     * Constructs a Jackson {@link ObjectNode} representing a Bugemon for JSON storage.
     *
     * @param mapper the ObjectMapper used to create nodes.
     * @param request the creation payload.
     * @return a populated {@code ObjectNode} ready to be serialized.
     */
    private ObjectNode buildBugemonNode(final ObjectMapper mapper, final BugemonCreationRequest request) {

        final ObjectNode newBugemonToAdd = mapper.createObjectNode();
        newBugemonToAdd.put(ID_KEY, request.name().toLowerCase().replace(" ", "_"));
        newBugemonToAdd.put(NAME_KEY, request.name());
        newBugemonToAdd.put(TYPE_KEY, request.type().name().charAt(0) + request.type().name().substring(1).toLowerCase());
        final ObjectNode stats = mapper.createObjectNode();
        stats.put(HP_KEY, request.hp());
        stats.put(ATTACK_KEY, request.attack());
        stats.put(DEFENSE_KEY, request.defense());
        stats.put(INITIATIVE_KEY, request.initiative());
        newBugemonToAdd.set(STATS_KEY, stats);
        newBugemonToAdd.set(ATTACKS_KEY, buildAttackArray(mapper, request.attacks()));
        newBugemonToAdd.put(SPRITE_KEY, extractSpriteFileName(request.spritePath()));
        newBugemonToAdd.put(STARTER_KEY, request.starter());
        return newBugemonToAdd;
    }

    /**
     * Converts a list of {@link Attack} objects into a JSON array of normalized attack IDs.
     *
     * @param mapper  the ObjectMapper used to create the array.
     * @param attacks the list of attacks to convert.
     * @return an {@code ArrayNode} containing the processed attack identifiers.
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
     *
     * @param sprite the full path or URI string for the sprite.
     * @return the relative file name of the sprite.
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

        final JSONObject stats = obj.getJSONObject(STATS_KEY);
        final  BugemonStats bugemonStats = new BugemonStats(
            stats.getInt(HP_KEY),
            stats.getInt(ATTACK_KEY),
            stats.getInt(DEFENSE_KEY),
            stats.getInt(INITIATIVE_KEY)
        );

        final JSONArray attacksJson = obj.getJSONArray(ATTACKS_KEY);
        final List<String> attackIds = new ArrayList<>();
        for (int i = 0; i < attacksJson.length(); i++) {
            attackIds.add(attacksJson.getString(i));
        }

        final boolean starter = obj.has(STARTER_KEY) && obj.getBoolean(STARTER_KEY);

        return new BugemonMasterEntry(
            obj.getString(ID_KEY),
            obj.getString(NAME_KEY),
            Type.fromString(obj.getString(TYPE_KEY)),
            bugemonStats,
            attackIds,
            obj.getString(SPRITE_KEY),
            starter
        );
    }

}