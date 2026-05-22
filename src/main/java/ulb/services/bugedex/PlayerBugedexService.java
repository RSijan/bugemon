package ulb.services.bugedex;

import java.util.List;
import java.util.Set;

import ulb.models.bugedex.PlayerBugedex;
import ulb.models.bugedex.BugemonMasterEntry;

import com.google.inject.Inject;
import com.google.inject.Singleton;

import ulb.repositories.PlayerBugedexRepository;

/**
 * Service that manages player Bugedex unlock state.
 */
@Singleton
public class PlayerBugedexService {
    private final PlayerBugedexRepository repository;
    private PlayerBugedex playerBugedex;

    private PlayerBugedex loadPlayerBugedex() {
        return repository.load().orElseGet(PlayerBugedex::new);
    }

    @Inject
    public PlayerBugedexService(final PlayerBugedexRepository repository) {
        this.repository = repository;
        this.playerBugedex = loadPlayerBugedex();
    }

    /**
     * Initializes starter unlocks and ensures all current starter entries are unlocked.
     * <p>
     * This method is called at application startup to unlock starter Bugemons.
     * It ensures that if new starters are added to the game after the initial run,
     * they will be automatically unlocked on the next app restart.
     * </p>
     *
     * @param starterEntries starter entries to unlock
     */
    public void initializeIfMissing(final List<BugemonMasterEntry> starterEntries) {
        boolean changed = false;

        for (BugemonMasterEntry entry : starterEntries) {
            if (!playerBugedex.isBugemonUnlocked(entry.getId())) {
                playerBugedex.unlockBugemon(entry.getId());
                playerBugedex.unlockAttacks(entry.getAttackIds());
                changed = true;
            }
        }

        if (changed) {
            repository.save(playerBugedex);
        }
    }

    /**
     * Unlocks a Bugemon and all attacks linked to it.
     *
     * @param entry master entry of the defeated/unlocked Bugemon
     * @return true if progress changed and was persisted
     */
    public boolean unlockBugemon(final BugemonMasterEntry entry) {
        final boolean bugemonChanged = playerBugedex.unlockBugemon(entry.getId());
        final boolean attacksChanged = playerBugedex.unlockAttacks(entry.getAttackIds());

        if (bugemonChanged || attacksChanged) {
            repository.save(playerBugedex);
            return true;
        }
        return false;
    }

    /**
     * Checks whether an attack id is unlocked.
     *
     * @param attackId attack id
     * @return true if unlocked
     */
    public boolean isAttackUnlocked(final String attackId) {
        return playerBugedex.isAttackUnlocked(attackId);
    }

    /**
     * Persists current in-memory Bugedex state.
     */
    public void save() {
        repository.save(playerBugedex);
    }

    /**
     * @return unlocked Bugemon ids
     */
    public Set<String> getUnlockedBugemonIds() {
        return playerBugedex.getUnlockedBugemonIds();
    }

    /**
     * @return unlocked attack ids
     */
    public Set<String> getUnlockedAttackIds() {
        return playerBugedex.getUnlockedAttackIds();
    }
}
