package ulb.network.messages.combat;

import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.TargetedMessage;

/**
 * Message sent to notify clients that the combat has started.
 * It includes a random seed to synchronize random events across clients.
 */
public class CombatStartMessage extends NetworkMessage implements TargetedMessage {

    private final long randomSeed;
    private final String opponentId;

    /**
     * Constructs a new CombatStartMessage.
     *
     * @param randomSeed the seed used to synchronize the Random instance
     * @param opponentId the ID of the opponent player to route the message to
     * @throws IllegalArgumentException if {@code opponentId} is null or blank
     */
    public CombatStartMessage(long randomSeed, String opponentId) {
        super(MessageType.COMBAT_START);
        if (opponentId == null || opponentId.isBlank()) {
            throw new IllegalArgumentException("Opponent ID cannot be null or blank");
        }
        this.randomSeed = randomSeed;
        this.opponentId = opponentId;
    }

    /**
     * Returns the random seed for synchronization.
     *
     * @return the random seed
     */
    public long getRandomSeed() {
        return randomSeed;
    }

    public String getOpponentId() {
        return opponentId;
    }

    @Override
    public String getTargetPlayerId() {
        return opponentId;
    }
}