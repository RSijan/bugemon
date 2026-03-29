package ulb.models.tower;

import ulb.models.bugemon.Bugemon;
import ulb.models.parsers.BugemonParser;
import ulb.models.team.Team;

import java.util.Collections;
import java.util.List;

/**
 * Represents a boss room in the tower.
 *
 * <p>A boss room is a special type of {@link CombatRoom} that generates
 * an enemy team for a boss encounter.
 *
 * <p>The difficulty of the encounter depends on the number of bugemons
 * set before entering the room.
 */
public class BossRoom extends CombatRoom{

    private int bugemonNumber = 0;
    private Team ennemyTeam;

    /**
     * Executes the room activity by generating the enemy team.
     *
     * @throws Exception if the team generation fails
     */
    @Override
    public void doRoomActivity() throws Exception {
        this.ennemyTeam = this.generateEnemyTeam();
    }

    /**
     * Generates the enemy team for the boss encounter.
     *
     * <p>This method:
     * <ul>
     *     <li>Retrieves all available bugemons</li>
     *     <li>Shuffles them randomly</li>
     *     <li>Selects a subset based on the configured number</li>
     * </ul>
     *
     * @return the generated enemy team
     */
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

    /**
     * Sets the number of bugemons to include in the enemy team.
     *
     * @param size number of bugemons
     */
    @Override
    public void setBugemonNumber(int size){
        this.bugemonNumber = size;
    }

    /**
     * Returns the enemy team generated for this room.
     *
     * @return enemy team
     */
    @Override
    public Team getEnemyTeam() {
        return ennemyTeam;
    }
}

