package ulb.network.transport;


/**
 * Listener for server-side network events.
 *
 * <p>Implemented by classes that need to react to client connection changes
 * and incoming raw messages on the server side.</p>
 */
public interface ServerTransportListener {
    void onStatusChanged(ClientConnection connection, ConnectionStatus status);
    void onRawMessageReceived(ClientConnection connection, byte[] payload);
}
