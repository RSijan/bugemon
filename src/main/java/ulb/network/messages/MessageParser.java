package ulb.network.messages;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ulb.network.messages.challenges.AcceptChallengeMessage;
import ulb.network.messages.challenges.DeclineChallengeMessage;
import ulb.network.messages.challenges.SendChallengeMessage;
import ulb.network.messages.challenges.SendCustomsBugemonsMessage;
import ulb.network.messages.combat.CombatActionMessage;
import ulb.network.messages.lobby.HostRequestMessage;
import ulb.network.messages.lobby.JoinRequestMessage;
import ulb.network.messages.lobby.LeaveLobbyMessage;

/**
 * Deserializes raw JSON strings received from the network into their corresponding
 * {@link NetworkMessage} subtypes, based on the {@code messageType} field.
 */
public class MessageParser {
    private final Gson gson;

    public MessageParser() {
        this.gson = new Gson();
    }

    /**
     * Parses a JSON string into the appropriate {@link NetworkMessage} subtype.
     *
     * @param jsonReceived the raw JSON string received from the network
     * @return the parsed {@link NetworkMessage}
     */
    public NetworkMessage parse(String jsonReceived) {
        JsonObject jsonObject = JsonParser.parseString(jsonReceived).getAsJsonObject();
        String type = jsonObject.get("messageType").getAsString();

        return switch (type) {
            case "HOST_REQUEST"          -> gson.fromJson(jsonReceived, HostRequestMessage.class);
            case "JOIN_REQUEST"          -> gson.fromJson(jsonReceived, JoinRequestMessage.class);
            case "LEAVE_REQUEST"         -> gson.fromJson(jsonReceived, LeaveLobbyMessage.class);
            case "SEND_CHALLENGE"        -> gson.fromJson(jsonReceived, SendChallengeMessage.class);
            case "ACCEPT_CHALLENGE"      -> gson.fromJson(jsonReceived, AcceptChallengeMessage.class);
            case "DECLINE_CHALLENGE"     -> gson.fromJson(jsonReceived, DeclineChallengeMessage.class);
            case "SEND_CUSTOMS_BUGEMONS" -> gson.fromJson(jsonReceived, SendCustomsBugemonsMessage.class);
            case "COMBAT_ACTION"         -> gson.fromJson(jsonReceived, CombatActionMessage.class);
            case "ERROR"                 -> gson.fromJson(jsonReceived, ErrorMessage.class);
            default                      -> null;
        };
    }
}