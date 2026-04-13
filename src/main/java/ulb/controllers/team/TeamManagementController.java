package ulb.controllers.team;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.exceptions.TeamNotFoundException;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.BugemonSelector;
import ulb.models.team.SavedTeam;
import ulb.models.team.Team;
import ulb.services.TeamManagerService;
import ulb.views.team.TeamManagementView;

import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;

/**
 * Controller responsible for managing the team selection process before starting a game.
 * <p>
 * It acts as the intermediary between the {@link TeamManagementView} and the
 * {@link BugemonSelector} model. This controller handles the logic for adding or
 * removing Bugémons from a temporary selection and eventually committing that
 * selection to the {@link PlayerState} when the team is confirmed.
 * </p>
 */
@Singleton
public class TeamManagementController extends Controller<TeamManagementView> implements TeamManagementView.Listener {

    private final PlayerState playerState;
    private final BugemonSelector bugemonSelector;
    private final TeamManagerService teamManagerService;

    /**
     * Constructs a team management controller by injecting the necessary dependencies.
     * Initializes the view, player state, and bugemon selector for team composition.
     *
     * @param metaController the meta controller for managing scene transitions and game flow
     * @param playerState the player's state, including team information
     * @param bugemonSelector the selector for managing team composition
     * @param teamManagerService the team manager service
     * @throws IOException if an error occurs during view initialization
     */
    @Inject
    public TeamManagementController(IMetaController metaController, PlayerState playerState, BugemonSelector bugemonSelector, TeamManagerService teamManagerService) throws IOException {
        super(metaController, new TeamManagementView());
        this.playerState = playerState;
        this.bugemonSelector = bugemonSelector;
        this.teamManagerService = teamManagerService;
        this.view.setListener(this);
        this.view.reset();
    }

    /**
     * Confirms and saves the current team composition.
     * If the team is valid and not empty, saves it to player state and starts a new game.
     */
    public void confirmTeam() {
        Team playerTeam = this.bugemonSelector.getCurrentTeam();
        if (playerTeam != null && !playerTeam.isEmpty()) {
            playerState.setPlayerTeam(this.bugemonSelector.getCurrentTeam());
            metaController.startNewGame();
        }
    }


    /**
     * Saves a team.
     */
    public boolean saveTeam(String name) {
        teamManagerService.getTeams().removeIf(t -> t.name().equals(name));
        SavedTeam team = this.bugemonSelector.getCurrentTeam().toSavedTeam(name);
        return teamManagerService.getTeams().add(team);
    }

    public boolean loadTeam(String selectedName) {
        SavedTeam team = teamManagerService.getTeams()
                .stream()
                .filter(x -> x.name().equals(selectedName))
                .findFirst()
                .orElseThrow(() -> new TeamNotFoundException(selectedName));

        bugemonSelector.setFromSavedTeam(team);
        return true;
    }

    /**
     * Adds a Bugémon to the current team composition.
     *
     * @param b the Bugémon to add
     * @return true if the Bugémon was successfully added, false otherwise
     */
    public boolean addBugemon(Bugemon b) {
        return this.bugemonSelector.selectBugemon(b);
    }

    /**
     * Removes a Bugémon from the current team composition.
     *
     * @param b the Bugémon to remove
     * @return true if the Bugémon was successfully removed, false otherwise
     */
    public boolean removeBugemon(Bugemon b) {
        return this.bugemonSelector.unselectBugemon(b);
    }

    /**
     * Resets the team composition and view to their initial state.
     */
    public void reset() {
        this.bugemonSelector.reset();
        this.view.reset();
    }

    /**
     * Retrieves the list of Bugémons currently in the team.
     *
     * @return the list of current team members
     */
    public List<Bugemon> getCurrentTeam() {
        return bugemonSelector.getCurrentTeamMembers();
    }

    /**
     * Retrieves the list of the names of available saved teams
     * @return The list of the names of available saved teams
     */
    public List<String> getSavedTeams() {
        return teamManagerService.getTeams().stream().map(SavedTeam::name).toList();
    }

    /**
     * Retrieves a stream of Bugémons currently in the team.
     *
     * @return a stream of current team members
     */
    public Stream<Bugemon> getCurrentTeamStream(){
        return getCurrentTeam().stream();
    }

    /**
     * Retrieves the list of all available Bugémons that can be added to the team.
     *
     * @return the list of available Bugémons (bugedex)
     */
    public List<Bugemon> getBugedex() {
        return bugemonSelector.getAvailableBugemons();
    }

    public void prepareForEdit() {
        this.view.setManagementButtonsVisible(false);
    }

    public void prepareForNewGame() {
        this.view.setManagementButtonsVisible(true);
    }

    public void continueButtonVisibility(){
        this.view.setManagementContinueButtonVisible(true);
    }

    /**
     * Force la vue à se redessiner avec les données actuelles du modèle.
     */
    public void refreshUI() {
        this.view.reset();
    }
    /**
     * Checks if a Bugémon is currently selected in the team.
     *
     * @param b the Bugémon to check
     * @return true if the Bugémon is selected, false otherwise
     */
    public boolean isSelected(Bugemon b) {
        return this.bugemonSelector.isSelected(b);
    }
}
