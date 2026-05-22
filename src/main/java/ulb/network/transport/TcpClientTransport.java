package ulb.network.transport;

import ulb.config.NetworkConfig;
import ulb.utils.Log;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * TCP client transport that connects to a host, sends length-prefixed raw payloads,
 * and forwards received bytes to a listener.
 */
public class TcpClientTransport extends Transport<ClientTransportListener> {
    private Socket socket;
    private DataInputStream input;
    private DataOutputStream output;
    private ClientTransportListener listener;
    private final CountDownLatch readyLatch = new CountDownLatch(1);
    private static final Log LOG = new Log(TcpClientTransport.class);
    private ConnectionStatus currentStatus = ConnectionStatus.DISCONNECTED;

    /**
     * Notifies the listener about a connection status change.
     */
    private void notifyStatus(ConnectionStatus status) {
        if (currentStatus == status) {
            return;
        }
        this.currentStatus = status;
        if (listener != null) {
            listener.onStatusChanged(status);
        }
    }

    /**
     * Notifies the listener about a received raw payload.
     */
    private void notifyMessage(byte[] payload) {
        if (listener != null) listener.onRawMessageReceived(payload);
    }

    /**
     * Waits for the connect attempt to complete or time out.
     */
    private boolean awaitReady() {
        try {
            return readyLatch.await(NetworkConfig.CONNECT_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }


    /**
     * Connects to the specified host and port using the configured connection timeout.
     *
     * <p>
     * Sets the read timeout on the socket if configured.
     * Notifies the listener with {@link ConnectionStatus#CONNECTED} on success,
     * or {@link ConnectionStatus#FAILED} if the connection fails.
     * </p>
     *
     * @param host the remote hostname or IP address
     * @param port the remote port number
     *
     * @throws IOException if the connection fails or times out
     */
    @Override
    public void connect(String host, int port) throws IOException {

        notifyStatus(ConnectionStatus.CONNECTING);

        try {

            socket = new Socket();

            socket.connect(
                    new InetSocketAddress(host, port),
                    NetworkConfig.CONNECT_TIMEOUT_MS
            );

            if (NetworkConfig.READ_TIMEOUT_MS > 0) {
                socket.setSoTimeout(NetworkConfig.READ_TIMEOUT_MS);
            }

            input = new DataInputStream(
                    new BufferedInputStream(socket.getInputStream())
            );

            output = new DataOutputStream(
                    new BufferedOutputStream(socket.getOutputStream())
            );

            readyLatch.countDown();

            notifyStatus(ConnectionStatus.CONNECTED);

        } catch (SocketTimeoutException e) {

            LOG.warn("Connection timed out to " + host + ":" + port);

            readyLatch.countDown();

            notifyStatus(ConnectionStatus.FAILED);

            throw e;

        } catch (IOException e) {

            LOG.warn("Failed to connect to " + host + ":" + port + " (" + e.getMessage() + ")");
            readyLatch.countDown();
            notifyStatus(ConnectionStatus.FAILED);

            throw e;
        }
    }


    /**
     * Blocks and forwards each received raw payload to the provided listener.
     *
     * <p>Waits for the connection to be ready before starting the read loop.
     * Distinguishes between server-side disconnection (EOF), read timeout,
     * and general I/O errors, notifying the listener accordingly.</p>
     *
     * @param listener the {@link ClientTransportListener} to receive incoming messages and status updates
     */
    @Override
    public void startListening(ClientTransportListener listener) {
        this.listener = listener;

        if (currentStatus != ConnectionStatus.DISCONNECTED) {
            listener.onStatusChanged(currentStatus);
        }

        if (!awaitReady() || socket == null || input == null) {
            notifyStatus(ConnectionStatus.DISCONNECTED);
            return;
        }
        try {
            while (!socket.isClosed()) {
                int length = input.readInt();
                if (length <= 0) continue;
                byte[] payload = new byte[length];
                input.readFully(payload);
                notifyMessage(payload);
            }
        } catch (EOFException e) {
            LOG.warn("Server disconnected (EOF)");
            notifyStatus(ConnectionStatus.DISCONNECTED);
        } catch (SocketTimeoutException e) {
            LOG.warn("Read timeout -> server unreachable");
            notifyStatus(ConnectionStatus.FAILED);
        } catch (IOException e) {
            LOG.error("I/O error while listening", e);
            notifyStatus(ConnectionStatus.DISCONNECTED);
        }
    }

    /**
     * Sends a length-prefixed raw payload to the connected server.
     *
     * <p>Does nothing if the output stream is not initialized or the payload is null.
     * Logs and notifies disconnection if the send operation fails.</p>
     *
     * @param payload the raw bytes to send
     */
    @Override
    public void sendRaw(byte[] payload) {
        if (output == null || payload == null) return;
        try {
            output.writeInt(payload.length);
            output.write(payload);
            output.flush();
        } catch (IOException e) {
            LOG.error("Failed to send payload to server", e);
            notifyStatus(ConnectionStatus.DISCONNECTED);
        }
    }

    /**
     * Closes the input stream, output stream, and underlying socket, logging any errors encountered.
     *
     * <p>Notifies the listener with {@link ConnectionStatus#DISCONNECTED} after cleanup,
     * regardless of whether any stream failed to close.</p>
     */
    @Override
    public void close() {
        try {
            if (input != null) input.close();
        } catch (IOException e) {
            LOG.warn("Failed to close input stream: " + e.getMessage());
        }
        try {
            if (output != null) output.close();
        } catch (IOException e) {
            LOG.warn("Failed to close output stream: " + e.getMessage());
        }
        try {
            if (socket != null) socket.close();
        } catch (IOException e) {
            LOG.warn("Failed to close socket: " + e.getMessage());
        }
        notifyStatus(ConnectionStatus.DISCONNECTED);
    }

    /**
     * Returns the current connection status.
     *
     * @return the current ConnectionStatus
     */
    public ConnectionStatus getCurrentStatus() {
        return currentStatus;
    }

}
