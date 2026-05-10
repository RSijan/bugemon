package ulb.network.exceptions;

/**
 * Base checked exception for all multiplayer-related errors in the network layer.
 *
 * <p>Serves as the root of the exception hierarchy, allowing callers to catch
 * all multiplayer errors with a single handler when needed.</p>
 */
public class MultiplayerException extends Exception {

    /**
     * Constructs a new {@code MultiplayerException} with the specified message and cause.
     *
     * @param message a description of the error
     * @param cause   the underlying exception that triggered this error, or {@code null}
     */
    public MultiplayerException(String message, Throwable cause) {
        super(message, cause);
    }
}
