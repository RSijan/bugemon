package ulb.models.bugedex;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Player unlock state for Bugedex.
 */
public class PlayerBugedex {

    private final Set<String> unlockedBugemonIds;
    private final Set<String> unlockedAttackIds;

    public PlayerBugedex() {
        this.unlockedBugemonIds = new HashSet<>();
        this.unlockedAttackIds = new HashSet<>();
    }

    public PlayerBugedex(final Collection<String> unlockedBugemonIds, final Collection<String> unlockedAttackIds) {
        this.unlockedBugemonIds = new HashSet<>(unlockedBugemonIds);
        this.unlockedAttackIds = new HashSet<>(unlockedAttackIds);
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