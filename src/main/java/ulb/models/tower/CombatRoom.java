package ulb.models.tower;

import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;
import ulb.models.parsers.BugemonParser;

import java.util.List;
import java.util.Collections;

public class CombatRoom extends Room {
    private int bugemonNumber = 0;
    private Team ennemyTeam;

    @Override
    public void doRoomActivity() throws Exception {
        this.ennemyTeam = this.generateEnemyTeam();
    }

    public Team generateEnemyTeam() {
        List<Bugemon> allBugemons = BugemonParser.extractBugedex();
        Collections.shuffle(allBugemons);
        Team enemyTeam = new Team("Enemy Team");

        for (int i = 0; i < Math.min(6,bugemonNumber); i++) {
            Bugemon enemyBugemon = allBugemons.get(i);
            enemyTeam.addBugemon(enemyBugemon);
        }
        return enemyTeam;
    }

    public void setBugemonNumber(int size){
        this.bugemonNumber = size;
    }

    public Team getEnnemyTeam() {
        return ennemyTeam;
    }
}
