package ulb.network.messages.combat;

import ulb.network.messages.dto.BugemonDTO;

import java.util.List;

/**
 * Payload embedded in {@link CombatStartMessage} when the server wants to fully
 * initialize clients (both teams + player ids) with a single start message.
 */
public record CombatStartData(
        String player1Id,
        String player2Id,
        String player1TeamName,
        List<BugemonDTO> player1Team,
        String player2TeamName,
        List<BugemonDTO> player2Team
) {
}
