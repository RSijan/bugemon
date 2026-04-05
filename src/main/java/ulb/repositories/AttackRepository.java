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

    public List<Attack> findAll(URL filePath) {
        List<Attack> attacks = new ArrayList<>();

        try {
            JsonNode root = mapper.readTree(filePath.openStream());
            JsonNode attacksNode = root.get("attaques");

            for (JsonNode node : attacksNode) {
                String id = node.get("id").asText();
                String name = node.get("nom").asText();
                String typeString = node.get("type").asText();
                Type type = Type.valueOf(typeString.toUpperCase());
                int power = node.get("puissance").asInt();

                AttackEffect effect = new AttackEffect();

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
                            } catch (Exception ignored) {
                                duration = 1;
                            }
                        }
                    }

                    effect = new AttackEffect(targetType, effectType, stat, duration);
                }

                Attack attack = new Attack(id, name, power, type, effect);
                attacks.add(attack);
            }

        } catch (IOException e) {
            Log.error("Error while reading attacks from " + filePath, e);
        }

        return attacks;
    }
}
