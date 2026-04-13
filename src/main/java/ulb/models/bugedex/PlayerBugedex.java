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

    /**
     * Creates an empty player Bugedex.
     */
    public PlayerBugedex() {
        this(null, null);
    }

    /**
     * Creates a player Bugedex from persisted unlock sets.
     */
    @JsonCreator
    public PlayerBugedex(
        @JsonProperty("unlockedBugemonIds") Set<String> unlockedBugemonIds,
        @JsonProperty("unlockedAttackIds") Set<String> unlockedAttackIds
    ) {
        this.unlockedBugemonIds = new HashSet<>(Objects.requireNonNullElse(unlockedBugemonIds, Set.of()));
        this.unlockedAttackIds = new HashSet<>(Objects.requireNonNullElse(unlockedAttackIds, Set.of()));
    }

    /**
     * Unlocks a Bugemon id.
     *
     * @param bugemonId Bugemon id to unlock
     * @return true if the set changed
     */
    public boolean unlockBugemon(final String bugemonId) {
        if (bugemonId == null || bugemonId.isBlank()) {
            return false;
        }
        return unlockedBugemonIds.add(bugemonId);
    }

    /**
     * Unlocks multiple attack ids.
     *
     * @param attackIds attack ids to unlock
     * @return true if at least one id was added
     */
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

    /**
     * Checks whether a Bugemon id is unlocked.
     *
     * @param bugemonId Bugemon id
     * @return true if unlocked
     */
    public boolean isBugemonUnlocked(final String bugemonId) {
        return bugemonId != null && unlockedBugemonIds.contains(bugemonId);
    }

    /**
     * Checks whether an attack id is unlocked.
     *
     * @param attackId attack id
     * @return true if unlocked
     */
    public boolean isAttackUnlocked(final String attackId) {
        return attackId != null && unlockedAttackIds.contains(attackId);
    }

    /**
     * @return unlocked Bugemon ids as an unmodifiable set
     */
    public Set<String> getUnlockedBugemonIds() {
        return Collections.unmodifiableSet(unlockedBugemonIds);
    }

    /**
     * @return unlocked attack ids as an unmodifiable set
     */
    public Set<String> getUnlockedAttackIds() {
        return Collections.unmodifiableSet(unlockedAttackIds);
    }
}