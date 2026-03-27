package ulb.models.tower;

import java.util.ArrayList;

/**
 * Represents a floor in the tower.
 *
 * <p>A floor is composed of a sequence of rooms that the player must traverse.
 * It manages:
 * <ul>
 *     <li>The current floor number</li>
 *     <li>The progression through rooms</li>
 *     <li>The transition to the next floor</li>
 *     <li>The completion state of the tower</li>
 * </ul>
 *
 * <p>Each floor contains a predefined set of rooms, with a special configuration
 * for the final floor.
 */
public class Floor {
    private static final int MAX_FLOOR = 10;
    private static final int MIN_FLOOR = 2;
    private static final int LAST_ROOM_INDEX = 6;
    private static final int LAST_ROOM_INDEX_MAX_FLOOR = 1;
    private static final int FIRST_ROOM_INDEX = 0;

    private int floorNumber;
    private boolean isCompleted;
    private boolean isTowerCompleted;
    private int currentRoomIndex;

    private ArrayList<Room> rooms = new ArrayList<>();

    /**
     * Adds the standard sequence of rooms for a regular floor.
     */
    private void addRoomsLinear() {
        rooms.add(new StartRoom());
        rooms.add(new CombatRoom());
        rooms.add(new CompensationRoom());
        rooms.add(new CombatRoom());
        rooms.add(new CombatRoom());
        rooms.add(new CompensationRoom());
        rooms.add(new BossRoom());
    }

    /**
     * Adds the sequence of rooms for the final floor.
     */
    private void addRoomsLinearLastFloor() {
        rooms.add(new StartRoom());
        rooms.add(new BossRoom());
    }

    /**
     * Creates a new floor starting at the minimum floor level.
     */
    public Floor() {
        this.floorNumber = MIN_FLOOR;
        this.isCompleted = false;
        this.addRoomsLinear();
        this.currentRoomIndex = FIRST_ROOM_INDEX;
    }

    /**
     * Creates a floor with a specific floor number.
     *
     * @param floorNumber the number of the floor (must be between 2 and 10)
     * @throws IllegalArgumentException if the floor number is out of bounds
     */
    public Floor(int floorNumber) {
        if (MIN_FLOOR > floorNumber || floorNumber > MAX_FLOOR) {
            throw new IllegalArgumentException("Floor number must be between 2 and 10");
        }
        this.floorNumber = floorNumber;
        this.isCompleted = false;

        if (floorNumber == MAX_FLOOR) {
            this.addRoomsLinearLastFloor();
        } else {
            this.addRoomsLinear();
        }
        this.currentRoomIndex = FIRST_ROOM_INDEX;
    }

    /**
     * Marks the current floor as completed.
     */
    public void completeFloor() {
        this.isCompleted = true;
    }


    /**
     * Moves to the next floor if the current one is completed.
     *
     * <p>Resets:
     * <ul>
     *     <li>Room progression</li>
     *     <li>Completion state</li>
     *     <li>Room list</li>
     * </ul>
     *
     * <p>If the last floor is reached, marks the tower as completed.
     */
    public void goToNextFloor() {
        if (this.floorNumber < MAX_FLOOR && this.isCompleted) {

            this.floorNumber++;
            this.isCompleted = false;
            this.currentRoomIndex = FIRST_ROOM_INDEX;
            this.rooms.clear();                             //is there a way to rewrite new rooms directly?

            if (this.floorNumber == MAX_FLOOR) {
                this.addRoomsLinearLastFloor();
            } else {
                this.addRoomsLinear();
            }
        } else {
            this.isTowerCompleted = true;
        }
    }

    /**
     * Returns the display name of the current floor.
     *
     * @return "Final BOSS" for the last floor, otherwise a formatted floor number
     */
    public String getFloorName(){
        if (this.floorNumber == MAX_FLOOR) {
            return "Final BOSS";
        } else {
            return "NO" + "0" + this.floorNumber;
        }
    }

    /**
     * @return current floor number
     */
    public int getFloorNumber() {
        return this.floorNumber;
    }

    /**
     * @return true if the floor is completed
     */
    public boolean isCompleted() {
        return this.isCompleted;
    }

    /**
     * @return true if the tower is completed
     */
    public boolean isTowerCompleted() {
        return this.isTowerCompleted;
    }

    /**
     * Returns the current room based on the progression index.
     *
     * @return the current room
     */
    public Room getRoom() {
        return this.rooms.get(this.currentRoomIndex);
    }

    /**
     * Returns the index of the current room in the floor.
     *
     * @return current room index
     */
    public int getCurrentRoomIndex() {
        return this.currentRoomIndex;
    }

    /**
     * Advances to the next room in the current floor.
     *
     * <p>If the last room is reached:
     * <ul>
     *     <li>Marks the floor as completed</li>
     *     <li>Marks the tower as completed if it is the final floor</li>
     * </ul>
     */
    public void goToNextRoom() {
        int lastRoomIndex = (this.floorNumber == MAX_FLOOR) ? LAST_ROOM_INDEX_MAX_FLOOR : LAST_ROOM_INDEX;

        if (this.currentRoomIndex < lastRoomIndex) {
            this.currentRoomIndex++;
        } else {
            completeFloor();
            if (this.floorNumber == MAX_FLOOR) {
                this.isTowerCompleted = true;
            }
        }
    }
}
