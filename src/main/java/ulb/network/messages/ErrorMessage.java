package ulb.network.messages;

/**
 * Message sent by the server to indicate that an error has occurred.
 * It contains a textual description of the problem.
 */
public class ErrorMessage extends NetworkMessage {

    private final String message;

    /**
     * Constructs a new ErrorMessage.
     *
     * @param message the detailed description of the error
     */
    public ErrorMessage(String message) {
        super(MessageType.ERROR);
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Error message cannot be null or blank");
        }
        this.message = message;
    }

    /**
     * Returns the description of the error.
     *
     * @return the error message string
     */
    public String getMessage() {
        return this.message;
    }
}