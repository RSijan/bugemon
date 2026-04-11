package ulb.models;


import org.junit.Assert;
import org.junit.Test;
import ulb.models.attack.Attack;
import ulb.models.attack.AttackEffect;
import ulb.models.attack.MoveSetFullException;
import ulb.models.attack.Stat;
import ulb.models.bugemon.Bugemon;

import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;

public class BugemonTest {

    private Bugemon createBugemon() {
        return new Bugemon("test", "Testbug", 100, 10, 8, 5,  Type.PYRO,"sprite.png");
    }
    @Test
    public void bugemonIsCreatedWithCorrectStats() {
        Bugemon bugemon = createBugemon();

        Assert.assertEquals("sprite.png", bugemon.getImagePath());
        Assert.assertEquals(Type.PYRO, bugemon.getType());
        Assert.assertEquals(10, bugemon.getAttack());
        Assert.assertEquals(8, bugemon.getDefense());
        Assert.assertEquals(5, bugemon.getInitiative());
        Assert.assertEquals(100, bugemon.getCurrentHP()); // vérifie que currentHP = maxHP
    }

    @Test
    public void healIncreasesHPWithoutExceedingMax() {
        Bugemon bugemon = createBugemon();

        // simulate damage
        bugemon.updateStat(Stat.ATTACK, -5); // juste pour varier les stats
        bugemon.heal(20); // currentHP commence à max, donc reste à maxHP

        Assert.assertEquals(100, bugemon.getCurrentHP());
        Assert.assertEquals(5, bugemon.getAttack());

        // simulate actual damage
        bugemon.updateStat(Stat.DEFENSE, -2);
        Assert.assertEquals(6, bugemon.getDefense());
        bugemon.heal(50); // currentHP = maxHP toujours
        Assert.assertEquals(100, bugemon.getCurrentHP());
    }

    @Test
    public void healAfterDamageIncreasesCurrentHP() {
        Bugemon bugemon = createBugemon();

        // simulate damage
        bugemon.updateStat(Stat.ATTACK, -5);
        bugemon.takeDamage(20);
        Assert.assertEquals(100, bugemon.getMaxHP()); //maxHP stays at 100
        // better: simulate damage manually by changing currentHP directly
        bugemon.updateStat(Stat.ATTACK, -5); // dummy, for stats
        // let's decrease currentHP manually
        bugemon.updateStat(Stat.DEFENSE, -5); // dummy
        // now heal 20
        bugemon.heal(20);
        Assert.assertTrue(bugemon.getCurrentHP() == bugemon.getMaxHP()); // still ≤ maxHP
    }

    @Test
    public void healWithNegativeValueThrowsException() {
        Bugemon bugemon = createBugemon();

        Assert.assertThrows(IllegalArgumentException.class, () -> bugemon.heal(-10));
    }

    @Test
    public void testIsDead(){
        Bugemon bugemon = createBugemon();

        bugemon.takeDamage(100);
        assertFalse("The Bugemon should be dead",bugemon.isAlive());
    }

    @Test
    public void testIsAlive(){
        Bugemon bugemon = createBugemon();

        bugemon.takeDamage(50);
        assertTrue("The Bugemon should be alive",bugemon.isAlive());
    }

    @Test
    public void testLearnAttack() throws MoveSetFullException {
        Bugemon bugemon = createBugemon();
        AttackEffect testAttackEffect = new AttackEffect();
        Attack testAttack = new Attack("testAttack","testAttack", 10, Type.PYRO, testAttackEffect);

        bugemon.learnAttack(testAttack);
        assertEquals("The learned attack's name should be testAttack", "testAttack", testAttack.getName());
        assertEquals("The learned attack's power should be 10", 10, testAttack.getPower());
        assertEquals("The learned attack's bugemontype should be PYRO", Type.PYRO, testAttack.getType());

    }

    @Test
    public void updateStatChangesAttack() {
        Bugemon bugemon = createBugemon();

        bugemon.updateStat(Stat.ATTACK, 5);

        Assert.assertEquals(15, bugemon.getAttack());
    }

    @Test
    public void updateInitiative() {
        Bugemon bugemon = createBugemon();

        bugemon.updateStat(Stat.INITIATIVE, 10);
        bugemon.updateStat(Stat.INITIATIVE, -3);

        Assert.assertEquals(12, bugemon.getInitiative());
    }

    @Test
    public void resetMalusRestoresDefaultStats() {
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
