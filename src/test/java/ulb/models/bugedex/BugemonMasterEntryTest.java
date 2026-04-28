package ulb.models.bugedex;

import ulb.models.Type;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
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
    public void testShouldCreateValidEntry() {
        List<String> attacks = List.of("atk_001", "atk_002");

        BugemonMasterEntry entry = new BugemonMasterEntry(
                "bug_001",
                "Florachu",
                Type.FLORA,
                stats,
                attacks,
                spriteFileName,
                true);

        assertEquals("bug_001", entry.getId());
        assertEquals("Florachu", entry.getName());
        assertEquals(Type.FLORA, entry.getType());
        assertEquals(100, entry.getHp());
        assertEquals(50, entry.getAttack());
        assertEquals(40, entry.getDefense());
        assertEquals(60, entry.getInitiative());
        assertEquals(attacks, entry.getAttackIds());
        assertEquals(spriteFileName, entry.getSprite());
        assertTrue(entry.isStarter());
    }

    @Test
    public void testShouldHandleEmptyAttackList() {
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
    public void testShouldSupportAllTypes() {
        for (Type type : Type.values()) {
            BugemonMasterEntry entry = new BugemonMasterEntry(
                    "id",
                    "name",
                    type,
                    stats,
                    List.of(),
                    spriteFileName,
                    false);

            assertEquals(type, entry.getType());
        }
    }

    @Test
    public void testShouldReturnUnmodifiableAttackList() {
        BugemonMasterEntry entry = new BugemonMasterEntry(
                "bug_001",
                "Florachu",
                Type.FLORA,
                stats,
                List.of("atk_001"),
                spriteFileName,
                true);

        List<String> attacks = entry.getAttackIds();

        assertThrows(UnsupportedOperationException.class, () -> {
            attacks.add("atk_999");
        });
    }

    @Test
    public void testShouldNotBeAffectedByExternalListModification() {
        List<String> attacks = new ArrayList<>();
        attacks.add("atk_001");

        BugemonMasterEntry entry = new BugemonMasterEntry(
                "bug_001",
                "Florachu",
                Type.FLORA,
                stats,
                attacks,
                spriteFileName,
                true);

        attacks.add("atk_999");

        assertEquals(1, entry.getAttackIds().size());
        assertFalse(entry.getAttackIds().contains("atk_999"));
    }

    @Test
    public void testShouldHandleMultipleAttacksCorrectly() {
        List<String> attacks = List.of("atk_001", "atk_002", "atk_003");

        BugemonMasterEntry entry = new BugemonMasterEntry(
                "bug_004",
                "Powermon",
                Type.FLORA,
                stats,
                attacks,
                spriteFileName,
                false);

        assertEquals(3, entry.getAttackIds().size());
        assertEquals(attacks, entry.getAttackIds());
    }

    @Test
    public void testShouldRespectStarterFlag() {
        BugemonMasterEntry starter = new BugemonMasterEntry(
                "bug_001",
                "Startermon",
                Type.FLORA,
                stats,
                List.of(),
                spriteFileName,
                true);

        BugemonMasterEntry nonStarter = new BugemonMasterEntry(
                "bug_002",
                "Wildmon",
                Type.FLORA,
                stats,
                List.of(),
                spriteFileName,
                false);

        assertTrue(starter.isStarter());
        assertFalse(nonStarter.isStarter());
    }
}