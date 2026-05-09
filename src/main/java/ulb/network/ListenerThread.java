package ulb.network;

import ulb.network.transport.ClientTransportListener;
import ulb.network.transport.TcpClientTransport;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

public class ListenerThread implements Runnable {

    private final TcpClientTransport transport;
    private final ClientTransportListener listener;

    public ListenerThread(TcpClientTransport transport, ClientTransportListener listener){
        this.transport = transport;
        this.listener = listener;

    }

    @Override
    public void run(){
        transport.startListening(listener);
    }



}
