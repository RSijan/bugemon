package ulb.models.bugedex;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.HashSet;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;

/**
 * Player unlock state for Bugedex.
 */
public class PlayerBugedex {

    private final Set<String> unlockedBugemonIds;
    private final Set<String> unlockedAttackIds;

    public PlayerBugedex() {
        this(null, null);
    }

    @JsonCreator
    public PlayerBugedex(
        @JsonProperty("unlockedBugemonIds") Set<String> unlockedBugemonIds,
        @JsonProperty("unlockedAttackIds") Set<String> unlockedAttackIds
    ) {
        this.unlockedBugemonIds = new HashSet<>(Objects.requireNonNullElse(unlockedBugemonIds, Set.of()));
        this.unlockedAttackIds = new HashSet<>(Objects.requireNonNullElse(unlockedAttackIds, Set.of()));
    }

    public boolean unlockBugemon(final String bugemonId) {
        if (bugemonId == null || bugemonId.isBlank()) {
            return false;
        }
        return unlockedBugemonIds.add(bugemonId);
    }

    public boolean unlockAttacks(final Collection<String> attackIds) {
        if (attackIds == null || attackIds.isEmpty()) {
            return false;
        }

        boolean changed = false;
        for (String id : attackIds) {
            if (id != null && !id.isBlank()) {
                changed |= unlockedAttackIds.add(id);
            }
        }
        return changed;
    }

    public boolean isBugemonUnlocked(final String bugemonId) {
        return bugemonId != null && unlockedBugemonIds.contains(bugemonId);
    }

    public boolean isAttackUnlocked(final String attackId) {
        return attackId != null && unlockedAttackIds.contains(attackId);
    }

    public Set<String> getUnlockedBugemonIds() {
        return Collections.unmodifiableSet(unlockedBugemonIds);
    }

    public Set<String> getUnlockedAttackIds() {
        return Collections.unmodifiableSet(unlockedAttackIds);
    }
}