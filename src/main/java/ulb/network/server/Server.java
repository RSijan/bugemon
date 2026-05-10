package ulb.network.server;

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
        LOG.log("Server started on port " + port);
    }

    /**
     * Stops the server and disconnects all clients.
     */
    public void stop() {
        transport.close();
        LOG.log("Server stopped.");
    }

    @Override
    public void onStatusChanged(ClientConnection connection, ConnectionStatus status) {
        if (status == ConnectionStatus.DISCONNECTED && connection != null) {
            String playerId = connection.getPlayerId();
            if (playerId != null) {
                lobby.removePlayer(playerId);
                sessionRegistry.unregisterSession(playerId);
            }
        }
    }

    @Override
    public void onRawMessageReceived(ClientConnection connection, byte[] payload) {
        String receivedJson = new String(payload, StandardCharsets.UTF_8);
        NetworkMessage message = messageParser.parse(receivedJson);

        if (message == null) {
            LOG.warn("Unable to parse the JSON: " + receivedJson);
        }
        // auto routing for messages that implements TargetedMessage
        else if (message instanceof TargetedMessage targetedMessage) {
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
                case LEAVE_REQUEST -> handleLeaveRequest((LeaveLobbyMessage) message);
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

    private void handleHostRequest(ClientConnection connection, HostRequestMessage message) {
        String playerId = message.getPlayerID();
        sessionRegistry.registerSession(playerId, connection);
        lobby.createLobby(playerId);
    }

    private void handleJoinRequest(ClientConnection connection, JoinRequestMessage message) {
        String playerId = message.getPlayerID();
        sessionRegistry.registerSession(playerId, connection);
        lobby.addPlayer(playerId);
    }

    private void handleLeaveRequest(LeaveLobbyMessage message) {
        String playerId = message.getPlayerID();
        lobby.removePlayer(playerId);
        sessionRegistry.unregisterSession(playerId);
    }
}
