package ulb.network.exceptions;

/**
 * Base class for all protocol-level exceptions in the multiplayer network layer.
 *
 * <p>Signals that an incoming network message could not be interpreted correctly,
 * either due to malformed content or an unrecognized message type.</p>
 */
public class ProtocolException extends MultiplayerException {

    /**
     * Constructs a new {@code ProtocolException} with the specified message and cause.
     *
     * @param message a description of the protocol violation
     * @param cause   the underlying exception that triggered this error, or {@code null}
     */
    public ProtocolException(String message, Throwable cause) {
        super(message, cause);
    }
}


