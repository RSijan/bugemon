package ulb.network.messages.match;

import ulb.network.messages.MessageType;
import ulb.network.messages.NetworkMessage;
import ulb.network.messages.TargetedMessage;

public class GameSessionCancelledMessage extends NetworkMessage implements TargetedMessage {
    private final String targetPlayerId;

    public GameSessionCancelledMessage(String targetPlayerId) {
        super(MessageType.GAME_SESSION_CANCELLED);
        this.targetPlayerId = targetPlayerId;
    }

    @Override
    public String getTargetPlayerId() {
        return targetPlayerId;
    }

}
