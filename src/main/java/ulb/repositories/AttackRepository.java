package ulb.repositories;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Singleton;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.attack.AttackEffect;
import ulb.models.attack.EffectType;
import ulb.models.attack.Stat;
import ulb.models.attack.TargetType;
import ulb.utils.Log;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

@Singleton
public class AttackRepository {
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Reads all attacks from the provided JSON resource.
     *
     * @param filePath URL pointing to the attacks JSON file
     * @return all parsed attacks, or an empty list if parsing fails
     */
    public List<Attack> findAll(URL filePath) {
        List<Attack> attacks = new ArrayList<>();

        try {
            JsonNode root = mapper.readTree(filePath.openStream());
            JsonNode attacksNode = root.get("attaques");

            for (JsonNode node : attacksNode) {
                attacks.add(parseAttack(node));
            }

        } catch (IOException e) {
            Log.error("Error while reading attacks from " + filePath, e);
        }

        return attacks;
    }

    private Attack parseAttack(JsonNode node) {
        String id = node.get("id").asText();
        String name = node.get("nom").asText();
        Type type = Type.valueOf(node.get("type").asText().toUpperCase());
        int power = node.get("puissance").asInt();
        AttackEffect effect = parseEffect(node);
        return new Attack(id, name, power, type, effect);
    }

    private AttackEffect parseEffect(JsonNode node) {
        if (!node.has("effets") || !node.get("effets").isArray() || node.get("effets").isEmpty()) {
            return new AttackEffect();
        }

        JsonNode effectNode = node.get("effets").get(0);
        TargetType targetType = parseTargetType(effectNode.get("cible").asText());
        EffectType effectType = parseEffectType(effectNode.get("type").asText());
        Stat stat = parseStat(effectNode);
        int duration = parseDuration(effectNode);

        return new AttackEffect(targetType, effectType, stat, duration);
    }

    private TargetType parseTargetType(String targetStr) {
        return switch (targetStr) {
            case "adversaire" -> TargetType.ENEMY;
            case "lanceur" -> TargetType.SELF;
            case "equipe" -> TargetType.TEAM;
            default -> TargetType.ENEMY;
        };
    }

    private EffectType parseEffectType(String effectTypeStr) {
        return switch (effectTypeStr) {
            case "stat_modifier" -> EffectType.STAT_MODIFIER;
            case "soin" -> EffectType.HEAL;
            default -> EffectType.STAT_MODIFIER;
        };
    }

    private Stat parseStat(JsonNode effectNode) {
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

    private int parseDuration(JsonNode effectNode) {
        if (!effectNode.has("duree")) {
            return 0;
        }

        String durationText = effectNode.get("duree").asText();
        if ("permanent".equals(durationText)) {
            return 0;
        }

        try {
            return Integer.parseInt(durationText.split("_")[0]);
        } catch (Exception ignored) {
            return 1;
        }
    }
}
