package ulb.models.bugemon;


import org.junit.Before;
import org.junit.Test;
import ulb.exceptions.MoveSetFullException;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.effect.Stat;

import static org.junit.Assert.*;

public class BugemonTest {


    private Bugemon bugemon;

    @Before
    public void setUp() {
        bugemon = new Bugemon(
                new BugemonData("test", "Testbug", 100, 10, 8, 5, Type.PYRO, "sprite.png")
        );
    }

    @Test
    public void testShouldNotExceedMaxHpWhenHealing() {
        bugemon.takeDamage(5);
        bugemon.heal(20);

        assertEquals(100, bugemon.getCurrentHP());
    }

    @Test
    public void testShouldHealCorrectAmountAfterDamage() {
        bugemon.takeDamage(30);
        bugemon.heal(10);

        assertEquals(80, bugemon.getCurrentHP());
    }

    @Test
    public void testShouldNotChangeHpWhenHealingZero() {
        bugemon.heal(0);

        assertEquals(100, bugemon.getCurrentHP());
    }

    @Test
    public void testShouldNotDropBelowZeroHp() {
        bugemon.takeDamage(200);

        assertEquals(0, bugemon.getCurrentHP());
    }

    @Test
    public void testShouldThrowWhenDamageIsNegative() {
        assertThrows(IllegalArgumentException.class, () -> bugemon.takeDamage(-10));
    }

    @Test
    public void testShouldThrowWhenHealIsNegative() {
        assertThrows(IllegalArgumentException.class, () -> bugemon.heal(-10));
    }


    @Test
    public void testShouldReturnFalseWhenDead() {
        bugemon.takeDamage(100);

        assertFalse(bugemon.isAlive());
    }

    @Test
    public void testShouldReturnTrueWhenAlive() {
        bugemon.takeDamage(50);

        assertTrue(bugemon.isAlive());
    }

    @Test
    public void testShouldAddAttackToMoveSet() throws MoveSetFullException {
        Attack attack = new Attack("A1", "Fire", Type.PYRO,10,null, "");

        bugemon.learnAttack(attack);

        assertEquals(1, bugemon.getMoveSet().size());
        assertTrue(bugemon.getMoveSet().contains(attack));
    }

    @Test
    public void testShouldThrowWhenMoveSetIsFull() throws MoveSetFullException {
        bugemon.learnAttack(new Attack("A1", "A", Type.PYRO,10,null, ""));
        bugemon.learnAttack(new Attack("A2", "B", Type.PYRO,10,null, ""));
        bugemon.learnAttack(new Attack("A3", "C", Type.PYRO,10,null, ""));

        assertThrows(MoveSetFullException.class, () ->
                bugemon.learnAttack(new Attack("A4", "D", Type.PYRO,10,null, ""))
        );
    }

    @Test
    public void testShouldThrowWhenLearningNullAttack() {
        assertThrows(IllegalArgumentException.class,
                () -> bugemon.learnAttack(null));
    }

    @Test
    public void testShouldReturnUnmodifiableMoveSet() throws MoveSetFullException {
        bugemon.learnAttack(new Attack("A1", "A", Type.PYRO,10,null, ""));

        assertThrows(UnsupportedOperationException.class,
                () -> bugemon.getMoveSet().add(new Attack("A2", "B", Type.PYRO,10,null, "")));
    }

    @Test
    public void testshouldIncreaseAttackTemporarily() {
        bugemon.updateStatTemporarily(Stat.ATTACK, 5);

        assertEquals(15, bugemon.getAttack());
    }

    @Test
    public void testShouldStackInitiativeModifiers() {
        bugemon.updateStatTemporarily(Stat.INITIATIVE, 10);
        bugemon.updateStatTemporarily(Stat.INITIATIVE, -3);
        assertEquals(12, bugemon.getInitiative());
    }

    @Test
    public void testShouldResetStatsToBaseValues() {
        bugemon.updateStatTemporarily(Stat.ATTACK, -5);
        bugemon.updateStatTemporarily(Stat.DEFENSE, -3);

        bugemon.updateStatTemporarily(Stat.INITIATIVE, 3);
        bugemon.updateStatTemporarily(Stat.INITIATIVE, -2);

        bugemon.resetStatToBase();

        assertEquals(10, bugemon.getAttack());
        assertEquals(8, bugemon.getDefense());
        assertEquals(5, bugemon.getInitiative());

    }

    @Test
    public void testShouldKeepStatsWhenResetWithoutChanges() {
        bugemon.resetStatToBase();

        assertEquals(10, bugemon.getAttack());
        assertEquals(8, bugemon.getDefense());
        assertEquals(5, bugemon.getInitiative());
    }

    @Test
    public void testShouldResetHpAfterTemporaryBoost() {
        int initialHP = bugemon.getMaxHP();

        bugemon.updateStatTemporarily(Stat.HP, 50);

        assertEquals(initialHP + 50, bugemon.getMaxHP());
        assertEquals(initialHP + 50, bugemon.getCurrentHP());

        bugemon.resetStatToBase();

        assertEquals(initialHP, bugemon.getMaxHP());
        assertEquals(initialHP, bugemon.getCurrentHP());
    }
    
    @Test
    public void testShouldPermanentlyIncreaseHp() {
        int initialHP = bugemon.getMaxHP();

        bugemon.updateStatPermanently(Stat.HP, 20);

        assertEquals(initialHP + 20, bugemon.getMaxHP());
        assertEquals(initialHP + 20, bugemon.getCurrentHP());

        bugemon.resetStatToBase();

        assertEquals(initialHP + 20, bugemon.getMaxHP());
        assertEquals(initialHP + 20, bugemon.getCurrentHP());
    }
}
