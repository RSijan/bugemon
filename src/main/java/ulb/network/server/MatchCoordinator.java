package ulb.network.server;

import com.google.gson.Gson;
import ulb.network.messages.combat.CombatStartMessage;
import ulb.network.messages.combat.CombatStartData;
import ulb.network.messages.dto.BugemonDTO;
import ulb.network.messages.match.TeamReadyMessage;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Coordinates the pre-combat "team ready" handshake for online matches.
 * <p>
 * The server receives {@link TeamReadyMessage} from both players, then broadcasts
 * a {@link CombatStartMessage} containing both teams and a shared random seed.
 * </p>
 */
public class MatchCoordinator {

    private static final Random RANDOM = new Random();

    private final Gson gson = new Gson();
    private final SessionRegistry sessionRegistry;

    /** Key: deterministic pair key (A|B), Value: match state. */
    private final ConcurrentHashMap<String, MatchState> matches = new ConcurrentHashMap<>();

    public MatchCoordinator(SessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }

    public void onTeamReady(String playerId, TeamReadyMessage msg) {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(msg, "msg");

        String opponentId = msg.getOpponentId();
        String matchKey = matchKey(playerId, opponentId);

        MatchState state = matches.computeIfAbsent(matchKey, k -> new MatchState(playerId, opponentId));
        state.storeReady(playerId, msg);

        CombatStartMessage start = state.tryBuildCombatStart();
        if (start == null) {
            return;
        }

        // Send a personalized message to each player so opponentId is meaningful.
        CombatStartMessage toP1 = state.tryBuildCombatStartFor(state.player1Id);
        CombatStartMessage toP2 = state.tryBuildCombatStartFor(state.player2Id);
        if (toP1 == null || toP2 == null) {
            return;
        }

        sessionRegistry.sendToPlayer(state.player1Id, gson.toJson(toP1).getBytes(StandardCharsets.UTF_8));
        sessionRegistry.sendToPlayer(state.player2Id, gson.toJson(toP2).getBytes(StandardCharsets.UTF_8));

        matches.remove(matchKey);
    }

    private static String matchKey(String p1, String p2) {
        if (p1.compareTo(p2) <= 0) {
            return p1 + "|" + p2;
        }
        return p2 + "|" + p1;
    }

    private static final class MatchState {
        private final String player1Id;
        private final String player2Id;

        private Long seed;

        private String player1TeamName;
        private List<BugemonDTO> player1Team;

        private String player2TeamName;
        private List<BugemonDTO> player2Team;

        private MatchState(String playerA, String playerB) {
            if (playerA.compareTo(playerB) <= 0) {
                this.player1Id = playerA;
                this.player2Id = playerB;
            } else {
                this.player1Id = playerB;
                this.player2Id = playerA;
            }
        }

        private synchronized void storeReady(String fromPlayerId, TeamReadyMessage msg) {
            if (fromPlayerId.equals(player1Id)) {
                this.player1TeamName = msg.getTeamName();
                this.player1Team = msg.getTeamAsBugemonDTOs();
            } else if (fromPlayerId.equals(player2Id)) {
                this.player2TeamName = msg.getTeamName();
                this.player2Team = msg.getTeamAsBugemonDTOs();
            }
        }

        private synchronized CombatStartMessage tryBuildCombatStart() {
            if (player1Team == null || player2Team == null) {
                return null;
            }
            if (seed == null) {
                seed = RANDOM.nextLong();
            }
            // opponentId is not meaningful for this placeholder; we personalize per recipient below.
            return new CombatStartMessage(seed, "", new CombatStartData(
                    player1Id,
                    player2Id,
                    player1TeamName,
                    player1Team,
                    player2TeamName,
                    player2Team
            ));
        }

        private synchronized CombatStartMessage tryBuildCombatStartFor(String recipientId) {
            if (player1Team == null || player2Team == null) {
                return null;
            }

            if (seed == null) {
                seed = RANDOM.nextLong();
            }

            String opponentId = recipientId.equals(player1Id) ? player2Id : player1Id;

                return new CombatStartMessage(seed, opponentId, new CombatStartData(
                    player1Id,
                    player2Id,
                    player1TeamName,
                    player1Team,
                    player2TeamName,
                    player2Team
                ));
        }
    }
}
