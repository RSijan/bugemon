package ulb.models.combat;

import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.gameobject.GameObject;
import ulb.models.gameobject.Inventory;
import ulb.models.team.Team;
import ulb.services.skilltree.PassiveSkillService;

/**
 * Interface for a turn-based combat engine.
 * This abstraction allows for different combat implementations, such as
 * single-player (against AI) or multiplayer (networked).
 */
public interface ICombatEngine {

    /**
     * Applies initial passive skill bonuses to the player's team at the start of combat.
     * @param skillService The service providing the stat bonuses to apply.
     */
    void initializeSkillTreeBonuses(PassiveSkillService skillService);

    /**
     * Retrieves the next pending combat step to be processed and displayed by the UI.
     * @return The next CombatStep, or null if the queue is empty.
     */
    CombatStep nextStep();

    /**
     * Queues and processes a player's attack action for the current turn.
     * @param attack The attack chosen by the player.
     */
    void queuePlayerAttack(final Attack attack);

    /**
     * Queues and processes the player's use of an inventory item for the current turn.
     * @param object The item selected from the inventory.
     */
    void queuePlayerItem(GameObject object);

    /**
     * Queues and processes the player's request to switch their active Bugemon.
     * @param newActiveBugemon The Bugemon entering the field.
     */
    void queuePlayerBugemonSwitch(final Bugemon newActiveBugemon);

    /**
     * Ends the combat immediately with the player fleeing.
     */
    void queuePlayerFlee();

    /**
     * Checks if the player has won the combat.
     * @return true if the player has won, false otherwise.
     */
    boolean hasPlayerWon();

    /**
     * Checks if the combat has finished.
     * @return true if the combat is over, false otherwise.
     */
    boolean isCombatFinished();

    /**
     * Checks if the engine is waiting for a player to switch a knocked-out Bugemon.
     * @return true if a switch is required, false otherwise.
     */
    boolean isWaitingForSwitch();

    /**
     * Gets the final result of the combat.
     * @return The CombatResult.
     */
    CombatResult getCombatResult();

    /**
     * Gets the player's team.
     * @return The player's team.
     */
    Team getPlayerTeam();

    /**
     * Sets the player's team.
     * @param playerTeam The team to set.
     */
    void setPlayerTeam(Team playerTeam);

    /**
     * Gets the enemy's team.
     * @return The enemy's team.
     */
    Team getEnemyTeam();

    /**
     * Sets the enemy's team.
     * @param enemyTeam The team to set.
     */
    void setEnemyTeam(Team enemyTeam);

    /**
     * Initializes the player's inventory.
     * @param inventory The inventory to use.
     */
    void initializeInventory(final Inventory inventory);
}
