package ulb.network.messages.combat;

import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.TargetedMessage;

/**
 * Message sent by a player to notify the opponent
 * that they abandoned the current online combat.
 */
public class AbandonCombatMessage extends NetworkMessage implements TargetedMessage {
    private final String targetPlayerId;
    private final String abandoningPlayerId;

    /**
     * Creates an abandon combat message.
     *
     * @param targetPlayerId the opponent receiving the notification
     * @param abandoningPlayerId the player abandoning the combat
     */
    public AbandonCombatMessage(String targetPlayerId, String abandoningPlayerId) {
        super(MessageType.ABANDON_COMBAT);
        if (targetPlayerId == null || targetPlayerId.isBlank()) {
            throw new IllegalArgumentException("Target player ID cannot be null or blank");
        }
        if (abandoningPlayerId == null || abandoningPlayerId.isBlank()) {
            throw new IllegalArgumentException("Abandoning player ID cannot be null or blank");
        }
        this.targetPlayerId = targetPlayerId;
        this.abandoningPlayerId = abandoningPlayerId;
    }

    /**
     * Returns the opponent receiving the message.
     *
     * @return the target player ID
     */
    @Override
    public String getTargetPlayerId() {
        return targetPlayerId;
    }

    /**
     * Returns the player who abandoned the combat.
     *
     * @return the abandoning player ID
     */
    public String getAbandoningPlayerId() {
        return abandoningPlayerId;
    }
}
