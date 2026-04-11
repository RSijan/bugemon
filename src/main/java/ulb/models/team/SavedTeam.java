package ulb.models.team;

import com.google.common.collect.ImmutableList;

public record SavedTeam(String name, ImmutableList<String> bugemonIds) {
    public SavedTeam withNewBugemon(ImmutableList<String> newIds) {
        return new SavedTeam(name, newIds);
    }
}
