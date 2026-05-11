package ulb.network.combat;

import ulb.models.combat.CombatEngine;
import ulb.models.combat.CombatStep;
import ulb.models.combat.TeamCombatManager;
import ulb.models.combat.actions.CombatAction;
import ulb.models.combat.actions.AttackAction;
import ulb.models.combat.actions.SwitchAction;
import ulb.models.combat.actions.UseItemAction;
import ulb.models.combat.actions.CombatContext;
import ulb.models.attack.Attack;
import ulb.models.gameobject.GameObject;
import ulb.models.bugemon.Bugemon;
import ulb.models.damage.DamageCalculator;
import ulb.models.team.Team;
import ulb.network.messages.dto.CombatStepDTO;
import ulb.services.network.CombatStepDTOConverter;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Networked implementation of CombatEngine for handling 1v1 multiplayer battles.
 * 
 * - Receives actions from both players
 * - Validates actions before execution
 * - Processes turns once both actions are confirmed
 * - Broadcasts results to both clients via DTOs
 */
public class NetworkCombatEngine extends CombatEngine {

    private CombatAction player1Action;
    private CombatAction player2Action;
    private boolean player1ActionReady = false;
    private boolean player2ActionReady = false;

    private final NetworkCombatActionValidator validator;
    private final CombatStepDTOConverter stepConverter;

    public NetworkCombatEngine(long randomSeed) {
        super(new Random(randomSeed));
        DamageCalculator.setSeed(randomSeed);
        Team.setSeed(randomSeed);
        this.validator = new NetworkCombatActionValidator();
        this.stepConverter = new CombatStepDTOConverter();
    }

    /**
     * Registers a player's action for the current turn.
     * Validates the action before storing it.
     *
     * @param playerId the unique identifier of the player sending the action
     * @param action   the combat action to execute
     * @throws IllegalArgumentException if the action is invalid
     */
    public void setPlayerAction(String playerId, CombatAction action) {
        if (teamManager.getPlayerTeam().getPlayerId() == null) {
            throw new IllegalArgumentException("Player team does not have an associated player ID");
        }

        try {
            Team actingTeam;
            Team opposingTeam;

            if (teamManager.getPlayerTeam().getPlayerId().equals(playerId)) {
                actingTeam = teamManager.getPlayerTeam();
                opposingTeam = teamManager.getEnemyTeam();
            } else if (teamManager.getEnemyTeam().getPlayerId().equals(playerId)) {
                actingTeam = teamManager.getEnemyTeam();
                opposingTeam = teamManager.getPlayerTeam();
            } else {
                throw new IllegalArgumentException("Player ID does not match either team: " + playerId);
            }

            // Validate the action before storing it against the correct team
            validator.validateAction(action, actingTeam, opposingTeam);

            // Handle forced switch immediately
            if (teamManager.getState() == TeamCombatManager.CombatState.WAITING_FOR_SWITCH 
                && action instanceof SwitchAction) {
                action.process();
                teamManager.setState(TeamCombatManager.CombatState.WAITING_FOR_INPUT);
                return;
            }

            if (actingTeam == teamManager.getPlayerTeam()) {
                this.player1Action = action;
                this.player1ActionReady = true;
            } else {
                this.player2Action = action;
                this.player2ActionReady = true;
            }
        } catch (Exception e) {
            // Reset the flag if validation fails
            if (teamManager.getPlayerTeam().getPlayerId().equals(playerId)) {
                this.player1ActionReady = false;
            } else {
                this.player2ActionReady = false;
            }
            throw e;
        }
    }

    /**
     * Checks if both players have submitted valid actions for the current turn.
     *
     * @return true if both actions are ready, false otherwise
     */
    public boolean areBothActionsReady() {
        return player1ActionReady && player2ActionReady;
    }

