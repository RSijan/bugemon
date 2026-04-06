package ulb.controllers.team;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.BugemonSelector;
import ulb.models.team.Team;
import ulb.views.team.TeamManagementView;
import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;

@Singleton
public class TeamManagementController extends Controller<TeamManagementView> implements TeamManagementView.Listener {

    private final PlayerState playerState;
    private final BugemonSelector bugemonSelector;

    @Inject
    public TeamManagementController(IMetaController metaController, PlayerState playerState, BugemonSelector bugemonSelector) throws IOException {
        super(metaController, new TeamManagementView());
        this.playerState = playerState;
        this.bugemonSelector = bugemonSelector;
        this.view.setListener(this);
        this.view.reset();
    }

    public void confirmTeam() {
        Team playerTeam = this.bugemonSelector.getCurrentTeam();
        if (playerTeam != null && !playerTeam.isEmpty()) {
            playerState.setPlayerTeam(this.bugemonSelector.getCurrentTeam());
            metaController.startNewGame();
        }
    }

    public boolean addBugemon(Bugemon b) {
        return this.bugemonSelector.selectBugemon(b);
    }

    public boolean removeBugemon(Bugemon b) {
        return this.bugemonSelector.unselectBugemon(b);
    }

    public void reset() {
        this.bugemonSelector.reset();
        this.view.reset();
    }

    public List<Bugemon> getCurrentTeam() {
        return bugemonSelector.getCurrentTeamMembers();
    }

    public Stream<Bugemon> getCurrentTeamStream(){
        return getCurrentTeam().stream();

    }
    public List<Bugemon> getBugedex() {
        return bugemonSelector.getAvailableBugemons();
    }

    public boolean isSelected(Bugemon b) {
        return this.bugemonSelector.isSelected(b);
    }
}
