package team.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import bugemon.model.Bugemon;
import bugemon.model.BugemonType;
import org.junit.Test;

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

        Bugemon testBugemon = new Bugemon("Testmon", 100, 50, 30, 20, testType);
        team.addBugemon(testBugemon);

        assertTrue("Bugemon should be correctly added to the team!", team.teamContains(testBugemon));
    }


    @Test
    public void testRemoveBugemon() {
        Team team = new Team(team_name_test);

        Bugemon testBugemon = new Bugemon("Testmon", 100, 50, 30, 20, testType);
        team.addBugemon(testBugemon);
        team.removeBugemon(testBugemon);

        assertFalse("Bugemon should be correctly removed from the team!", team.teamContains(testBugemon));
    }

    @Test
    public void testAddBugemonTwice() {
        Team team = new Team(team_name_test);

        Bugemon testBugemon = new Bugemon("Testmon", 100, 50, 30, 20, testType);

        team.addBugemon(testBugemon);
        team.addBugemon(testBugemon);

        assertEquals("The same bugemon should not be added twice!", team.getCurrentSize(), 1);
    }

    @Test
    public void testMaxComposition() {
        Team team = new Team(team_name_test);

        for (int i = 0; i < 6; i++) {
            Bugemon testBugemon = new Bugemon("Testmon" + i, 100, 50, 30, 20, testType);
            team.addBugemon(testBugemon);
        }

        Bugemon testBugemon = new Bugemon("Testmon6", 100, 50, 30, 20, testType);
        team.addBugemon(testBugemon);

        assertEquals("A team should not have more than 6 Bugemons!", team.getCurrentSize(), 6);
    }
}
