package ulb.network.transport;

import ulb.config.NetworkConfig;

public class TcpServerTransport extends Transport {

    private int port = NetworkConfig.DEFAULT_PORT;
    private final int backlog = NetworkConfig.DEFAULT_BACKLOG;

    public TcpServerTransport() {
        // TODO: implement
    }

    public void startServer(int port) {
        // TODO: implement
    }

    @Override
    public void startListening(TransportListener listener) {
        // TODO: implement
    }

    @Override
    public void sendRaw(byte[] payload) {
        // TODO: implement
    }

    @Override
    public void close() {
        // TODO: implement
    }
}


