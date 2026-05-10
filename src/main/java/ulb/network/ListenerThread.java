package ulb.network;

import ulb.network.transport.ClientTransportListener;
import ulb.network.transport.TcpClientTransport;



public class ListenerThread implements Runnable {

    private final TcpClientTransport transport;
    private final ClientTransportListener listener;

    public ListenerThread(TcpClientTransport transport, ClientTransportListener listener){
        if (transport == null) {
            throw new IllegalArgumentException("Transport cannot be null");
        }
        if (listener == null) {
            throw new IllegalArgumentException("Listener cannot be null");
        }
        this.transport = transport;
        this.listener = listener;

    }

    @Override
    public void run(){
        transport.startListening(listener);
    }



}
