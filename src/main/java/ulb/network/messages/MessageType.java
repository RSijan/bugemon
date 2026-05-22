package ulb.network.messages;

/**
 * Enumeration of all possible network message types used in the protocol.
 * Identifies the purpose of a message during JSON deserialization.
 */
public enum MessageType {

    /** Sent by the client to create and host a new lobby. */
    HOST_REQUEST,

    /** Sent by the client to join an existing lobby; contains the host's ID. */
    JOIN_REQUEST,

    /** Sent by the client to leave the current lobby. */
    LEAVE_REQUEST,

    /** Sent by the server to acknowledge a lobby action and update clients with the current list of players. */
    SYNC_LOBBY,

    /** Sent by the client to challenge another player; contains the target's ID, team name, and Bugemon roster. */
    SEND_CHALLENGE,

    /** Sent by the client to cancel a previously sent challenge request. */
    SEND_CANCELLED_CHALLENGE,

    /** Sent by the challenged client to accept a combat challenge. */
    ACCEPT_CHALLENGE,

    /** Sent by the challenged client to refuse a combat challenge. */
    DECLINE_CHALLENGE,

    /** Sent by a player to notify that an active game session was cancelled. */
    GAME_SESSION_CANCELLED,

    /** Sent by a player to notify the opponent that they abandoned the current online combat. */
    ABANDON_COMBAT,

    /** Sent by clients to exchange custom Bugemon data before loading the combat scene. */
    SEND_CUSTOMS_BUGEMONS,

    /** Sent by the client to specify the chosen action (attack, switch, use item) for the current combat turn. */
    COMBAT_ACTION,

    /** Sent by the client when their online team selection is complete and they are ready. */
    TEAM_READY,

    /** Sent by the server to signal the start of a combat and share the random seed for synchronization. */
    COMBAT_START,

    /** Sent by the server to broadcast the resolved sequence of events for a combat turn. */
    TURN_RESULT,

    /** Sent by the server to request a specific player to switch their knocked-out Bugemon. */
    FORCED_SWITCH_REQUEST,

    /** Sent by the server to declare the end of the combat and announce the winner. */
    COMBAT_END,

    /** Sent by the server to indicate that the host has left the lobby. */
    HOST_LEFT,

    /** Sent by the server when an invalid action or system error occurs. */
    ERROR
}