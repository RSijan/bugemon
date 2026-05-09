package ulb.network;

import com.google.gson.Gson;
import ulb.network.messages.NetworkMessage;
import ulb.network.transport.TcpClientTransport;

import java.nio.charset.StandardCharsets;
import java.util.Deque;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class SenderThread implements Runnable {


    private final TcpClientTransport transport;
    private final BlockingQueue<NetworkMessage> messageQueue;
    private volatile boolean running = true;
    private final Gson gson;

    public SenderThread(TcpClientTransport transport){
        this.transport = transport;
        this.messageQueue = new LinkedBlockingQueue<>();
        this.gson = new Gson();
    }

    public void addMessage(NetworkMessage message){
        messageQueue.add(message);
    }

    @Override
    public void run(){
        while(running){

            try {
                NetworkMessage message = messageQueue.take();

                String messageJson = gson.toJson(message);

                byte[] payload = messageJson.getBytes(StandardCharsets.UTF_8);
                transport.sendRaw(payload);

            } catch (InterruptedException e) {
                running = false;
                throw new RuntimeException(e);

                // TODO: exception Firasse
            }


        }



    }








}
