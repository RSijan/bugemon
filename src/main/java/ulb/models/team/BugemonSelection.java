package ulb.models.team;

import ulb.models.bugemon.Bugemon;

import java.util.List;
import java.util.Random;

public class BugemonSelection {
    private List<Bugemon> availableBugemons;
    private Team currentTeam;

    public BugemonSelection(List<Bugemon> bugedex) {
        currentTeam = new Team("");
        availableBugemons = bugedex;
    }

    void selectBugemon(Bugemon b) {
        if (!availableBugemons.contains(b)) {
            System.out.println("The selected bugemon is not available");
            return;
        }

        // If the bugemon is available and has been successfully added
        if (currentTeam.addBugemon(b)) {} // Color the corresponding cell
    }

    void unselectBugemon(Bugemon b) {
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