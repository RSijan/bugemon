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
    private static final int MAX_TEAM_SIZE = 6;

    private final List<BugemonDTO> teamAsBugemonDTOs;
    private final String teamName;
    private final String playerChallengedID;

    /**
     * @param playerChallengedID the unique ID of the player being challenged
     * @param teamName           the name of the challenger's team
     * @param bugemonList        the team members serialized as DTOs; must contain 1 to 6 entries
     * @throws IllegalArgumentException if {@code bugemonList} is null, empty, or exceeds 6 entries
     */
    public SendChallengeMessage(String playerChallengedID, String teamName, List<BugemonDTO> bugemonList) {
        super(MessageType.SEND_CHALLENGE);
        if (playerChallengedID == null || playerChallengedID.isBlank()) {
            throw new IllegalArgumentException("Player challenged ID cannot be null or blank");
        }
        if (teamName == null || teamName.isBlank()) {
            throw new IllegalArgumentException("Team name cannot be null or blank");
        }
        if (bugemonList == null || bugemonList.isEmpty() || bugemonList.size() > MAX_TEAM_SIZE) {
            throw new IllegalArgumentException(
                    "Bugemon list must contain between 1 and " + MAX_TEAM_SIZE + " entries");
        }
        this.playerChallengedID = playerChallengedID;
        this.teamAsBugemonDTOs = bugemonList;
        this.teamName = teamName;
    }

    /** @return the unique ID of the player being challenged */
    public String getPlayerChallengedID() {
        return this.playerChallengedID;
    }

    /** @return the challenger's team members as DTOs */
    public List<BugemonDTO> getTeamAsBugemonDTOs() {
        return teamAsBugemonDTOs;
    }

    /** @return the name of the challenger's team */
    public String getTeamName() {
        return this.teamName;
    }

    @Override
    public String getTargetPlayerId() {
        return getPlayerChallengedID();
    }
}