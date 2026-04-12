package ulb.views.team;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import ulb.config.Config;
import ulb.views.View;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class EditTeamView extends View implements Initializable {
    private Listener listener;

    // On utilise une liste de chaînes de caractères (le nom des équipes sauvegardées)
    @FXML private ListView<String> teamListView;

    @FXML private Button btnNewTeam;
    @FXML private Button btnReturn;
    @FXML private Button btnRename;
    @FXML private Button btnModify;
    @FXML private Button btnDelete;

    public EditTeamView() throws IOException {
        super(Config.EDIT_TEAM_FXML_PATH);
    }

    @Override
    public String getTitle() {
        return "Edit Team";
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        btnReturn.setOnAction(e -> { if (listener != null) listener.goBack(); });
        btnNewTeam.setOnAction(e -> { if (listener != null) listener.createNewTeam(); }); // Corrigé !
        btnRename.setOnAction(e -> { if (listener != null) listener.renameTeam(); });
        btnModify.setOnAction(e -> { if (listener != null) listener.modifyTeam(); });
        btnDelete.setOnAction(e -> { if (listener != null) listener.deleteTeam(); });
    }

    // Renvoie maintenant le nom de l'équipe sous forme de String
    public String getSelectedTeam() {
        return teamListView.getSelectionModel().getSelectedItem();
    }

    // Accepte une liste de noms
    public void setTeams(List<String> teamNames) {
        if (teamNames != null) {
            teamListView.getItems().setAll(teamNames);
        }
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public interface Listener {
        void modifyTeam();
        void renameTeam();
        void deleteTeam();
        void createNewTeam();
        void goBack();
    }
}