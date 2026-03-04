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

public class BugemonSelection {
    private List<Bugemon> availableBugemons;
    private Team currentTeam;

    public BugemonSelection(List<Bugemon> bugedex) {
        currentTeam = new Team("");
        availableBugemons = extractBugedex(); // Contient tout les bugemons, temporaire en attendant le vrai bugedex
    }

    public List<Bugemon> extractBugedex() {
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

                Bugemon b = new Bugemon(
                        obj.getString("nom"),
                        stats.getInt("pv"),
                        stats.getInt("attaque"),
                        stats.getInt("defense"),
                        stats.getInt("initiative"),
                        BugemonType.valueOf(obj.getString("type").toUpperCase()),
                        fullPath
                );
                bugedex.add(b);
            }
        } catch (Exception e) {
            System.err.println("Error while reading file : " + e.getMessage());
            e.printStackTrace();
        }

        return bugedex;
    }

    void selectBugemon(Bugemon b) {
        if (!availableBugemons.contains(b)) {
            System.out.println("The selected bugemon is not available");
            return;
        }

        if (currentTeam.addBugemon(b)) { // If the bugemon is available and has been successfully added

            // Color the corresponding cell

        }

        else { System.out.println("The selected bugemon was not added to the team"); }

    }

    void unselectBugemon(Bugemon b) {
        if (!availableBugemons.contains(b)) {
            System.out.println("The selected bugemon is not available");
            return;
        }

        if (currentTeam.removeBugemon(b)) { // If the bugemon has been successfully removed

            // Uncolor the corresponding cell

        }

        else { System.out.println("The selected bugemon is not in the team"); }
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
}