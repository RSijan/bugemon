package ulb.network.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import ulb.network.ClientNetworkListener;
import ulb.network.ListenerThread;
import ulb.network.SenderThread;
import ulb.network.exceptions.MalformedMessageException;
import ulb.network.exceptions.UnknownMessageTypeException;
import ulb.network.messages.MessageParser;
import ulb.network.messages.NetworkMessage;
import ulb.network.transport.ClientTransportListener;
import ulb.network.transport.ConnectionStatus;
import ulb.network.transport.TcpClientTransport;
import ulb.utils.DisconnectPopupHandler;
import ulb.utils.Log;

import javafx.application.Platform;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Singleton service managing network communications on the client side.
 * Acts as the bridge between raw transport threads and the JavaFX application logic.
 */
@Singleton
public class NetworkService implements ClientTransportListener {

    private static final Log LOG = new Log(NetworkService.class);

    private SenderThread senderThread;
    private TcpClientTransport transport;
    private String localPlayerId;

    private final MessageParser parser = new MessageParser();

    /** List of observers (controllers) listening for network messages */
    private final List<ClientNetworkListener> registerListener = new ArrayList<>();

    @Inject
    public NetworkService(DisconnectPopupHandler disconnectPopupHandler) {
        // We always want at least a DisconnectPopupHandler
        registerListener.add(disconnectPopupHandler);
    }

    /**
     * Connects to a remote server and starts the networking threads.
     * <p>
     * This method establishes a TCP connection to the specified host.
     * If the connection succeeds, the sender and listener threads
     * are started automatically.
     * </p>
     *
     * <p>
     * All spawned threads are configured as daemon threads so they
     * terminate automatically when the application exits.
     * </p>
     *
     * @param ip the target server IP address
     * @param port the target server port
     *
     * @throws IOException if the connection to the server fails
     */
    public void connect(String ip, int port) throws IOException {

        transport = new TcpClientTransport();

        /*
         * This can throw IOException if:
         * - the host does not exist
         * - the server is offline
         * - the port is incorrect
         * - the connection times out
         */
        transport.connect(ip, port);

        senderThread = new SenderThread(transport);

        Thread sender = new Thread(senderThread, "Sender-Thread");
        sender.setDaemon(true);
        sender.start();

        ListenerThread listenerThread =
                new ListenerThread(transport, this);

        Thread listener =
                new Thread(listenerThread, "Listener-Thread");

        listener.setDaemon(true);
        listener.start();
    }

    /**
     * Disconnects from the current server.
     */
    public void disconnect() {
        if (transport != null) {
            transport.close();
            transport = null;
        }
    }

    /**
     * Sets the local player identifier.
     *
     * @param playerId the local player ID
     */
    public void setLocalPlayerId(String playerId) {

        this.localPlayerId = playerId;
    }

    /**
     * Queues a message to be sent asynchronously by the sender thread.
     * @param message The NetworkMessage object to send.
     */
    public void sendMessage(NetworkMessage message){
        if(senderThread != null){
            senderThread.addMessage(message);
        }
    }

    /**
     * Registers a new observer to receive parsed network messages.
     * @param listener A controller implementing the ClientNetworkListener interface.
     */
    public void addObserver(ClientNetworkListener listener) {
        if (!registerListener.contains(listener)) {
            registerListener.add(listener);
        }
    }

    /**
     * Callback for connection status updates from the transport layer.
     */
    @Override
    public void onStatusChanged(ConnectionStatus status) {
        if (status == ConnectionStatus.DISCONNECTED) {
            LOG.warn("Connection lost -> status: " + status);
            registerListener.forEach(ClientNetworkListener::onDisconnected);
        }
    }

    /**
     * Processes raw bytes received from the ListenerThread.
     * Translates bytes into a JSON string, then into a NetworkMessage object.
     * Finally, broadcasts the message to all observers on the JavaFX Application Thread.
     */
    @Override
    public void onRawMessageReceived(byte[] payload){
        if (payload == null || payload.length == 0) {
            LOG.warn("Received null or empty payload, ignoring.");
            return;
        }

        String receivedJson = new String(payload, StandardCharsets.UTF_8);
        LOG.log("Message received: " + receivedJson);

        NetworkMessage message;
        try {
            message = parser.parse(receivedJson);
        } catch (MalformedMessageException e) {
            LOG.warn("Malformed message received: " + e.getMessage());
            return;
        } catch (UnknownMessageTypeException e) {
            LOG.warn("Unknown message type received: " + e.getMessage());
            return;
        }

        Platform.runLater(() -> {
            List<ClientNetworkListener> currentSubscribers = new ArrayList<>(registerListener);

            // Broadcast the parsed message to all registered observers (controllers)
            for (ClientNetworkListener listener : currentSubscribers) {
                listener.onMessageReceived(message);
            }
        });
    }

    /**
     * Returns the local player identifier.
     *
     * @return the local player ID
     */
    public String getLocalPlayerId() {

        return localPlayerId;
    }

    /**
     * Returns whether the client is currently connected
     * to a remote server.
     *
     * @return true if connected, false otherwise
     */
    public boolean isConnected() {
        return transport != null && transport.getCurrentStatus() == ConnectionStatus.CONNECTED;
    }
}