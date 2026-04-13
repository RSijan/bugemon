package ulb.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import ulb.annotations.TeamFileName;
import ulb.exceptions.TeamSaveException;
import ulb.models.team.SavedTeam;
import ulb.utils.Log;
import ulb.utils.SystemUtils;

import java.io.FileOutputStream;
import java.io.IOException;

/**
 * This service manages saving and loading the player's teams.
 */
@Singleton
public class TeamManagerService {
    private static final Log LOG = new Log(TeamManagerService.class);
    private final String teamFileName;
    private final ObservableList<SavedTeam> teams;

    @Inject
    public TeamManagerService(@TeamFileName String teamFileName) throws IOException {
        this.teamFileName = teamFileName;
        teams = FXCollections.observableArrayList();

        // Load into the list
        var mapper = new ObjectMapper();
        try {
            SavedTeam[] buffer = mapper.readValue(SystemUtils.ensureSaveFile(teamFileName), SavedTeam[].class);
            teams.addAll(buffer);
        } catch (MismatchedInputException e) {
            LOG.error("Failed to decode teams file, defaulting to an empty list. File may have just been empty!", e);
        }

        teams.addListener(new TeamSaveListener(teams, teamFileName));
    }

    public ObservableList<SavedTeam> getTeams() {
        return teams;
    }

    public String getFileName() {
        return teamFileName;
    }

    private record TeamSaveListener(ObservableList<SavedTeam> teams, String teamFileName) implements ListChangeListener<SavedTeam> {
        @Override
            public void onChanged(Change<? extends SavedTeam> ignored) {
                try (var file = new FileOutputStream(SystemUtils.ensureSaveFile(teamFileName))) {
                    var mapper = new ObjectMapper();
                    file.write(mapper.writeValueAsBytes(teams));
                } catch (IOException e) {
                    throw new TeamSaveException(e);
                }
            }
        }
}