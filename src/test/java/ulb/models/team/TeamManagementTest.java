package ulb.models.team;

import org.junit.Test;
import ulb.models.Type;
import ulb.models.bugemon.Bugemon;
import ulb.models.bugemon.BugemonData;

import java.util.List;

import static org.junit.Assert.*;
public class TeamManagementTest {

    private Bugemon createBugemon(String id, String name) {
        return new Bugemon(new BugemonData(id, name, 100, 50, 30, 20, Type.FLORA, "test.png"));
    }

    @Test
    public void testSaveTeamNameIsCorrect() {
        Team team = new Team("test");
        Bugemon b1 = createBugemon("id-001", "Testmon1");
        team.addBugemon(b1);

        SavedTeam result = team.toSavedTeam("MonEquipe");

        assertEquals("MonEquipe", result.name());
    }

    @Test
    public void testSaveTeams() {
        Team team = new Team("test");
        Bugemon b1 = createBugemon("id-001", "Testmon1");
        Bugemon b2 = createBugemon("id-002", "Testmon2");
        team.addBugemon(b1);
        team.addBugemon(b2);

        SavedTeam result = team.toSavedTeam("MonEquipe");

        assertEquals(List.of("id-001", "id-002"), result.bugemonIds());
    }

    @Test
    public void testSaveTeamDoesNotStoreDuplicateIds() {
        Team team = new Team("test");
        Bugemon b1 = createBugemon("id-001", "Testmon1");
        team.addBugemon(b1);
        team.addBugemon(b1);

        SavedTeam result = team.toSavedTeam("MonEquipe");

        assertEquals(1, result.bugemonIds().size());
    }


    @Test
    public void testSaveTeamPreservesOrderOfBugemons() {
        Team team = new Team("test");
        Bugemon b1 = createBugemon("id-001", "Testmon1");
        Bugemon b2 = createBugemon("id-002", "Testmon2");
        Bugemon b3 = createBugemon("id-003", "Testmon3");
        team.addBugemon(b1);
        team.addBugemon(b2);
        team.addBugemon(b3);

        SavedTeam result = team.toSavedTeam("MonEquipe");

        assertEquals(List.of("id-001", "id-002", "id-003"), result.bugemonIds());
    }
}