    /**
     * Processes a complete turn once both players' actions have been received and validated.
     * 
     * 1. Ensures both actions are ready
     * 2. Executes the turn using the standard TurnProcessor
     * 3. Checks for game-ending conditions
     * 4. Resets actions for the next turn
     * 
     * @throws IllegalStateException if both actions are not ready
     */
    public void processNetworkRound() {
        if (!areBothActionsReady()) {
            throw new IllegalStateException("Both player actions must be ready before processing a round");
        }

        turnProcessor.processRound(
                player1Action, player2Action,
                teamManager.getPlayerTeam().getActiveBugemon(),
                teamManager.getEnemyTeam().getActiveBugemon()
        );

        // Reset state for next turn
        if (teamManager.getState() == TeamCombatManager.CombatState.PROCESSING) {
            teamManager.setState(TeamCombatManager.CombatState.WAITING_FOR_INPUT);
        }

        resetActionsForNextTurn();
    }

    /**
     * Retrieves all pending combat steps from the queue and converts them to DTOs
     * for network transmission.
     *
     * @return a list of CombatStepDTOs ready to be sent to clients
     */
    public List<CombatStepDTO> getTurnResultsAsDTO() {
        List<CombatStep> steps = new ArrayList<>();
        CombatStep step;
        
        while ((step = nextStep()) != null) {
            steps.add(step);
        }

        return stepConverter.convertSteps(steps);
    }

    /**
     * Resets action tracking for the next turn.
     * Called after a round is processed.
     */
    private void resetActionsForNextTurn() {
        this.player1Action = null;
        this.player2Action = null;
        this.player1ActionReady = false;
        this.player2ActionReady = false;
    }

    @Override
    public void queuePlayerAttack(final Attack attack) {
        if (!isWaitingForInput()) return;

        CombatContext combatContext = new CombatContext(passiveSkillService, logger, effectProcessor);
        submitPlayerAction(new AttackAction(
                teamManager.getPlayerTeam().getActiveBugemon(),
                teamManager.getEnemyTeam().getActiveBugemon(),
                attack, true, combatContext, teamManager.getPlayerTeam()
        ));
    }

    @Override
    public void queuePlayerItem(GameObject object) {
        if (!isWaitingForInput()) return;

        submitPlayerAction(new UseItemAction(
                playerInventory, object,
                teamManager.getPlayerTeam().getActiveBugemon(),
                teamManager.getEnemyTeam().getActiveBugemon(), logger
        ));
    }

    @Override
    public void queuePlayerBugemonSwitch(final Bugemon newActiveBugemon) {
        if (!canSwitchBugemon()) return;

        boolean isForced = (teamManager.getState() == TeamCombatManager.CombatState.WAITING_FOR_SWITCH);

        if (isForced) {
            CombatAction switchAction = new SwitchAction(teamManager.getPlayerTeam(), newActiveBugemon, logger);
            switchAction.process();
            teamManager.setState(TeamCombatManager.CombatState.WAITING_FOR_INPUT);
        } else {
            submitPlayerAction(new SwitchAction(
                    teamManager.getPlayerTeam(), newActiveBugemon, logger
            ));
        }
    }

    private boolean isWaitingForInput() {
        return teamManager.getState() == TeamCombatManager.CombatState.WAITING_FOR_INPUT;
    }

    private boolean canSwitchBugemon() {
        TeamCombatManager.CombatState state = teamManager.getState();
        return state == TeamCombatManager.CombatState.WAITING_FOR_INPUT 
            || state == TeamCombatManager.CombatState.WAITING_FOR_SWITCH;
    }

    private void submitPlayerAction(CombatAction action) {
        setPlayerAction(teamManager.getPlayerTeam().getPlayerId(), action);
    }

    /**
     * Overrides the single-player processRound to prevent unintended use.
     * Network combat uses processNetworkRound instead.
     */
    @Override
    protected void processRound(CombatAction playerAction) {
        throw new UnsupportedOperationException(
            "NetworkCombatEngine does not support single-action rounds. Use processNetworkRound() instead."
        );
    }
}
