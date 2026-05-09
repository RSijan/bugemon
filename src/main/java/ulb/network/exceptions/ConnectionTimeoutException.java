package ulb.network.exceptions;

/**
 * Thrown when a connection attempt exceeds the allowed time limit
 * and no response is received from the remote peer.
 */
public class ConnectionTimeoutException extends NetworkException {

    /**
     * Constructs a new {@code ConnectionTimeoutException} with the specified message and cause.
     *
     * @param message a description including the timeout duration
     * @param cause   the underlying {@link java.net.SocketTimeoutException}
     */
    public ConnectionTimeoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
