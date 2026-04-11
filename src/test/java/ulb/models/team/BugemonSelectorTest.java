package ulb.models.team;

import ulb.models.bugemon.Bugemon;
import ulb.models.Type;
import org.junit.Test;

import static org.junit.Assert.*;


public class BugemonSelectorTest {

    private BugemonSelector createSelector() {
        return new BugemonSelector();
    }

    @Test
    public void testSelectUnavailableBugemonReturnsFalse() {
        BugemonSelector selector = createSelector();
        Bugemon bug = new Bugemon("X", 100, 10, 10, 10, Type.FLORA, "x.png");

        boolean result = selector.selectBugemon(bug);

        assertFalse(result);
        assertEquals("An unavailable bugemon can not be selected!", 0, selector.getCurrentTeam().getCurrentSize());
    }

    @Test
    public void testAvailableBugemonListCanBeEmpty() {
        BugemonSelector selector = createSelector();

        assertNotNull(selector.getAvailableBugemons());
        assertTrue("Selector should not crash if no bugemon is currently selectable", selector.getAvailableBugemons().size() >= 0);
    }

    @Test
    public void testSelectAndUnselectUnavailableBugemonKeepsTeamEmpty() {
        BugemonSelector selector = createSelector();
        Bugemon bug = new Bugemon("X", 100, 10, 10, 10, Type.FLORA, "x.png");

        assertFalse(selector.selectBugemon(bug));
        selector.unselectBugemon(bug);

        assertEquals(0, selector.getCurrentTeam().getCurrentSize());
    }

    @Test
    public void testSelectUnavailableBugemon() {
        BugemonSelector selector = new BugemonSelector();
        Bugemon testBugemon = new Bugemon("test", "Testmon", 100, 50, 30, 20, Type.FLORA, "test_path.png");

        selector.selectBugemon(testBugemon);
    public void testIsSelectedReturnsFalseForUnavailableBugemon() {
        BugemonSelector selector = createSelector();
        Bugemon bug = new Bugemon("X", 100, 10, 10, 10, Type.FLORA, "x.png");

        assertFalse(selector.isSelected(bug));
    }

    @Test
    public void testResetClearsTeam() {
        BugemonSelector selector = createSelector();

        selector.reset();

        assertEquals(0, selector.getCurrentTeam().getCurrentSize());
        assertNotNull(selector.getAvailableBugemons());
    }
}

