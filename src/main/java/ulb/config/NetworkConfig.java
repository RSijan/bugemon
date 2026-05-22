package ulb.config;

/**
 * Configuration constants for network connections
 */
@SuppressWarnings({"java:S1118"})
public class NetworkConfig {

    /**
     * Maximum time in milliseconds to wait when establishing a connection
     */
    public static final int CONNECT_TIMEOUT_MS = 5000;

    /**
     * Maximum time in milliseconds to wait when reading data
     */
    public static final int READ_TIMEOUT_MS = 0;

    /**
     * Maximum queue length for incoming connection requests
     */
    public static final int DEFAULT_BACKLOG = 10;
}