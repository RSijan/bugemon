package ulb.network.combat;

import ulb.models.bugemon.Bugemon;
import ulb.models.combat.actions.CombatAction;
import ulb.models.combat.actions.SwitchAction;
import ulb.models.team.Team;

/**
 * Validator for network combat actions.
 * Ensures that actions received from remote players are legal and safe to execute.
 */
public class NetworkCombatActionValidator {

    /**
     * Validates that a player's action is legal given the current combat state.
     *
     * @param action     the combat action to validate
     * @param playerTeam the team performing the action
     * @param enemyTeam  the opposing team
     * @return true if the action is valid, false otherwise
     * @throws IllegalArgumentException if validation fails with a descriptive error message
     */
    public boolean validateAction(CombatAction action, Team playerTeam, Team enemyTeam) {
        if (action == null) {
            throw new IllegalArgumentException("Action cannot be null");
        }

        // Validate that the acting Bugemon exists and is alive (unless it's a SwitchAction)
        Bugemon activeBugemon = playerTeam.getActiveBugemon();
        if (activeBugemon == null) {
            throw new IllegalArgumentException("No active Bugemon on the player's team");
        }

        if (activeBugemon.getCurrentHP() <= 0 && !(action instanceof SwitchAction)) {
            throw new IllegalArgumentException("Active Bugemon is knocked out and cannot act");
        }

        return true;
    }

}
