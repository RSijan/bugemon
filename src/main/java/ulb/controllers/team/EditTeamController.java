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
        // On récupère uniquement les noms de toutes les équipes sauvegardées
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
            // On demande au contrôleur de gestion d'équipe de charger cette équipe
            teamManagementController.loadTeam(selectedName);
            // Puis on bascule sur l'écran
            metaController.selectTeam();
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
                    // ASTUCE : Pour renommer sans toucher aux données complexes de SavedTeam :
                    // 1. On charge l'équipe dans le brouillon
                    teamManagementController.loadTeam(selectedName);
                    // 2. On la sauvegarde avec le nouveau nom
                    teamManagementController.saveTeam(cleanName);
                    // 3. On supprime l'ancienne
                    teamManagerService.getTeams().removeIf(t -> t.name().equals(selectedName));

                    System.out.println("Équipe renommée en : " + cleanName);
                    refresh();
                }
            });
        }
    }

    @Override
    public void deleteTeam() {
        String selectedName = this.view.getSelectedTeam();
        if (selectedName != null) {
            // On supprime l'équipe de la base de données locale si son nom correspond
            teamManagerService.getTeams().removeIf(t -> t.name().equals(selectedName));
            System.out.println("Équipe supprimée : " + selectedName);
            refresh();
        }
    }

    @Override
    public void createNewTeam() {
        System.out.println("Création d'une nouvelle équipe");
        // On s'assure que l'écran de création est vide
        teamManagementController.reset();
        metaController.selectTeam();
    }

    @Override
    public void goBack() {
        System.out.println("Retour au Title Screen");
        metaController.returnTitleScreen(); // Assure-toi d'aller vers le bon écran
    }
}