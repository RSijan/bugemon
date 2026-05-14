package ulb.network.messages.match;

import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.TargetedMessage;

public class GameSessionCancelledMessage extends NetworkMessage implements TargetedMessage {
    private final String targetPlayerId;
    private final String leavingPlayerId;

    public GameSessionCancelledMessage(String targetPlayerId, String leavingPlayerId) {
        super(MessageType.GAME_SESSION_CANCELLED);
        this.targetPlayerId = targetPlayerId;
        this.leavingPlayerId = leavingPlayerId;
    }

    @Override
    public String getTargetPlayerId() {
        return targetPlayerId;
    }

    public String getLeavingPlayerId() {
        return leavingPlayerId;
    }
}
