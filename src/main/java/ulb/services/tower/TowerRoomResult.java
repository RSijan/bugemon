package ulb.services.tower;

import ulb.models.reward.Reward;
import ulb.models.tower.Room;

import java.util.List;

/**
 * Immutable result returned by room-arrival handling.
 *
 * @param action high-level action the caller should perform next
 * @param room room associated with the action, or {@code null} when not applicable
 * @param rewards rewards to display when {@code action == SHOW_REWARDS}; empty otherwise
 */
public record TowerRoomResult(TowerRoomArrivalAction action, Room room, List<Reward> rewards) {
    /**
     * Creates a result indicating that no follow-up action is needed.
     *
     * @return a result with {@link TowerRoomArrivalAction#NONE}
     */
    public static TowerRoomResult none() {
        return new TowerRoomResult(TowerRoomArrivalAction.NONE, null, List.of());
    }

    /**
     * Creates a result indicating combat should start for the given room.
     *
     * @param room combat room to use when launching the combat flow
     * @return a result with {@link TowerRoomArrivalAction#START_COMBAT}
     */
    public static TowerRoomResult startCombat(Room room) {
        return new TowerRoomResult(TowerRoomArrivalAction.START_COMBAT, room, List.of());
    }

    /**
     * Creates a result indicating rewards should be shown for the given room.
     *
     * @param room room that produced the rewards
     * @param rewards rewards to present to the player
     * @return a result with {@link TowerRoomArrivalAction#SHOW_REWARDS}
     */
    public static TowerRoomResult showRewards(Room room, List<Reward> rewards) {
        return new TowerRoomResult(TowerRoomArrivalAction.SHOW_REWARDS, room, rewards);
    }
}

