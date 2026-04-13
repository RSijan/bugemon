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

/**
 * JavaFX view used to manage teams from the edit-team screen.
 * It exposes actions such as create, rename, modify, delete, continue, and go back.
 */
public class EditTeamView extends View implements Initializable {
    private Listener listener;

    @FXML private ListView<String> teamListView;

    @FXML private Button btnNewTeam;
    @FXML private Button btnReturn;
    @FXML private Button btnRename;
    @FXML private Button btnModify;
    @FXML private Button btnDelete;
    @FXML private Button btnContinue;

    /**
     * Builds the view and loads its FXML layout.
     *
     * @throws IOException if the FXML resource cannot be loaded
     */
    public EditTeamView() throws IOException {
        super(Config.EDIT_TEAM_FXML_PATH);
    }

    @Override
    public String getTitle() {
        return "Edit Team";
    }

    /**
     * Wires UI button actions to the listener callbacks after FXML initialization.
     *
     * @param url location used to resolve relative paths for the root object, or {@code null}
     * @param resourceBundle resources used to localize the root object, or {@code null}
     */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        btnReturn.setOnAction(e -> { if (listener != null) listener.goBack(); });
        btnNewTeam.setOnAction(e -> { if (listener != null) listener.createNewTeam(); });
        btnRename.setOnAction(e -> { if (listener != null) listener.renameTeam(); });
        btnModify.setOnAction(e -> { if (listener != null) listener.modifyTeam(); });
        btnDelete.setOnAction(e -> { if (listener != null) listener.deleteTeam(); });
        btnContinue.setOnAction( e -> { if (listener != null) listener.playGame(); });
    }

    /**
     * Returns the currently selected team name from the list.
     *
     * @return selected team name, or {@code null} if nothing is selected
     */
    public String getSelectedTeam() {
        return teamListView.getSelectionModel().getSelectedItem();
    }

    /**
     * Replaces the displayed team names with the provided list.
     *
     * @param teamNames list of team names to display; ignored if {@code null}
     */
    public void setTeams(List<String> teamNames) {
        if (teamNames != null) {
            teamListView.getItems().setAll(teamNames);
        }
    }

    /**
     * Sets the listener used to handle user actions from this view.
     *
     * @param listener action listener implementation
     */
    public void setListener(Listener listener) {
        this.listener = listener;
    }

    /**
     * Callback contract for actions triggered from the edit-team view.
     */
    public interface Listener {
        /** Opens the selected team in modify mode. */
        void modifyTeam();

        /** Starts the rename flow for the selected team. */
        void renameTeam();

        /** Deletes the selected team. */
        void deleteTeam();

        /** Continues to the game flow. */
        void playGame();

        /** Opens the create-team flow. */
        void createNewTeam();

        /** Navigates back to the previous screen. */
        void goBack();
    }
}