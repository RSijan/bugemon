package ulb.models.team;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.models.bugemon.Bugemon;
import ulb.repositories.AttackRepository;
import ulb.repositories.BugemonRepository;
import ulb.services.BugemonService;
import ulb.utils.Log;

import java.util.Collections;
import java.util.List;

/**
 * Model class responsible for managing the selection and composition of a player's team.
 * <p>
 * This class serves as a draft manager for the "Bugedex," allowing players to pick
 * from a list of available Bugémons to build their current {@link Team}. It enforces
 * selection rules, such as ensuring only existing Bugémons from the repository are
 * added, and provides a clean state management through its reset functionality to
 * ensure team health and composition are handled correctly between game sessions.
 * </p>
 */
@Singleton
public class BugemonSelector {
    private final static Log LOG = new Log(BugemonSelector.class);
    private final BugemonService bugemonService;
    private List<Bugemon> availableBugemons;
    private Team currentTeam;

    /**
     * Constructs a BugemonSelector with a default BugemonService.
     * This constructor is used for testing or when no dependency injection is available.
     */
    public BugemonSelector() {
        this(new BugemonService(new BugemonRepository(new AttackRepository())));
    }

    /**
     * Constructs a BugemonSelector by injecting the BugemonService.
     * Initializes the current team and loads the available Bugémons from the service.
     *
     * @param bugemonService the service for managing Bugémons
     */
    @Inject
    public BugemonSelector(final BugemonService bugemonService) {
        this.bugemonService = bugemonService;
        this.currentTeam = new Team("");
        // Contient tout les bugemons, temporaire en attendant le vrai bugedex
        this.availableBugemons = bugemonService.getBugedex();
    }

    /**
     * Selects a Bugémon to add to the current team.
     * Checks if the Bugémon is available before adding it.
     *
     * @param b the Bugémon to select
     * @return true if the Bugémon was successfully added, false otherwise
     */
    public boolean selectBugemon(final Bugemon b) {
        if (!availableBugemons.contains(b)) {
            LOG.warn("The selected bugemon is not available");
            return false;
        }
        return currentTeam.addBugemon(b);
    }

    /**
     * Unselects a Bugémon by removing it from the current team.
     *
     * @param b the Bugémon to unselect
     * @return true if the Bugémon was successfully removed, false otherwise
     */
    public boolean unselectBugemon(final Bugemon b) {
        return currentTeam.removeBugemon(b);
    }

    /**
     * Resets the selector by restoring the team's HP, creating a new empty team, and reloading available Bugémons.
     */
    public void reset() {
        this.currentTeam.restoreFullHP();
        this.currentTeam = new Team("");
        this.availableBugemons = bugemonService.getBugedex();
    }

    /**
     * Retrieves the list of available Bugémons that can be selected.
     *
     * @return the list of available Bugémons
     */
    public List<Bugemon> getAvailableBugemons() {
        return availableBugemons;
    }

    /**
     * Retrieves the current team being built.
     *
     * @return the current team
     */
    public Team getCurrentTeam() {
        return currentTeam;
    }

    /**
     * Retrieves an unmodifiable list of the current team members.
     *
     * @return the list of current team members
     */
    public List<Bugemon> getCurrentTeamMembers(){
        return Collections.unmodifiableList(this.currentTeam.getMembers());}

    /**
     * Checks if a Bugémon is currently selected in the team.
     *
     * @param b the Bugémon to check
     * @return true if the Bugémon is selected, false otherwise
     */
    public boolean isSelected(final Bugemon b) {
        return currentTeam.teamContains(b);
    }

    /**
     * Clears the selection and selects the bugemon listed in the {@link SavedTeam}
     * @param savedTeam team whose bugemon will be selected
     */
    public void setFromSavedTeam(SavedTeam savedTeam) {
        List<Bugemon> bugemonsToRemove = new java.util.ArrayList<>(currentTeam.getMembers());
        bugemonsToRemove.forEach(this::unselectBugemon);

        // La suite reste identique (ajout des nouveaux bugemons)
        savedTeam.bugemonIds()
                .stream()
                .map(x -> availableBugemons.stream().filter(i -> i.getId().equals(x)).findFirst().orElseThrow())
                .forEach(this::selectBugemon);
    }


}
