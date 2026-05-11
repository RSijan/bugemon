package ulb.models.combat;

import ulb.models.combat_actions.CombatAction;
import ulb.models.bugemon.Bugemon;

/**
 * Manages the sequence of actions of a combat turn.
 * Determines the execution order of actions based on the Bugemons' initiative,
 * and ensures that time-based effects (start/end of turn) are applied correctly.
 */
public class TurnProcessor {
    private final EffectProcessor effectProcessor;
    private final CombatLogger logger;
    private final TeamCombatManager teamManager;

    public TurnProcessor(EffectProcessor effectProcessor, CombatLogger logger, TeamCombatManager teamManager) {
        this.effectProcessor = effectProcessor;
        this.logger = logger;
        this.teamManager = teamManager;
    }

    /**
     * Executes a full combat round, determining the order of actions based on initiative
     * and applying turn-based status effects.
     * @param playerAction The action chosen by the player.
     * @param enemyAction The action chosen by the AI.
     * @param playerBugemon The player's active Bugemon.
     * @param enemyBugemon The enemy's active Bugemon.
     */
    public void processRound(CombatAction playerAction, CombatAction enemyAction, Bugemon playerBugemon, Bugemon enemyBugemon) {
        effectProcessor.processStartTurnEffects();

        playerBugemon.markCombatParticipation();

        boolean playerGoesFirst;
        if (playerBugemon.getInitiative() > enemyBugemon.getInitiative()) {
            playerGoesFirst = true;
        } else if (playerBugemon.getInitiative() < enemyBugemon.getInitiative()) {
            playerGoesFirst = false;
        } else {
            // Symmetry check for network desyncs on equal initiative
            String playerTeamId = teamManager.getPlayerTeam().getPlayerId();
            String enemyTeamId = teamManager.getEnemyTeam().getPlayerId();
            
            if (playerTeamId != null && enemyTeamId != null) {
                playerGoesFirst = playerTeamId.compareTo(enemyTeamId) > 0;
            } else {
                playerGoesFirst = true;
            }
        }

        if (playerGoesFirst) {
            executeSequence(playerAction, enemyAction, enemyBugemon);
        } else {
            logger.logInitiative(enemyBugemon, playerBugemon);
            executeSequence(enemyAction, playerAction, playerBugemon);
        }

        effectProcessor.processEndTurnEffects();
    }

    /**
     * Executes a sequence of two actions, ensuring the second action is aborted
     * if the first action causes its initiator to faint or ends the combat.
     * @param firstAction The action to execute first.
     * @param secondAction The action to execute second.
     * @param targetOfFirstAction The Bugemon targeted by the first action, used to check survival.
     */
    private void executeSequence(CombatAction firstAction, CombatAction secondAction, Bugemon targetOfFirstAction) {
        firstAction.process();
        teamManager.checkCasualties();

        if (targetOfFirstAction.isAlive() && !teamManager.isCombatFinished()) {
            secondAction.process();
            teamManager.checkCasualties();
        }
    }
}