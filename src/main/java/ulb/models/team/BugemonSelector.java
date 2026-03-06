package ulb.models.team;

import ulb.config.Config;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonType;


import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class BugemonSelector {
    private List<Bugemon> availableBugemons;
    private Team currentTeam;

    public BugemonSelector() {
        currentTeam = new Team("");
        availableBugemons = extractBugedex(); // Contient tout les bugemons, temporaire en attendant le vrai bugedex
    }

    private List<Bugemon> extractBugedex() {
        List<Bugemon> bugedex = new ArrayList<>();

        try {
            InputStream is = getClass().getClassLoader().getResourceAsStream("ulb/assets/json/bugemons.json");

            if (is == null) { throw new Exception("File not found in resources"); }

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

                // TEST
                String nom = obj.getString("nom");
                int pv = stats.getInt("pv");
                int attaque = stats.getInt("attaque");
                int defense = stats.getInt("defense");
                int initiative = stats.getInt("initiative");
                BugemonType type = BugemonType.valueOf(obj.getString("type").toUpperCase());
                Bugemon b1 = new Bugemon(nom, pv, attaque, defense, initiative, type, fullPath);
                //Bugemon b2 = new Bugemon(nom, pv, attaque, defense, initiative, type, fullPath);
                bugedex.add(b1);
                //bugedex.add(b2);
                // TEST

                /*Bugemon b = new Bugemon(
                        obj.getString("nom"),
                        stats.getInt("pv"),
                        stats.getInt("attaque"),
                        stats.getInt("defense"),
                        stats.getInt("initiative"),
                        BugemonType.valueOf(obj.getString("type").toUpperCase()),
                        fullPath
                );
                bugedex.add(b);*/
            }
        } catch (Exception e) {
            System.err.println("Error while reading file : " + e.getMessage());
            e.printStackTrace();
        }

        return bugedex;
    }

    public boolean selectBugemon(Bugemon b) {
        if (!availableBugemons.contains(b)) {
            System.out.println("The selected bugemon is not available");
            return false;
        }

        return currentTeam.addBugemon(b);
    }

    public boolean unselectBugemon(Bugemon b) {
        return currentTeam.removeBugemon(b);
    }

    void selectRandomBugemon() {
        int availableBugemonsSize = availableBugemons.size();

        Random random = new Random();
        int randomBugemonIndex = random.nextInt(availableBugemonsSize);
        Bugemon randomBugemon = availableBugemons.get(randomBugemonIndex);

        selectBugemon(randomBugemon);
    }

    public List<Bugemon> getAvailableBugemons() { return availableBugemons; }
    public Team          getCurrentTeam()       { return currentTeam; }
    public boolean       isSelected(Bugemon b)  { return currentTeam.teamContains(b); }
}