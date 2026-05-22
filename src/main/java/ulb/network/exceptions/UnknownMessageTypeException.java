package ulb.network.exceptions;

/**
 * Thrown when the {@code messageType} field of a received JSON message does not
 * match any known and supported message type in the protocol.
 */
public class UnknownMessageTypeException extends ProtocolException {

    /**
     * Constructs a new {@code UnknownMessageTypeException} with the specified message and cause.
     *
     * @param message a description including the unrecognized type value
     * @param cause   the underlying exception, or {@code null} if not applicable
     */
    public UnknownMessageTypeException(String message, Throwable cause) {
        super(message, cause);
    }
}
