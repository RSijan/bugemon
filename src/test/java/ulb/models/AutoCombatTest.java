package ulb.models;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

import ulb.PlayerState;
import ulb.models.attack.Attack;
import ulb.models.attack.AttackEffect;
import ulb.models.attack.MoveSetFullException;
import ulb.models.bugemon.Bugemon;
import ulb.models.Type;
import ulb.models.combat.CombatEngine;
import ulb.models.combat.CombatResult;
import ulb.models.combat.CombatStep;
import ulb.models.combat.StepType;
import ulb.models.team.Team;

public class AutoCombatTest {
    PlayerState testPlayerState = new PlayerState();
    CombatEngine testAutoCombat = new CombatEngine(testPlayerState);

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
    public void testFinishCombatSetsResultAndQueuesEndStep() {
        Team winner = new Team("winningTeam");
        Team loser = new Team("losingTeam");

        testAutoCombat.finishCombat(winner, loser);

        assertTrue("Combat should be finished after finishCombat()", testAutoCombat.isCombatFinished());
        assertEquals("Winning team should be stored in result", winner,
                testAutoCombat.getCombatResult().getWinningTeam());
        assertEquals("Losing team should be stored in result", loser, testAutoCombat.getCombatResult().getLosingTeam());

        CombatStep endStep = testAutoCombat.nextStep();
        assertEquals("First queued step should be END", StepType.END, endStep.getStepType());
        // Updated to French message
        assertTrue("END message should contain win message", endStep.getMessage().contains("Vous avez perdu !"));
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
        Bugemon attacker = new Bugemon("NoMovesMon", 100, 20, 20, 20, Type.PYRO, "test_path.png");

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> {
            testAutoCombat.pickRandomAttack(attacker);
        });
        assertTrue(e.getMessage().contains("n'a pas de capacités"));
    }

    @Test
    public void testLearnAttackThrowsWhenMoveSetFull() throws MoveSetFullException {
        Bugemon attacker = new Bugemon("FullMovesMon", 100, 20, 20, 20, Type.LITHO, "test_path.png");
        attacker.learnAttack(new Attack("Attack1", 10, Type.LITHO, new AttackEffect()));
        attacker.learnAttack(new Attack("Attack2", 20, Type.LITHO, new AttackEffect()));
        attacker.learnAttack(new Attack("Attack3", 30, Type.LITHO, new AttackEffect()));

        MoveSetFullException e = assertThrows(MoveSetFullException.class, () -> {
            attacker.learnAttack(new Attack("Attack4", 40, Type.LITHO, new AttackEffect()));
        });
        assertTrue(e.getMessage().contains("a atteint la limite de capacités"));
    }

    @Test
    public void testPickRandomAttackSingleMoveReturnsThatMove() throws MoveSetFullException {
        Bugemon attacker = new Bugemon("Bugikarp",  100, 20, 20, 20, Type.AQUA, "BugiKarp.png");
        Attack onlyAttack = new Attack("Splash", 1, Type.AQUA, new AttackEffect());
        attacker.learnAttack(onlyAttack);

        Attack picked = testAutoCombat.pickRandomAttack(attacker);

        assertEquals("With one move only, pickRandomAttack should return it", "Splash", picked.getName());
        assertEquals(1, picked.getPower());
        assertEquals("Both attacks should be the same", onlyAttack, picked);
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
}
