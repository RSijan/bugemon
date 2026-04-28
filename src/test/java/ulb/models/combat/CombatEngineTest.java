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
import java.util.ArrayList;
import java.util.Random;

import static org.junit.Assert.*;

public class CombatEngineTest {
    private CombatEngine testAutoCombat;
    private TeamCombatManager testTeamManager;
    private CombatLogger logger;

    @Before
    public void setUp() {
        testAutoCombat = new CombatEngine();
        logger = new CombatLogger(new ArrayDeque<>());
        testTeamManager = new TeamCombatManager(new Team("P1"), new Team("E1"), logger);
    }

    private Bugemon createBugemon(String name, int hp, int attack, int defense, int initiative, Type type) {
        return new Bugemon(new BugemonData("id", name, hp, attack, defense, initiative, type, name + ".png"));
    }

    private static Attack createAttack(String name) {
        return new Attack("id", name, Type.PYRO, 10, null, "desc");
    }



    @Test
    public void testCombatNotFinishedInitially() {
        assertFalse(testAutoCombat.isCombatFinished());
    }

    @Test
    public void testCombatResultIsEmptyBeforeEnd() {
        CombatResult result = testAutoCombat.getCombatResult();
        assertNull(result.getWinningTeam());
        assertNull(result.getLosingTeam());
    }

    @Test
    public void testQueuePlayerFleeEndsCombat() {
        testAutoCombat.queuePlayerFlee();

        assertTrue(testAutoCombat.isCombatFinished());
        assertNotNull(testAutoCombat.getCombatResult().getWinningTeam());
    }

    @Test
    public void testSetPlayerAndEnemyTeamTogether() {
        Team player = new Team("P1");
        Team enemy = new Team("E1");

        testAutoCombat.setPlayerTeam(player);
        testAutoCombat.setEnemyTeam(enemy);

        assertSame(player, testAutoCombat.getPlayerTeam());
        assertSame(enemy, testAutoCombat.getEnemyTeam());
    }

}