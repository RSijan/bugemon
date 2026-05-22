package ulb.models.bugedex;

import org.junit.Before;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class PlayerBugedexTest {

    private PlayerBugedex playerBugedex;

    @Before
    public void setUp() {
        playerBugedex = new PlayerBugedex();
    }

    @Test
    public void testShouldStartWithEmptySets() {
        assertTrue("Unlocked Bugemons should be empty", playerBugedex.getUnlockedBugemonIds().isEmpty());
        assertTrue("Unlocked Attacks should be empty", playerBugedex.getUnlockedAttackIds().isEmpty());
    }

    @Test
    public void testShouldInitializeWithGivenSets() {
        PlayerBugedex bugedex = new PlayerBugedex(Set.of("bug_001", "bug_002"), Set.of("atk_001"));

        assertTrue(bugedex.isBugemonUnlocked("bug_001"));
        assertTrue(bugedex.isBugemonUnlocked("bug_002"));
        assertTrue(bugedex.isAttackUnlocked("atk_001"));
    }

    @Test
    public void testShouldUnlockBugemon() {
        playerBugedex.unlockBugemon("bug_starter_001");

        assertTrue( playerBugedex.isBugemonUnlocked("bug_starter_001"));
        assertFalse(playerBugedex.isBugemonUnlocked("bug_other"));
    }

    @Test
    public void testShouldNotDuplicateBugemon() {
        playerBugedex.unlockBugemon("bug_001");
        playerBugedex.unlockBugemon("bug_001");

        assertEquals(1, playerBugedex.getUnlockedBugemonIds().size());
    }

    @Test
    public void testShouldUnlockMultipleAttacks() {
        playerBugedex.unlockAttacks(Set.of("atk_001", "atk_002", "atk_003"));

        assertEquals(3, playerBugedex.getUnlockedAttackIds().size());
        assertTrue(playerBugedex.isAttackUnlocked("atk_001"));
        assertTrue(playerBugedex.isAttackUnlocked("atk_002"));
        assertTrue(playerBugedex.isAttackUnlocked("atk_003"));
    }

    @Test
    public void testShouldMergeAttackUnlocksWithoutDuplicates() {
        playerBugedex.unlockAttacks(Set.of("atk_001", "atk_002"));
        playerBugedex.unlockAttacks(Set.of("atk_002", "atk_003"));

        assertEquals( 3, playerBugedex.getUnlockedAttackIds().size());
        assertTrue(playerBugedex.isAttackUnlocked("atk_003"));
    }

    @Test
    public void testShouldReturnFalseForNullBugemon() {
        assertFalse(playerBugedex.isBugemonUnlocked(null));
    }

    @Test
    public void testShouldReturnFalseForUnknownBugemon() {
        playerBugedex.unlockBugemon("bug_001");
        assertFalse(playerBugedex.isBugemonUnlocked("bug_999"));
    }

    @Test
    public void testShouldReturnFalseForNullAttack() {
        assertFalse(playerBugedex.isAttackUnlocked(null));
    }

    @Test
    public void testShouldReturnUnmodifiableBugemonSet() {
        playerBugedex.unlockBugemon("bug_001");
        Set<String> ids = playerBugedex.getUnlockedBugemonIds();

        assertThrows(UnsupportedOperationException.class, () ->
                ids.add("bug_002"));
    }

    @Test
    public void shouldNotBeAffectedByExternalModification() {
        playerBugedex.unlockBugemon("bug_001");
        Set<String> ids = playerBugedex.getUnlockedBugemonIds();

        assertThrows(
                "La collection retournée doit être en lecture seule",
                UnsupportedOperationException.class,
                () -> ids.add("bug_999")
        );

        assertFalse(playerBugedex.isBugemonUnlocked("bug_999"));
    }
}
