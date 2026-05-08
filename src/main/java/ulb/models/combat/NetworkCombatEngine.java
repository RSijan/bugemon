package ulb.models.combat;

import ulb.models.combat_actions.CombatAction;

import java.util.Random;

public class NetworkCombatEngine extends CombatEngine {

    private CombatAction player1Action;
    private CombatAction player2Action;

    public NetworkCombatEngine(long randomSeed) {
        super(new Random(randomSeed));
    }

    public void setPlayerAction(String playerId, CombatAction action) {
        if (getPlayerTeam().getPlayerId().equals(playerId)) {
            this.player1Action = action;
        } else {
            this.player2Action = action;
        }
    }

    public boolean areBothActionsReady() {
        return player1Action != null && player2Action != null;
    }

    public void processNetworkRound() {
        if (!areBothActionsReady()) {
            return;
        }

        turnProcessor.processRound(
                player1Action, player2Action,
                teamManager.getPlayerTeam().getActiveBugemon(),
                teamManager.getEnemyTeam().getActiveBugemon()
        );

        if (teamManager.getState() == TeamCombatManager.CombatState.PROCESSING) {
            teamManager.setState(TeamCombatManager.CombatState.WAITING_FOR_INPUT);
        }

        // Reset actions for the next turn
        player1Action = null;
        player2Action = null;
    }

    @Override
    protected void processRound(CombatAction playerAction) {
        // This method is for single player, so we override it to do nothing in the network engine.
        // The logic is handled by processNetworkRound when both actions are received.
    }
}
