package ulb.network.transport;

/**
 * Listener for server-side network events.
 */
public interface ServerTransportListener {
    void onStatusChanged(ClientConnection connection, ConnectionStatus status);
    void onRawMessageReceived(ClientConnection connection, byte[] payload);
}
