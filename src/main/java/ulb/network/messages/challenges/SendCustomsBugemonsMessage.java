package ulb.network.messages.challenges;

import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.TargetedMessage;
import ulb.network.messages.dto.BugemonDTO;

import java.util.List;

/**
 * Message sent by a player to share their custom Bugemon roster before a challenge.
 * The Bugemons are serialized as {@link BugemonDTO}s to be reconstructed on the receiver's side.
 */
public class SendCustomsBugemonsMessage extends NetworkMessage implements TargetedMessage {
    private final List<BugemonDTO> customsBugemonsDTOs;
    private final String opponentId;

    /**
     * @param customsBugemons the list of custom Bugemons serialized as DTOs
     * @param opponentId      the ID of the opponent player to route the message to
     * @throws IllegalArgumentException if {@code customsBugemons} is null or empty,
     * or if {@code opponentId} is null or blank
     */
    public SendCustomsBugemonsMessage(List<BugemonDTO> customsBugemons, String opponentId) {
        super(MessageType.SEND_CUSTOMS_BUGEMONS);
        if (customsBugemons == null || customsBugemons.isEmpty()) {
            throw new IllegalArgumentException("Bugemon list cannot be null or empty");
        }
        if (opponentId == null || opponentId.isBlank()) {
            throw new IllegalArgumentException("Opponent ID cannot be null or blank");
        }
        this.customsBugemonsDTOs = customsBugemons;
        this.opponentId = opponentId;
    }

    /** @return the list of custom Bugemon DTOs */
    public List<BugemonDTO> getCustomsBugemonsDTOs() {
        return this.customsBugemonsDTOs;
    }

    /** @return the ID of the opponent player to route the message to */
    public String getOpponentId() {
        return opponentId;
    }

    @Override
    public String getTargetPlayerId() {
        return getOpponentId();
    }
}