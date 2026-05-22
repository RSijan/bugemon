package ulb.services.bugedex;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.models.attack.Attack;
import ulb.models.bugedex.BugemonMasterEntry;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;
import ulb.services.AttackService;
import ulb.services.bugemon.BugemonService;

import java.net.URL;
import java.util.*;

/**
 * Orchestrates Bugedex-related gameplay logic.
 */
@Singleton
public class BugedexService {

    private final BugemonService bugemonService;
    private final PlayerBugedexService playerBugedexService;
    private final AttackService attackService;

    private void initializePlayerBugedex() {
        playerBugedexService.initializeIfMissing(bugemonService.getStarterMasterEntries());
    }

    @Inject
    public BugedexService(
        final BugemonService bugemonService,
        final PlayerBugedexService playerBugedexService,
        final AttackService attackService
    ) {
        this.bugemonService = bugemonService;
        this.playerBugedexService = playerBugedexService;
        this.attackService = attackService;
        initializePlayerBugedex();
    }

    /**
     * Returns Bugemons that can be selected at game start.
     *
     * @return selectable Bugemons filtered by unlocked Bugemon ids, sorted by Type
     */
    public Map<Bugemon, Boolean> getSelectableAtGameStart() {
        final Set<String> unlockedIds = playerBugedexService.getUnlockedBugemonIds();
        final List<Bugemon> allBugemons = bugemonService.getBugedex();

        // Sorts by type
        allBugemons.sort(Comparator.comparing(Bugemon::getType).thenComparing(Bugemon::getName));

        // Using linked hash map to keep order
        final LinkedHashMap<Bugemon, Boolean> selectable = new LinkedHashMap<>();

        for (final Bugemon b : allBugemons) {
            final BugemonMasterEntry entry = bugemonService.findMasterEntryByName(b.getName()).orElse(null);
            if (entry == null) { continue; }

            boolean bugemonIsUnlocked = unlockedIds.contains(entry.getId());
            selectable.put(b, bugemonIsUnlocked);
        }

        return selectable;
    }

    /**
     * Unlocks Bugemons (and their attacks) from a defeated enemy team.
     *
     * @param enemyTeam defeated enemy team
     */
    public void unlockFromEnemyTeam(final Team enemyTeam) {
        if (enemyTeam == null) {
            return;
        }

        for (Bugemon enemy : enemyTeam.getMembers()) {
            bugemonService.findMasterEntryByName(enemy.getName()).ifPresent(playerBugedexService::unlockBugemon);
        }
    }

    /**
     * Returns attacks currently unlocked in the player Bugedex.
     *
     * @param attacksUrl attacks data resource URL
     * @return unlocked attacks only
     */
    public List<Attack> getUnlockedAttack(final URL attacksUrl) {
        final Set<String> unlockedAttackIds = playerBugedexService.getUnlockedAttackIds();
        final List<Attack> allAttacks = attackService.getAllAttacks(attacksUrl);

        return allAttacks.stream()
            .filter(Objects::nonNull)
            .filter(a -> unlockedAttackIds.contains(a.getId()))
            .toList();
    }

}
