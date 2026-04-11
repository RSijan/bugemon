package ulb.models.bugedex;

import org.junit.Test;

import static org.junit.Assert.*;

public class BugemonStatsTest {

    @Test
    public void testRecordCreation() {
        BugemonStats stats = new BugemonStats(100, 50, 40, 60);

        assertEquals(100, stats.hp());
        assertEquals(50, stats.attack());
        assertEquals(40, stats.defense());
        assertEquals(60, stats.initiative());
    }

    @Test
    public void testRecordEquality() {
        BugemonStats stats1 = new BugemonStats(100, 50, 40, 60);
        BugemonStats stats2 = new BugemonStats(100, 50, 40, 60);

        assertEquals(stats1, stats2);
    }

    @Test
    public void testRecordInequalityDifferentHp() {
        BugemonStats stats1 = new BugemonStats(100, 50, 40, 60);
        BugemonStats stats2 = new BugemonStats(99, 50, 40, 60);

        assertNotEquals(stats1, stats2);
    }

    @Test
    public void testRecordInequalityDifferentAttack() {
        BugemonStats stats1 = new BugemonStats(100, 50, 40, 60);
        BugemonStats stats2 = new BugemonStats(100, 51, 40, 60);

        assertNotEquals(stats1, stats2);
    }

    @Test
    public void testRecordInequalityDifferentDefense() {
        BugemonStats stats1 = new BugemonStats(100, 50, 40, 60);
        BugemonStats stats2 = new BugemonStats(100, 50, 41, 60);

        assertNotEquals(stats1, stats2);
    }

    @Test
    public void testRecordInequalityDifferentInitiative() {
        BugemonStats stats1 = new BugemonStats(100, 50, 40, 60);
        BugemonStats stats2 = new BugemonStats(100, 50, 40, 61);

        assertNotEquals(stats1, stats2);
    }

    @Test
    public void testRecordHashCode() {
        BugemonStats stats1 = new BugemonStats(100, 50, 40, 60);
        BugemonStats stats2 = new BugemonStats(100, 50, 40, 60);

        assertEquals(stats1.hashCode(), stats2.hashCode());
    }

    @Test
    public void testRecordToString() {
        BugemonStats stats = new BugemonStats(100, 50, 40, 60);

        String str = stats.toString();
        assertNotNull(str);
        assertTrue(str.contains("100"));
        assertTrue(str.contains("50"));
        assertTrue(str.contains("40"));
        assertTrue(str.contains("60"));
    }

    @Test
    public void testZeroValues() {
        BugemonStats stats = new BugemonStats(0, 0, 0, 0);

        assertEquals(0, stats.hp());
        assertEquals(0, stats.attack());
        assertEquals(0, stats.defense());
        assertEquals(0, stats.initiative());
    }

    @Test
    public void testHighValues() {
        BugemonStats stats = new BugemonStats(999, 999, 999, 999);

        assertEquals(999, stats.hp());
        assertEquals(999, stats.attack());
        assertEquals(999, stats.defense());
        assertEquals(999, stats.initiative());
    }
}