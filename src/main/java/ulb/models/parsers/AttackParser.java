package ulb.models.parsers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ulb.models.*;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class AttackParser {
    private static final ObjectMapper mapper = new ObjectMapper();

    public static List<Attack> parseAttacks(URL filePath) {
        List<Attack> attacks = new ArrayList<>();

        try {
            JsonNode root = mapper.readTree(filePath.openStream());
            JsonNode attacksNode = root.get("attaques");

            for (JsonNode node : attacksNode) {
                String name = node.get("nom").asText();
                String typeString = node.get("type").asText();
                Type type = Type.valueOf(typeString.toUpperCase());
                int power = node.get("puissance").asInt();

                AttackEffect effect = new AttackEffect(); // Default effect

                if (node.has("effets") && node.get("effets").isArray() && !node.get("effets").isEmpty()) {
                    JsonNode effectNode = node.get("effets").get(0);

                    String targetStr = effectNode.get("cible").asText();
                    TargetType targetType = switch (targetStr) {
                        case "adversaire" -> TargetType.ENEMY;
                        case "lanceur" -> TargetType.SELF;
                        case "equipe" -> TargetType.TEAM;
                        default -> TargetType.ENEMY;
                    };

                    String effectTypeStr = effectNode.get("type").asText();
                    EffectType effectType = switch (effectTypeStr) {
                        case "stat_modifier" -> EffectType.STAT_MODIFIER;
                        case "soin" -> EffectType.HEAL;
                        default -> EffectType.STAT_MODIFIER;
                    };

                    Stat stat = null;
                    if (effectNode.has("stat")) {
                        String statStr = effectNode.get("stat").asText();
                        stat = switch (statStr) {
                            case "attaque" -> Stat.ATTACK;
                            case "defense" -> Stat.DEFENSE;
                            case "initiative" -> Stat.INITIATIVE;
                            default -> Stat.ATTACK;
                        };
                    }

                    int duration = 0;
                    if (effectNode.has("duree")) {
                        String dureeStr = effectNode.get("duree").asText();
                        if (!dureeStr.equals("permanent")) {
                            try {
                                duration = Integer.parseInt(dureeStr.split("_")[0]);
                            } catch (Exception e) {
                                duration = 1;
                            }
                        }
                    }

                    effect = new AttackEffect(targetType, effectType, stat, duration);
                }

                Attack attack = new Attack(name, power, type, effect);
                attacks.add(attack);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return attacks;
    }
}
