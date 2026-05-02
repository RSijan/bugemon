package ulb.network.transport;

import ulb.config.NetworkConfig;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class TcpServerTransport extends Transport {

    private TransportListener listener;
    private ServerSocket serverSocket;
    private ClientConnection clientConnection;
    private Socket clientSocket;
    private volatile boolean running;

    public TcpServerTransport() {
    }

    /**
     * Starts the server socket on the specified port.
     */
    public void startServer(int port) {
        try {
            serverSocket = new ServerSocket(port, NetworkConfig.DEFAULT_BACKLOG);
        } catch (IOException e){
            notifyListenerStatus(ConnectionStatus.FAILED);
            //TODO: implement LOG or notify the UI
        }
    }

    /**
     * Notifies the listener about a connection status change.
     */
    private void notifyListenerStatus(ConnectionStatus status) {
        if (listener != null) listener.onStatusChanged(status);
    }


    /**
     * Accepts a client connection and begins receiving raw payloads.
     */
    @Override
    public void startListening(TransportListener listener) {
        this.listener = listener;
        if (serverSocket == null){
            notifyListenerStatus(ConnectionStatus.DISCONNECTED);
            return;
        }
        running = true;
        try {
            clientSocket = serverSocket.accept();
            if (NetworkConfig.READ_TIMEOUT_MS > 0) {
                clientSocket.setSoTimeout(NetworkConfig.READ_TIMEOUT_MS);
            }
            clientConnection = new ClientConnection(clientSocket);
            notifyListenerStatus(ConnectionStatus.CONNECTED);
            while (running) {
                clientConnection.listen(listener);
            }
        } catch (IOException e) {
            if (running) {
                notifyListenerStatus(ConnectionStatus.DISCONNECTED);
            }
        }
    }

    /**
     * Sends a raw payload to the connected client.
     */
    @Override
    public void sendRaw(byte[] payload) {
        if (clientConnection == null || payload == null) return;
        try {
            clientConnection.send(payload);
        } catch (IOException e) {
            notifyListenerStatus(ConnectionStatus.DISCONNECTED);
        }
    }

    /**
     * Stops the server and closes any active client connection.
     */
    @Override
    public void close() {
        running = false;
        if (clientConnection != null) {
            clientConnection.close();
        }
        try {
            if (clientSocket != null) clientSocket.close();
        } catch (IOException ignored) {
            // ignore
        }
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException ignored) {
            // ignore
        }
        notifyListenerStatus(ConnectionStatus.DISCONNECTED);
    }
}
