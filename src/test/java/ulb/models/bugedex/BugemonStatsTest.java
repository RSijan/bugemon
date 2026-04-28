package ulb.models.bugedex;

import org.junit.Test;

import static org.junit.Assert.*;

public class BugemonStatsTest {

    @Test
    public void testShouldCreateStatsCorrectly() {
        BugemonStats stats = new BugemonStats(100, 50, 40, 60);

        assertEquals(100, stats.hp());
        assertEquals(50, stats.attack());
        assertEquals(40, stats.defense());
        assertEquals(60, stats.initiative());
    }

    @Test
    public void testShouldHandleZeroValues() {
        BugemonStats stats = new BugemonStats(0, 0, 0, 0);

        assertEquals(0, stats.hp());
        assertEquals(0, stats.attack());
        assertEquals(0, stats.defense());
        assertEquals(0, stats.initiative());
    }

    @Test
    public void testShouldHandleHighValues() {
        BugemonStats stats = new BugemonStats(999, 999, 999, 999);

        assertEquals(999, stats.hp());
        assertEquals(999, stats.attack());
        assertEquals(999, stats.defense());
        assertEquals(999, stats.initiative());
    }
}