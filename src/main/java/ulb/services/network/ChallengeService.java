package ulb.services.network;

import com.google.inject.Singleton;
import ulb.utils.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Singleton
public class ChallengeService {
    private static final Log LOG = new Log(ChallengeService.class);

    public static class PendingChallenge {
        private final String challengerId;
        private final String challengedId;

        public PendingChallenge(String challengerId, String challengedId) {
            this.challengerId = challengerId;
            this.challengedId = challengedId;
        }

        public String getChallengerId() { return challengerId; }
        public String getChallengedId() { return challengedId; }
    }

    private final List<PendingChallenge> incomingChallenges = new CopyOnWriteArrayList<>();
    private final List<PendingChallenge> outgoingChallenges = new CopyOnWriteArrayList<>();

    public void addIncomingChallenge(String challengerId, String yourId) {
        PendingChallenge challenge = new PendingChallenge(challengerId, yourId);
        incomingChallenges.add(challenge);
        LOG.log("Incoming challenge from " + challengerId + " to " + yourId);
    }

    public void addOutgoingChallenge(String yourId, String targetId) {
        PendingChallenge challenge = new PendingChallenge(yourId, targetId);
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

    public boolean removeIncomingChallenge(String playerId, String challengerId) {
        return incomingChallenges.removeIf(c ->
                c.getChallengedId().equals(playerId) && c.getChallengerId().equals(challengerId));
    }

    public boolean removeOutgoingChallenge(String playerId, String targetId) {
        return outgoingChallenges.removeIf(c ->
                c.getChallengerId().equals(playerId) && c.getChallengedId().equals(targetId));
    }


}

