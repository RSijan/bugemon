package ulb.network.messages.lobby;

import ulb.network.messages.NetworkMessage;
import ulb.network.messages.MessageType;

import java.util.List;

/**
 * Represents a network message broadcasted by the server to update clients
 * with the current list of players connected to the lobby.
 */
public class SyncLobbyMessage extends NetworkMessage {

    private final List<String> lobbyPlayerIDs;

    /**
     * Constructs a new SyncLobbyMessage.
     *
     * @param lobby the updated list of player IDs currently in the lobby
     */
    public SyncLobbyMessage(List<String> lobby) {
        super(MessageType.SYNC_LOBBY);
        if (lobby == null) {
            throw new IllegalArgumentException("Lobby player IDs list cannot be null");
        }
        this.lobbyPlayerIDs = lobby;
    }

    /**
     * Retrieves the list of player IDs currently in the lobby.
     *
     * @return a list of player IDs
     */
    public List<String> getLobbyPlayerIDs() {
        return this.lobbyPlayerIDs;
    }
}