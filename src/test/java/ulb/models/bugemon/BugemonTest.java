package ulb.models.bugemon;


import org.junit.Assert;
import org.junit.Test;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.attack.AttackEffect;
import ulb.models.attack.MoveSetFullException;
import ulb.models.attack.Stat;

import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;

public class BugemonTest {

    private Bugemon createBugemon() {
        return new Bugemon("Testbug", 100, 10, 8, 5,  Type.PYRO,"sprite.png");
    }

    @Test
    public void testHealDoesNotExceedMaxHP() {
        Bugemon bugemon = createBugemon();

        bugemon.takeDamage(5);
        bugemon.heal(20);

        assertEquals(100, bugemon.getCurrentHP());
    }

    @Test
    public void testHealAfterDamageRestoresCorrectAmount() {
        Bugemon bugemon = createBugemon();

        bugemon.takeDamage(30);
        bugemon.heal(10);

        assertEquals(80, bugemon.getCurrentHP());
    }

    @Test
    public void testTakeDamageCannotGoBelowZero() {
        Bugemon bugemon = createBugemon();

        bugemon.takeDamage(200);

        assertEquals(0, bugemon.getCurrentHP());
    }

    @Test
    public void testTakeDamageNegativeThrowsException() {
        Bugemon bugemon = createBugemon();

        assertThrows(IllegalArgumentException.class, () -> bugemon.takeDamage(-10));
    }

    @Test
    public void testHealNegativeThrowsException() {
        Bugemon bugemon = createBugemon();

        assertThrows(IllegalArgumentException.class, () -> bugemon.heal(-10));
    }


    @Test
    public void testIsAliveReturnsFalseWhenHPZero() {
        Bugemon bugemon = createBugemon();

        bugemon.takeDamage(100);

        assertFalse(bugemon.isAlive());
    }

    @Test
    public void testIsAliveReturnsTrueWhenHPPositive() {
        Bugemon bugemon = createBugemon();

        bugemon.takeDamage(50);

        assertTrue(bugemon.isAlive());
    }

    @Test
    public void testLearnAttackAddsAttackToMoveSet() throws MoveSetFullException {
        Bugemon bugemon = createBugemon();
        Attack attack = new Attack("A1", "Fire", 10, Type.PYRO, new AttackEffect());

        bugemon.learnAttack(attack);

        assertTrue(bugemon.getMoveSet().contains(attack));
    }

    @Test
    public void testLearnAttackThrowsWhenMoveSetFull() throws MoveSetFullException {
        Bugemon bugemon = createBugemon();

        bugemon.learnAttack(new Attack("A1", "A", 10, Type.PYRO, new AttackEffect()));
        bugemon.learnAttack(new Attack("A2", "B", 10, Type.PYRO, new AttackEffect()));
        bugemon.learnAttack(new Attack("A3", "C", 10, Type.PYRO, new AttackEffect()));

        assertThrows(MoveSetFullException.class, () ->
                bugemon.learnAttack(new Attack("A4", "D", 10, Type.PYRO, new AttackEffect()))
        );
    }

    @Test
    public void testUpdateStatChangesAttack() {
        Bugemon bugemon = createBugemon();

        bugemon.updateStat(Stat.ATTACK, 5);

        Assert.assertEquals(15, bugemon.getAttack());
    }

    @Test
    public void testUpdateStatChangesInitiative() {
        Bugemon bugemon = createBugemon();

        bugemon.updateStat(Stat.INITIATIVE, 10);
        bugemon.updateStat(Stat.INITIATIVE, -3);

        Assert.assertEquals(12, bugemon.getInitiative());
    }

    @Test
    public void testResetMalusRestoresDefaultStats() {
        Bugemon bugemon = createBugemon();

        bugemon.updateStat(Stat.ATTACK, -5);
        bugemon.updateStat(Stat.DEFENSE, -3);
        bugemon.updateStat(Stat.INITIATIVE, 3);
        bugemon.updateStat(Stat.INITIATIVE, -2);

        bugemon.resetMalus();

        Assert.assertEquals(10, bugemon.getAttack());
        Assert.assertEquals(8, bugemon.getDefense());
        Assert.assertEquals(5, bugemon.getInitiative());

    }
}
