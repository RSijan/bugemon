package ulb.network.messages.combat;

import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.TargetedMessage;
import ulb.network.messages.dto.CombatStepDTO;

import java.util.List;

/**
 * Message sent by the host to all clients containing the resolved steps of the current turn.
 */
public class TurnResultMessage extends NetworkMessage implements TargetedMessage {

    private final List<CombatStepDTO> combatSteps;
    private final String opponentId;

    /**
     * Constructs a TurnResultMessage.
     *
     * @param combatSteps the ordered list of combat steps formatted for network transfer
     * @param opponentId  the ID of the opponent player to route the message to
     * @throws IllegalArgumentException if {@code combatSteps} is null or empty,
     * or if {@code opponentId} is null or blank
     */
    public TurnResultMessage(List<CombatStepDTO> combatSteps, String opponentId) {
        super(MessageType.TURN_RESULT);
        if (combatSteps == null || combatSteps.isEmpty()) {
            throw new IllegalArgumentException("Combat steps cannot be null or empty");
        }
        if (opponentId == null || opponentId.isBlank()) {
            throw new IllegalArgumentException("Opponent ID cannot be null or blank");
        }
        this.combatSteps = combatSteps;
        this.opponentId = opponentId;
    }

    public List<CombatStepDTO> getCombatSteps() {
        return combatSteps;
    }

    public String getOpponentId() {
        return opponentId;
    }

    @Override
    public String getTargetPlayerId() {
        return opponentId;
    }
}