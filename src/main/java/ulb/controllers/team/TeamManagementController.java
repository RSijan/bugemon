package ulb.controllers.team;

import ulb.controllers.Controller;
import ulb.controllers.MetaController;
import ulb.PlayerState;
import ulb.models.team.BugemonSelector;
import ulb.models.team.Team;
import ulb.views.team.TeamManagementView;
import java.io.IOException;

public class TeamManagementController extends Controller<TeamManagementView> {

    private final PlayerState playerState;

    public TeamManagementController(MetaController metaController, PlayerState playerState) throws IOException {

        super(metaController, new TeamManagementView());
        this.playerState = playerState;
        this.view.setController(this);

    }

    /**
     Fonction pour bouton continuer
     */
    public void confirmTeam() {
        Team playerTeam = this.view.bugemonSelector.currentTeam;
        if (playerTeam != null && !playerTeam.isEmpty()) {
            playerState.setPlayerTeam(this.view.bugemonSelector.currentTeam);
            this.metaController.startNewGame();
        }
    }

    public void resetView(){
        this.view.reset();
    }
}