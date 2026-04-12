package ulb.exceptions;

public class TeamNotFoundException extends RuntimeException {
    final String teamName;

    public TeamNotFoundException(String teamName) {
        this.teamName = teamName;
    }

    @Override
    public String getMessage() {
        return "Team '" + teamName + "' not found.";
    }

    public String getTeamName() {
        return teamName;
    }
}
