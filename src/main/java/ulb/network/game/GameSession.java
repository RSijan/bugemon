package ulb.network.game;

import java.util.UUID;

/**
 * Represents a game session between two players.
 * Tracks match state, participating players, their teams, and match results.
 */
public class GameSession {

    private final String sessionId;
    private final String player1Id;
    private final String player2Id;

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

