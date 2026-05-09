package ulb.network.messages.lobby;

import ulb.network.messages.NetworkMessage;
import ulb.network.messages.MessageType;

/**
 * Represents a network message sent by a client requesting to become a host and create a new lobby.
 */
public class HostRequestMessage extends NetworkMessage {

    private final String playerID;

    /**
     * Constructs a new HostRequestMessage.
     *
     * @param playerID the unique identifier of the player requesting to host
     */
    public HostRequestMessage(String playerID) {
        super(MessageType.HOST_REQUEST);
        if (playerID == null || playerID.isBlank()) {
            throw new IllegalArgumentException("Player ID cannot be null or blank");
        }
        this.playerID = playerID;
    }

    /**
     * Retrieves the ID of the player requesting to host.
     *
     * @return the player ID
     */
    public String getPlayerID() {
        return this.playerID;
    }
}