package ulb.models.bugemonlevel;

import org.junit.Test;

import org.junit.Assert;


public class BugemonLevelTest {

    @Test
    public void testXpGainedBossFight(){
        BugemonLevel level = new BugemonLevel();
        int floor = 2;
        int enemyNumber = 6;
        boolean isBossFight = true;
        int result = level.calculateXpForLevel(floor, enemyNumber, isBossFight);
        Assert.assertEquals("The xp gained is not correct !", 720, result);
    }

    @Test
    public void testXpGainedNormalFight(){
        BugemonLevel level = new BugemonLevel();
        int floor = 2;
        int enemyNumber = 6;
        boolean isBossFight = false;
        int result = level.calculateXpForLevel(floor, enemyNumber, isBossFight);
        Assert.assertEquals("The xp gained is not correct !", 360, result);
    }

    @Test
    public void testLevelUp(){
        BugemonLevel level2 = new BugemonLevel();
        BugemonLevel level3 = new BugemonLevel();
        BugemonLevel level4 = new BugemonLevel();
        BugemonLevel level5 = new BugemonLevel();
        
       Assert.assertFalse("New level should not be leveled up yet", level2.hasLeveledUp());

        level2.earnXp(2, 1, false,1);
        level3.earnXp(2, 2, true,1);
        level4.earnXp(2, 4, true,1);
        level5.earnXp(3, 5, true, 1);
        
        Assert.assertEquals("The level should be 2 !", 2, level2.getLevel());
        Assert.assertEquals("The level should be 3 !", 3, level3.getLevel());
        Assert.assertEquals("The level should be 4 !", 4, level4.getLevel());
        Assert.assertTrue("Leveling up should flag hasLeveledUp to true", level2.hasLeveledUp());
        Assert.assertTrue("Leveling up should flag hasLeveledUp to true", level3.hasLeveledUp());
    }

    @Test
    public void testResetLeveledUp() {
        BugemonLevel level = new BugemonLevel();
        level.earnXp(2, 1, false,1);
        
        Assert.assertTrue("Should have leveled up", level.hasLeveledUp());
        
        level.resetLeveledUp();
        
        Assert.assertFalse("Leveled up flag should be reset", level.hasLeveledUp());
    }

    @Test
    public void testMarkLeveledUp() {
        BugemonLevel level = new BugemonLevel();
        Assert.assertFalse(level.hasLeveledUp());

        level.markLeveledUp();

        Assert.assertTrue(level.hasLeveledUp());
    }
}
