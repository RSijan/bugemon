package ulb.services;

import com.google.common.collect.ImmutableList;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Provides;
import org.junit.Assert;
import org.junit.Test;
import ulb.annotations.TeamFileName;
import ulb.models.team.SavedTeam;
import ulb.utils.SystemUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.Random;

public class TeamManagerServiceTest {
    private Injector getInjector() {
        return Guice.createInjector(new AbstractModule() {
            @Override
            protected void configure() {
                super.configure();
            }

            @Provides
            @TeamFileName
            public String getFileName() {
                String safeDateTime = LocalDateTime.now().toString().replace(":", "-");
                return "teams-test-" + safeDateTime + "-" + new Random().nextInt() + ".json";
            }
        });
    }

    @Test
    public void fileIsCreated() {
        var srv = getInjector().getInstance(TeamManagerService.class);

        Assert.assertTrue(Files.exists(SystemUtils.getSaveFile(srv.getFileName())));
    }

    @Test
    public void fileGetsChangedWhenTeamAdded() throws IOException {
        var srv = getInjector().getInstance(TeamManagerService.class);
        var path = SystemUtils.getSaveFile(srv.getFileName());

        var initialContent = Files.readString(path);

        srv.getTeams().add(new SavedTeam("Sample team", ImmutableList.of()));

        var newContent = Files.readString(path);

        Assert.assertNotEquals(initialContent, newContent);
        System.out.println("Used " + path);
    }

    @Test
    public void fileGetsChangedWhenTeamRemoved() throws IOException {
        var srv = getInjector().getInstance(TeamManagerService.class);
        var path = SystemUtils.getSaveFile(srv.getFileName());

        srv.getTeams().add(new SavedTeam("Sample team", ImmutableList.of()));

        var initialContent = Files.readString(path);

        srv.getTeams().removeFirst();

        var newContent = Files.readString(path);

        Assert.assertNotEquals(initialContent, newContent);
        System.out.println("Used " + path);
    }

    @Test
    public void fileGetsChangedWhenTeamChanged() throws IOException {
        var srv = getInjector().getInstance(TeamManagerService.class);
        var path = SystemUtils.getSaveFile(srv.getFileName());

        // Static analysis seems to really hate this line but this is just what Java wants
        var team = new SavedTeam("Sample team", ImmutableList.of());

        srv.getTeams().add(team);

        var initialContent = Files.readString(path);

        srv.getTeams().set(0, team.withNewBugemon(ImmutableList.of("test")));

        var newContent = Files.readString(path);

        Assert.assertNotEquals(initialContent, newContent);
        System.out.println("Used " + path);
    }

    @Test
    public void fileIsUnchangedOtherwise() throws IOException {
        var srv = getInjector().getInstance(TeamManagerService.class);
        var path = SystemUtils.getSaveFile(srv.getFileName());

        srv.getTeams().add(new SavedTeam("Sample team", ImmutableList.of()));

        var initialContent = Files.readString(path);
        var newContent = Files.readString(path);

        Assert.assertEquals(initialContent, newContent);
        System.out.println("Used " + path);
    }
}