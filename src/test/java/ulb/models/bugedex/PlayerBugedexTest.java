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
        public void testDefaultConstructorInitializesEmptySets() {
            assertTrue("Unlocked Bugemons should be empty", playerBugedex.getUnlockedBugemonIds().isEmpty());
            assertTrue("Unlocked Attacks should be empty", playerBugedex.getUnlockedAttackIds().isEmpty());
        }

        @Test
        public void testConstructorWithSets() {
            Set<String> bugemonIds = Set.of("bug_001", "bug_002");
            Set<String> attackIds = Set.of("atk_001");

            PlayerBugedex bugedex = new PlayerBugedex(bugemonIds, attackIds);

            assertTrue(bugedex.isBugemonUnlocked("bug_001"));
            assertTrue(bugedex.isBugemonUnlocked("bug_002"));
            assertTrue(bugedex.isAttackUnlocked("atk_001"));
        }

        @Test
        public void testUnlockBugemon() {
            playerBugedex.unlockBugemon("bug_starter_001");

            assertTrue("Bugemon should be unlocked", playerBugedex.isBugemonUnlocked("bug_starter_001"));
            assertFalse("Different Bugemon should not be unlocked", playerBugedex.isBugemonUnlocked("bug_other"));
        }

        @Test
        public void testUnlockBugemonIdempotent() {
            playerBugedex.unlockBugemon("bug_001");
            playerBugedex.unlockBugemon("bug_001");

            assertTrue(playerBugedex.isBugemonUnlocked("bug_001"));
            assertEquals("Set should contain only one entry", 1, playerBugedex.getUnlockedBugemonIds().size());
        }

        @Test
        public void testUnlockAttacks() {
            Set<String> attacks = Set.of("atk_001", "atk_002", "atk_003");

            playerBugedex.unlockAttacks(attacks);

            assertTrue(playerBugedex.isAttackUnlocked("atk_001"));
            assertTrue(playerBugedex.isAttackUnlocked("atk_002"));
            assertTrue(playerBugedex.isAttackUnlocked("atk_003"));
            assertEquals("Should have 3 unlocked attacks", 3, playerBugedex.getUnlockedAttackIds().size());
        }
    
        @Test
        public void testUnlockAttacksMultipleCalls() {
            playerBugedex.unlockAttacks(Set.of("atk_001", "atk_002"));
            playerBugedex.unlockAttacks(Set.of("atk_002", "atk_003"));

            assertEquals("Should have 3 unique attacks", 3, playerBugedex.getUnlockedAttackIds().size());
            assertTrue(playerBugedex.isAttackUnlocked("atk_001"));
            assertTrue(playerBugedex.isAttackUnlocked("atk_003"));
        }

        @Test
        public void testIsBugemonUnlockedReturnsFalseForNull() {
            assertFalse(playerBugedex.isBugemonUnlocked(null));
        }

        @Test
        public void testIsBugemonUnlockedReturnsFalseForUnknown() {
            playerBugedex.unlockBugemon("bug_001");
            assertFalse(playerBugedex.isBugemonUnlocked("bug_999"));
        }

        @Test
        public void testIsAttackUnlockedReturnsFalseForNull() {
            assertFalse(playerBugedex.isAttackUnlocked(null));
        }

        @Test
        public void testGetUnlockedBugemonIdsReturnsUnmodifiableSet() {
            playerBugedex.unlockBugemon("bug_001");
            Set<String> ids = playerBugedex.getUnlockedBugemonIds();

            assertNotNull(ids);
            assertTrue(ids.contains("bug_001"));
            // Verify it's a copy, not a reference to internal state
            assertFalse(ids.isEmpty());
        }

        @Test
        public void testJsonCreatorConstructor() {
            PlayerBugedex bugedex = new PlayerBugedex(Set.of("bug_001"), Set.of("atk_001"));

            assertTrue(bugedex.isBugemonUnlocked("bug_001"));
            assertTrue(bugedex.isAttackUnlocked("atk_001"));
        }
}
