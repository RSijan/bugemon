package ulb.network.messages.lobby;

import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;

import java.util.Map;

/**
 * Represents a network message broadcasted by the server
 * to synchronize the current lobby state with all clients.
 *
 * <p>
 * The message contains all players currently connected
 * to the lobby, mapped as:
 * </p>
 *
 * <pre>
 * playerId -> displayName
 * </pre>
 */
public class SyncLobbyMessage extends NetworkMessage {

    private final Map<String, String> lobbyPlayers;

    /**
     * Constructs a new SyncLobbyMessage.
     *
     * @param lobbyPlayers the current players in the lobby
     */
    public SyncLobbyMessage(Map<String, String> lobbyPlayers) {

        super(MessageType.SYNC_LOBBY);

        if (lobbyPlayers == null) {
            throw new IllegalArgumentException(
                    "Lobby players map cannot be null"
            );
        }

        this.lobbyPlayers = lobbyPlayers;
    }

    /**
     * Returns all players currently in the lobby.
     *
     * @return the lobby players map
     */
    public Map<String, String> getLobbyPlayers() {

        return lobbyPlayers;
    }
}