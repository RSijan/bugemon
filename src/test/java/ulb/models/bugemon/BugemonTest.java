package ulb.models.bugemon;


import org.junit.Assert;
import org.junit.Test;
import ulb.exceptions.MoveSetFullException;
import ulb.models.Type;
import ulb.models.attack.Attack;
import ulb.models.effect.Stat;

import static org.junit.Assert.*;

public class BugemonTest {

    private Bugemon createBugemon() {
        return new Bugemon(new BugemonData("test", "Testbug", 100, 10, 8, 5, Type.PYRO, "sprite.png"));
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
        Attack attack = new Attack("A1", "Fire", Type.PYRO,10,null, "");

        bugemon.learnAttack(attack);

        assertTrue(bugemon.getMoveSet().contains(attack));
    }

    @Test
    public void testLearnAttackThrowsWhenMoveSetFull() throws MoveSetFullException {
        Bugemon bugemon = createBugemon();

        bugemon.learnAttack(new Attack("A1", "A", Type.PYRO,10,null, ""));
        bugemon.learnAttack(new Attack("A2", "B", Type.PYRO,10,null, ""));
        bugemon.learnAttack(new Attack("A3", "C", Type.PYRO,10,null, ""));

        assertThrows(MoveSetFullException.class, () ->
                bugemon.learnAttack(new Attack("A4", "D", Type.PYRO,10,null, ""))
        );
    }

    @Test
    public void testUpdateStatTemporarilyChangesAttack() {
        Bugemon bugemon = createBugemon();

        bugemon.updateStatTemporarily(Stat.ATTACK, 5);

        Assert.assertEquals(15, bugemon.getAttack());
    }

    @Test
    public void testUpdateStatTemporarilyChangesInitiative() {
        Bugemon bugemon = createBugemon();

        bugemon.updateStatTemporarily(Stat.INITIATIVE, 10);
        bugemon.updateStatTemporarily(Stat.INITIATIVE, -3);

        Assert.assertEquals(12, bugemon.getInitiative());
    }

    @Test
    public void testResetStatToBaseRestoresDefaultStats() {
        Bugemon bugemon = createBugemon();

        bugemon.updateStatTemporarily(Stat.ATTACK, -5);
        bugemon.updateStatTemporarily(Stat.DEFENSE, -3);
        bugemon.updateStatTemporarily(Stat.INITIATIVE, 3);
        bugemon.updateStatTemporarily(Stat.INITIATIVE, -2);

        bugemon.resetStatToBase();

        Assert.assertEquals(10, bugemon.getAttack());
        Assert.assertEquals(8, bugemon.getDefense());
        Assert.assertEquals(5, bugemon.getInitiative());

    }

    @Test
    public void testResetStatToBaseCapsCurrentHP() {
        Bugemon bugemon = createBugemon();
        int initialHP = bugemon.getMaxHP();

        bugemon.updateStatTemporarily(Stat.HP, 50);

        Assert.assertEquals(initialHP + 50, bugemon.getMaxHP());
        Assert.assertEquals(initialHP + 50, bugemon.getCurrentHP());

        bugemon.resetStatToBase();

        Assert.assertEquals(initialHP, bugemon.getMaxHP());
        Assert.assertEquals(initialHP, bugemon.getCurrentHP());
    }
    
    @Test
    public void testUpdateStatTemporarilyPermanentlyIncreasesBaseHP() {
        Bugemon bugemon = createBugemon();
        int initialHP = bugemon.getMaxHP();

        bugemon.updateStatPermanently(Stat.HP, 20);

        Assert.assertEquals(initialHP + 20, bugemon.getMaxHP());
        Assert.assertEquals(initialHP + 20, bugemon.getCurrentHP());

        bugemon.resetStatToBase();

        Assert.assertEquals(initialHP + 20, bugemon.getMaxHP());
        Assert.assertEquals(initialHP + 20, bugemon.getCurrentHP());
    }
}
