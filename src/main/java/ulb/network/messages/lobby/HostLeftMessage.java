package ulb.network.messages.lobby;

import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;

/**
 * Message sent by the server to notify all clients
 * that the host has left the lobby.
 *
 * <p>
 * Clients receiving this message should leave the lobby
 * and return to the online selection screen.
 * </p>
 */
public class HostLeftMessage extends NetworkMessage {

    /**
     * Creates a HOST_LEFT message.
     */
    public HostLeftMessage() {
        super(MessageType.HOST_LEFT);
    }
}
