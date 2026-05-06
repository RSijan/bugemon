package ulb.network.transport;

import ulb.config.NetworkConfig;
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
    private final List<ClientConnection> connections = new CopyOnWriteArrayList<>(); // cause it's thread-safe

    public TcpServerTransport() {
    }

    /**
     * Starts the server socket on the specified port.
     */
    public void startServer(int port) {
        try {
            serverSocket = new ServerSocket(port, NetworkConfig.DEFAULT_BACKLOG);
            running = true;
            LOG.log("Server started on port " + port);
        } catch (IOException e){
            LOG.error("Failed to start server on port " + port, e);
            notifyListenerStatus(null, ConnectionStatus.FAILED);
        }
    }

    /**
     * Notifies the listener about a connection status change.
     */
    private void notifyListenerStatus(ClientConnection conn, ConnectionStatus status) {
        if (listener != null) listener.onStatusChanged(conn, status);
    }

    /**
     * Accepts client connections in a loop and starts a listener thread for each.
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
                    } catch (IOException e) {
                        notifyListenerStatus(clientConnection, ConnectionStatus.DISCONNECTED);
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
     * Sends a raw payload to all connected clients.
     * Note: Targeted messaging should be done via SessionRegistry using specific ClientConnections.
     */
    @Override
    public void sendRaw(byte[] payload) {
        if (payload == null) return;
        for (ClientConnection connectedClient : connections) {
            try {
                connectedClient.send(payload);
            } catch (IOException e) {
                LOG.warn("Failed to send message to client. : " + connectedClient.getRemoteSocketAddress());
            }
        }
    }

    /**
     * Stops the server and closes all active client connections.
     */
    @Override
    public void close() {
        LOG.log("Stopping the server...");
        running = false;
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException ignored) {
            // ignore
        }
        for (ClientConnection connectedClient : connections) {
            connectedClient.close();
        }
        connections.clear();
        notifyListenerStatus(null, ConnectionStatus.DISCONNECTED);
        LOG.log("Server stopped successfully.");
    }
}
