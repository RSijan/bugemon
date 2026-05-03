package ulb.network.transport;


public abstract class Transport {


    public void connect(String host, int port) {
    }

    public void startListening(TransportListener listener) {
    }

    public void sendRaw(byte[] payload) {
    }

    public void close() {
    }
}
