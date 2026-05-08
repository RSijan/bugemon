package ulb.network.messages.challenges;

import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.TargetedMessage;

/**
 * Represents a network message sent to reject a combat challenge initiated by another player.
 */
public class DeclineChallengeMessage extends NetworkMessage implements TargetedMessage {

    private final String playerChallengingID;

    /**
     * Constructs a new DeclineChallengeMessage.
     *
     * @param playerChallengingID the unique identifier of the player who sent the initial challenge
     */
    public DeclineChallengeMessage(String playerChallengingID) {
        super(MessageType.DECLINE_CHALLENGE);
        this.playerChallengingID = playerChallengingID;
    }

    /**
     * Retrieves the ID of the player whose challenge was declined.
     *
     * @return the challenging player's ID
     */
    public String getPlayerChallengingID() {
        return this.playerChallengingID;
    }

    @Override
    public String getTargetPlayerId() {
        return getPlayerChallengingID();
    }
}