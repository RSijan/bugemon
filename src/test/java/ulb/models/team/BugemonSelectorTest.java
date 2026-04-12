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
        Bugemon bug = new Bugemon("x", "X", 100, 10, 10, 10, Type.FLORA, "x.png");

        boolean result = selector.selectBugemon(bug);

        assertFalse(result);
        assertEquals("An unavailable bugemon can not be selected!", 0, selector.getCurrentTeam().getCurrentSize());
    }

    @Test
    public void testSelectAvailableBugemonAddsToTeam() {
        BugemonSelector selector = createSelector();

        Bugemon bug = selector.getAvailableBugemons().get(0);

        boolean result = selector.selectBugemon(bug);

        assertTrue(result);
        assertTrue(selector.getCurrentTeam().teamContains(bug));
    }

    @Test
    public void testUnselectBugemonRemovesFromTeam() {
        BugemonSelector selector = createSelector();
        Bugemon bug = selector.getAvailableBugemons().get(0);

        selector.selectBugemon(bug);
        selector.unselectBugemon(bug);

        assertFalse(selector.getCurrentTeam().teamContains(bug));
    }

    @Test
    public void testIsSelectedReturnsCorrectValue() {
        BugemonSelector selector = createSelector();
        Bugemon bug = selector.getAvailableBugemons().get(0);

        selector.selectBugemon(bug);

        assertTrue(selector.isSelected(bug));
    }

    @Test
    public void testResetClearsTeam() {
        BugemonSelector selector = createSelector();
        Bugemon bug = selector.getAvailableBugemons().get(0);

        selector.selectBugemon(bug);
        selector.reset();

        assertEquals(0, selector.getCurrentTeam().getCurrentSize());
    }
}

