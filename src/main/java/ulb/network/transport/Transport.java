package ulb.network.transport;

public abstract class Transport<L> {

    public void connect(String host, int port) {
    }

    public void startListening(L listener) {
    }

    public void sendRaw(byte[] payload) {
    }

    public void close() {
    }
}
