package ulb.models.combat;

import org.junit.Before;
import org.junit.Test;

import ulb.models.team.Team;

import static org.junit.Assert.*;

public class CombatEngineTest {
    private CombatEngine testAutoCombat;

    @Before
    public void setUp() {
        testAutoCombat = new CombatEngine();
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