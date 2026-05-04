package ulb.network.messages.combat;

import ulb.network.messages.NetworkMessage;
import ulb.network.messages.MessageType;

/**
 * Message sent by the server to indicate the end of a combat.
 * It contains the identifiers of the winning and losing players.
 */
public class CombatEndMessage extends NetworkMessage {

    private final String winnerId;
    private final String loserId;

    /**
     * Constructs a new CombatEndMessage.
     *
     * @param winnerId the unique identifier of the winning player
     * @param loserId  the unique identifier of the losing player
     */
    public CombatEndMessage(String winnerId, String loserId) {
        super(MessageType.COMBAT_END);
        this.winnerId = winnerId;
        this.loserId = loserId;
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
}