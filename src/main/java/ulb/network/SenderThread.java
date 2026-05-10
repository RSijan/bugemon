package ulb.network;

import com.google.gson.Gson;
import ulb.network.messages.NetworkMessage;
import ulb.network.transport.TcpClientTransport;
import ulb.utils.Log;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;


public class SenderThread implements Runnable {

    private final TcpClientTransport transport;
    private final BlockingQueue<NetworkMessage> messageQueue;
    private static final Log LOG = new Log(SenderThread.class);
    private final Gson gson;
    private volatile boolean running = true;

    /**
     * @param transport The TCP transport layer used to send raw data.
     */
    public SenderThread(TcpClientTransport transport){
        if (transport == null) {
            throw new IllegalArgumentException("Transport cannot be null");
        }
        this.transport = transport;
        this.messageQueue = new LinkedBlockingQueue<>();
        this.gson = new Gson();
    }

    /**
     * Adds a message to the queue to be sent by the thread.
     * @param message The NetworkMessage to be enqueued.
     */
    public void addMessage(NetworkMessage message){
        if (message == null) {
            LOG.warn("Attempted to enqueue a null message, ignoring.");
            return;
        }
        messageQueue.add(message);
    }

    /**
     * Main loop: takes messages from the queue, converts them to JSON, and sends them via TCP.
     */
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
                Thread.currentThread().interrupt();
                LOG.warn("SenderThread interrupted, stopping.");
            }
        }
    }
}