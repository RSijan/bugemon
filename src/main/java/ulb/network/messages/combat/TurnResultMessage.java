package ulb.network.messages.combat;

import ulb.network.messages.dto.CombatStepDTO;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.MessageType;

import java.util.List;

/**
 * Message sent by the host to all clients containing the resolved steps of the current turn.
 */
public class TurnResultMessage extends NetworkMessage {

    private final List<CombatStepDTO> combatSteps;

    /**
     * Constructs a TurnResultMessage.
     *
     * @param combatSteps the ordered list of combat steps formatted for network transfer
     */
    public TurnResultMessage(List<CombatStepDTO> combatSteps) {
        super(MessageType.TURN_RESULT);
        this.combatSteps = combatSteps;
    }

    public List<CombatStepDTO> getCombatSteps() {
        return combatSteps;
    }
}