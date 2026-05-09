package ulb.network.exceptions;

/**
 * Thrown when a received JSON message is null, blank, structurally invalid,
 * or missing a required field such as {@code messageType}.
 */
public class MalformedMessageException extends ProtocolException {

    /**
     * Constructs a new {@code MalformedMessageException} with the specified message and cause.
     *
     * @param message a description of the malformation detected
     * @param cause   the underlying exception (e.g. {@link com.google.gson.JsonSyntaxException}),
     * or {@code null} if not applicable
     */
    public MalformedMessageException(String message, Throwable cause) {
        super(message, cause);
    }
}

