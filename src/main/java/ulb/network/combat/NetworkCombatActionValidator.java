package ulb.network.combat;

import ulb.models.bugemon.Bugemon;
import ulb.models.combat_actions.CombatAction;
import ulb.models.combat_actions.SwitchAction;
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

    /**
     * Validates that a target Bugemon is alive and on the opposing team.
     *
     * @param targetName the name of the target Bugemon
     * @param enemyTeam the opposing team
     * @return true if the target is valid and alive
     * @throws IllegalArgumentException if the target is not found or is knocked out
     */
    public boolean validateTarget(String targetName, Team enemyTeam) {
        Bugemon target = findBugemonByName(targetName, enemyTeam);

        if (target == null) {
            throw new IllegalArgumentException("Target Bugemon not found on opponent's team: " + targetName);
        }

        if (target.getCurrentHP() <= 0) {
            throw new IllegalArgumentException("Target Bugemon is already knocked out");
        }

        return true;
    }

    /**
     * Finds a Bugemon by its name within a team.
     *
     * @param bugemonName the name of the Bugemon
     * @param team      the team to search in
     * @return the Bugemon if found, null otherwise
     */
    private Bugemon findBugemonByName(String bugemonName, Team team) {
        for (Bugemon bugemon : team.getMembers()) {
            if (bugemon.getName().equals(bugemonName)) {
                return bugemon;
            }
        }
        return null;
    }
}
