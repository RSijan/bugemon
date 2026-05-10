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

    /** Optional payload: when provided, clients can reconstruct both teams immediately. */
    private final CombatStartData data;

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
        this.data = null;
    }

    public CombatStartMessage(long randomSeed, String opponentId, CombatStartData data) {
        super(MessageType.COMBAT_START);
        this.randomSeed = randomSeed;
        this.opponentId = opponentId;
        this.data = data;
    }

    /**
     * Returns the random seed for synchronization.
     *
     * @return the random seed
     */
    public long getRandomSeed() {
        return randomSeed;
    }

    public String getPlayer1Id() {
        return data == null ? null : data.player1Id();
    }

    public String getPlayer2Id() {
        return data == null ? null : data.player2Id();
    }

    public String getPlayer1TeamName() {
        return data == null ? null : data.player1TeamName();
    }

    public java.util.List<ulb.network.messages.dto.BugemonDTO> getPlayer1Team() {
        return data == null ? null : data.player1Team();
    }

    public String getPlayer2TeamName() {
        return data == null ? null : data.player2TeamName();
    }

    public java.util.List<ulb.network.messages.dto.BugemonDTO> getPlayer2Team() {
        return data == null ? null : data.player2Team();
    }
    
    @Override
    public String getTargetPlayerId() {
        return opponentId;
    }
}