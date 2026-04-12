package ulb.models.combat;

import org.junit.Assert;
import org.junit.Test;

import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.attack.AttackEffect;
import ulb.exceptions.MoveSetFullException;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;

import static org.junit.Assert.*;

public class CombatEngineTest {
    CombatEngine testAutoCombat = new CombatEngine();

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
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> {
            testAutoCombat.pickRandomAttack(null);
        });
        assertTrue(e.getMessage().contains("l'attaquant est null"));
    }

    @Test
    public void testPickRandomAttackNoMovesThrows() {
        Bugemon attacker = new Bugemon("test", "NoMovesMon", 100, 20, 20, 20, Type.PYRO, "test_path.png");

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> {
            testAutoCombat.pickRandomAttack(attacker);
        });
        assertTrue(e.getMessage().contains("n'a pas de capacités"));
    }

    @Test
    public void testLearnAttackThrowsWhenMoveSetFull() throws MoveSetFullException {
        Bugemon attacker = new Bugemon("test", "FullMovesMon", 100, 20, 20, 20, Type.LITHO, "test_path.png");
        attacker.learnAttack(new Attack("attack1","Attack1", 10, Type.LITHO, new AttackEffect()));
        attacker.learnAttack(new Attack("attack2","Attack2", 20, Type.LITHO, new AttackEffect()));
        attacker.learnAttack(new Attack("attack3","Attack3", 30, Type.LITHO, new AttackEffect()));

        MoveSetFullException e = assertThrows(MoveSetFullException.class, () -> {
            attacker.learnAttack(new Attack("attack4","Attack4", 40, Type.LITHO, new AttackEffect()));
        });
        assertTrue(e.getMessage().contains("has reached the limit of moves."));
    }

    @Test
    public void testPickRandomAttackSingleMoveReturnsThatMove() throws MoveSetFullException {
        Bugemon attacker = new Bugemon("test", "Bugikarp",  100, 20, 20, 20, Type.AQUA, "BugiKarp.png");
        Attack onlyAttack = new Attack("splash","Splash", 1, Type.AQUA, null, 1, null);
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
        Bugemon firstBug = new Bugemon("test1", "FirstBug", 50, 20, 15, 30, Type.PYRO, "first.png");
        Bugemon secondBug = new Bugemon("test2", "SecondBug", 40, 25, 10, 10, Type.AQUA, "second.png");

        Assert.assertEquals(firstBug, testAutoCombat.getFirstToHit(firstBug,secondBug));
    }

    @Test
    public void firstToHitEqualInitiativeReturnsPlayer() {
        Bugemon a = new Bugemon("A", 50, 10, 10, 20, Type.PYRO, "a.png");
        Bugemon b = new Bugemon("B", 50, 10, 10, 20, Type.AQUA, "b.png");

        assertEquals(a, testAutoCombat.getFirstToHit(a, b));
    }
}
