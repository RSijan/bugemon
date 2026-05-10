package ulb.network.messages.combat;

import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.TargetedMessage;

/**
 * Message sent by the server to indicate the end of a combat.
 * It contains the identifiers of the winning and losing players.
 */
public class CombatEndMessage extends NetworkMessage implements TargetedMessage {

    private final String winnerId;
    private final String loserId;
    private final String opponentId;

    /**
     * Constructs a new CombatEndMessage.
     *
     * @param winnerId   the unique identifier of the winning player
     * @param loserId    the unique identifier of the losing player
     * @param opponentId the ID of the opponent player to route the message to
     */
    public CombatEndMessage(String winnerId, String loserId, String opponentId) {
        super(MessageType.COMBAT_END);
        if (winnerId == null || winnerId.isBlank()) {
            throw new IllegalArgumentException("Winner ID cannot be null or blank");
        }
        if (loserId == null || loserId.isBlank()) {
            throw new IllegalArgumentException("Loser ID cannot be null or blank");
        }
        if (opponentId == null || opponentId.isBlank()) {
            throw new IllegalArgumentException("Opponent ID cannot be null or blank");
        }
        this.winnerId = winnerId;
        this.loserId = loserId;
        this.opponentId = opponentId;
    }

    /**
     * Returns the identifier of the winning player.
     *
     * @return the winner's player ID
     */
    public String getWinnerId() {
        return winnerId;
    }

    /**
     * Returns the identifier of the losing player.
     *
     * @return the loser's player ID
     */
    public String getLoserId() {
        return loserId;
    }

    @Override
    public String getTargetPlayerId() {
        return opponentId;
    }
}