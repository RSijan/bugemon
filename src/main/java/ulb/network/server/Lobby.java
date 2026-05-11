package ulb.network.server;

import com.google.gson.Gson;
import ulb.network.messages.lobby.HostLeftMessage;
import ulb.network.messages.lobby.SyncLobbyMessage;
import ulb.utils.Log;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages the state of the lobby and connected players.
 */
public class Lobby {

    private static final Log LOG = new Log(Lobby.class);

    /*
     * Maps player IDs to their display names.
     *
     * playerId -> displayName
     */
    private final Map<String, String> playersInLobby =
            new ConcurrentHashMap<>();

    private final SessionRegistry sessionRegistry;

    private final Gson gson = new Gson();

    private String hostId;

    public Lobby(SessionRegistry sessionRegistry) {

        this.sessionRegistry = sessionRegistry;
    }

    /**
     * Creates the lobby and registers the host as the first player.
     *
     * @param hostId the host player ID
     * @param displayName the host display name
     */
    public void createLobby(String hostId, String displayName) {

        if (hostId == null || hostId.isBlank()) {
            throw new IllegalArgumentException(
                    "Host ID cannot be null or blank"
            );
        }

        this.hostId = hostId;

        addPlayer(hostId, displayName);

        LOG.log("Lobby created by host: " + hostId);
    }

    /**
     * Adds a player to the lobby and broadcasts the updated state.
     *
     * @param playerId the player unique identifier
     * @param displayName the player display name
     */
    public void addPlayer(String playerId, String displayName) {

        if (playerId == null || playerId.isBlank()) {
            throw new IllegalArgumentException(
                    "Player ID cannot be null or blank"
            );
        }

        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException(
                    "Display name cannot be null or blank"
            );
        }

        if (!playersInLobby.containsKey(playerId)) {

            playersInLobby.put(playerId, displayName);

            broadcastSync();

            LOG.log(
                    "Player "
                            + displayName
                            + " added to lobby. Total players: "
                            + playersInLobby.size()
            );
        }
    }

    /**
     * Removes a player from the lobby and broadcasts the updated state.
     *
     * @param playerId the player ID to remove
     */
    public void removePlayer(String playerId) {

        if (playerId == null || playerId.isBlank()) {
            throw new IllegalArgumentException(
                    "Player ID cannot be null or blank"
            );
        }

        String removedPlayer = playersInLobby.remove(playerId);

        if (removedPlayer != null) {

            broadcastSync();

            LOG.log(
                    "Player "
                            + removedPlayer
                            + " removed from lobby. Total players: "
                            + playersInLobby.size()
            );
        }
    }

    /**
     * Broadcasts the current lobby state to all connected players.
     */
    private void broadcastSync() {

        SyncLobbyMessage syncMessage =
                new SyncLobbyMessage(
                        new ConcurrentHashMap<>(playersInLobby)
                );

        byte[] payload =
                gson.toJson(syncMessage)
                        .getBytes(StandardCharsets.UTF_8);

        sessionRegistry.broadcast(payload);
    }

    /**
     * Notifies all connected players that the host left the lobby.
     */
    public void notifyHostLeft() {

        broadcastHostLeft();
    }

    /**
     * Broadcasts a HostLeftMessage to all connected players.
     */
    private void broadcastHostLeft() {

        HostLeftMessage hostLeftMessage =
                new HostLeftMessage();

        byte[] payload =
                gson.toJson(hostLeftMessage)
                        .getBytes(StandardCharsets.UTF_8);

        sessionRegistry.broadcast(payload);
    }

    /**
     * Returns the host player ID.
     *
     * @return the host player ID
     */
    public String getHostId() {

        return hostId;
    }

    /**
     * Returns all players currently in the lobby.
     *
     * @return the lobby players map
     */
    public Map<String, String> getPlayersInLobby() {

        return playersInLobby;
    }
}
