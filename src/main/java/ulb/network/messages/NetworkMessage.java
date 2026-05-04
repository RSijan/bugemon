package ulb.network.messages;

/**
 * Base abstract class for all network messages exchanged between clients and the server.
 * Every message in the protocol must inherit from this class and define its specific type.
 */
public abstract class NetworkMessage {

    private final MessageType messageType;

    /**
     * Constructs a new network message with the specified type.
     *
     * @param messageType the exact type of the message being created
     */
    protected NetworkMessage(MessageType messageType) {
        this.messageType = messageType;
    }

    /**
     * Returns the type of this network message, used for parsing and routing.
     *
     * @return the message type
     */
    public MessageType getType() {
        return this.messageType;
    }
}