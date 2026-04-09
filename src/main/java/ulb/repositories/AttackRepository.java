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
        final Type type = Type.valueOf(node.get("type").asText().toUpperCase());
        final String description = node.get("description").asText();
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

        final EffectType effectType = parseEffectType(effectNode.get("type").asText());//todo enlever le dupliquer
        final TargetType targetType = parseTargetType(effectNode.get("cible").asText());
        final Stat stat = parseStat(effectNode);
        final int value = effectNode.has("valeur") ? effectNode.get("valeur").asInt() : 0;
        final int modifier = effectNode.has("modificateur") ? effectNode.get("modificateur").asInt() : 0;
        final EffectDuration effectDuration = parseEffectDuration(effectNode);

        return new AttackEffect(effectType, targetType, stat, value, modifier, effectDuration);
    }

    /**
     * Maps a target string from the JSON (in French) to a {@link TargetType} enum.
     *
     * @param targetStr the raw target string ("adversaire", "lanceur")
     * @return the corresponding {@code TargetType}, defaulting to {@code ENEMY} if unknown
     */
    private TargetType parseTargetType(final String targetStr) {
        return switch (targetStr) {
            case "adversaire" -> TargetType.ENEMY;
            case "lanceur" -> TargetType.SELF;
            case "equipe" -> TargetType.TEAM;
            default -> TargetType.ENEMY;
        };
    }

    /**
     * Maps an effect type string from the JSON to an {@link EffectType} enum.
     *
     * @param effectTypeStr the raw effect type string ("stat_modifier", "soin")
     * @return the corresponding {@code EffectType}, defaulting to {@code STAT_MODIFIER}
     */
    private EffectType parseEffectType(final String effectTypeStr) {
        return switch (effectTypeStr) {
            case "stat_modifier" -> EffectType.STAT_MODIFIER;
            case "soin" -> EffectType.HEAL;
            default -> EffectType.STAT_MODIFIER;
        };
    }

    /**
     * Parses the statistic affected by an attack from the JSON node.
     *
     * @param effectNode the JSON node containing effect details
     * @return the corresponding {@link Stat} enum, or {@code null} if the field is missing
     */
    private Stat parseStat(final JsonNode effectNode) {
        if (!effectNode.has("stat")) {
            return null;
        }

        return switch (effectNode.get("stat").asText()) {
            case "attaque" -> Stat.ATTACK;
            case "defense" -> Stat.DEFENSE;
            case "initiative" -> Stat.INITIATIVE;
            default -> Stat.ATTACK;
        };
    }

    /**
     * Parses the duration of an effect from the JSON node.
     * <p>
     * Handles "permanent" (returns 0) and strings formatted as "N_tours" (returns N).
     * </p>
     *
     * @param effectNode the JSON node containing the duration field
     * @return the duration in turns as an integer, or 1 as a fallback for invalid formats
     */
    private EffectDuration parseEffectDuration(final JsonNode effectNode) {
        if (!effectNode.has("duree")) {
            return null;
        }
        return switch (effectNode.get("duree").asText()) {
            case "permanent" -> EffectDuration.PERMANENT;
            case "1_tour" -> EffectDuration.ONE_TURN;
            default -> throw new IllegalArgumentException("Duree inconnue: " + effectNode.get("duree").asText()); //todo clean ici
        };

    }

}