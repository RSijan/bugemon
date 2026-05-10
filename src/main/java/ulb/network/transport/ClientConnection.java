package ulb.network.transport;

import ulb.network.exceptions.ConnectionException;
import ulb.network.exceptions.PlayerDisconnectedException;

import java.io.*;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketException;
import java.util.logging.Logger;

/**
 * ClientConnection class manages the connection between the client and the server.
 * It handles the sending and receiving of messages through the socket.
 */
public class ClientConnection {
    private final Socket socket;
    private final DataInputStream input;
    private final DataOutputStream output;
    private static final Logger logger = Logger.getLogger(ClientConnection.class.getName());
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
     *
     * @throws PlayerDisconnectedException if the client disconnects unexpectedly
     * @throws ConnectionException if an I/O error occurs while listening
     */
    public void listen(ServerTransportListener listener)
            throws PlayerDisconnectedException, ConnectionException {

        try {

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

        } catch (EOFException e) {

            // Proper client disconnection
            throw new PlayerDisconnectedException(
                    "Player " + playerId + " disconnected",
                    e
            );

        } catch (SocketException e) {

            /*
             * Socket closed during server shutdown.
             * This is expected and should not be treated
             * as a connection error.
             */
            if (socket.isClosed()) {
                return;
            }
            throw new ConnectionException(
                    "Socket error while listening to player "
                            + playerId, e);

        } catch (IOException e) {
            throw new ConnectionException(
                    "I/O error while listening to player "
                            + playerId, e);
        }
    }

    /**
     * Sends a raw payload length-prefixed over the socket.
     *
     * @param payload the message payload to be sent
     * @throws ConnectionException if an I/O error occurs while sending
     */
    public void send(byte[] payload) throws ConnectionException {
        if (payload == null) return;
        try {
            output.writeInt(payload.length);
            output.write(payload);
            output.flush();
        } catch (IOException e) {
            throw new ConnectionException(
                    "Failed to send message to player " + playerId, e);
        }
    }

    /**
     * Closes streams and the underlying socket, logging any errors encountered.
     */
    public void close() {
        try {
            input.close();
        } catch (IOException e) {
            logger.warning("Failed to close input stream: " + e.getMessage());
        }
        try {
            output.close();
        } catch (IOException e) {
            logger.warning("Failed to close output stream: " + e.getMessage());
        }
        try {
            socket.close();
        } catch (IOException e) {
            logger.warning("Failed to close socket: " + e.getMessage());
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
