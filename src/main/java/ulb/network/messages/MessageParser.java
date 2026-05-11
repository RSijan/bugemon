package ulb.network.messages;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import ulb.network.exceptions.MalformedMessageException;
import ulb.network.exceptions.UnknownMessageTypeException;
import ulb.network.messages.challenges.AcceptChallengeMessage;
import ulb.network.messages.challenges.DeclineChallengeMessage;
import ulb.network.messages.challenges.SendChallengeMessage;
import ulb.network.messages.challenges.SendCustomsBugemonsMessage;
import ulb.network.messages.combat.CombatActionMessage;
import ulb.network.messages.combat.CombatEndMessage;
import ulb.network.messages.combat.CombatStartMessage;
import ulb.network.messages.combat.ForcedSwitchRequestMessage;
import ulb.network.messages.combat.TurnResultMessage;
import ulb.network.messages.lobby.HostRequestMessage;
import ulb.network.messages.lobby.JoinRequestMessage;
import ulb.network.messages.lobby.LeaveLobbyMessage;
import ulb.network.messages.lobby.SyncLobbyMessage;
import ulb.network.messages.match.TeamReadyMessage;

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
     * <p>Validates that the input is non-null, well-formed JSON, and contains
     * a known {@code messageType} field before deserializing.</p>
     *
     * @param jsonReceived the raw JSON string received from the network
     * @return the parsed {@link NetworkMessage} subtype
     * @throws MalformedMessageException  if the JSON is null, blank, malformed,
     * or missing the {@code messageType} field
     * @throws UnknownMessageTypeException if the {@code messageType} value does
     * not match any known message type
     */
    public NetworkMessage parse(String jsonReceived) throws UnknownMessageTypeException, MalformedMessageException {
        if (jsonReceived == null || jsonReceived.isBlank()) {
            throw new MalformedMessageException("JSON message is null or blank", null);
        }

        JsonObject jsonObject = toJsonObject(jsonReceived);
        String type = extractMessageType(jsonObject);

        return switch (type) {
            case "HOST_REQUEST"          -> gson.fromJson(jsonReceived, HostRequestMessage.class);
            case "JOIN_REQUEST"          -> gson.fromJson(jsonReceived, JoinRequestMessage.class);
            case "LEAVE_REQUEST"         -> gson.fromJson(jsonReceived, LeaveLobbyMessage.class);
            case "SYNC_LOBBY"            -> gson.fromJson(jsonReceived, SyncLobbyMessage.class);
            case "SEND_CHALLENGE"        -> gson.fromJson(jsonReceived, SendChallengeMessage.class);
            case "ACCEPT_CHALLENGE"      -> gson.fromJson(jsonReceived, AcceptChallengeMessage.class);
            case "DECLINE_CHALLENGE"     -> gson.fromJson(jsonReceived, DeclineChallengeMessage.class);
            case "SEND_CUSTOMS_BUGEMONS" -> gson.fromJson(jsonReceived, SendCustomsBugemonsMessage.class);
            case "COMBAT_ACTION"         -> gson.fromJson(jsonReceived, CombatActionMessage.class);
            case "TEAM_READY"            -> gson.fromJson(jsonReceived, TeamReadyMessage.class);
            case "COMBAT_START"          -> gson.fromJson(jsonReceived, CombatStartMessage.class);
            case "TURN_RESULT"           -> gson.fromJson(jsonReceived, TurnResultMessage.class);
            case "FORCED_SWITCH_REQUEST" -> gson.fromJson(jsonReceived, ForcedSwitchRequestMessage.class);
            case "COMBAT_END"            -> gson.fromJson(jsonReceived, CombatEndMessage.class);
            case "HOST_LEFT"             -> gson.fromJson(jsonReceived, HostLeftMessage.class);
            case "ERROR"                 -> gson.fromJson(jsonReceived, ErrorMessage.class);
            default -> throw new UnknownMessageTypeException("Type de message inconnu : " + type, null);
        };
    }


    /**
     * Parses a raw JSON string into a {@link JsonObject}.
     *
     * @param json the raw JSON string to parse
     * @return the parsed {@link JsonObject}
     * @throws MalformedMessageException if the string is not valid JSON
     */
    private JsonObject toJsonObject(String json) throws MalformedMessageException {
        try {
            return JsonParser.parseString(json).getAsJsonObject();
        } catch (JsonSyntaxException e) {
            throw new MalformedMessageException("Invalid JSON received: " + json, e);
        }
    }

    /**
     * Extracts the {@code messageType} field value from a parsed {@link JsonObject}.
     *
     * @param jsonObject the parsed JSON object
     * @return the value of the {@code messageType} field
     * @throws MalformedMessageException if the field is absent or null
     */
    private String extractMessageType(JsonObject jsonObject) throws MalformedMessageException {
        if (!jsonObject.has("messageType") || jsonObject.get("messageType").isJsonNull()) {
            throw new MalformedMessageException("Missing required field 'messageType'", null);
        }
        return jsonObject.get("messageType").getAsString();
    }
}