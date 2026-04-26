package ulb.services.tower;

import ulb.models.reward.Reward;
import ulb.models.tower.Room;

import java.util.List;

/**
 * Result produced when the player enters a room.
 */
public record TowerRoomResult(TowerRoomArrivalAction action, Room room, List<Reward> rewards) {
    public static TowerRoomResult none() {
        return new TowerRoomResult(TowerRoomArrivalAction.NONE, null, List.of());
    }

    public static TowerRoomResult startCombat(Room room) {
        return new TowerRoomResult(TowerRoomArrivalAction.START_COMBAT, room, List.of());
    }

    public static TowerRoomResult showRewards(Room room, List<Reward> rewards) {
        return new TowerRoomResult(TowerRoomArrivalAction.SHOW_REWARDS, room, rewards);
    }
}

