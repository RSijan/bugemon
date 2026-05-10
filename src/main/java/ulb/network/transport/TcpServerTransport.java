package ulb.network.transport;

import ulb.config.NetworkConfig;
import ulb.network.exceptions.ConnectionException;
import ulb.network.exceptions.PlayerDisconnectedException;
import ulb.utils.Log;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class TcpServerTransport extends Transport<ServerTransportListener> {

    private static final Log LOG = new Log(TcpServerTransport.class);

    private ServerTransportListener listener;
    private ServerSocket serverSocket;
    private volatile boolean running;
    private final List<ClientConnection> connections = new CopyOnWriteArrayList<>();

    /**
     * Starts the server socket on the specified port.
     *
     * <p>Notifies the listener with {@link ConnectionStatus#FAILED} if the
     * server socket cannot be created.</p>
     *
     * @param port the port number to listen on
     */
    public void startServer(int port) {
        try {
            serverSocket = new ServerSocket(
                    port,
                    NetworkConfig.DEFAULT_BACKLOG
            );

            running = true;

            LOG.log("Server started on port "
                    + serverSocket.getLocalPort());

        } catch (IOException e) {

            LOG.error("Failed to start server on port " + port, e);

            notifyListenerStatus(null, ConnectionStatus.FAILED);
        }
    }


    /**
     * Notifies the listener about a connection status change for a given client.
     *
     * @param conn   the {@link ClientConnection} concerned, or {@code null} for server-level events
     * @param status the new {@link ConnectionStatus} to report
     */
    private void notifyListenerStatus(ClientConnection conn, ConnectionStatus status) {
        if (listener != null) listener.onStatusChanged(conn, status);
    }

    /**
     * Accepts incoming client connections in a loop and starts a dedicated listener thread for each.
     *
     * <p>Each client is wrapped in a {@link ClientConnection} and registered in the active
     * connections list. The listener thread distinguishes between player disconnections
     * and general I/O errors, notifying the listener accordingly.</p>
     *
     * @param listener the {@link ServerTransportListener} to receive connection and message events
     */
    @Override
    public void startListening(ServerTransportListener listener) {
        this.listener = listener;
        if (serverSocket == null){
            notifyListenerStatus(null, ConnectionStatus.DISCONNECTED);
            return;
        }

        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                if (NetworkConfig.READ_TIMEOUT_MS > 0) {
                    clientSocket.setSoTimeout(NetworkConfig.READ_TIMEOUT_MS);
                }

                LOG.log("Client connected at: " + clientSocket.getRemoteSocketAddress());
                ClientConnection clientConnection = new ClientConnection(clientSocket);
                connections.add(clientConnection);
                notifyListenerStatus(clientConnection, ConnectionStatus.CONNECTED);

                new Thread(() -> {
                    try {
                        clientConnection.listen(listener);
                    } catch (PlayerDisconnectedException e) {
                        LOG.warn("Player disconnected: " + clientSocket.getRemoteSocketAddress());
                        notifyListenerStatus(clientConnection, ConnectionStatus.DISCONNECTED);
                    } catch (ConnectionException e) {
                        LOG.error("Connection error with client: " + clientSocket.getRemoteSocketAddress(), e.getCause());
                        notifyListenerStatus(clientConnection, ConnectionStatus.FAILED);
                    } finally {
                        connections.remove(clientConnection);
                        clientConnection.close();
                        LOG.log("Client disconnected: " + clientSocket.getRemoteSocketAddress());
                    }
                }).start();

            } catch (IOException e) {
                if (running) {
                    LOG.error("Error accepting client connection.", e);
                    notifyListenerStatus(null, ConnectionStatus.DISCONNECTED);
                }
            }
        }
    }

    /**
     * Sends a raw payload to all currently connected clients.
     *
     * <p>Failed sends are logged individually without interrupting the broadcast to other clients.
     * For targeted messaging, use {@code SessionRegistry} directly.</p>
     *
     * @param payload the raw bytes to broadcast
     */
    @Override
    public void sendRaw(byte[] payload) {
        if (payload == null) return;
        for (ClientConnection connectedClient : connections) {
            try {
                connectedClient.send(payload);
            } catch (ConnectionException e) {
                LOG.warn("Failed to send message to client. : " + connectedClient.getRemoteSocketAddress());
            }
        }
    }

    /**
     * Stops the server, closes the server socket, and disconnects all active clients.
     *
     * <p>Notifies the listener with {@link ConnectionStatus#DISCONNECTED} after cleanup.</p>
     */
    @Override
    public void close() {
        LOG.log("Stopping the server...");
        running = false;
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException e) {
            LOG.warn("Failed to close server socket: " + e.getMessage());
        }
        for (ClientConnection connectedClient : connections) {
            connectedClient.close();
        }
        connections.clear();
        notifyListenerStatus(null, ConnectionStatus.DISCONNECTED);
        LOG.log("Server stopped successfully.");
    }

    public int getPort() {
        if (serverSocket == null) {
            return -1;
        }

        return serverSocket.getLocalPort();
    }
}
