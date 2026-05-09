package ulb.network.exceptions;

/**
 * Thrown when a TCP connection fails or is interrupted unexpectedly
 * during a send or receive operation.
 */
public class ConnectionException extends NetworkException {

    /**
     * Constructs a new {@code ConnectionException} with the specified message and cause.
     *
     * @param message a description of the connection failure
     * @param cause   the underlying {@link java.io.IOException} that triggered this error
     */
    public ConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}


