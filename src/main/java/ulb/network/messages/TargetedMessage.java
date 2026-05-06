package ulb.network.messages;

/**
 * Interface for network messages that are intended to be routed directly to a specific player.
 * The server uses this interface to automatically forward the message to the target.
 */
public interface TargetedMessage {
    /**
     * Returns the unique identifier of the player who should receive this message.
     *
     * @return the target player ID
     */
    String getTargetPlayerId();
}
