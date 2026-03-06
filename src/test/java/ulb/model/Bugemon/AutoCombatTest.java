package ulb.model.Bugemon;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

import ulb.models.Attack;
import ulb.models.AttackEffect;
import ulb.models.AutoCombat;
import ulb.models.Bugemon;
import ulb.models.BugemonType;
import ulb.models.CombatResult;
import ulb.models.CombatStep;
import ulb.models.MoveSetFullException;
import ulb.models.StepType;
import ulb.models.Team;

public class AutoCombatTest {
    AutoCombat testAutoCombat = new AutoCombat();

    @Test
    public void testIsCombatFinishedInitially(){
        assertFalse("The combat should not be finished at start", testAutoCombat.isCombatFinished());
    }

    @Test
    public void testIsPlayersTurnInitially() {
        assertTrue("It should be the player's turn at start", testAutoCombat.isPlayersTurn());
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
        assertTrue("END message should contain winner name", endStep.getMessage().contains("winningTeam wins"));
    }

    @Test
    public void testNextStepNoBugemonOnBothTeamsEndsCombat() {
        CombatStep step = testAutoCombat.nextStep();

        assertEquals("When no bugemon are available, next step should be END", StepType.END, step.getStepType());
        assertEquals("No bugemon available to fight", step.getMessage());
        assertTrue("Combat should be finished", testAutoCombat.isCombatFinished());
    }

    @Test
    public void testNextStepAfterFinishedReturnsCombatIsOver() {
        Team winner = new Team("Winners");
        Team loser = new Team("Losers");
        testAutoCombat.finishCombat(winner, loser);

        CombatStep firstEnd = testAutoCombat.nextStep(); // queued END from finishCombat
        assertEquals(StepType.END, firstEnd.getStepType());

        CombatStep secondEnd = testAutoCombat.nextStep(); // combat already over
        assertEquals(StepType.END, secondEnd.getStepType());
        assertEquals("Combat is over", secondEnd.getMessage());
    }

    @Test
    public void testPickRandomAttackNullAttackerThrows() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> {
            testAutoCombat.pickRandomAttack(null);
        });
        assertTrue(e.getMessage().contains("attacker is null"));
    }

    @Test
    public void testPickRandomAttackNoMovesThrows() {
        Bugemon attacker = new Bugemon("NoMovesMon", 100, 20, 20, 20, BugemonType.PYRO);

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> {
            testAutoCombat.pickRandomAttack(attacker);
        });
        assertTrue(e.getMessage().contains("has no moves"));
    }

    @Test
    public void testLearnAttackThrowsWhenMoveSetFull() throws MoveSetFullException {
        Bugemon attacker = new Bugemon("FullMovesMon", 100, 20, 20, 20, BugemonType.LITHO);
        attacker.learnAttack(new Attack("Attack1", 10, BugemonType.LITHO, new AttackEffect()));
        attacker.learnAttack(new Attack("Attack2", 20, BugemonType.LITHO, new AttackEffect()));
        attacker.learnAttack(new Attack("Attack3", 30, BugemonType.LITHO, new AttackEffect()));

        MoveSetFullException e = assertThrows(MoveSetFullException.class, () -> {
            attacker.learnAttack(new Attack("Attack4", 40, BugemonType.LITHO, new AttackEffect()));
        });
        assertTrue(e.getMessage().contains("has reached the limit of moves"));
    }

    @Test
    public void testPickRandomAttackSingleMoveReturnsThatMove() throws MoveSetFullException {
        Bugemon attacker = new Bugemon("Bugikarp", 100, 20, 20, 20, BugemonType.AQUA);
        Attack onlyAttack = new Attack("Splash", 1, BugemonType.AQUA, new AttackEffect());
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
