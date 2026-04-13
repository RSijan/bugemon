package ulb.models.reward;

import org.junit.Assert;
import org.junit.Test;
import ulb.models.Type;
import ulb.models.effect.Stat;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;

public class StatRewardTest {

    private Bugemon createBugemon() {
        return new Bugemon(new BugemonData("test", "Testbug", 100, 10, 8, 5, Type.PYRO, "sprite.png"));
    }

    @Test
    public void testApplyHPReward() {
        Bugemon bugemon = createBugemon();
        int initialMaxHP = bugemon.getMaxHP();
        StatReward reward = new StatReward(Stat.HP, 20);

        reward.apply(bugemon);

        Assert.assertEquals("Max HP should be increased by 20", initialMaxHP + 20, bugemon.getMaxHP());
    }

    @Test
    public void testApplyAttackReward() {
        Bugemon bugemon = createBugemon();
        int initialAttack = bugemon.getAttack();
        StatReward reward = new StatReward(Stat.ATTACK, 10);

        reward.apply(bugemon);

        Assert.assertEquals("Attack should be increased by 10", initialAttack + 10, bugemon.getAttack());
    }


    @Test
    public void testApplyDefenseReward() {
        Bugemon bugemon = createBugemon();
        int initialDefense = bugemon.getDefense();
        StatReward reward = new StatReward(Stat.DEFENSE, 5);

        reward.apply(bugemon);

        Assert.assertEquals("Defense should be increased by 5", initialDefense + 5, bugemon.getDefense());
    }

    @Test
    public void testApplyInitiativeReward() {
        Bugemon bugemon = createBugemon();
        int initialInitiative = bugemon.getInitiative();
        StatReward reward = new StatReward(Stat.INITIATIVE, 15);

        reward.apply(bugemon);

        Assert.assertEquals("Initiative should be increased by 15", initialInitiative + 15, bugemon.getInitiative());
    }
}