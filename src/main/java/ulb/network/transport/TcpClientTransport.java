package ulb.network.transport;

import ulb.config.NetworkConfig;

public class TcpClientTransport extends Transport {

    private String host;
    private int port;
    private final int connectTimeoutMs = NetworkConfig.CONNECT_TIMEOUT_MS;
    private final int readTimeoutMs = NetworkConfig.READ_TIMEOUT_MS;

    public TcpClientTransport() {
        // TODO: implement
    }

    @Override
    public void connect(String host, int port) {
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

