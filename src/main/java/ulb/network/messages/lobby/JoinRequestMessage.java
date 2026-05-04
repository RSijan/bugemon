package ulb.network.messages.lobby;

import ulb.network.messages.NetworkMessage;
import ulb.network.messages.MessageType;

/**
 * Represents a network message sent by a client requesting to join an existing host's lobby.
 */
public class JoinRequestMessage extends NetworkMessage {

    private final String playerID;
    private final String hostID;

    /**
     * Constructs a new JoinRequestMessage.
     *
     * @param playerID the unique identifier of the player requesting to join
     * @param hostID   the unique identifier of the host player managing the lobby
     */
    public JoinRequestMessage(String playerID, String hostID) {
        super(MessageType.JOIN_REQUEST);
        this.playerID = playerID;
        this.hostID = hostID;
    }

    /**
     * Retrieves the ID of the player requesting to join.
     *
     * @return the player ID
     */
    public String getPlayerID() {
        return this.playerID;
    }

    /**
     * Retrieves the ID of the host whose lobby the player wants to join.
     *
     * @return the host ID
     */
    public String getHostID() {
        return this.hostID;
    }
}