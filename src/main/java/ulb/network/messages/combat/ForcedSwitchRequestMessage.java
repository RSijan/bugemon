package ulb.network.messages.combat;

import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.TargetedMessage;

/**
 * Message sent by the server to request a player to switch their active Bugemon,
 * typically after their current Bugemon is knocked out.
 */
public class ForcedSwitchRequestMessage extends NetworkMessage implements TargetedMessage {

    private final String playerId;

    /**
     * Constructs a new ForcedSwitchRequestMessage.
     *
     * @param playerId the unique identifier of the player required to switch their Bugemon
     */
    public ForcedSwitchRequestMessage(String playerId) {
        super(MessageType.FORCED_SWITCH_REQUEST);
        this.playerId = playerId;
    }

    /**
     * Returns the identifier of the player who must switch.
     *
     * @return the player ID
     */
    public String getPlayerId() {
        return playerId;
    }

    @Override
    public String getTargetPlayerId() {
        return playerId;
    }
}