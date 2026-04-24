package ulb.models.combat_actions;

import ulb.models.bugemon.Bugemon;
import ulb.models.combat.CombatLogger;
import ulb.models.team.Team;

/**
 * Manages the replacement of a team's active Bugemon.
 * Handles updating the active Bugemon on the field and marking
 * its participation in combat for future experience calculation.
 */
public class SwitchAction implements CombatAction {
    private final Team team;
    private final Bugemon newActiveBugemon;
    private final CombatLogger logger;

    public SwitchAction(Team team, Bugemon newActiveBugemon, CombatLogger logger) {
        this.team = team;
        this.newActiveBugemon = newActiveBugemon;
        this.logger = logger;
    }

    /**
     * Executes the switch, updating the active Bugemon and registering their combat participation.
     */
    @Override
    public void process() {
        Bugemon oldActiveBugemon = team.getActiveBugemon();
        team.setActiveBugemon(newActiveBugemon);

        if (oldActiveBugemon != null) {
            oldActiveBugemon.markCombatParticipation();
        }
        newActiveBugemon.markCombatParticipation();

        logger.logSwitch(newActiveBugemon, oldActiveBugemon);
    }
}