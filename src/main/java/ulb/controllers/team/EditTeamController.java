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

@Singleton
public class EditTeamController extends Controller<EditTeamView> implements EditTeamView.Listener {

    private final TeamManagerService teamManagerService;
    private final TeamManagementController teamManagementController;

    @Inject
    public EditTeamController(IMetaController metaController, TeamManagerService teamManagerService, TeamManagementController teamManagementController) throws IOException {
        super(metaController, new EditTeamView());
        this.teamManagerService = teamManagerService;
        this.teamManagementController = teamManagementController; // Utilisé pour charger/sauvegarder
        this.view.setListener(this);
        this.refresh();
    }

    public void refresh() {
        List<String> savedTeamNames = teamManagerService.getTeams().stream()
                .map(SavedTeam::name)
                .toList();
        this.view.setTeams(savedTeamNames);
    }

    @Override
    public void modifyTeam() {
        String selectedName = this.view.getSelectedTeam();
        if (selectedName != null) {
            System.out.println("Modification de : " + selectedName);
            teamManagementController.loadTeam(selectedName);
            teamManagementController.refreshUI();
            metaController.openTeamManagement();
        }
    }

    @Override
    public void renameTeam() {
        String selectedName = this.view.getSelectedTeam();
        if (selectedName != null) {
            TextInputDialog dialog = new TextInputDialog(selectedName);
            dialog.setTitle("Renommer l'équipe");
            dialog.setHeaderText("Changement de nom pour : " + selectedName);
            dialog.setContentText("Veuillez entrer le nouveau nom :");

            Optional<String> result = dialog.showAndWait();

            result.ifPresent(newName -> {
                String cleanName = newName.trim();
                if (!cleanName.isEmpty() && !cleanName.equals(selectedName)) {

                    teamManagementController.loadTeam(selectedName);
                    teamManagementController.saveTeam(cleanName);
                    teamManagerService.getTeams().removeIf(t -> t.name().equals(selectedName));

                    System.out.println("Équipe renommée en : " + cleanName);
                    refresh();
                }
            });
        }
    }

    @Override
    public void playGame() {
        String selectedName = this.view.getSelectedTeam();

        if (selectedName != null) {
            System.out.println("Préparation de l'équipe : " + selectedName);

            teamManagementController.loadTeam(selectedName);
            teamManagementController.confirmTeam();

        } else {
            System.out.println("Erreur : Sélectionnez une équipe avant de lancer la partie.");
        }
    }
    @Override
    public void deleteTeam() {
        String selectedName = this.view.getSelectedTeam();
        if (selectedName != null) {
            teamManagerService.getTeams().removeIf(t -> t.name().equals(selectedName));
            System.out.println("Équipe supprimée : " + selectedName);
            refresh();
        }
    }

    @Override
    public void createNewTeam() {
        System.out.println("Création d'une nouvelle équipe");
        teamManagementController.reset();
        teamManagementController.refreshUI();
        metaController.openTeamManagement();
    }

    @Override
    public void goBack() {
        System.out.println("Retour au Title Screen");
        metaController.returnTitleScreen();
    }
}