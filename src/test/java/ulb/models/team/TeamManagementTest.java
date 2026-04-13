package ulb.models.team;

import org.junit.Test;
import ulb.models.Type;
import ulb.models.bugemon.Bugemon;

import java.util.List;

import static org.junit.Assert.*;
public class TeamManagementTest {

    @Test
    public void testSaveTeamNameIsCorrect() {
        Team team = new Team("test");
        Bugemon b1 = new Bugemon("id-001", "Testmon1", 100, 50, 30, 20, Type.FLORA, "test.png");
        team.addBugemon(b1);

        SavedTeam result = team.toSavedTeam("MonEquipe");

        assertEquals("MonEquipe", result.name());
    }

    @Test
    public void testSaveTeams() {
        Team team = new Team("test");
        Bugemon b1 = new Bugemon("id-001", "Testmon1", 100, 50, 30, 20, Type.FLORA, "test.png");
        Bugemon b2 = new Bugemon("id-002", "Testmon2", 100, 50, 30, 20, Type.FLORA, "test.png");
        team.addBugemon(b1);
        team.addBugemon(b2);

        SavedTeam result = team.toSavedTeam("MonEquipe");

        assertEquals(List.of("id-001", "id-002"), result.bugemonIds());
    }

    @Test
    public void testSaveTeamDoesNotStoreDuplicateIds() {
        Team team = new Team("test");
        Bugemon b1 = new Bugemon("id-001", "Testmon1", 100, 50, 30, 20, Type.FLORA, "test.png");
        team.addBugemon(b1);
        team.addBugemon(b1);

        SavedTeam result = team.toSavedTeam("MonEquipe");

        assertEquals(1, result.bugemonIds().size());
    }


    @Test
    public void testSaveTeamPreservesOrderOfBugemons() {
        Team team = new Team("test");
        Bugemon b1 = new Bugemon("id-001", "Testmon1", 100, 50, 30, 20, Type.FLORA, "test.png");
        Bugemon b2 = new Bugemon("id-002", "Testmon2", 100, 50, 30, 20, Type.FLORA, "test.png");
        Bugemon b3 = new Bugemon("id-003", "Testmon3", 100, 50, 30, 20, Type.FLORA, "test.png");
        team.addBugemon(b1);
        team.addBugemon(b2);
        team.addBugemon(b3);

        SavedTeam result = team.toSavedTeam("MonEquipe");

        assertEquals(List.of("id-001", "id-002", "id-003"), result.bugemonIds());
    }
}