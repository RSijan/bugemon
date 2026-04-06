package ulb.controllers.combat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemonlevel.BugemonLevel;
import ulb.models.team.Team;
import ulb.models.tower.BossRoom;
import ulb.views.combat.VictoryView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Singleton
public class VictoryController extends Controller<VictoryView> implements VictoryView.Listener {
    private final PlayerState playerState;


    @Inject
    public VictoryController(IMetaController metaController, PlayerState playerState) throws IOException {
        super(metaController, new VictoryView());
        this.playerState = playerState;
        this.view.setListener(this);

    }

    public void initVictoryScreen() {
        BugemonLevel level = new BugemonLevel();
        int floorNumber = this.metaController.getFloorNumber();
        List<Bugemon> playerTeamMembers = playerState.getPlayerTeam().getMembers();
        Team activeTeam = playerState.getPlayerTeam();

        int enemyTeamSize = playerTeamMembers.size();
        boolean isBossFight = this.metaController.getRoom() instanceof BossRoom;

        int xpWon = level.calculateXpForLevel(floorNumber, enemyTeamSize, isBossFight);
        int totalParticipated = activeTeam.getParticipatedNumber();
        List<String> bugemonLines = new ArrayList<>();

        for (Bugemon b : playerTeamMembers) {
            if (b.hasParticipated()) {
                String line = b.getName() + " : +" + xpWon / totalParticipated + " XP";
                b.earnXp(floorNumber, enemyTeamSize, isBossFight, totalParticipated);
                bugemonLines.add(line);
            }
        }

        this.view.displayStats(xpWon, bugemonLines);
    }

    public void continueGame() throws Exception {
        boolean hasABugemonLeveledUp = false;
        for (Bugemon bugemon : playerState.getPlayerTeam().getMembers()) {
            if (bugemon.hasLeveledUp()) {
                hasABugemonLeveledUp = true;
                this.metaController.handleBugemonLevelUpRewards();
                break;
            }
        }
        if (!hasABugemonLeveledUp) {
            this.metaController.onCombatFinished(true);
        }
    }
}