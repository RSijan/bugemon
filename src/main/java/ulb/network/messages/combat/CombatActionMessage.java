package ulb.network.messages.combat;

import ulb.network.messages.dto.CombatActionDTO;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.MessageType;

/**
 * Message sent during a battle to communicate a player's chosen action for the current turn.
 * It wraps a {@link CombatActionDTO} which contains the actual action parameters.
 */
public class CombatActionMessage extends NetworkMessage {

    private final CombatActionDTO combatAction;

    /**
     * @param combatAction the DTO containing the details of the player's action
     */
    public CombatActionMessage(CombatActionDTO combatAction) {
        super(MessageType.COMBAT_ACTION);
        this.combatAction = combatAction;
    }

    /**
     * @return the DTO containing the combat action details
     */
    public CombatActionDTO getCombatAction() {
        return combatAction;
    }
}