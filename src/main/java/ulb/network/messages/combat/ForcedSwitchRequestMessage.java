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
     * @throws IllegalArgumentException if playerId is null or blank
     */
    public ForcedSwitchRequestMessage(String playerId) {
        super(MessageType.FORCED_SWITCH_REQUEST);
        if (playerId == null || playerId.isBlank()) {
            throw new IllegalArgumentException("Player ID cannot be null or blank");
        }
        this.playerId = playerId;
    }

    @Override
    public String getTargetPlayerId() {
        return playerId;
    }
}