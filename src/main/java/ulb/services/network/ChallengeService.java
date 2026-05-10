package ulb.services.network;

import com.google.inject.Singleton;
import ulb.utils.Log;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Singleton
public class ChallengeService {
    private static final Log LOG = new Log(ChallengeService.class);

    public static class PendingChallenge {
        private final String challengerId;
        private final String challengedId;
        private final String challengerTeamName;
        private final LocalDateTime createdAt;

        public PendingChallenge(String challengerId, String challengedId, String teamName) {
            this.challengerId = challengerId;
            this.challengedId = challengedId;
            this.challengerTeamName = teamName;
            this.createdAt = LocalDateTime.now();
        }

        public String getChallengerId() { return challengerId; }
        public String getChallengedId() { return challengedId; }
        public String getChallengerTeamName() { return challengerTeamName; }
        public LocalDateTime getCreatedAt() { return createdAt; }
    }

    private final List<PendingChallenge> incomingChallenges = new CopyOnWriteArrayList<>();
    private final List<PendingChallenge> outgoingChallenges = new CopyOnWriteArrayList<>();

    public void addIncomingChallenge(String challengerId, String yourId, String teamName) {
        PendingChallenge challenge = new PendingChallenge(challengerId, yourId, teamName);
        incomingChallenges.add(challenge);
        LOG.log("Incoming challenge from " + challengerId + " to " + yourId);
    }

    public void addOutgoingChallenge(String yourId, String targetId, String teamName) {
        PendingChallenge challenge = new PendingChallenge(yourId, targetId, teamName);
        outgoingChallenges.add(challenge);
        LOG.log("Outgoing challenge from " + yourId + " to " + targetId);
    }

    public List<PendingChallenge> getIncomingChallenges(String playerId) {
        List<PendingChallenge> result = new ArrayList<>();
        incomingChallenges.forEach(c -> {
            if (c.getChallengedId().equals(playerId)) {
                result.add(c);
            }
        });
        return result;
    }

    public List<PendingChallenge> getOutgoingChallenges(String playerId) {
        List<PendingChallenge> result = new ArrayList<>();
        outgoingChallenges.forEach(c -> {
            if (c.getChallengerId().equals(playerId)) {
                result.add(c);
            }
        });
        return result;
    }

    public Optional<PendingChallenge> getIncomingChallenge(String playerId, String challengerId) {
        return incomingChallenges.stream()
                .filter(c -> c.getChallengedId().equals(playerId) && c.getChallengerId().equals(challengerId))
                .findFirst();
    }

    public Optional<PendingChallenge> getOutgoingChallenge(String playerId, String targetId) {
        return outgoingChallenges.stream()
                .filter(c -> c.getChallengerId().equals(playerId) && c.getChallengedId().equals(targetId))
                .findFirst();
    }

    public boolean removeIncomingChallenge(String playerId, String challengerId) {
        return incomingChallenges.removeIf(c ->
                c.getChallengedId().equals(playerId) && c.getChallengerId().equals(challengerId));
    }

    public boolean removeOutgoingChallenge(String playerId, String targetId) {
        return outgoingChallenges.removeIf(c ->
                c.getChallengerId().equals(playerId) && c.getChallengedId().equals(targetId));
    }

    public void clearIncomingChallenges(String playerId) {
        incomingChallenges.removeIf(c -> c.getChallengedId().equals(playerId));
        LOG.log("Cleared all incoming challenges for " + playerId);
    }

    public void clearOutgoingChallenges(String playerId) {
        outgoingChallenges.removeIf(c -> c.getChallengerId().equals(playerId));
        LOG.log("Cleared all outgoing challenges for " + playerId);
    }

    public int getIncomingChallengeCount(String playerId) {
        return (int) incomingChallenges.stream()
                .filter(c -> c.getChallengedId().equals(playerId))
                .count();
    }

    public int getOutgoingChallengeCount(String playerId) {
        return (int) outgoingChallenges.stream()
                .filter(c -> c.getChallengerId().equals(playerId))
                .count();
    }

    public boolean hasPendingChallenge(String player1, String player2) {
        return outgoingChallenges.stream()
                .anyMatch(c -> c.getChallengerId().equals(player1) && c.getChallengedId().equals(player2)) ||
               incomingChallenges.stream()
                .anyMatch(c -> c.getChallengerId().equals(player1) && c.getChallengedId().equals(player2));
    }
}

