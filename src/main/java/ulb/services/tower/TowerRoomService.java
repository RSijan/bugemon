package ulb.services.tower;

import com.google.inject.Singleton;
import ulb.models.tower.CombatRoom;
import ulb.models.tower.CompensationRoom;
import ulb.models.tower.Floor;
import ulb.models.tower.Room;
import ulb.utils.Coordinates;

/**
 * Resolves gameplay effects when the player enters a room.
 *
 * <p>This service executes room-specific activity and returns a
 * {@link TowerRoomResult} describing the next UI or gameplay action.</p>
 */
@Singleton
public class TowerRoomService {

	/**
	 * Executes room logic after movement and returns what the controller should do next.
	 *
	 * <p>If the room is already completed (or missing), this method returns
	 * {@link TowerRoomResult#none()}.</p>
	 *
	 * @param floor floor containing the target room
	 * @param target coordinates of the room entered by the player
	 * @param playerTeamSize current number of bugemon in the player's team, used to
	 *                       scale combat-room enemy count
	 * @return result describing whether to start combat, show rewards, or do nothing
	 */
	public TowerRoomResult handleArrival(Floor floor, Coordinates target, int playerTeamSize) {
		Room room = floor.getRoom(target);
		if (room == null || room.isCompleted()) {
			return TowerRoomResult.none();
		}

		if (room instanceof CombatRoom) {
			room.setBugemonNumber(playerTeamSize);
			room.doRoomActivity();
			return TowerRoomResult.startCombat(room);
		}

		if (room instanceof CompensationRoom compensationRoom) {
			compensationRoom.doRoomActivity();
			return TowerRoomResult.showRewards(room, compensationRoom.getRewards());
		}

		return TowerRoomResult.none();
	}
}