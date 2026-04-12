package ulb.models.team;

import java.util.List;

public record SavedTeam(String name, List<String> bugemonIds) {
    public SavedTeam withNewBugemon(List<String> newIds) {
        return new SavedTeam(name, newIds);
    }
}
