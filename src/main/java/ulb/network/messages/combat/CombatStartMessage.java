package ulb.network.messages.combat;

import ulb.network.messages.NetworkMessage;
import ulb.network.messages.MessageType;

/**
 * Message sent to notify clients that the combat has started.
 * It includes a random seed to synchronize random events across clients.
 */
public class CombatStartMessage extends NetworkMessage {

    private final long randomSeed;

    /**
     * Constructs a new CombatStartMessage.
     *
     * @param randomSeed the seed used to synchronize the Random instance
     */
    public CombatStartMessage(long randomSeed) {
        super(MessageType.COMBAT_START);
        this.randomSeed = randomSeed;
    }

    /**
     * Returns the random seed for synchronization.
     *
     * @return the random seed
     */
    public long getRandomSeed() {
        return randomSeed;
    }
}