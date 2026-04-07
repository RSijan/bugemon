package ulb.models.tower;

import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;
import ulb.repositories.AttackRepository;
import ulb.repositories.BugemonRepository;
import ulb.services.BugemonService;
import java.util.Collections;
import java.util.List;

/**
 * Represents a combat room in the tower.
 *
 * <p>A combat room generates an enemy team that the player must defeat.
 * The composition of the team depends on the number of bugemons specified
 * before entering the room.
 *
 * <p>This class defines the default behavior for combat encounters.
 * Specialized rooms (e.g., boss rooms) may extend and customize this behavior.
 */
public class CombatRoom extends Room {

    private final BugemonService bugemonService = new BugemonService(new BugemonRepository(new AttackRepository()));
    private int bugemonNumber = 0;
    private Team ennemyTeam;

    /**
     * Generates a random enemy team for the combat.
     *
     * <p>This method:
     * <ul>
     *     <li>Retrieves all available bugemons</li>
     *     <li>Shuffles them randomly</li>
     *     <li>Selects a subset based on the configured number</li>
     *     <li>Limits the team size to a maximum of 6 bugemons</li>
     * </ul>
     *
     * @return the generated enemy team
     */
    public Team generateEnemyTeam() {
        final List<Bugemon> allBugemons = bugemonService.getBugedex();
        Collections.shuffle(allBugemons);
        Team enemyTeam = new Team("Enemy Team");
        for (int i = 0; i < Math.min(6, bugemonNumber); i++) {
            Bugemon enemyBugemon = allBugemons.get(i);
            enemyTeam.addBugemon(enemyBugemon);
        }
        return enemyTeam;
    }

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
     * Sets the number of bugemons to include in the enemy team.
     *
     * @param size number of bugemons to generate
     */
    @Override
    public void setBugemonNumber(final int size) {
        this.bugemonNumber = size;
    }

    /**
     * Returns the enemy team generated for this combat.
     *
     * @return enemy team
     */
    @Override
    public Team getEnemyTeam() {
        return ennemyTeam;
    }
}
