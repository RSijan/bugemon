package ulb.network.messages.challenges;

import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.TargetedMessage;

/**
 * Message sent by a player to cancel a previously sent challenge.
 */
public class SendCancelledChallengeMessage extends NetworkMessage
        implements TargetedMessage {

    private final String playerChallengedID;
    private final String playerChallengingID;

    /**
     * @param playerChallengedID the unique ID of the player whose challenge is being cancelled
     * @param playerChallengingID the unique ID of the player cancelling the challenge
     */
    public SendCancelledChallengeMessage(String playerChallengedID, String playerChallengingID) {
        super(MessageType.SEND_CANCELLED_CHALLENGE);
        if (playerChallengedID == null || playerChallengedID.isBlank()) {
            throw new IllegalArgumentException(
                    "Player challenged ID cannot be null or blank"
            );
        }
        if (playerChallengingID == null || playerChallengingID.isBlank()) {
            throw new IllegalArgumentException(
                    "Player challenging ID cannot be null or blank"
            );
        }
        this.playerChallengedID = playerChallengedID;
        this.playerChallengingID = playerChallengingID;
    }

    /**
     * @return the unique ID of the challenged player
     */
    public String getPlayerChallengedID() {

        return this.playerChallengedID;
    }

    /**
     * @return the unique ID of the player cancelling the challenge
     */
    public String getPlayerChallengingID() {
        return this.playerChallengingID;
    }

    @Override
    public String getTargetPlayerId() {
        return getPlayerChallengedID();
    }
}