package ulb.network.messages.lobby;

import ulb.network.messages.NetworkMessage;
import ulb.network.messages.MessageType;

/**
 * Represents a network message sent to indicate that a player is leaving the multiplayer lobby.
 */
public class LeaveLobbyMessage extends NetworkMessage {

    private final String playerID;

    /**
     * Constructs a new LeaveLobbyMessage.
     *
     * @param playerID the unique identifier of the player leaving the lobby
     */
    public LeaveLobbyMessage(String playerID) {
        super(MessageType.LEAVE_REQUEST);
        if (playerID == null || playerID.isBlank()) {
            throw new IllegalArgumentException("Player ID cannot be null or blank");
        }
        this.playerID = playerID;
    }

    /**
     * Retrieves the ID of the player leaving the lobby.
     *
     * @return the player ID
     */
    public String getPlayerID() {
        return this.playerID;
    }
}