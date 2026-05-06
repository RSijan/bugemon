package ulb.network.transport;

import org.junit.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;

/**
 * Tests for TCP transports using localhost sockets.
 * These tests validate connection status callbacks and raw payload delivery
 * without requiring higher-level protocol classes.
 */
public class TcpTransportTest {

    /**
     * Verifies that a client can connect to the server and both sides report CONNECTED.
     */
    @Test
    public void testClientServerConnectsAndStatus() throws Exception {
        int port = findFreePort();
        TcpServerTransport server = new TcpServerTransport();
        TcpClientTransport client = new TcpClientTransport();

        TestListener serverListener = new TestListener(0);
        TestListener clientListener = new TestListener(0);
        AtomicReference<Throwable> serverError = new AtomicReference<>();
        AtomicReference<Throwable> clientError = new AtomicReference<>();

        server.startServer(port);
        startListeningAsync(server, serverListener, serverError);
        startListeningAsync(client, clientListener, clientError);

        client.connect("127.0.0.1", port);

        assertTrue("Server should report CONNECTED", serverListener.awaitConnected(2000));
        assertTrue("Client should report CONNECTED", clientListener.awaitConnected(2000));

        assertNoAsyncError(serverError);
        assertNoAsyncError(clientError);

        client.close();
        server.close();
    }

    /**
     * Verifies that raw byte payloads can be sent from client to server and back.
     */
    @Test
    public void testRawMessageRoundTrip() throws Exception {
        int port = findFreePort();
        TcpServerTransport server = new TcpServerTransport();
        TcpClientTransport client = new TcpClientTransport();

        TestListener serverListener = new TestListener(1);
        TestListener clientListener = new TestListener(1);
        AtomicReference<Throwable> serverError = new AtomicReference<>();
        AtomicReference<Throwable> clientError = new AtomicReference<>();

        server.startServer(port);
        startListeningAsync(server, serverListener, serverError);
        startListeningAsync(client, clientListener, clientError);

        client.connect("127.0.0.1", port);
        assertTrue("Server should report CONNECTED", serverListener.awaitConnected(2000));
        assertTrue("Client should report CONNECTED", clientListener.awaitConnected(2000));

        byte[] clientMsgRaw = "ping".getBytes(StandardCharsets.UTF_8);
        client.sendRaw(clientMsgRaw);
        assertTrue("Server should receive payload", serverListener.awaitMessage(2000));
        assertArrayEquals(clientMsgRaw, serverListener.getLastMessage());

        byte[] serverMsgRaw = "pong".getBytes(StandardCharsets.UTF_8);
        server.sendRaw(serverMsgRaw);
        assertTrue("Client should receive payload", clientListener.awaitMessage(2000));
        assertArrayEquals(serverMsgRaw, clientListener.getLastMessage());

        assertNoAsyncError(serverError);
        assertNoAsyncError(clientError);

        client.close();
        server.close();
    }

    /**
     * Runs the blocking listen loop on a daemon thread and captures any failures.
     */
    private static <L> void startListeningAsync(Transport<L> transport, L listener, AtomicReference<Throwable> errorRef) {
        Thread thread = new Thread(() -> {
            try {
                transport.startListening(listener);
            } catch (Throwable t) {
                errorRef.set(t);
            }
        }, "transport-listener");
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Allocates a free local port for a temporary server instance.
     */
    private static int findFreePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    /**
     * Fails the test if the listener thread captured an unexpected exception.
     */
    private static void assertNoAsyncError(AtomicReference<Throwable> errorRef) {
        Throwable error = errorRef.get();
        if (error != null) {
            throw new AssertionError("Listener thread failed", error);
        }
    }

    /**
     * Test-only listener that records status transitions and raw payloads.
     */
    private static class TestListener implements ClientTransportListener, ServerTransportListener {
        private final CountDownLatch connectedLatch = new CountDownLatch(1);
        private final CountDownLatch messageLatch;
        private final List<byte[]> messages = Collections.synchronizedList(new ArrayList<>());

        /**
         * Creates a listener configured to wait for a specific number of messages.
         */
        private TestListener(int expectedMessages) {
            this.messageLatch = new CountDownLatch(expectedMessages);
        }

        /**
         * Marks the connection as established when CONNECTED is reported.
         */
        @Override
        public void onStatusChanged(ConnectionStatus status) {
            if (status == ConnectionStatus.CONNECTED) {
                connectedLatch.countDown();
            }
        }

        /**
         * Records a received payload and releases any waiting test threads.
         */
        @Override
        public void onRawMessageReceived(byte[] payload) {
            messages.add(payload);
            messageLatch.countDown();
        }

        @Override
        public void onStatusChanged(ClientConnection connection, ConnectionStatus status) {
            onStatusChanged(status);
        }

        @Override
        public void onRawMessageReceived(ClientConnection connection, byte[] payload) {
            onRawMessageReceived(payload);
        }

        /**
         * Waits for the CONNECTED status within the timeout.
         */
        private boolean awaitConnected(long timeoutMs) throws InterruptedException {
            return connectedLatch.await(timeoutMs, TimeUnit.MILLISECONDS);
        }

        /**
         * Waits for the expected message count within the timeout.
         */
        private boolean awaitMessage(long timeoutMs) throws InterruptedException {
            return messageLatch.await(timeoutMs, TimeUnit.MILLISECONDS);
        }

        /**
         * Returns the last captured payload, or null if none were received.
         */
        private byte[] getLastMessage() {
            synchronized (messages) {
                return messages.isEmpty() ? null : messages.get(messages.size() - 1);
            }
        }
    }
}

