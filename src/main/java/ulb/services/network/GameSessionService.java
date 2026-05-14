package ulb.services.network;

import com.google.inject.Singleton;
import ulb.network.game.GameSession;
import ulb.utils.Log;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Server-side service for managing all active game sessions.
 * Runs on the server to coordinate multiplayer matches.
 */
@Singleton
public class GameSessionService {

    private static final Log LOG = new Log(GameSessionService.class);
    private final List<GameSession> activeSessions = new CopyOnWriteArrayList<>();

    public GameSession createSession(String p1, String p2) {
        GameSession session = new GameSession(p1, p2);
        activeSessions.add(session);
        LOG.log("Game session created: " + session.getSessionId());
        return session;
    }

    public Optional<GameSession> getActiveSession(String id) {
        return activeSessions.stream().filter(s -> s.getSessionId().equals(id)).findFirst();
    }

    public Optional<GameSession> getPlayerActiveSession(String playerId) {
        return activeSessions.stream()
                .filter(s -> s.containsPlayer(playerId) &&
                        s.getStatus() != GameSession.SessionStatus.DECLINED &&
                        s.getStatus() != GameSession.SessionStatus.FINISHED)
                .findFirst();
    }

    public List<GameSession> getPlayerSessions(String playerId) {
        List<GameSession> result = new ArrayList<>();
        activeSessions.forEach(s -> {
            if (s.containsPlayer(playerId)) result.add(s);
        });
        return result;
    }

    public Optional<GameSession> findActiveSessionBetweenPlayers(String p1, String p2) {
        return activeSessions.stream()
                .filter(s -> (s.getPlayer1Id().equals(p1) && s.getPlayer2Id().equals(p2)) ||
                        (s.getPlayer1Id().equals(p2) && s.getPlayer2Id().equals(p1)))
                .findFirst();
    }

    public boolean completeSession(String id, GameSession.SessionStatus status) {
        Optional<GameSession> opt = getActiveSession(id);
        if (opt.isPresent()) {
            GameSession s = opt.get();
            s.setStatus(status);
            activeSessions.remove(s);
            LOG.log("Session " + id + " completed");
            return true;
        }
        return false;
    }

    public List<GameSession> getAllActiveSessions() {
        return new ArrayList<>(activeSessions);
    }

    public boolean removeSession(String sessionId) {
        Optional<GameSession> opt = getActiveSession(sessionId);
        if (opt.isPresent()) {
            activeSessions.remove(opt.get());
            LOG.log("Session " + sessionId + " removed");
            return true;
        }
        return false;
    }
}



