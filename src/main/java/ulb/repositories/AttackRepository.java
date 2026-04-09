package ulb.repositories;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Singleton;
import ulb.models.EffectDuration;
import ulb.models.Type;
import ulb.models.attack.*;
import ulb.utils.Log;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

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
            final JsonNode attacksNode = root.get("attaques");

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
        final String id = node.get("id").asText();
        final String name = node.get("nom").asText();
        final String description = node.get("description").asText();
        final Type type = Type.fromString(node.get("type").asText());
        final int power = node.get("puissance").asInt();

        final JsonNode effectNode = node.get("effets");
        if (effectNode == null || !effectNode.isArray() || effectNode.isEmpty()) {
            return new Attack(id, name, type, description, power, null);
        }

        final AttackEffect effect = parseAttackEffect(effectNode.get(0));
        return new Attack(id, name, type, description, power, effect);
    }

    /**
     * Extracts and parses the primary effect from an attack node.
     * <p>
     * If no effects are present or the array is empty, returns a default {@link AttackEffect}.
     * </p>
     *
     * @param effectNode the JSON node representing the attack
     * @return an {@code AttackEffect} object containing target, type, stat, and duration data
     */
    private AttackEffect parseAttackEffect(final JsonNode effectNode) {

        final EffectType effectType = EffectType.fromString(effectNode.get("type").asText());
        final TargetType targetType = TargetType.fromString(effectNode.get("cible").asText());
        final int value = effectNode.has("valeur") ? effectNode.get("valeur").asInt() : 0;
        final int modifier = effectNode.has("modificateur") ? effectNode.get("modificateur").asInt() : 0;
        final EffectDuration effectDuration = effectNode.has("duree") ? EffectDuration.fromString(effectNode.get("duree").asText()) : null;
        final Stat stat = effectNode.has("stat") ? Stat.fromString(effectNode.get("stat").asText()) : null;

        return new AttackEffect(effectType, targetType, stat, value, modifier, effectDuration);
    }

}