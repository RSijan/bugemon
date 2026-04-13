package ulb.models.team;

import org.junit.Test;
import ulb.models.Type;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;

import static org.junit.Assert.*;

public class TeamCompositionTest {

    String team_name_test = "team_name";
    Type type = Type.LITHO;

    /**
     * Helper method to create a test Bugemon.
     */
    private Bugemon createTestBugemon(String id, String name, int hp, int attack, int defense, int initiative, Type type, String sprite) {
        BugemonData data = new BugemonData(id, name, hp, attack, defense, initiative, type, sprite);
        return new Bugemon(data);
    }

    @Test
    public void testGetName() {
        Team team = new Team(team_name_test);

        assertEquals("Team should have the correct name", team_name_test, team.getName());
    }

    @Test
    public void testAddBugemon() {
        Team team = new Team(team_name_test);

        Bugemon testBugemon = createTestBugemon("test", "Testmon",  100, 50, 30, 20, Type.FLORA, "test_path.png");
        team.addBugemon(testBugemon);

        assertTrue("Bugemon should be correctly added to the team", team.teamContains(testBugemon));
    }


    @Test
    public void testRemoveBugemon() {
        Team team = new Team(team_name_test);

        Bugemon testBugemon = createTestBugemon("test", "Testmon",  100, 50, 30, 20, Type.FLORA, "test_path.png");
        team.addBugemon(testBugemon);
        team.removeBugemon(testBugemon);

        assertFalse("Bugemon should be correctly removed from the team", team.teamContains(testBugemon));
    }

    @Test
    public void testRemoveActiveBugemonSwitches() {
        Team team = new Team(team_name_test);

        Bugemon b1 = createTestBugemon("Test","A", 100, 50, 30, 20, Type.FLORA, "test.png");
        Bugemon b2 = createTestBugemon("Test","B", 100, 50, 30, 20, Type.FLORA, "test.png");

        team.addBugemon(b1);
        team.addBugemon(b2);

        team.removeBugemon(b1);

        assertEquals(b2, team.getActiveBugemon());
    }

    @Test
    public void testHasAliveBugemon() {
        Team team = new Team(team_name_test);

        Bugemon b1 = createTestBugemon("a", "A", 100, 50, 30, 20, Type.FLORA, "test.png");
        team.addBugemon(b1);

        assertTrue(team.hasAliveBugemon());

        b1.takeDamage(100);

        assertFalse(team.hasAliveBugemon());
    }

    @Test
    public void testSetActiveBugemonValid() {
        Team team = new Team(team_name_test);

        Bugemon b1 = createTestBugemon("a", "A", 100, 50, 30, 20, Type.FLORA, "test.png");
        Bugemon b2 = createTestBugemon("b", "B", 100, 50, 30, 20, Type.FLORA, "test.png");

        team.addBugemon(b1);
        team.addBugemon(b2);

        team.setActiveBugemon(b2);

        assertEquals(b2, team.getActiveBugemon());
    }

    @Test
    public void testAddBugemonTwice() {
        Team team = new Team(team_name_test);

        Bugemon testBugemon = createTestBugemon("test", "Testmon",  100, 50, 30, 20, Type.FLORA, "test_path.png");

        team.addBugemon(testBugemon);
        team.addBugemon(testBugemon);

        assertEquals("The same bugemon should not be added twice", team.getCurrentSize(), 1);
    }

    @Test
    public void testMaxComposition() {
        Team team = new Team(team_name_test);

        for (int i = 0; i < 6; i++) {
            Bugemon testBugemon = createTestBugemon("test" + i, "Testmon" + i, 100, 50, 30, 20, Type.FLORA, "test_path.png");
            team.addBugemon(testBugemon);
        }

        Bugemon testBugemon = createTestBugemon("test", "Testmon",  100, 50, 30, 20, Type.FLORA, "test_path.png");
        team.addBugemon(testBugemon);

        assertEquals("A team should not have more than 6 Bugemons", 6, team.getCurrentSize());
    }

    @Test
    public void testSwitchToRandomAliveReturnsAliveBugemon() {
        Team team = new Team(team_name_test);
        Bugemon b1 = createTestBugemon("test", "Testmon",  100, 50, 30, 20, Type.FLORA, "test_path.png");
        Bugemon b2 = createTestBugemon("test2", "Testmon2", 100, 50, 30, 20,  Type.FLORA,"test_path.png");

        team.addBugemon(b1);
        team.addBugemon(b2);

        Bugemon newActive = team.switchToRandomAlive();

        assertTrue(newActive == b1 || newActive == b2);
        assertTrue(newActive.isAlive());
    }

    @Test
    public void testFirstAddedBecomesActive() {
        Team team = new Team(team_name_test);
        Bugemon b1 = createTestBugemon("test", "Testmon", 100, 50, 30, 20, Type.FLORA, "test.png");
        Bugemon b2 = createTestBugemon("test2", "Testmon2", 100, 50, 30, 20, Type.FLORA, "test.png");

        team.addBugemon(b1);
        team.addBugemon(b2);

        assertEquals(b1, team.getActiveBugemon());
    }
}
