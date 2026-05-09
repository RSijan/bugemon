package ulb.network.service;


import ulb.network.ListenerThread;
import ulb.network.SenderThread;
import ulb.network.messages.NetworkMessage;
import ulb.network.transport.ClientTransportListener;
import ulb.network.transport.ConnectionStatus;
import ulb.network.transport.TcpClientTransport;

public class NetworkService implements ClientTransportListener {

    private static NetworkService instance;
    private TcpClientTransport transport;
    private SenderThread senderThread;

    private NetworkService(){}

    public static NetworkService getInstance(){
        if(instance == null){
            instance = new NetworkService();
        }
        return instance;
    }

    public void connect(String ip, int port){
        new Thread(() -> {
            transport = new TcpClientTransport();
            transport.connect(ip, port);

            senderThread = new SenderThread(transport);
            new Thread(senderThread, "Sender-Thread").start();

            ListenerThread listenerThread = new ListenerThread(transport, this);
            new Thread(listenerThread, "Listener-Thread").start();

        }).start();
    }

    /**
     * Queues the message for sending by the sender thread.
     */
    public void sendMessage(NetworkMessage message){
        if(senderThread != null){
            senderThread.addMessage(message);
        }
    }







    @Override
    public void onStatusChanged(ConnectionStatus status) {

        if (status == ConnectionStatus.DISCONNECTED) {
            // TODO: deconnection, erreur ou affichage a mettre, FIRASSE
        }
    }

    @Override
    public void onRawMessageReceived(byte[] payload){



    }



}
