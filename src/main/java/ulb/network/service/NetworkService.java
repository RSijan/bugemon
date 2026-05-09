package ulb.network.service;

import ulb.network.ClientNetworkListener;
import ulb.network.ListenerThread;
import ulb.network.SenderThread;
import ulb.network.exceptions.MalformedMessageException;
import ulb.network.exceptions.UnknownMessageTypeException;
import ulb.network.messages.MessageParser;
import ulb.network.messages.NetworkMessage;
import ulb.network.server.Server;
import ulb.network.transport.ClientTransportListener;
import ulb.network.transport.ConnectionStatus;
import ulb.network.transport.TcpClientTransport;
import ulb.utils.Log;


import javafx.application.Platform;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class NetworkService implements ClientTransportListener {

    private static final Log LOG = new Log(NetworkService.class);

    private static NetworkService instance;
    private TcpClientTransport transport;
    private SenderThread senderThread;

    private final MessageParser parser = new MessageParser();
    private final List<ClientNetworkListener> registerListener = new ArrayList<>();

    private NetworkService(){}

    public static NetworkService getInstance(){
        if(instance == null){
            instance = new NetworkService();
        }
        return instance;
    }

    public void connect(String ip, int port){

        Thread connectionThread = new Thread(() -> {
            transport = new TcpClientTransport();
            transport.connect(ip, port);

            // 2. Thread d'envoi
            senderThread = new SenderThread(transport);
            Thread sender = new Thread(senderThread, "Sender-Thread");
            sender.setDaemon(true);
            sender.start();

            ListenerThread listenerThread = new ListenerThread(transport, this);
            Thread listener = new Thread(listenerThread, "Listener-Thread");
            listener.setDaemon(true);
            listener.start();

        });

        connectionThread.setDaemon(true);
        connectionThread.start();
    }

    /**
     * Queues the message for sending by the sender thread.
     */
    public void sendMessage(NetworkMessage message){
        if(senderThread != null){
            senderThread.addMessage(message);
        }
    }


    public void addObserver(ClientNetworkListener listener) {
        if (!registerListener.contains(listener)) {
            registerListener.add(listener);
        }
    }

    @Override
    public void onStatusChanged(ConnectionStatus status) {
        if (status == ConnectionStatus.DISCONNECTED) {
            LOG.warn("Connection lost -> status: " + status);
        }
    }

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

            for (ClientNetworkListener listener : currentSubscribers) {
                listener.onMessageReceived(message);
            }

        });
    }

}