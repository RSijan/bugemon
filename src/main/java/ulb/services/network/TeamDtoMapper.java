package ulb.services.network;

import ulb.models.attack.Attack;
import ulb.models.bugemon.Bugemon;
import ulb.models.team.Team;
import ulb.network.messages.dto.BugemonDTO;

import java.util.List;

/**
 * Utility for mapping local model objects to their network DTO representations.
 */
public final class TeamDtoMapper {
    private TeamDtoMapper() {
        /* utility class */
    }

    public static List<BugemonDTO> toBugemonDTOs(Team team) {
        if (team == null) {
            throw new IllegalArgumentException("team must not be null");
        }

        return team.getMembers().stream()
                .map(TeamDtoMapper::toBugemonDTO)
                .toList();
    }

    private static BugemonDTO toBugemonDTO(Bugemon bugemon) {
        return new BugemonDTO(
                bugemon.getBaseData(),
                bugemon.getMoveSet().stream().map(Attack::getId).toList(),
                bugemon.getCurrentHP(),
                bugemon.getLevel()
        );
    }
}
