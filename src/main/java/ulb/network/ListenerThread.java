package ulb.network;

import ulb.network.transport.ClientTransportListener;
import ulb.network.transport.TcpClientTransport;

/**
 * Background thread that continuously listens for incoming network data.
 * It prevents the main UI thread from blocking while waiting for messages.
 */
public class ListenerThread implements Runnable {

    private final TcpClientTransport transport;
    private final ClientTransportListener listener;

    /**
     * @param transport The TCP transport layer.
     * @param listener The callback service (NetworkService) to handle received data.
     */
    public ListenerThread(TcpClientTransport transport, ClientTransportListener listener){
        if (transport == null || listener == null) {
            throw new IllegalArgumentException("Transport and Listener cannot be null");
        }
        this.transport = transport;
        this.listener = listener;
    }

    /**
     * Starts the blocking listening loop in the transport layer.
     */
    @Override
    public void run(){
        transport.startListening(listener);
    }
}