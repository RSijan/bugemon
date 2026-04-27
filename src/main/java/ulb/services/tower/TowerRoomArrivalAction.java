package ulb.services.tower;

/**
 * High-level outcomes produced when resolving room arrival logic.
 */
public enum TowerRoomArrivalAction {
    /** No extra action is required after entering the room. */
    NONE,
    /** A combat scene must be started for the entered room. */
    START_COMBAT,
    /** A reward selection flow must be shown for the entered room. */
    SHOW_REWARDS
}

