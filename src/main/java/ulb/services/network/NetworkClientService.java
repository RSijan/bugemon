package ulb.services.network;

import com.google.gson.Gson;
import com.google.inject.Singleton;
import ulb.network.messages.MessageParser;
import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;
import ulb.network.transport.ClientTransportListener;
import ulb.network.transport.ConnectionStatus;
import ulb.network.transport.TcpClientTransport;

import ulb.network.exceptions.MalformedMessageException;
import ulb.network.exceptions.UnknownMessageTypeException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Small client-side network facade.
 * <p>
 * Handles connection + background listening and dispatches parsed {@link NetworkMessage}
 * instances to subscribed handlers by {@link MessageType}.
 * </p>
 */
@Singleton
public class NetworkClientService implements ClientTransportListener {

    private final TcpClientTransport transport;
    private final MessageParser parser;
    private final Gson gson;

    private final Map<MessageType, List<Consumer<NetworkMessage>>> handlers;

    public NetworkClientService() {
        this.transport = new TcpClientTransport();
        this.parser = new MessageParser();
        this.gson = new Gson();
        this.handlers = new ConcurrentHashMap<>();
    }

    /**
     * Connects and starts listening on a background thread.
     */
    public void connectAsync(String host, int port) {
        Thread connectThread = new Thread(() -> transport.connect(host, port), "net-connect");
        connectThread.setDaemon(true);
        connectThread.start();

        Thread listenThread = new Thread(() -> transport.startListening(this), "net-listen");
        listenThread.setDaemon(true);
        listenThread.start();
    }

    public void close() {
        transport.close();
    }

    public void send(NetworkMessage message) {
        if (message == null) {
            return;
        }
        byte[] payload = gson.toJson(message).getBytes(StandardCharsets.UTF_8);
        transport.sendRaw(payload);
    }

    public void on(MessageType type, Consumer<NetworkMessage> handler) {
        handlers.computeIfAbsent(type, k -> new CopyOnWriteArrayList<>()).add(handler);
    }

    @Override
    public void onStatusChanged(ConnectionStatus status) {
        // Intentionally no-op: UI does not currently track connection state.
    }

    @Override
    public void onRawMessageReceived(byte[] payload) {
        if (payload == null) {
            return;
        }
        String receivedJson = new String(payload, StandardCharsets.UTF_8);

        NetworkMessage message;
        try {
            message = parser.parse(receivedJson);
        } catch (MalformedMessageException | UnknownMessageTypeException e) {
            // Catch the exceptions and abort processing this payload
            System.err.println("Failed to parse incoming message: " + e.getMessage());
            return;
        }

        if (message == null) {
            return;
        }

        List<Consumer<NetworkMessage>> listeners = handlers.get(message.getType());
        if (listeners == null || listeners.isEmpty()) {
            return;
        }

        // Ensure UI-facing handlers can safely update JavaFX when available.
        try {
            javafx.application.Platform.runLater(() -> {
                for (Consumer<NetworkMessage> listener : listeners) {
                    listener.accept(message);
                }
            });
        } catch (IllegalStateException noJavaFxToolkit) {
            // Happens in headless/unit-test contexts where JavaFX isn't started.
            for (Consumer<NetworkMessage> listener : listeners) {
                listener.accept(message);
            }
        }
    }
}
