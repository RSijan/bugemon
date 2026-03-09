package ulb.models.tower;

import ulb.models.bugemon.Bugemon;
import ulb.models.parsers.BugemonParser;
import ulb.models.team.Team;

import java.util.Collections;
import java.util.List;

public class BossRoom extends CombatRoom{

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
