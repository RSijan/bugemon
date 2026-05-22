package ulb.network.transport;

import java.io.IOException;

/**
 * Abstract base class for all network transport implementations.
 *
 * <p>Defines the common contract for connecting, listening, sending,
 * and closing a network transport, regardless of the underlying protocol.</p>
 *
 * @param <L> the type of listener that receives transport events
 */
public abstract class Transport<L> {

    public void connect(String host, int port) throws IOException {
    }

    public void startListening(L listener) {
    }

    public void sendRaw(byte[] payload) {
    }

    public void close() {
    }
}
