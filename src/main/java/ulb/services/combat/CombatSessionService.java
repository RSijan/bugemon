package ulb.services.combat;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.combat.CombatEngine;
import ulb.models.gameobject.Inventory;
import ulb.models.team.Team;
import ulb.services.skilltree.PassiveSkillService;
import ulb.utils.Log;

import java.util.List;

/**
 * Service responsible for preparing and initializing combat sessions.
 */
@Singleton
public class CombatSessionService {
    private static final Log LOG = new Log(CombatSessionService.class);
    private final PassiveSkillService passiveSkillService;

    @Inject
    public CombatSessionService(PassiveSkillService passiveSkillService) {
        this.passiveSkillService = passiveSkillService;
    }

    /**
     * Creates a fresh combat engine instance.
     *
     * @return a new {@link CombatEngine}
     */
    public CombatEngine createCombatEngine() {
        return new CombatEngine();
    }

    /**
     * Initializes the given combat engine for a combat session.
     *
     * @param engine combat engine to initialize
     * @param playerTeam player's team
     * @param enemyTeam enemy team
     * @param playerInventory player inventory
     */
    public void initializeCombatSession(CombatEngine engine, Team playerTeam, Team enemyTeam, Inventory playerInventory) {
        engine.setPlayerTeam(playerTeam);
        engine.setEnemyTeam(enemyTeam);
        engine.initializeInventory(playerInventory);
        engine.initializeSkillTreeBonuses(this.passiveSkillService);
    }

    /**
     * Resets participation flags and marks the active player bugemon as a combat participant.
     *
     * @param playerTeam player's team
     */
    public void preparePlayerTeam(Team playerTeam) {
        playerTeam.resetCombatParticipationForAll();
        Bugemon activeBugemon = playerTeam.getActiveBugemon();
        if (activeBugemon == null) {
            return;
        }
        activeBugemon.markCombatParticipation();
        LOG.log("Starting combat - level " + activeBugemon.getLevel() + ", xp " + activeBugemon.getXp());
    }

    /**
     * Returns the display name of each bugemon in the given team.
     *
     * @param playerTeam player's team
     * @return list of display names
     */
    public List<String> getPlayerTeamDisplayNames(Team playerTeam) {
        return playerTeam.getMembers().stream()
                .map(b -> b.getName() + " (Lv. " + b.getLevel() + ")")
                .toList();
    }

    /**
     * Returns the attacks available to the currently active player bugemon.
     *
     * @param playerTeam player's team
     * @return available attacks
     */
    public List<Attack> getPlayerAttacks(Team playerTeam) {
        return playerTeam.getPlayerAttacks();
    }
}

