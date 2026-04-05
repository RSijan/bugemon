package ulb.models.team;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.models.bugemon.Bugemon;
import ulb.repositories.AttackRepository;
import ulb.repositories.BugemonRepository;
import ulb.services.BugemonService;

import java.util.List;
import java.util.Random;
import ulb.utils.Log;


@Singleton
public class BugemonSelector {
    private List<Bugemon> availableBugemons;
    private Team currentTeam;
    private final BugemonService bugemonService;

    public BugemonSelector() {
        this(new BugemonService(new BugemonRepository(new AttackRepository())));
    }

    @Inject
    public BugemonSelector(BugemonService bugemonService) {
        this.bugemonService = bugemonService;
        this.currentTeam = new Team("");
        this.availableBugemons = bugemonService.getBugedex(); // Contient tout les bugemons, temporaire en attendant le vrai bugedex
    }

    public boolean selectBugemon(Bugemon b) {
        if (!availableBugemons.contains(b)) {
            Log.warn("The selected bugemon is not available");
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

    public void reset() {
        this.currentTeam.restoreFullHP();
        this.currentTeam = new Team("");
        this.availableBugemons = bugemonService.getBugedex();

    }

    public List<Bugemon> getAvailableBugemons() { return availableBugemons; }
    public Team          getCurrentTeam()       { return currentTeam; }
    public boolean       isSelected(Bugemon b)  { return currentTeam.teamContains(b); }
}