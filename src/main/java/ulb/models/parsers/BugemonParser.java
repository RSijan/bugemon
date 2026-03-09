package ulb.models.parsers;

import ulb.config.Config;
import ulb.models.bugemon.Bugemon;
import ulb.models.attack.Attack;
import ulb.models.Type;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class BugemonParser {
    public static List<Bugemon> extractBugedex() {
        Map<String, Attack> allAttacks = AttackParser.extractAttacks();
        List<Bugemon> bugedex = new ArrayList<>();

        try {
            InputStream is = BugemonParser.class.getClassLoader().getResourceAsStream("ulb/assets/json/bugemons.json");
            if (is == null) { throw new Exception("bugemons.json not found in resources"); }

            String content;
            try (Scanner scanner = new Scanner(is, StandardCharsets.UTF_8.name())) {
                content = scanner.useDelimiter("\\A").next();
            }

            JSONObject root = new JSONObject(content);
            JSONArray jsonArray = root.getJSONArray("bugemons");

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                JSONObject stats = obj.getJSONObject("stats");

                String spriteName = obj.getString("sprite");
                String fullPath = Config.BUGEMON_SPRITES_PATH + spriteName;

                Bugemon b = new Bugemon(
                        obj.getString("nom"),
                        stats.getInt("pv"),
                        stats.getInt("attaque"),
                        stats.getInt("defense"),
                        stats.getInt("initiative"),
                        Type.valueOf(obj.getString("type").toUpperCase()),
                        fullPath
                );

                JSONArray attaquesJson = obj.getJSONArray("attaques");
                for (int j = 0; j < attaquesJson.length(); j++) {
                    String attackId = attaquesJson.getString(j);
                    Attack attack = allAttacks.get(attackId);

                    if (attack != null) {
                        try {
                            b.learnAttack(attack);
                        } catch (Exception e) {
                            System.err.println("Impossible d'apprendre l'attaque : " + e.getMessage());
                        }
                    } else {
                        System.err.println("Attaque inconnue dans le JSON : " + attackId);
                    }
                }

                bugedex.add(b);

                // NÉCESSAIRE POUR DÉMO HISTOIRE 1 AU CLIENT
                if (Objects.equals(b.getName(), "Florachu")) {
                    Bugemon bDuplicate = new Bugemon(
                            obj.getString("nom"),
                            stats.getInt("pv"),
                            stats.getInt("attaque"),
                            stats.getInt("defense"),
                            stats.getInt("initiative"),
                            Type.valueOf(obj.getString("type").toUpperCase()),
                            fullPath
                    );

                    for (int j = 0; j < attaquesJson.length(); j++) {
                        String attackId = attaquesJson.getString(j);
                        Attack attack = allAttacks.get(attackId);

                        if (attack != null) {
                            try {
                                bDuplicate.learnAttack(attack);
                            } catch (Exception e) {
                                System.err.println("Impossible d'apprendre l'attaque : " + e.getMessage());
                            }
                        } else {
                            System.err.println("Attaque inconnue dans le JSON : " + attackId);
                        }
                    }

                    bugedex.add(bDuplicate);
                }
                // NÉCESSAIRE POUR DÉMO HISTOIRE 1 AU CLIENT
            }
        } catch (Exception e) {
            System.err.println("Error while reading bugemons.json : " + e.getMessage());
            e.printStackTrace();
        }

        return bugedex;
    }
}
