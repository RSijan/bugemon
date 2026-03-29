package ulb.models.parsers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.json.JSONArray;
import org.json.JSONObject;
import ulb.models.*;
import ulb.models.attack.*;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import ulb.utils.Log;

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
            Log.error("Error while reading attacks from " + filePath, e);
        }

        return attacks;
    }
    public static Map<String, Attack> extractAttacks() {
        Map<String, Attack> attacksMap = new HashMap<>();

        try {
            InputStream is = AttackParser.class.getClassLoader().getResourceAsStream("ulb/assets/json/attaques.json");
            if (is == null) { throw new Exception("attaques.json not found in resources"); }

            String content;
            try (Scanner scanner = new Scanner(is, StandardCharsets.UTF_8.name())) {
                content = scanner.useDelimiter("\\A").next();
            }

            JSONObject root = new JSONObject(content);
            JSONArray jsonArray = root.getJSONArray("attaques");

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                String id = obj.getString("id");
                String nom = obj.getString("nom");
                int puissance = obj.getInt("puissance");
                Type type = Type.valueOf(obj.getString("type").toUpperCase());

                AttackEffect attackEffect = null;
                JSONArray effetsArray = obj.getJSONArray("effets");

                if (effetsArray.length() > 0) {
                    JSONObject effetObj = effetsArray.getJSONObject(0);
                    String typeEffetStr = effetObj.getString("type");

                    EffectType effectType = EffectType.DAMAGE; // Valeur par défaut
                    Stat affectedStat = Stat.HEALTH;
                    TargetType targetType = TargetType.ENEMY;
                    int duration = 0; // 0 = permanent

                    if (typeEffetStr.equals("stat_modifier")) {
                        effectType = EffectType.STAT_MODIFIER;
                        targetType = effetObj.getString("cible").equals("lanceur") ? TargetType.SELF : TargetType.ENEMY;

                        String statStr = effetObj.getString("stat");
                        if (statStr.equals("defense")) affectedStat = Stat.DEFENSE;
                        else if (statStr.equals("initiative")) affectedStat = Stat.INITIATIVE;
                        else if (statStr.equals("attaque")) affectedStat = Stat.ATTACK;

                        String dureeStr = effetObj.optString("duree", "permanent");
                        duration = dureeStr.equals("permanent") ? 0 : 1;

                    } else if (typeEffetStr.equals("soin")) {
                        effectType = EffectType.HEAL;
                        targetType = effetObj.getString("cible").equals("lanceur") ? TargetType.SELF : TargetType.AREA;
                    }

                    attackEffect = new AttackEffect(targetType, effectType, affectedStat, duration);
                }

                Attack attack = new Attack(nom, puissance, type, attackEffect);
                attacksMap.put(id, attack);
            }
        } catch (Exception e) {
            Log.error("Error while reading attaques.json", e);
        }

        return attacksMap;
    }
}

