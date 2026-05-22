package ulb.services.tower;

import com.google.inject.Singleton;
import ulb.models.tower.BossRoom;
import ulb.models.tower.Floor;
import ulb.models.tower.Room;
import ulb.utils.Coordinates;

/**
 * Handles floor-to-floor progression concerns for the tower mode.
 *
 * <p>This service creates floor instances and exposes progression checks used by
 * controllers, such as boss room detection and tower completion after a boss clear.</p>
 */
@Singleton
public class TowerFloorProgressionService {

    /**
     * Creates the first playable floor of the tower.
     *
     * @return a newly initialized floor with the default floor number
     */
    public Floor createInitialFloor() {
        return new Floor();
    }

    /**
     * Creates the floor immediately after the given one.
     *
     * @param currentFloor the current floor used to compute the next floor number
     * @return a new floor whose number is {@code currentFloor.getFloorNumber() + 1}
     */
    public Floor createNextFloor(Floor currentFloor) {
        return new Floor(currentFloor.getFloorNumber() + 1);
    }

    /**
     * Checks whether the room at the given coordinates is a boss room.
     *
     * @param floor the floor containing the room
     * @param at coordinates of the room to inspect
     * @return {@code true} if the room is a {@link BossRoom}, otherwise {@code false}
     */
    public boolean isBossRoom(Floor floor, Coordinates at) {
        Room room = floor.getRoom(at);
        return room instanceof BossRoom;
    }

    /**
     * Marks the floor as completed after boss completion and reports tower completion.
     *
     * <p>This method mutates {@code floor} by calling {@link Floor#completeFloor()}.</p>
     *
     * @param floor the floor to complete
     * @return {@code true} if completing this floor also completes the tower,
     *         otherwise {@code false}
     */
    public boolean completeBossRoom(Floor floor) {
        floor.completeFloor();
        return floor.isTowerCompleted();
    }
}