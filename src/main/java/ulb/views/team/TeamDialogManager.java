package ulb.views.team;

import javafx.scene.control.*;
import java.util.List;

/**
 * Manager responsible for handling dialogs related to team management operations,
 * such as saving, loading, and displaying alerts.
 */
public class TeamDialogManager {

    private final TeamManagementView.Listener listener;
    private final Runnable onTeamLoadedCallback;

    /**
     * Constructs a TeamDialogManager.
     *
     * @param listener             the main listener to interact with the game data
     * @param onTeamLoadedCallback a callback executed when a team is successfully loaded to refresh the UI
     */
    public TeamDialogManager(TeamManagementView.Listener listener, Runnable onTeamLoadedCallback) {
        this.listener = listener;
        this.onTeamLoadedCallback = onTeamLoadedCallback;
    }

    /**
     * Displays a dialog allowing the user to save their current team.
     */
    public void showSaveDialog() {
        final TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Sauvegarder l'équipe");
        dialog.setHeaderText("Entrez un nom pour votre équipe :");
        dialog.setContentText("Nom :");
        styleDialog(dialog.getDialogPane());

        dialog.showAndWait().ifPresent(name -> {
            final String teamName = name.trim();

            if (listener.getCurrentTeam().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Équipe vide", "Vous ne pouvez pas sauvegarder une équipe vide.");
                return;
            }
            if (teamName.isEmpty()) {
                showAlert(Alert.AlertType.INFORMATION, "Nom Invalide", "Le nom de l'équipe ne peut pas être vide.");
                return;
            }
            final boolean success = listener.saveTeam(teamName);
            if (success) {
                showAlert(Alert.AlertType.INFORMATION, "Sauvegarde réussie", "L'équipe \"" + teamName + "\" a bien été sauvegardée.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Nom déjà utilisé", "Une équipe ayant pour nom \"" + teamName + "\" existe déjà. Choisissez un autre nom.");
            }
        });
    }

    /**
     * Displays a dialog allowing the user to load a previously saved team.
     */
    public void showLoadDialog() {
        final List<String> savedTeams = listener.getSavedTeams();

        if (savedTeams == null || savedTeams.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Aucune Données de Sauvegarde", "Vous n'avez pas encore sauvegardé d'équipe.");
            return;
        }

        final Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Charger une équipe");
        dialog.setHeaderText("Choisissez une équipe à charger :");
        styleDialog(dialog.getDialogPane());

        final ListView<String> listView = new ListView<>();
        listView.getItems().addAll(savedTeams);
        listView.setPrefSize(300, 200);
        listView.getSelectionModel().selectFirst();

        dialog.getDialogPane().setContent(listView);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK)
                return listView.getSelectionModel().getSelectedItem();
            return null;
        });

        dialog.showAndWait().ifPresent(selectedName -> {
            final boolean success = listener.loadTeam(selectedName);
            if (success) {
                onTeamLoadedCallback.run();
                showAlert(Alert.AlertType.INFORMATION, "Chargement réussi !", "L'équipe \"" + selectedName + "\" a bien été chargée.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Erreur de chargement", "Impossible de charger l'équipe \"" + selectedName + "\".");
            }
        });
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void styleDialog(final DialogPane pane) {
        pane.setStyle("-fx-font-size: 13px;");
    }
}