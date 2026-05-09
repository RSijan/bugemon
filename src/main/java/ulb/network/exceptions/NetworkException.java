package ulb.network.exceptions;

/**
 * Base checked exception for all network-level errors in the multiplayer layer.
 */
public class NetworkException extends MultiplayerException {

    /**
     * Constructs a new {@code NetworkException} with the specified message and cause.
     *
     * @param message a description of the network error
     * @param cause   the underlying exception, or {@code null}
     */
    public NetworkException(String message, Throwable cause) {
        super(message, cause);
    }
}

