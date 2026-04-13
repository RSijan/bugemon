package ulb.models.bugemon;

import org.junit.Assert;
import org.junit.Test;
import ulb.models.Type;

public class BugemonLevelUpRewardsTest {

    private Bugemon createBugemon() {
        return new Bugemon(new BugemonData("test", "Testbug", 100, 10, 8, 5, Type.PYRO, "sprite.png"));
    }

    @Test
    public void testBugemonLevelUpFlags() {
        Bugemon bugemon = createBugemon();
        
        Assert.assertFalse("New Bugemon should not be leveled up yet", bugemon.hasLeveledUp());

        bugemon.markLeveledUp();
        Assert.assertTrue("Bugemon should be marked as leveled up", bugemon.hasLeveledUp());

        bugemon.resetLeveledUp();
        Assert.assertFalse("Bugemon level up flag should be reset", bugemon.hasLeveledUp());
    }
}