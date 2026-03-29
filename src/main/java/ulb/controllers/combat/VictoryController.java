package ulb.controllers.combat;

import ulb.PlayerState;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.controllers.Controller;
import ulb.controllers.MetaController;
import ulb.controllers.tower.TowerFloorController;
import ulb.models.bugemonlevel.BugemonLevel;
import ulb.models.tower.BossRoom;
import ulb.controllers.IMetaController;
import ulb.views.combat.VictoryView;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Singleton
public class VictoryController extends Controller<VictoryView> {
    private final TowerFloorController towerFloorController;
    private final PlayerState playerState;


    @Inject
    public VictoryController(IMetaController metaController, TowerFloorController towerFloorController, PlayerState playerState) throws IOException {
        super(metaController, new VictoryView());
        this.towerFloorController = towerFloorController;
        this.playerState = playerState;
        this.view.setVictoryController(this);

    }


    public void initVictoryScreen() {
        BugemonLevel level = new BugemonLevel();
        int floorNumber = this.towerFloorController.getFloorNumber();
        List<Bugemon> playerTeamMembers = playerState.getPlayerTeam().getMembers();
        Team activeTeam = playerState.getPlayerTeam();

        int enemyTeamSize = playerTeamMembers.size();
        boolean isBossFight = this.towerFloorController.getRoom() instanceof BossRoom;

        int xpWon = level.calculateXpForLevel(floorNumber, enemyTeamSize, isBossFight);
        int totalParticipated = activeTeam.getParticipatedNumber();
        List<String> bugemonLines = new ArrayList<>();

        for (Bugemon b : playerTeamMembers) {

            if(b.hasParticipated()) {
                String line = b.getName() + " : +" + xpWon/totalParticipated + " XP";
                bugemonLines.add(line);
            }
        }

        this.view.displayStats(xpWon, bugemonLines);
    }

    public void continueGame() throws Exception {
        this.metaController.onCombatFinished(true);
    }
}