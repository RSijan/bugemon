package ulb.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.models.attack.Attack;
import ulb.models.bugedex.BugemonMasterEntry;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/*
 * Service for managing the global Bugedex state.
 */
@Singleton
public class BugedexService {

    private final BugemonService bugemonService;
    private final PlayerBugedexService playerBugedexService;
    private final AttackService attackService;

    @Inject
    public BugedexService(
        final BugemonService bugemonService,
        final PlayerBugedexService playerBugedexService,
        final AttackService attackService
    ) {
        this.bugemonService = bugemonService;
        this.playerBugedexService = playerBugedexService;
        this.attackService = attackService;

        // First-time initialization of player's Bugedex with starter entries
        playerBugedexService.initializeIfMissing(bugemonService.getStarterMasterEntries());
    }

    public List<Bugemon> getSelectableAtTeamStart() {
        final Set<String> unlockedIds = playerBugedexService.getUnlockedBugemonIds();
        final List<Bugemon> allBugemons = bugemonService.getBugedex();

        // Bugemon class does not expose its id, so map by name -> master entry id
        final List<Bugemon> selectable = new ArrayList<>();

        for (final Bugemon b : allBugemons) {
            final BugemonMasterEntry entry = bugemonService.findMasterEntryByName(b.getName()).orElse(null);
            if (entry != null && unlockedIds.contains(entry.getId())) {
                selectable.add(b);
            }
        }
        return selectable;
    }

    public void unlockFromEnemyTeam(final Team enemyTeam) {
        if (enemyTeam == null) {
            return;
        }

        for (Bugemon enemy : enemyTeam.getMembers()) {
            bugemonService.findMasterEntryByName(enemy.getName()).ifPresent(playerBugedexService::unlockBugemon);
        }
    }

    public List<Attack> getUnlockedAttack(final URL attacksUrl) {
        final Set<String> unlockedAttackIds = playerBugedexService.getUnlockedAttackIds();
        final List<Attack> allAttacks = attackService.getAllAttacks(attacksUrl);

        return allAttacks.stream()
            .filter(Objects::nonNull)
            .filter(a -> unlockedAttackIds.contains(a.getId()))
            .toList();
    }

}
