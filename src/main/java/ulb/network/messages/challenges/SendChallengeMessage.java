package ulb.network.messages.challenges;

import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.TargetedMessage;
import ulb.network.messages.dto.BugemonDTO;

import java.util.List;

/**
 * Message sent by a player to challenge another player to a Bugemon battle.
 * Carries the challenger's team serialized as {@link BugemonDTO}s, along with
 * the target player's ID and the team name.
 */
public class SendChallengeMessage extends NetworkMessage implements TargetedMessage {
    private final String playerChallengedID;
    private final String playerChallengingID;

    /**
     * @param playerChallengedID the unique ID of the player being challenged
     * @param playerChallengingID the unique ID of the challenger
     */
    public SendChallengeMessage(String playerChallengedID, String playerChallengingID) {
        super(MessageType.SEND_CHALLENGE);
        if (playerChallengedID == null || playerChallengedID.isBlank()) {
            throw new IllegalArgumentException("Player challenged ID cannot be null or blank");
        }
        if (playerChallengingID == null || playerChallengingID.isBlank()) {
            throw new IllegalArgumentException("Player challenging ID cannot be null or blank");
        }
        this.playerChallengedID = playerChallengedID;
        this.playerChallengingID = playerChallengingID;
    }

    /** @return the unique ID of the player being challenged */
    public String getPlayerChallengedID() {
        return this.playerChallengedID;
    }

    /** @return the unique ID of the challenger */
    public String getPlayerChallengingID() {
        return this.playerChallengingID;
    }

    @Override
    public String getTargetPlayerId() {
        return getPlayerChallengedID();
    }
}