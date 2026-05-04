package ulb.network.messages;

public class ErrorMessage extends NetworkMessage {

    private final String message;

    public ErrorMessage(String message) {
        super(MessageType.ERROR);
        this.message = message;
    }

    public String getMessage() {
        return this.message;
    }
}
