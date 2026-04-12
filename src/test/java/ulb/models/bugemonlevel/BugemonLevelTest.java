package ulb.models.bugemonlevel;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BugemonLevelTest {

    @Test
    public void testCalculateXpBossFight() {
        BugemonLevel level = new BugemonLevel();
        int xp = level.calculateXpForLevel(2, 6, true);
        assertEquals("The xp gained is not correct !", 720, xp);
    }

    @Test
    public void testCalculateXpNormalFight() {
        BugemonLevel level = new BugemonLevel();
        int xp = level.calculateXpForLevel(2, 6, false);
        assertEquals("The xp gained is not correct !", 360, xp);
    }

    @Test
    public void testLevelUpXpRequiredLevel1() {
        BugemonLevel level = new BugemonLevel();
        assertEquals(50, level.getLevelUpXpRequired());
    }

    @Test
    public void testLevelUpXpRequiredLevel2() {
        BugemonLevel level = new BugemonLevel();
        level.earnXp(2, 1, false, 1, 1);

        assertEquals(100, level.getLevelUpXpRequired());
    }


    @Test
    public void testEarnXpShouldLevelUpOnce() {
        BugemonLevel level = new BugemonLevel();

        level.earnXp(2, 1, false, 1, 1);

        assertEquals(2, level.getLevel());
        assertTrue(level.hasLeveledUp());
    }

    @Test
    public void testEarnXpShouldLevelUpMultipleTimes() {
        BugemonLevel level = new BugemonLevel();

        level.earnXp(3, 5, true, 1, 1);

        assertTrue(level.getLevel() >= 3);
    }

    @Test
    public void testEarnXpShouldKeepRemainingXp() {
        BugemonLevel level = new BugemonLevel();

        level.earnXp(2, 1, false, 1, 1); // 60 XP → lvl 2 (50 used, 10 left)

        assertEquals(10, level.getXp());
    }

    @Test
    public void testEarnXpShouldSplitXpBetweenParticipants() {
        BugemonLevel level = new BugemonLevel();

        level.earnXp(2, 2, false, 2, 1); // 120 / 2 = 60 XP

        assertEquals(2, level.getLevel()); // 60 XP → lvl up
    }


    @Test
    public void testResetLeveledUpResetsFlag() {
        BugemonLevel level = new BugemonLevel();

        level.markLeveledUp();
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
