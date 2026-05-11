package ulb.repositories;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Singleton;
import ulb.config.Config;
import ulb.config.JsonKeys;
import ulb.models.effect.Effect;
import ulb.models.effect.EffectSource;
import ulb.models.Type;
import ulb.models.attack.*;
import ulb.utils.Log;

import java.io.IOException;
import java.net.URL;
import java.util.*;

/**
 * Repository class responsible for loading and parsing attack data from external resources.
 * <p>
 * This class serves as the data access layer for {@link Attack} entities, using the Jackson
 * library to deserialize JSON files into Java objects. It includes specialized parsing
 * logic to translate French localized strings from the configuration files (targets,
 * stats, and durations) into the application's internal enums and models.
 * </p>
 */
@Singleton
public class AttackRepository {
    private static final Log LOG = new Log(AttackRepository.class);
    private final ObjectMapper mapper = new ObjectMapper();
    private final EffectRepository effectRepository = new EffectRepository();

    private Map<String, Attack> attacksCache = null;

    /**
     * Reads all attacks from the provided JSON resource.
     *
     * @param filePath URL pointing to the attacks JSON file
     * @return all parsed attacks, or an empty list if parsing fails
     */
    public List<Attack> findAll(final URL filePath) {
        final List<Attack> attacks = new ArrayList<>();

        try {
            final JsonNode root = mapper.readTree(filePath.openStream());
            final JsonNode attacksNode = root.get(JsonKeys.ATTACKS);

            for (final JsonNode node : attacksNode) {
                attacks.add(parseAttack(node));
            }

        } catch (IOException e) {
            LOG.error("Error while reading attacks from " + filePath, e);
        }

        return attacks;
    }

    /**
     * Parses a single JSON node into an {@link Attack} object.
     *
     * @param node the JSON node containing attack data
     * @return a new {@code Attack} instance with properties mapped from the JSON fields
     */
    private Attack parseAttack(final JsonNode node) {
        final String id = node.get(JsonKeys.ID).asText();
        final String name = node.get(JsonKeys.NAME).asText();
        final Type type = Type.fromString(node.get(JsonKeys.TYPE).asText());
        final int power = node.get(JsonKeys.POWER).asInt();
        final String description = node.get(JsonKeys.DESCRIPTION).asText();

        final JsonNode effectNode = node.get(JsonKeys.EFFECTS);
        if (effectNode == null || !effectNode.isArray() || effectNode.isEmpty()) {
            return new Attack(id, name, type, power, null, description);
        }

        final Effect effect = effectRepository.parseEffect(effectNode.get(0), EffectSource.ATTACK);
        return new Attack(id, name, type, power, effect, description);
    }

    /**
     * Retrieves an attack by its ID
     */
    public Attack findById(String id) {
        if (attacksCache == null) {
            initializeCache();
        }
        return attacksCache.get(id);
    }

    /**
     * Initialize cache by reading the Attacks JSON file
     */
    private void initializeCache() {
        attacksCache = new HashMap<>();
        final URL attacksUrl = AttackRepository.class.getResource(Config.ATTACKS_JSON_PATH);


        if (attacksUrl != null) {
            List<Attack> attacks = findAll(attacksUrl);
            for (Attack attack : attacks) {
                attacksCache.put(attack.getId(), attack);
            }
        } else {
            LOG.error("Fichier JSON des attaques introuvable au chemin : " + Config.ATTACKS_JSON_PATH,
                    new IllegalStateException("Ressource introuvable"));        }
    }
}