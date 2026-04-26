package ulb.services.tower;

import com.google.inject.Singleton;
import ulb.models.tower.BossRoom;
import ulb.models.tower.Floor;
import ulb.models.tower.Room;
import ulb.utils.Coordinates;

@Singleton
public class TowerFloorProgressionService {

    /**
     * Creates the first playable floor.
     */
    public Floor createInitialFloor() {
        return new Floor();
    }

    /**
     * Creates the floor immediately after the given one.
     */
    public Floor createNextFloor(Floor currentFloor) {
        return new Floor(currentFloor.getFloorNumber() + 1);
    }

    /**
     * Checks if the current room is a boss room.
     *
     * @return true if the current room is a boss room, false otherwise
     */
    public boolean isBossRoom(Floor floor, Coordinates at) {
        Room room = floor.getRoom(at);
        return room instanceof BossRoom;
    }

    /**
     * Completes the current floor and returns true if the whole tower is complete.
     */
    public boolean completeBossRoom(Floor floor) {
        floor.completeFloor();
        return floor.isTowerCompleted();
    }
}