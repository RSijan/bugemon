package ulb.models.combat;

import org.junit.Assert;
import org.junit.Test;
import ulb.exceptions.MoveSetFullException;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;
import ulb.models.team.Team;

import static org.junit.Assert.*;

public class CombatEngineTest {
    CombatEngine testAutoCombat = new CombatEngine();

    private Bugemon createBugemon(String id, String name, int hp, int attack, int defense, int initiative, Type type, String imagePath) {
        return new Bugemon(new BugemonData(id, name, hp, attack, defense, initiative, type, imagePath));
    }

    @Test
    public void testIsCombatFinishedInitially(){
        assertFalse("The combat should not be finished at start", testAutoCombat.isCombatFinished());
    }


    @Test
    public void testGetCombatResult(){
        CombatResult result = testAutoCombat.getCombatResult();
        assertNull("Winning team should be null before combat ends", result.getWinningTeam());
        assertNull("Losing team should be null before combat ends", result.getLosingTeam());
    }

    @Test
    public void testPickRandomAttackNullAttackerThrows() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> testAutoCombat.pickRandomAttack(null));
        assertTrue(e.getMessage().contains("l'attaquant est null"));
    }

    @Test
    public void testPickRandomAttackNoMovesThrows() {
        Bugemon attacker = createBugemon("test", "NoMovesMon", 100, 20, 20, 20, Type.PYRO, "test_path.png");

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> testAutoCombat.pickRandomAttack(attacker));
        assertTrue(e.getMessage().contains("n'a pas de capacités"));
    }

    @Test
    public void testLearnAttackThrowsWhenMoveSetFull() throws MoveSetFullException {
        Bugemon attacker = createBugemon("test", "FullMovesMon", 100, 20, 20, 20, Type.LITHO, "test_path.png");
        attacker.learnAttack(new Attack("attack1","Attack1", Type.LITHO, 10, null, ""));
        attacker.learnAttack(new Attack("attack2","Attack2", Type.LITHO, 20, null, ""));
        attacker.learnAttack(new Attack("attack3","Attack3", Type.LITHO, 30, null, ""));

        MoveSetFullException e = assertThrows(MoveSetFullException.class, () -> attacker.learnAttack(
                new Attack("attack4","Attack4", Type.LITHO, 40, null, ""))
        );
        assertTrue(e.getMessage().contains("has reached the limit of moves."));
    }

    @Test
    public void testPickRandomAttackSingleMoveReturnsThatMove() throws MoveSetFullException {
        Bugemon attacker = createBugemon("test", "Bugikarp",  100, 20, 20, 20, Type.AQUA, "BugiKarp.png");
        Attack onlyAttack = new Attack("splash","Splash", Type.AQUA, 1, null, "");
        attacker.learnAttack(onlyAttack);

        Attack picked = testAutoCombat.pickRandomAttack(attacker);
        assertEquals("Both attacks should be the same", onlyAttack, picked);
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

        assertSame("Player team should be updated", player, testAutoCombat.getPlayerTeam());
        assertSame("Enemy team should be updated", enemy, testAutoCombat.getEnemyTeam());
    }

    @Test
    public void firstToHitIsBugWithHigherInitiative() {
        Bugemon firstBug = createBugemon("test1", "FirstBug", 50, 20, 15, 30, Type.PYRO, "first.png");
        Bugemon secondBug = createBugemon("test2", "SecondBug", 40, 25, 10, 10, Type.AQUA, "second.png");

        Assert.assertEquals(firstBug, testAutoCombat.getFirstToHit(firstBug,secondBug));
    }

    @Test
    public void firstToHitEqualInitiativeReturnsPlayer() {
        Bugemon a = createBugemon("a", "A", 50, 10, 10, 20, Type.PYRO, "a.png");
        Bugemon b = createBugemon("b", "B", 50, 10, 10, 20, Type.AQUA, "b.png");

        assertEquals(a, testAutoCombat.getFirstToHit(a, b));
    }
}
