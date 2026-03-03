package ulb.models.team;

import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonType;


import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.json.JSONArray;
import org.json.JSONObject;

public class BugemonSelection {
    private static final String ressourcesPath = "../../../../ressources/ulb/assets/";
    private List<Bugemon> availableBugemons;
    private Team currentTeam;

    public BugemonSelection(List<Bugemon> bugedex) {
        currentTeam = new Team("");
        availableBugemons = extractBugedex(); // Contient tout les bugemons, temporaire en attendant le vrai bugedex
    }

    List<Bugemon> extractBugedex() {
        // Extracts all Bugemons in bugemons.json to add them in an array
        JSONArray jsonArray = new JSONArray(ressourcesPath + "json/bugemons.json"); // Ton contenu JSON en String
        List<Bugemon> bugedex = new ArrayList<>();

        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject obj = jsonArray.getJSONObject(i);
            JSONObject stats = obj.getJSONObject("stats");

            Bugemon b = new Bugemon(
                    obj.getString("nom"),
                    stats.getInt("pv"),
                    stats.getInt("attaque"),
                    stats.getInt("defense"),
                    stats.getInt("initiative"),
                    BugemonType.valueOf(obj.getString("type").toUpperCase())
            );
            bugedex.add(b);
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