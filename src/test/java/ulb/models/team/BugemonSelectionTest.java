package ulb.models.team;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;


public class BugemonSelectionTest {

    String team_name_test = "team_name";
    BugemonType testType = BugemonType.LITHO;

    @Test
    public void testSelectUnavailableBugemon() {
        List<Bugemon> empty_bugedex = new ArrayList<>();
        BugemonSelection selector = new BugemonSelection(empty_bugedex);
        Bugemon testBugemon = new Bugemon("Testmon", 100, 50, 30, 20, testType, "test_path.png");

        selector.selectBugemon(testBugemon);

        assertEquals("An unavailable bugemon can not be selected!", selector.getCurrentTeam().getCurrentSize(), 0);
    }

}

