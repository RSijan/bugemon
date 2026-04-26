package ulb.services.tower;

import com.google.inject.Singleton;
import ulb.models.tower.CombatRoom;
import ulb.models.tower.CompensationRoom;
import ulb.models.tower.Floor;
import ulb.models.tower.Room;
import ulb.utils.Coordinates;

@Singleton
public class TowerRoomService {

	/**
	 * Executes room logic after movement and returns what the controller should do next.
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