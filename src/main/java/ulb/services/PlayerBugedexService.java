package ulb.services;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import ulb.models.bugedex.PlayerBugedex;
import ulb.models.bugedex.BugemonMasterEntry;

import com.google.inject.Inject;
import com.google.inject.Singleton;

import ulb.repositories.PlayerBugedexRepository;

/*
 * Service for managing player's Bugedex state, including loading/saving progress and unlocking new entries.
 */
@Singleton
public class PlayerBugedexService {
    private final PlayerBugedexRepository repository;
    private PlayerBugedex playerBugedex;

    @Inject
    public PlayerBugedexService(final PlayerBugedexRepository repository) {
        this.repository = repository;
        this.playerBugedex = repository.load().orElseGet(PlayerBugedex::new);
    }

    public void initializeIfMissing(final List<BugemonMasterEntry> starterEntries) {
        // If already initialized, keep existing progress
        if (!playerBugedex.getUnlockedBugemonIds().isEmpty()) {
            return;
        }

        for (BugemonMasterEntry entry : starterEntries) {
            playerBugedex.unlockBugemon(entry.getId());
            playerBugedex.unlockAttacks(entry.getAttackIds());
        }
        repository.save(playerBugedex);
    }

    public boolean unlockBugemon(final BugemonMasterEntry entry) {
        final boolean bugemonChanged = playerBugedex.unlockBugemon(entry.getId());
        final boolean attacksChanged = playerBugedex.unlockAttacks(entry.getAttackIds());

        if (bugemonChanged || attacksChanged) {
            repository.save(playerBugedex);
            return true;
        }
        return false;
    }

    public Set<String> getUnlockedBugemonIds() {
        return playerBugedex.getUnlockedBugemonIds();
    }

    public Set<String> getUnlockedAttackIds() {
        return playerBugedex.getUnlockedAttackIds();
    }

    public boolean isAttackUnlocked(final String attackId) {
        return playerBugedex.isAttackUnlocked(attackId);
    }

    public void save() {
        repository.save(playerBugedex);
    }
}
