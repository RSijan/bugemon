package ulb.network.server;

import ulb.network.exceptions.ConnectionException;
import ulb.network.transport.ClientConnection;

import ulb.utils.Log;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages active client connections and maps them to player IDs.
 */
public class SessionRegistry {
    private static final Log LOG = new Log(SessionRegistry.class);
    private final Map<String, ClientConnection> activeSessions = new ConcurrentHashMap<>(); // for thread-safety

    /**
     * Associates a player ID with a specific ClientConnection.
     *
     * @param playerId   the unique identifier of the player
     * @param connection the {@link ClientConnection} to associate
     * @throws IllegalArgumentException if playerId is null/blank or connection is null
     */
    public void registerSession(String playerId, ClientConnection connection) {
        if (playerId == null || playerId.isBlank()) {
            throw new IllegalArgumentException("Player ID cannot be null or blank");
        }
        if (connection == null) {
            throw new IllegalArgumentException("ClientConnection cannot be null");
        }
        connection.setPlayerId(playerId);
        activeSessions.put(playerId, connection);
        LOG.log("Player " + playerId + " registered in SessionRegistry.");
    }

    /**
     * Removes the session associated with the given player ID.
     */
    public void unregisterSession(String playerId) {
        if (playerId != null && activeSessions.containsKey(playerId)) {
            activeSessions.remove(playerId);
            LOG.log("Player " + playerId + " unregistered from SessionRegistry.");
        }
    }

    /**
     * Retrieves the ClientConnection associated with a player ID.
     */
    public ClientConnection getConnection(String playerId) {
        return activeSessions.get(playerId);
    }

    /**
     * Sends a raw payload directly to a specific player.
     */
    public void sendToPlayer(String playerId, byte[] payload) {
        ClientConnection connection = activeSessions.get(playerId);
        if (connection != null) {
            try {
                connection.send(payload);
            } catch (ConnectionException e) {
                LOG.warn("Failed to send message to player " + playerId + ": " + e.getMessage());
            }
        } else {
            LOG.warn("Cannot send message. Player " + playerId + " not found.");
        }
    }

    /**
     * Broadcasts a raw payload to all registered players.
     */
    public void broadcast(byte[] payload) {
        for (ClientConnection connection : activeSessions.values()) {
            try {
                connection.send(payload);
            } catch (ConnectionException e) {
                LOG.warn("Failed to broadcast message to player " + connection.getPlayerId());
            }
        }
    }
}
