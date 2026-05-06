package ulb.network.transport;

/**
 * Listener for client-side network events.
 */
public interface ClientTransportListener {
    void onStatusChanged(ConnectionStatus status);
    void onRawMessageReceived(byte[] payload);
}
