package ulb.controllers.team;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import javafx.scene.control.TextInputDialog;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.models.team.SavedTeam;
import ulb.services.TeamManagerService;
import ulb.views.team.EditTeamView;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller responsible for managing the team editing screen.
 * <p>
 * This controller connects the {@link EditTeamView} with the team management services.
 * It allows the user to list, modify, rename, delete, create new teams, or start a game
 * with a selected team. It heavily relies on the {@link TeamManagementController} to reuse
 * the logic for loading and modifying teams.
 * </p>
 */
@Singleton
public class EditTeamController extends Controller<EditTeamView> implements EditTeamView.Listener {

    private final TeamManagerService teamManagerService;
    private final TeamManagementController teamManagementController;
    private static final Logger LOGGER = Logger.getLogger(EditTeamController.class.getName());

    /**
     * Constructs the team editing controller by injecting the necessary dependencies.
     * Initializes the view, sets the listener, and updates the displayed list of teams.
     *
     * @param metaController           the main controller handling navigation between screens
     * @param teamManagerService       the persistence service managing saved teams
     * @param teamManagementController the controller handling team composition logic
     * @throws IOException if loading the view's FXML file fails
     */
    @Inject
    public EditTeamController(IMetaController metaController, TeamManagerService teamManagerService, TeamManagementController teamManagementController) throws IOException {
        super(metaController, new EditTeamView());
        this.teamManagerService = teamManagerService;
        this.teamManagementController = teamManagementController;
        this.view.setListener(this);
        this.refresh();
    }

    /**
     * Refreshes the list of teams displayed in the view.
     * Retrieves the names of all saved teams from the service and passes them to the view.
     */
    public void refresh() {
        List<String> savedTeamNames = teamManagerService.getTeams().stream()
                .map(SavedTeam::name)
                .toList();
        this.view.setTeams(savedTeamNames);
    }

    /**
     * Handles the action of modifying a selected team.
     * Loads the team into memory, forces a visual refresh of the composition screen,
     * and then asks the MetaController to switch to that screen in "Edit" mode.
     */
    @Override
    public void modifyTeam() {
        String selectedName = this.view.getSelectedTeam();
        if (selectedName != null) {
            LOGGER.info(() -> "Modification of : " + selectedName);
            teamManagementController.loadTeam(selectedName);
            teamManagementController.refreshUI();
            metaController.openTeamManagement();
        }
    }

    /**
     * Handles the action of renaming a selected team.
     * Displays a dialog box asking for the new name. If the name is valid,
     * it loads the team under the old name, saves it under the new one, deletes the old
     * entry from the local database, and refreshes the view.
     */
    @Override
    public void renameTeam() {
        String selectedName = this.view.getSelectedTeam();
        if (selectedName != null) {
            TextInputDialog dialog = new TextInputDialog(selectedName);
            dialog.setTitle("Rename Team");
            dialog.setHeaderText("Name change for : " + selectedName);
            dialog.setContentText("Please enter the new name :");

            Optional<String> result = dialog.showAndWait();

            result.ifPresent(newName -> {
                String cleanName = newName.trim();
                if (!cleanName.isEmpty() && !cleanName.equals(selectedName)) {

                    teamManagementController.loadTeam(selectedName);
                    teamManagementController.saveTeam(cleanName);
                    teamManagerService.getTeams().removeIf(t -> t.name().equals(selectedName));

                    LOGGER.info(() -> "Team renamed to : " + cleanName);
                    refresh();
                }
            });
        }
    }

    /**
     * Handles the action of starting a game with the selected team.
     * Loads the chosen team and then uses the TeamManagementController to validate
     * the team and start the game.
     */
    @Override
    public void playGame() {
        String selectedName = this.view.getSelectedTeam();

        if (selectedName != null) {
            LOGGER.info(() -> "Preparing team : " + selectedName);

            teamManagementController.loadTeam(selectedName);
            teamManagementController.confirmTeam();

        } else {
            LOGGER.log(Level.WARNING, "Error : Select a team before starting the game.");
        }
    }

    /**
     * Handles the action of deleting a selected team.
     * Removes the corresponding team from the list managed by the service (which automatically
     * triggers saving to disk) and refreshes the displayed list.
     */
    @Override
    public void deleteTeam() {
        String selectedName = this.view.getSelectedTeam();
        if (selectedName != null) {
            teamManagerService.getTeams().removeIf(t -> t.name().equals(selectedName));
            LOGGER.info(() -> "Team deleted : " + selectedName);
            refresh();
        }
    }

    /**
     * Handles the action of creating a new team.
     * Resets the team selector (clears the draft), forces a visual update,
     * and then switches to the team composition screen.
     */
    @Override
    public void createNewTeam() {
        LOGGER.info("Creation of a new team");
        teamManagementController.reset();
        teamManagementController.refreshUI();
        metaController.openTeamManagement();
    }

    /**
     * Handles the action of returning to the previous screen.
     * Asks the MetaController to display the title screen again.
     */
    @Override
    public void goBack() {
        LOGGER.info("Return to Title Screen");
        metaController.returnTitleScreen();
    }

    @Override
    public void beforeShow(){
        refresh();
    }
}