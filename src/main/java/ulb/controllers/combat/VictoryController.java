package ulb.controllers.combat;

import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.MetaController;
import ulb.controllers.tower.FloorController;
import ulb.models.bugemonlevel.BugemonLevel;
import ulb.models.tower.BossRoom;
import ulb.views.combat.VictoryView;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class VictoryController extends Controller<VictoryView> {

    private final FloorController floorController;
    private final PlayerState playerState;

    public VictoryController(MetaController metaController, FloorController floorController, PlayerState playerState) throws IOException {
        super(metaController, new VictoryView());
        this.floorController = floorController;
        this.playerState = playerState;
        this.view.setVictoryController(this);

    }


    public void initVictoryScreen() {
        BugemonLevel level = new BugemonLevel();
        int floorNumber = this.floorController.getFloorNumber();
        List<Bugemon> playerTeamMembers = playerState.getPlayerTeam().getMembers();
        Team activeTeam = playerState.getPlayerTeam();

        int enemyTeamSize = playerTeamMembers.size();
        boolean isBossFight = this.floorController.getRoom() instanceof BossRoom;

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
        this.metaController.onCombatFinished();
    }
}