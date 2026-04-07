package ulb.models.bugemonlevel;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BugemonLevelTest {

    @Test
    public void testXpGainedBossFight(){
        BugemonLevel level = new BugemonLevel();
        int floor = 2;
        int enemyNumber = 6;
        boolean isBossFight = true;
        int result = level.calculateXpForLevel(floor, enemyNumber, isBossFight);
        assertEquals("The xp gained is not correct !", 720, result);
    }

    @Test
    public void testXpGainedNormalFight(){
        BugemonLevel level = new BugemonLevel();
        int floor = 2;
        int enemyNumber = 6;
        boolean isBossFight = false;
        int result = level.calculateXpForLevel(floor, enemyNumber, isBossFight);
        assertEquals("The xp gained is not correct !", 360, result);
    }

    @Test
    public void testLevelUp(){
        BugemonLevel level2 = new BugemonLevel();
        BugemonLevel level3 = new BugemonLevel();
        BugemonLevel level4 = new BugemonLevel();
        BugemonLevel level5 = new BugemonLevel();
        
        assertFalse("New level should not be leveled up yet", level2.hasLeveledUp());

        level2.earnXp(2, 1, false,1);
        level3.earnXp(2, 2, true,1);
        level4.earnXp(2, 4, true,1);
        level5.earnXp(3, 5, true, 1);
        
        assertEquals("The level should be 2 !", 2, level2.getLevel());
        assertEquals("The level should be 3 !", 3, level3.getLevel());
        assertEquals("The level should be 4 !", 4, level4.getLevel());

        assertTrue("Leveling up should flag hasLeveledUp to true", level2.hasLeveledUp());
        assertTrue("Leveling up should flag hasLeveledUp to true", level3.hasLeveledUp());
    }

    @Test
    public void testResetLeveledUp() {
        BugemonLevel level = new BugemonLevel();
        level.earnXp(2, 1, false,1);
        
        assertTrue("Should have leveled up", level.hasLeveledUp());
        
        level.resetLeveledUp();
        
        assertFalse("Leveled up flag should be reset", level.hasLeveledUp());
    }

    @Test
    public void testMarkLeveledUp() {
        BugemonLevel level = new BugemonLevel();
        assertFalse(level.hasLeveledUp());

        level.markLeveledUp();

        assertTrue(level.hasLeveledUp());
    }
}
