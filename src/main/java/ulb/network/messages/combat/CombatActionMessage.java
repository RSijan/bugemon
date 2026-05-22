package ulb.network.messages.combat;

import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.TargetedMessage;
import ulb.network.messages.dto.CombatActionDTO;

/**
 * Message sent during a battle to communicate a player's chosen action for the current turn.
 * It wraps a {@link CombatActionDTO} which contains the actual action parameters.
 */
public class CombatActionMessage extends NetworkMessage implements TargetedMessage {

    private final CombatActionDTO combatAction;

    /**
     * @param combatAction the DTO containing the details of the player's action
     */
    public CombatActionMessage(CombatActionDTO combatAction) {
        super(MessageType.COMBAT_ACTION);
        if (combatAction == null) {
            throw new IllegalArgumentException("CombatActionDTO cannot be null");
        }
        this.combatAction = combatAction;
    }

    /**
     * @return the DTO containing the combat action details
     */
    public CombatActionDTO getCombatAction() {
        return combatAction;
    }

    @Override
    public String getTargetPlayerId() {
        return combatAction.getOpponentId();
    }
}