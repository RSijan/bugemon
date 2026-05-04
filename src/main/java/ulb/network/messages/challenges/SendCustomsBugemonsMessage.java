package ulb.network.messages.challenges;

import ulb.network.messages.dto.BugemonDTO;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.MessageType;

import java.util.List;

/**
 * Message sent by a player to share their custom Bugemon roster before a challenge.
 * The Bugemons are serialized as {@link BugemonDTO}s to be reconstructed on the receiver's side.
 */
public class SendCustomsBugemonsMessage extends NetworkMessage {
    private final List<BugemonDTO> customsBugemonsDTOs;

    /**
     * @param customsBugemons the list of custom Bugemons serialized as DTOs
     */
    public SendCustomsBugemonsMessage(List<BugemonDTO> customsBugemons) {
        super(MessageType.SEND_CUSTOMS_BUGEMONS);
        this.customsBugemonsDTOs = customsBugemons;
    }

    /** @return the list of custom Bugemon DTOs */
    public List<BugemonDTO> getCustomsBugemonsDTOs() {
        return this.customsBugemonsDTOs;
    }
}