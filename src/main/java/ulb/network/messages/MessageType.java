package ulb.network.messages;

public enum MessageType {
    HOST_REQUEST, // Sent by the client to create and host a lobby
    JOIN_REQUEST, // Sent by the client to join a lobby, contains the lobby's host ID
    LEAVE_REQUEST, // Sent by the client to leave the lobby
    SYNC_LOBBY, // Sent by the server to ACK a host/join lobby message, contains the list of players in the lobby
    SEND_CHALLENGE, // Sent by the client to challenge another player, contains the player challenged ID, team name and a list of bugemons
    ACCEPT_CHALLENGE, // Sent by the client to accept the challenge, contains the player challenging ID, team name and a list of bugemons
    DECLINE_CHALLENGE, // Sent by the client to refuse a challenge
    SEND_CUSTOMS_BUGEMONS, // Sent by a client to add customs bugemons, contains the list of customs bugemons DTOs to be added
    COMBAT_ACTION, // Sent by the client to informs the combat action he's willing to take, contains a combat action
    COMBAT_START,
    TURN_RESULT,
    FORCED_SWITCH_REQUEST,
    COMBAT_END,
    ERROR // Sent by the server when an error has occurred
}
