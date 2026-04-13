package ulb.models.team;

import ulb.models.Type;
import org.junit.Test;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;

import static org.junit.Assert.*;


public class BugemonSelectorTest {

    private Bugemon createBugemon(String id, String name) {
        return new Bugemon(new BugemonData(id, name, 100, 10, 10, 10, Type.FLORA, "x.png"));
    }

    private BugemonSelector createSelector() {
        return new BugemonSelector();
    }

    @Test
    public void testSelectUnavailableBugemonReturnsFalse() {
        BugemonSelector selector = createSelector();
        Bugemon bug = createBugemon("Test", "X");

        boolean result = selector.selectBugemon(bug);

        assertFalse(result);
        assertEquals("An unavailable bugemon can not be selected!", 0, selector.getCurrentTeam().getCurrentSize());
    }

    @Test
    public void testAvailableBugemonListCanBeEmpty() {
        BugemonSelector selector = createSelector();

        assertNotNull(selector.getAvailableBugemons());
        assertNotNull("Selector should not crash if no bugemon is currently selectable", selector.getAvailableBugemons());
    }

    @Test
    public void testSelectAndUnselectUnavailableBugemonKeepsTeamEmpty() {
        BugemonSelector selector = createSelector();
        Bugemon bug = createBugemon("Test", "X");

        assertFalse(selector.selectBugemon(bug));
        selector.unselectBugemon(bug);

        assertEquals(0, selector.getCurrentTeam().getCurrentSize());
    }

    @Test
    public void testSelectUnavailableBugemon() {
        BugemonSelector selector = new BugemonSelector();
        Bugemon testBugemon = createBugemon("test", "Testmon");

        selector.selectBugemon(testBugemon);

        assertFalse(selector.isSelected(testBugemon));
    }

    @Test
    public void testResetClearsTeam() {
        BugemonSelector selector = createSelector();

        selector.reset();

        assertEquals(0, selector.getCurrentTeam().getCurrentSize());
        assertNotNull(selector.getAvailableBugemons());
    }
}

