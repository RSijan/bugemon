package ulb.models.team;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonType;
import org.junit.Test;

import java.util.Random;

public class TeamCompositionTest {

    String team_name_test = "team_name";
    BugemonType testType = BugemonType.LITHO;

    @Test
    public void testGetName() {
        Team team = new Team(team_name_test);

        assertEquals("Team should have the correct name", team_name_test, team.getName());
    }

    @Test
    public void testAddBugemon() {
        Team team = new Team(team_name_test);

        Bugemon testBugemon = new Bugemon("Testmon", 100, 50, 30, 20, testType, "test_path.png" );
        team.addBugemon(testBugemon);

        assertTrue("Bugemon should be correctly added to the team", team.teamContains(testBugemon));
    }


    @Test
    public void testRemoveBugemon() {
        Team team = new Team(team_name_test);

        Bugemon testBugemon = new Bugemon("Testmon", 100, 50, 30, 20, testType, "test_path.png");
        team.addBugemon(testBugemon);
        team.removeBugemon(testBugemon);

        assertFalse("Bugemon should be correctly removed from the team", team.teamContains(testBugemon));
    }

    @Test
    public void testAddBugemonTwice() {
        Team team = new Team(team_name_test);

        Bugemon testBugemon = new Bugemon("Testmon", 100, 50, 30, 20, testType, "test_path.png");

        team.addBugemon(testBugemon);
        team.addBugemon(testBugemon);

        assertEquals("The same bugemon should not be added twice", team.getCurrentSize(), 1);
    }

    @Test
    public void testMaxComposition() {
        Team team = new Team(team_name_test);

        for (int i = 0; i < 6; i++) {
            Bugemon testBugemon = new Bugemon("Testmon" + i, 100, 50, 30, 20, testType, "test_path.png");
            team.addBugemon(testBugemon);
        }

        Bugemon testBugemon = new Bugemon("Testmon6", 100, 50, 30, 20, testType, "test_path.png");
        team.addBugemon(testBugemon);

        assertEquals("A team should not have more than 6 Bugemons", team.getCurrentSize(), 6);
    }

    @Test
    public void testSwitchToRandomAlive() {
        Team team = new Team(team_name_test);
        Bugemon b1 = new Bugemon("Testmon1", 100, 50, 30, 20, testType, "test_path.png");
        Bugemon b2 = new Bugemon("Testmon2", 100, 50, 30, 20, testType, "test_path.png");

        team.addBugemon(b1);
        team.addBugemon(b2);

        Random random = new Random();
        Bugemon newActive = team.switchToRandomAlive(random);

        assertEquals("Should switch to the other alive Bugemon", b2, newActive);
        assertEquals("The active Bugemon reference in Team should be updated", b2, team.getActiveBugemon());
    }
}
