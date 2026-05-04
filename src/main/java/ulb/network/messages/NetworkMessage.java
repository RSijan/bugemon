package ulb.network.messages;


public abstract class NetworkMessage {

    private final MessageType messageType;

    protected NetworkMessage(MessageType messageType) {
        this.messageType = messageType;
    }

    public MessageType getType() {
        return this.messageType;
    }
}
