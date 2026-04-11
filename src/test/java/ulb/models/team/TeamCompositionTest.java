package ulb.models.team;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import ulb.models.bugemon.Bugemon;
import ulb.models.Type;
import org.junit.Test;

public class TeamCompositionTest {

    String team_name_test = "team_name";
    Type type =Type.LITHO;

    @Test
    public void testGetName() {
        Team team = new Team(team_name_test);

        assertEquals("Team should have the correct name", team_name_test, team.getName());
    }

    @Test
    public void testAddBugemon() {
        Team team = new Team(team_name_test);

        Bugemon testBugemon = new Bugemon("test", "Testmon",  100, 50, 30, 20, Type.FLORA, "test_path.png");
        team.addBugemon(testBugemon);

        assertTrue("Bugemon should be correctly added to the team", team.teamContains(testBugemon));
    }


    @Test
    public void testRemoveBugemon() {
        Team team = new Team(team_name_test);

        Bugemon testBugemon = new Bugemon("test", "Testmon",  100, 50, 30, 20, Type.FLORA, "test_path.png");
        team.addBugemon(testBugemon);
        team.removeBugemon(testBugemon);

        assertFalse("Bugemon should be correctly removed from the team", team.teamContains(testBugemon));
    }

    @Test
    public void testAddBugemonTwice() {
        Team team = new Team(team_name_test);

        Bugemon testBugemon = new Bugemon("test", "Testmon",  100, 50, 30, 20, Type.FLORA, "test_path.png");

        team.addBugemon(testBugemon);
        team.addBugemon(testBugemon);

        assertEquals("The same bugemon should not be added twice", team.getCurrentSize(), 1);
    }

    @Test
    public void testMaxComposition() {
        Team team = new Team(team_name_test);

        for (int i = 0; i < 6; i++) {
            Bugemon testBugemon = new Bugemon("test" + i, "Testmon" + i, 100, 50, 30, 20, Type.FLORA, "test_path.png");
            team.addBugemon(testBugemon);
        }

        Bugemon testBugemon = new Bugemon("test", "Testmon",  100, 50, 30, 20, Type.FLORA, "test_path.png");
        team.addBugemon(testBugemon);

        assertEquals("A team should not have more than 6 Bugemons", 6, team.getCurrentSize());
    }

    @Test
    public void testSwitchToRandomAlive() {
        Team team = new Team(team_name_test);
        Bugemon b1 = new Bugemon("test", "Testmon",  100, 50, 30, 20, Type.FLORA, "test_path.png");
        Bugemon b2 = new Bugemon("test2", "Testmon2", 100, 50, 30, 20,  Type.FLORA,"test_path.png");

        team.addBugemon(b1);
        team.addBugemon(b2);

        Bugemon newActive = team.switchToRandomAlive();

        assertEquals("Should switch to the other alive Bugemon", b2, newActive);
        assertEquals("The active Bugemon reference in Team should be updated", b2, team.getActiveBugemon());
    }
}
