package ulb.models.combat;

import org.junit.Before;
import org.junit.Test;
import ulb.exceptions.MoveSetFullException;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;
import ulb.models.combat_actions.CombatAction;
import ulb.models.team.Team;

import java.util.ArrayDeque;
import java.util.Random;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;

public class EnemyAITest {
    private EnemyAI enemyAI;
    private CombatLogger logger;

    @Before
    public void setUp() {
        enemyAI = new EnemyAI(new Random());
        logger = new CombatLogger(new ArrayDeque<>());
    }

    private Bugemon createBugemon(String name, int attack, int defense, int initiative, Type type) {
        return new Bugemon(new BugemonData("id", name, 100, attack, defense, initiative, type, name + ".png"));
    }
    private static Attack createAttack() {
        return new Attack("id", "Attack", Type.AQUA, 1, null, "desc");
    }

    @Test
    public void testNullAttackerThrows() {
        Team enemyTeam = new Team("Enemy");
        Team playerTeam = new Team("Player");

        assertThrows(IllegalStateException.class,
                () -> enemyAI.decideAction(enemyTeam, playerTeam, null, logger, null));
    }

    @Test
    public void testNoMovesThrows() {
        Team enemyTeam = new Team("Enemy");
        Bugemon attacker = createBugemon("NoMovesMon", 20, 20, 20, Type.PYRO);

        enemyTeam.addBugemon(attacker);
        enemyTeam.setActiveBugemon(attacker);

        Team playerTeam = new Team("Player");

        assertThrows(IllegalStateException.class,
                () -> enemyAI.decideAction(enemyTeam, playerTeam, null, logger, null));
    }

    @Test
    public void testSingleMoveReturnAction() throws MoveSetFullException {
        Bugemon attacker = createBugemon("Bugikarp", 20, 20, 20, Type.AQUA);
        attacker.learnAttack(createAttack());

        Team enemyTeam = new Team("Enemy");
        enemyTeam.addBugemon(attacker);
        enemyTeam.setActiveBugemon(attacker);

        Bugemon defender = createBugemon("Target", 10, 10, 10, Type.PYRO);
        Team playerTeam = new Team("Player");
        playerTeam.addBugemon(defender);
        playerTeam.setActiveBugemon(defender);

        CombatAction action = enemyAI.decideAction(enemyTeam, playerTeam, null, logger, null);
        assertNotNull( action);
    }


}
