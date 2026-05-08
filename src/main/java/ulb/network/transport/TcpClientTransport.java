package ulb.network.transport;

import ulb.config.NetworkConfig;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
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
    private ConnectionStatus currentStatus = ConnectionStatus.DISCONNECTED;

    /**
     * Notifies the listener about a connection status change.
     */
    private void notifyStatus(ConnectionStatus status) {
        this.currentStatus = status;
        if (listener != null) listener.onStatusChanged(status);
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
     * Connects to the specified host and port using the configured timeouts.
     */
    @Override
    public void connect(String host, int port) {
        notifyStatus(ConnectionStatus.CONNECTING);
        try {
            socket = new Socket();
            socket.connect(new InetSocketAddress(host, port), NetworkConfig.CONNECT_TIMEOUT_MS);
            if (NetworkConfig.READ_TIMEOUT_MS > 0) {
                socket.setSoTimeout(NetworkConfig.READ_TIMEOUT_MS);
            }
            input = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
            output = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()));
            readyLatch.countDown();
            notifyStatus(ConnectionStatus.CONNECTED);
        } catch (IOException e) {
            readyLatch.countDown();
            notifyStatus(ConnectionStatus.FAILED);
        }
    }

    /**
     * Blocks and forwards received payloads to the provided listener.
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
        } catch (IOException e) {
            notifyStatus(ConnectionStatus.DISCONNECTED);
        }
    }

    /**
     * Sends a raw payload to the connected server.
     */
    @Override
    public void sendRaw(byte[] payload) {
        if (output == null || payload == null) return;
        try {
            output.writeInt(payload.length);
            output.write(payload);
            output.flush();
        } catch (IOException e) {
            notifyStatus(ConnectionStatus.DISCONNECTED);
        }
    }

    /**
     * Closes the client socket and associated streams.
     */
    @Override
    public void close() {
        try {
            if (input != null) input.close();
        } catch (IOException ignored) {
            // ignore
        }
        try {
            if (output != null) output.close();
        } catch (IOException ignored) {
            // ignore
        }
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {
            // ignore
        }
        notifyStatus(ConnectionStatus.DISCONNECTED);
    }

}
