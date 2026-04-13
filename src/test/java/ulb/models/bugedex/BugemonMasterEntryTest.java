package ulb.models.bugedex;

import ulb.models.Type;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class BugemonMasterEntryTest {

    private BugemonStats stats;
    private String spriteFileName;

    @Before
    public void setUp() {
        stats = new BugemonStats(100, 50, 40, 60);
        spriteFileName = "florachu.png";
    }

    @Test
    public void testConstructorWithAllParameters() {
        BugemonMasterEntry entry = new BugemonMasterEntry(
                "bug_001",
                "Florachu",
                Type.FLORA,
                stats,
                List.of("atk_001", "atk_002"),
                spriteFileName,
                true);

        assertEquals("bug_001", entry.getId());
        assertEquals("Florachu", entry.getName());
        assertEquals(Type.FLORA, entry.getType());
        assertEquals(100, entry.getHp());
        assertEquals(50, entry.getAttack());
        assertEquals(40, entry.getDefense());
        assertEquals(60, entry.getInitiative());
        assertEquals(List.of("atk_001", "atk_002"), entry.getAttackIds());
        assertEquals(spriteFileName, entry.getSprite());
        assertTrue(entry.isStarter());
    }

    @Test
    public void testStatsGetters() {
        BugemonMasterEntry entry = new BugemonMasterEntry(
                "bug_002",
                "Exceflam",
                Type.PYRO,
                stats,
                List.of(),
                spriteFileName,
                true);

        assertEquals(100, entry.getHp());
        assertEquals(50, entry.getAttack());
        assertEquals(40, entry.getDefense());
        assertEquals(60, entry.getInitiative());
    }

    @Test
    public void testNonStarterBugemon() {
        BugemonMasterEntry entry = new BugemonMasterEntry(
                "bug_999",
                "Legendarymon",
                Type.FLORA,
                stats,
                List.of(),
                spriteFileName,
                false);

        assertFalse(entry.isStarter());
    }

    @Test
    public void testEmptyAttackList() {
        BugemonMasterEntry entry = new BugemonMasterEntry(
                "bug_003",
                "Babymon",
                Type.FLORA,
                stats,
                List.of(),
                spriteFileName,
                false);

        assertTrue(entry.getAttackIds().isEmpty());
    }

    @Test
    public void testMultipleAttacks() {
        List<String> attacks = List.of("atk_001", "atk_002", "atk_003", "atk_004");

        BugemonMasterEntry entry = new BugemonMasterEntry(
                "bug_004",
                "Powermon",
                Type.FLORA,
                stats,
                attacks,
                spriteFileName,
                false);

        assertEquals(4, entry.getAttackIds().size());
        assertTrue(entry.getAttackIds().contains("atk_001"));
        assertTrue(entry.getAttackIds().contains("atk_004"));
    }

    @Test
    public void testDifferentTypes() {
        for (Type type : Type.values()) {
            BugemonMasterEntry entry = new BugemonMasterEntry(
                    "bug_type_" + type.name(),
                    type.name() + "mon",
                    type,
                    stats,
                    List.of(),
                    spriteFileName,
                    false);

            assertEquals(type, entry.getType());
        }
    }

    @Test
    public void testIdNotNull() {
        BugemonMasterEntry entry = new BugemonMasterEntry(
                "bug_test",
                "Testmon",
                Type.FLORA,
                stats,
                List.of(),
                spriteFileName,
                false);

        assertNotNull(entry.getId());
        assertFalse(entry.getId().isEmpty());
    }

    @Test
    public void testNameNotNull() {
        BugemonMasterEntry entry = new BugemonMasterEntry(
                "bug_test",
                "Testmon",
                Type.FLORA,
                stats,
                List.of(),
                spriteFileName,
                false);

        assertNotNull(entry.getName());
        assertFalse(entry.getName().isEmpty());
    }

    @Test
    public void testSpriteUrlNotNull() {
        BugemonMasterEntry entry = new BugemonMasterEntry(
                "bug_test",
                "Testmon",
                Type.FLORA,
                stats,
                List.of(),
                spriteFileName,
                false);

        assertNotNull(entry.getSprite());
    }
}