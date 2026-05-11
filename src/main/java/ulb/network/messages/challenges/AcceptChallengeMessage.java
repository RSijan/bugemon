package ulb.network.messages.challenges;

import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.TargetedMessage;
import ulb.network.messages.dto.BugemonDTO;

import java.util.List;

/**
 * Message sent by a player to accept an incoming battle challenge.
 * Carries the accepting player's team serialized as {@link BugemonDTO}s,
 * along with the team name and the ID of the player who issued the challenge.
 */
public class AcceptChallengeMessage extends NetworkMessage implements TargetedMessage {
    private final String playerChallengingID;
    private final String playerAcceptingID;

    /**
     * @param playerChallengingID the unique ID of the player who sent the original challenge
     * @param playerAcceptingID   the unique ID of the player who accepts the challenge
     */
    public AcceptChallengeMessage(String playerChallengingID, String playerAcceptingID) {
        super(MessageType.ACCEPT_CHALLENGE);
        this.playerChallengingID = playerChallengingID;
        this.playerAcceptingID = playerAcceptingID;
    }

    /** @return the unique ID of the player who issued the challenge */
    public String getPlayerChallengingID() {
        return this.playerChallengingID;
    }

    /** @return the unique ID of the player who accepts the challenge */
    public String getPlayerAcceptingID() {
        return this.playerAcceptingID;
    }

    @Override
    public String getTargetPlayerId() {
        return getPlayerChallengingID();
    }
}