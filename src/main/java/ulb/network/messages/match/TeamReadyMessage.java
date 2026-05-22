package ulb.network.messages.match;

import ulb.models.team.Team;
import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.dto.BugemonDTO;

import java.util.List;

/**
 * Message sent by a client to the server once the player has selected their team and is ready.
 * <p>
 * This is a server-handled message (not automatically routed), used to coordinate the transition
 * from lobby/invite to the combat scene.
 * </p>
 */
public class TeamReadyMessage extends NetworkMessage {

    private final String opponentId;
    private final String teamName;
    private final List<BugemonDTO> teamAsBugemonDTOs;

    /**
     * @param opponentId the opponent player ID for match pairing on the server
     * @param teamName   the selected team's display name
     * @param team       the selected team members serialized as DTOs; must contain 1 to 6 entries
     */
    public TeamReadyMessage(String opponentId, String teamName, List<BugemonDTO> team) {
        super(MessageType.TEAM_READY);
        if (opponentId == null || opponentId.isBlank()) {
            throw new IllegalArgumentException("opponentId must be provided");
        }
        if (team == null || team.isEmpty() || team.size() > Team.getCapacity()) {
            throw new IllegalArgumentException("Online combat requires 1 to " + Team.getCapacity() + " Bugemons");
        }
        this.opponentId = opponentId;
        this.teamName = teamName;
        this.teamAsBugemonDTOs = team;
    }

    public String getOpponentId() {
        return opponentId;
    }

    public String getTeamName() {
        return teamName;
    }

    public List<BugemonDTO> getTeamAsBugemonDTOs() {
        return teamAsBugemonDTOs;
    }
}
