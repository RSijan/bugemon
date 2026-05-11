package ulb.network.game;

import ulb.models.team.Team;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents a game session between two players.
 * Tracks match state, participating players, their teams, and match results.
 */
public class GameSession {
    public enum SessionStatus {
        WAITING_FOR_ACCEPTANCE,  // Awaiting response to challenge
        WAITING_FOR_TEAM_SELECTION,  // Player hasn't selected team yet
        IN_PROGRESS,             // Combat is ongoing
        FINISHED,                // Combat completed
        DECLINED                 // Challenge was declined
    }

    private final String sessionId;
    private final String player1Id;
    private final String player2Id;
    private Team player1Team;
    private Team player2Team;
    private SessionStatus status;
    private String winnerId;
    private final LocalDateTime createdAt;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;

    /**
     * Creates a new game session between two players.
     *
     * @param player1Id the ID of the first player (challenger)
     * @param player2Id the ID of the second player (challenged)
     */
    public GameSession(String player1Id, String player2Id) {
        if (player1Id == null || player1Id.isBlank()) {
            throw new IllegalArgumentException("Player1 ID cannot be null or blank");
        }
        if (player2Id == null || player2Id.isBlank()) {
            throw new IllegalArgumentException("Player2 ID cannot be null or blank");
        }
        this.sessionId = UUID.randomUUID().toString();
        this.player1Id = player1Id;
        this.player2Id = player2Id;
        this.status = SessionStatus.WAITING_FOR_ACCEPTANCE;
        this.createdAt = LocalDateTime.now();
    }

    // Getters
    public String getSessionId() {
        return sessionId;
    }

    public String getPlayer1Id() {
        return player1Id;
    }

    public String getPlayer2Id() {
        return player2Id;
    }

    public Team getPlayer1Team() {
        return player1Team;
    }

    public Team getPlayer2Team() {
        return player2Team;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public String getWinnerId() {
        return winnerId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    // Setters
    public void setPlayer1Team(Team team) {
        if (team == null) {
            throw new IllegalArgumentException("Team cannot be null");
        }
        this.player1Team = team;
    }

    public void setPlayer2Team(Team team) {
        if (team == null) {
            throw new IllegalArgumentException("Team cannot be null");
        }
        this.player2Team = team;
    }

    public void setStatus(SessionStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        this.status = status;
        if (status == SessionStatus.IN_PROGRESS && startedAt == null) {
            this.startedAt = LocalDateTime.now();
        }
        if (status == SessionStatus.FINISHED && finishedAt == null) {
            this.finishedAt = LocalDateTime.now();
        }
    }

    public void setWinnerId(String winnerId) {
        if (winnerId == null || winnerId.isBlank()) {
            this.winnerId = null;
            return;
        }

        // invalid winner
        if (!winnerId.equals(player1Id) && !winnerId.equals(player2Id)) {
            throw new IllegalArgumentException("Winner ID must be one of the players");
        }

        this.winnerId = winnerId;
    }

    /**
     * Checks if both players have selected teams and are ready for combat.
     *
     * @return true if both teams are set, false otherwise
     */
    public boolean areTeamsReady() {
        return player1Team != null && player2Team != null;
    }

    /**
     * Gets the opponent's ID for a given player.
     *
     * @param playerId the player's ID
     * @return the opponent's ID, or null if playerId is not in this session
     */
    public String getOpponentId(String playerId) {
        if (playerId.equals(player1Id)) {
            return player2Id;
        } else if (playerId.equals(player2Id)) {
            return player1Id;
        }
        return null;
    }

    /**
     * Checks if a player is part of this session.
     *
     * @param playerId the player's ID
     * @return true if the player is in this session, false otherwise
     */
    public boolean containsPlayer(String playerId) {
        return player1Id.equals(playerId) || player2Id.equals(playerId);
    }
}

