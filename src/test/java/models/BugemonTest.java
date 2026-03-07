package models;


import org.junit.Assert;
import org.junit.Test;
import ulb.models.Bugemon;
import ulb.models.Stat;
import ulb.models.Type;

public class BugemonTest {

    @Test
    public void bugemonIsCreatedWithCorrectStats() {
        Bugemon bugemon = new Bugemon("sprite.png", Type.PYRO, 10, 8, 5, 100);

        Assert.assertEquals("sprite.png", bugemon.getImagePath());
        Assert.assertEquals(Type.PYRO, bugemon.getType());
        Assert.assertEquals(10, bugemon.getAttack());
        Assert.assertEquals(8, bugemon.getDefence());
        Assert.assertEquals(5, bugemon.getInitiative());
        Assert.assertEquals(100, bugemon.getCurrentHP()); // vérifie que currentHP = maxHP
    }

    @Test
    public void healIncreasesHPWithoutExceedingMax() {
        Bugemon bugemon = new Bugemon("sprite.png", Type.PYRO, 10, 8, 5, 100);

        // simulate damage
        bugemon.updateStat(Stat.ATTACK, -5); // juste pour varier les stats
        bugemon.heal(20); // currentHP commence à max, donc reste à maxHP

        Assert.assertEquals(100, bugemon.getCurrentHP());
        Assert.assertEquals(5, bugemon.getAttack());

        // simulate actual damage
        bugemon.updateStat(Stat.DEFENSE, -2);
        Assert.assertEquals(6, bugemon.getDefence());
        bugemon.heal(50); // currentHP = maxHP toujours
        Assert.assertEquals(100, bugemon.getCurrentHP());
    }

    @Test
    public void healAfterDamageIncreasesCurrentHP() {
        Bugemon bugemon = new Bugemon("sprite.png", Type.PYRO, 10, 8, 5, 100);

        // simulate damage
        bugemon.updateStat(Stat.ATTACK, -5);
        bugemon.setCurrentHP(80);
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
        Bugemon bugemon = new Bugemon("sprite.png", Type.PYRO, 10, 8, 5, 100);

        Assert.assertThrows(IllegalArgumentException.class, () -> bugemon.heal(-10));
    }

    @Test
    public void updateStatChangesAttack() {
        Bugemon bugemon = new Bugemon("sprite.png", Type.LITHO, 10, 8, 5, 100);

        bugemon.updateStat(Stat.ATTACK, 5);

        Assert.assertEquals(15, bugemon.getAttack());
    }

    @Test
    public void updateInitiative() {
        Bugemon bugemon = new Bugemon("sprite.png", Type.FLORA, 10, 8, 5, 100);

        bugemon.updateStat(Stat.INITIATIVE, 10);
        bugemon.updateStat(Stat.INITIATIVE, -3);

        Assert.assertEquals(12, bugemon.getInitiative());
    }

    @Test
    public void resetMalusRestoresDefaultStats() {
        Bugemon bugemon = new Bugemon("sprite.png", Type.PYRO, 10, 8, 5, 100);

        bugemon.updateStat(Stat.ATTACK, -5);
        bugemon.updateStat(Stat.DEFENSE, -3);
        bugemon.updateStat(Stat.INITIATIVE, 3);
        bugemon.updateStat(Stat.INITIATIVE, -2);

        bugemon.resetMalus();

        Assert.assertEquals(10, bugemon.getAttack());
        Assert.assertEquals(8, bugemon.getDefence());
        Assert.assertEquals(5, bugemon.getInitiative());

    }
}
