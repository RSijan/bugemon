package ulb.network.transport;

import java.io.*;
import java.net.Socket;
import java.net.SocketAddress;

/**
 * ClientConnection class manages the connection between the client and the server.
 * It handles the sending and receiving of messages through the socket.
 */
public class ClientConnection {
    private final Socket socket;
    private final DataInputStream input;
    private final DataOutputStream output;
    private String playerId;

    /**
     * Creates a connection wrapper around the given socket and its streams.
     *
     * @param socket the socket to be wrapped
     * @throws IOException if an I/O error occurs when creating the input or output stream
     */
    public ClientConnection(Socket socket) throws IOException {
        this.socket = socket;
        this.input = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
        this.output = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
    }

    public String getPlayerId() {
        return playerId;
    }

    public void setPlayerId(String playerId) {
        this.playerId = playerId;
    }

    /**
     * Blocks and forwards each received raw payload to the listener.
     *
     * @param listener the listener that will handle the received messages
     * @throws IOException if an I/O error occurs while listening for messages
     */
    public void listen(ServerTransportListener listener) throws IOException {
        while (!socket.isClosed()) {
            int length = input.readInt();
            if (length <= 0) {
                continue;
            }
            byte[] payload = new byte[length];
            input.readFully(payload);
            if (listener != null) {
                listener.onRawMessageReceived(this, payload);
            }
        }
    }

    /**
     * Sends a raw payload length-prefixed over the socket.
     *
     * @param payload the message payload to be sent
     * @throws IOException if an I/O error occurs while sending the message
     */
    public void send(byte[] payload) throws IOException {
        if (payload == null) {
            return;
        }
        output.writeInt(payload.length);
        output.write(payload);
        output.flush();
    }

    /**
     * Closes streams and the underlying socket.
     */
    public void close() {
        try {
            input.close();
        } catch (IOException ignored) {
            // ignore
        }
        try {
            output.close();
        } catch (IOException ignored) {
            // ignore
        }
        try {
            socket.close();
        } catch (IOException ignored) {
            // ignore
        }
    }

    /**
     * Returns the underlying socket for identification or routing.
     *
     * @return the socket associated with this connection
     */
    public Socket getSocket() {
        return socket;
    }

    /**
     * Returns the underlying socket address for identification or routing.
     *
     * @return the socket address associated with this connection
     */
    public SocketAddress getRemoteSocketAddress() {
        return socket.getRemoteSocketAddress();
    }

}
