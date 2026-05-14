package ulb.network.server;

import ulb.network.exceptions.MalformedMessageException;
import ulb.network.exceptions.UnknownMessageTypeException;
import ulb.network.messages.MessageParser;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.TargetedMessage;
import ulb.network.messages.lobby.HostRequestMessage;
import ulb.network.messages.lobby.JoinRequestMessage;
import ulb.network.messages.lobby.LeaveLobbyMessage;
import ulb.network.messages.match.TeamReadyMessage;
import ulb.network.transport.ClientConnection;
import ulb.network.transport.ConnectionStatus;
import ulb.network.transport.ServerTransportListener;
import ulb.network.transport.TcpServerTransport;
import ulb.utils.Log;

import java.nio.charset.StandardCharsets;
/**
 * Server : handles client connections and routes messages between players.
 */
public class Server implements ServerTransportListener {
    private static final Log LOG = new Log(Server.class);

    private final TcpServerTransport transport;
    private final SessionRegistry sessionRegistry;
    private final Lobby lobby;
    private final MatchCoordinator matchCoordinator;
    private final MessageParser messageParser;

    public Server() {
        this.transport = new TcpServerTransport();
        this.sessionRegistry = new SessionRegistry();
        this.lobby = new Lobby(sessionRegistry);
        this.matchCoordinator = new MatchCoordinator(sessionRegistry);
        this.messageParser = new MessageParser();
    }

    /**
     * Starts the server on the specified port.
     */
    public void start(int port) {
        transport.startServer(port);
        transport.startListening(this);
    }

    /**
     * Stops the server and disconnects all clients.
     */
    public void stop() {
        transport.close();
        LOG.log("Server stopped.");
    }

    /**
     * Handles connection status changes for connected clients.
     *
     * <p>
     * When a client disconnects, the associated player is
     * automatically removed from the lobby and unregistered
     * from the SessionRegistry.
     * </p>
     *
     * <p>
     * If the disconnected player is the host, the lobby is
     * closed for every remaining player and the server shuts
     * down gracefully.
     * </p>
     *
     * @param connection the affected client connection,
     *                   or {@code null} for server-level events
     * @param status the new connection status
     */
    @Override
    public void onStatusChanged(ClientConnection connection, ConnectionStatus status) {
        if (status != ConnectionStatus.DISCONNECTED || connection == null) {
            return;
        }
        String playerId = connection.getPlayerId();

        if (playerId == null || playerId.isBlank()) {
            return;
        }
        boolean hostDisconnected = playerId.equals(lobby.getHostId());

        // Host disconnected
        if (hostDisconnected) {
            LOG.log("Host disconnected. Closing server.");
            lobby.notifyHostLeft();
            transport.close();
            return;
        }
        // Normal player disconnected
        lobby.removePlayer(playerId);
        sessionRegistry.unregisterSession(playerId);
    }

    /**
     * Parses and routes an incoming raw message from a client.
     *
     * @param connection the {@link ClientConnection} that sent the message
     * @param payload    the raw bytes received from the network
     */
    @Override
    public void onRawMessageReceived(ClientConnection connection, byte[] payload) {
        if (payload == null || payload.length == 0) {
            LOG.warn("Received null or empty payload, ignoring.");
            return;
        }
        String receivedJson = new String(payload, StandardCharsets.UTF_8);

        NetworkMessage message;
        try {
            message = messageParser.parse(receivedJson);
        } catch (MalformedMessageException e) {
            LOG.warn("Malformed message received: " + e.getMessage());
            return;
        } catch (UnknownMessageTypeException e) {
            LOG.warn("Unknown message type received: " + e.getMessage());
            return;
        }
        // auto routing for messages that implements TargetedMessage
        if (message instanceof TargetedMessage targetedMessage) {
            String targetId = targetedMessage.getTargetPlayerId();
            if (targetId != null) {
                sessionRegistry.sendToPlayer(targetId, payload);
                LOG.log("Routed " + message.getType() + " to " + targetId);
            } else {
                LOG.warn("Failed to route " + message.getType() + " (targetId is null)");
            }
        } else {
            switch (message.getType()) {
                case HOST_REQUEST -> handleHostRequest(connection, (HostRequestMessage) message);
                case JOIN_REQUEST -> handleJoinRequest(connection, (JoinRequestMessage) message);
                case LEAVE_REQUEST -> handleLeaveRequest(connection, (LeaveLobbyMessage) message);
                case TEAM_READY -> handleTeamReady(connection, (TeamReadyMessage) message);
                default -> LOG.warn("Unhandled message type: " + message.getType());
            }
        }
    }

    private void handleTeamReady(ClientConnection connection, TeamReadyMessage message) {
        String playerId = connection.getPlayerId();
        if (playerId == null) {
            LOG.warn("TEAM_READY received from an unregistered connection");
            return;
        }
        matchCoordinator.onTeamReady(playerId, message);
    }

    /**
     * Handles a host request by registering the session
     * and creating the lobby.
     *
     * @param connection the client connection of the host
     * @param message the received HostRequestMessage
     */
    private void handleHostRequest(ClientConnection connection,HostRequestMessage message) {

        String playerId = message.getPlayerID();
        String displayName = message.getDisplayName();

        if (playerId == null || playerId.isBlank()) {

            LOG.warn(
                    "Received HOST_REQUEST with missing player ID."
            );

            return;
        }

        sessionRegistry.registerSession(playerId, connection);
        lobby.createLobby(playerId, displayName);
    }

    /**
     * Handles a join request by registering the session
     * and adding the player to the lobby.
     *
     * @param connection the client connection
     * @param message the received JoinRequestMessage
     */
    private void handleJoinRequest( ClientConnection connection, JoinRequestMessage message) {
        String playerId = message.getPlayerID();
        String displayName = message.getDisplayName();

        if (playerId == null || playerId.isBlank()) {

            LOG.warn(
                    "Received JOIN_REQUEST with missing player ID."
            );

            return;
        }
        sessionRegistry.registerSession(playerId, connection);
        lobby.addPlayer(playerId, displayName);
    }


    /**
     * Handles a leave request sent by a client.
     *
     * <p>
     * For a normal player, the server closes the associated
     * connection. The actual cleanup is then handled centrally
     * inside {@link #onStatusChanged(ClientConnection, ConnectionStatus)}.
     * </p>
     *
     * <p>
     * If the leaving player is the host, all connected players
     * are notified before the server shuts down completely.
     * </p>
     *
     * @param connection the client connection associated
     *                   with the leaving player
     * @param message the received LeaveLobbyMessage
     */
    private void handleLeaveRequest(ClientConnection connection, LeaveLobbyMessage message) {
        String playerId = message.getPlayerID();
        if (playerId == null || playerId.isBlank()) {
            LOG.warn(
                    "Received LEAVE_REQUEST with missing player ID."
            );
            return;
        }
        boolean hostLeaving = playerId.equals(lobby.getHostId());

        // Host leaves the lobby
        if (hostLeaving) {
            LOG.log("Host left the lobby. Closing server.");
            lobby.notifyHostLeft();
            transport.close();
            return;
        }
        // Normal player leaves lobby
        lobby.removePlayer(playerId);
        connection.close();
    }

    public int getPort() {
        return transport.getPort();
    }
}
