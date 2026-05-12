package ulb.network.messages.challenges;

import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.TargetedMessage;
import ulb.network.messages.dto.BugemonDTO;


/**
 * Message sent by a player to challenge another player to a Bugemon battle.
 * Carries the challenger's team serialized as {@link BugemonDTO}s, along with
 * the target player's ID and the team name.
 */
public class SendChallengeMessage extends NetworkMessage implements TargetedMessage {
    private final String playerChallengedID;
    private final String playerChallengingID;
    private final String playerChallengingName;

    /**
     * @param playerChallengedID the unique ID of the player being challenged
     * @param playerChallengingID the unique ID of the challenger
     * @param playerChallengingName the display name of the challenger
     */
    public SendChallengeMessage(String playerChallengedID, String playerChallengingID, String playerChallengingName) {
        super(MessageType.SEND_CHALLENGE);
        if (playerChallengedID == null || playerChallengedID.isBlank()) {
            throw new IllegalArgumentException("Player challenged ID cannot be null or blank");
        }
        if (playerChallengingID == null || playerChallengingID.isBlank()) {
            throw new IllegalArgumentException("Player challenging ID cannot be null or blank");
        }
        if (playerChallengingName == null || playerChallengingName.isBlank()) {
            throw new IllegalArgumentException("Player challenging name cannot be null or blank");
        }
        this.playerChallengedID = playerChallengedID;
        this.playerChallengingID = playerChallengingID;
        this.playerChallengingName = playerChallengingName;
    }

    /** @return the unique ID of the player being challenged */
    public String getPlayerChallengedID() {
        return this.playerChallengedID;
    }

    /** @return the unique ID of the challenger */
    public String getPlayerChallengingID() {
        return this.playerChallengingID;
    }

    /** @return the challenger's name */
    public String getPlayerChallengingName() {return this.playerChallengingName;}

    @Override
    public String getTargetPlayerId() {
        return getPlayerChallengedID();
    }
}