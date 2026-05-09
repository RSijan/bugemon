package ulb.network.server;

import com.google.gson.Gson;
import ulb.network.messages.lobby.SyncLobbyMessage;
import ulb.utils.Log;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Manages the state of the lobby and players connected to it.
 */
public class Lobby {
    private static final Log LOG = new Log(Lobby.class);
    private final List<String> playersInLobby = new CopyOnWriteArrayList<>(); // for thread-safety
    private final SessionRegistry sessionRegistry;
    private final Gson gson = new Gson();
    private String hostId;

    public Lobby(SessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }

    /**
     * Called when the host creates the lobby.
     */
    public void createLobby(String hostId) {
        if (hostId == null || hostId.isBlank()) {
            throw new IllegalArgumentException("Host ID cannot be null or blank");
        }
        this.hostId = hostId;
        addPlayer(hostId);
        LOG.log("Lobby created by host: " + hostId);
    }

    /**
     * Adds a player to the lobby and broadcasts the updated state.
     */
    public void addPlayer(String playerId) {
        if (playerId == null || playerId.isBlank()) {
            throw new IllegalArgumentException("Player ID cannot be null or blank");
        }
        if (!playersInLobby.contains(playerId)) {
            playersInLobby.add(playerId);
            broadcastSync();
            LOG.log("Player " + playerId + " added to lobby. Total players: " + playersInLobby.size());
        }
    }

    /**
     * Removes a player from the lobby and broadcasts the updated state.
     */
    public void removePlayer(String playerId) {
        if (playerId == null || playerId.isBlank()) {
            throw new IllegalArgumentException("Player ID cannot be null or blank");
        }
        if (playersInLobby.remove(playerId)) {
            broadcastSync();
            LOG.log("Player " + playerId + " removed from lobby. Total players: " + playersInLobby.size());
        }
    }

    /**
     * Broadcasts a SyncLobbyMessage to all connected players via SessionRegistry.
     */
    private void broadcastSync() {
        SyncLobbyMessage syncMessage = new SyncLobbyMessage(new ArrayList<>(playersInLobby));
        byte[] payload = gson.toJson(syncMessage).getBytes(StandardCharsets.UTF_8);
        sessionRegistry.broadcast(payload);
    }

    public String getHostId() {
        return hostId;
    }
}
