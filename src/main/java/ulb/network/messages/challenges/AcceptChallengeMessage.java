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
    private final String teamName;
    private final List<BugemonDTO> teamAsBugemonDTOs;

    /**
     * @param teamName            the name of the accepting player's team
     * @param bugemonList         the accepting player's team members serialized as DTOs
     * @param playerChallengingID the unique ID of the player who sent the original challenge
     */
    public AcceptChallengeMessage(String teamName, List<BugemonDTO> bugemonList, String playerChallengingID) {
        super(MessageType.ACCEPT_CHALLENGE);
        this.teamName = teamName;
        this.teamAsBugemonDTOs = bugemonList;
        this.playerChallengingID = playerChallengingID;
    }

    /** @return the accepting player's team members as DTOs */
    public List<BugemonDTO> getTeam() {
        return this.teamAsBugemonDTOs;
    }

    /** @return the name of the accepting player's team */
    public String getTeamName() {
        return this.teamName;
    }

    /** @return the unique ID of the player who issued the challenge */
    public String getPlayerChallengingID() {
        return this.playerChallengingID;
    }

    @Override
    public String getTargetPlayerId() {
        return getPlayerChallengingID();
    }
}