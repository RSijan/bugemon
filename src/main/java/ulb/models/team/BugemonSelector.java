package ulb.models.team;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.models.bugemon.Bugemon;
import ulb.repositories.AttackRepository;
import ulb.repositories.BugemonRepository;
import ulb.repositories.PlayerBugedexRepository;
import ulb.services.bugedex.PlayerBugedexService;
import ulb.services.AttackService;
import ulb.services.bugedex.BugedexService;
import ulb.services.bugemon.BugemonService;
import ulb.utils.Log;

import java.util.Collections;
import java.util.List;
import java.util.Map;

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
    private static final Log LOG = new Log(BugemonSelector.class);
    private final BugedexService bugedexService;
    private Map<Bugemon, Boolean> availableBugemons;
    private Team currentTeam;

    public BugemonSelector() {
        this(new BugedexService(
            new BugemonService(new BugemonRepository(new AttackRepository())),
            new PlayerBugedexService(new PlayerBugedexRepository()),
            new AttackService(new AttackRepository())
        ));
    }

    @Inject
    public BugemonSelector(final BugedexService bugedexService) {
        this.bugedexService = bugedexService;
        this.currentTeam = new Team("");
        this.availableBugemons = bugedexService.getSelectableAtGameStart();
    }

    /**
     * Selects a Bugémon to add to the current team.
     * Checks if the Bugémon is available before adding it.
     *
     * @param b the Bugémon to select
     * @return true if the Bugémon was successfully added, false otherwise
     */
    public boolean selectBugemon(final Bugemon b) {
        Boolean bugemonIsAvailable = availableBugemons.getOrDefault(b, false);
        if (Boolean.FALSE.equals(bugemonIsAvailable)) {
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
        this.availableBugemons = bugedexService.getSelectableAtGameStart();
    }

    public boolean isSelected(final Bugemon b) {
        return currentTeam.teamContains(b);
    }

    /**
     * Retrieves the list of available Bugémons that can be selected.
     *
     * @return the map of available Bugémons
     */
    public Map<Bugemon, Boolean> getAvailableBugemons() {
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
     * Clears the selection and selects the bugemon listed in the {@link SavedTeam}
     * if they are available and unlocked.
     * @param savedTeam team whose bugemon will be selected
     */
    public void setFromSavedTeam(SavedTeam savedTeam) {
        // Clears current team
        List<Bugemon> bugemonsToRemove = new java.util.ArrayList<>(currentTeam.getMembers());
        bugemonsToRemove.forEach(this::unselectBugemon);

        // Iterates over bugemons IDs
        savedTeam.bugemonIds().forEach(savedId ->
                availableBugemons.entrySet().stream()
                        // Looking for the corresponding ID
                        .filter(entry -> entry.getKey().getId().equals(savedId))
                        // Checks if the bugemon is unlocked
                        .filter(Map.Entry::getValue)
                        // Gets the bugemon
                        .map(Map.Entry::getKey)
                        .findFirst()
                        .ifPresent(this::selectBugemon));
    }


}
