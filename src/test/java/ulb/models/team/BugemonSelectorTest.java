package ulb.models.team;

import static org.junit.Assert.assertEquals;

import ulb.models.bugemon.Bugemon;
import ulb.models.Type;
import org.junit.Test;



public class BugemonSelectorTest {

    String team_name_test = "team_name";
    Type testType = Type.LITHO;

    @Test
    public void testSelectUnavailableBugemon() {
        BugemonSelector selector = new BugemonSelector();
        Bugemon testBugemon = new Bugemon("test", "Testmon", 100, 50, 30, 20, Type.FLORA, "test_path.png");

        selector.selectBugemon(testBugemon);

        assertEquals("An unavailable bugemon can not be selected!", selector.getCurrentTeam().getCurrentSize(), 0);
    }

}

