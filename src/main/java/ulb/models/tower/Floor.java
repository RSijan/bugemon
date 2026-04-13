package ulb.models.tower;

import org.checkerframework.checker.nullness.qual.NonNull;
import ulb.models.floorgenerator.FloorGrid;
import ulb.models.floorgenerator.FloorGridBranch;
import ulb.models.floorgenerator.FloorGridCell;
import ulb.utils.Coordinates;
import ulb.utils.Log;
import java.util.List;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a floor in the tower.
 *
 * <p>A floor has a grid of tiles which are connected across branches. The player
 * can move between connected tiles. Tiles can be empty or contain a fight, a reward
 * or a boss fight.
 */
public class Floor {
    private static final Log LOG = new Log(Floor.class);

    private static final int MAX_FLOOR = 10;
    private static final int MIN_FLOOR = 2;
    private final int floorNumber;
    private boolean isCompleted;
    private boolean isTowerCompleted;
    private final Map<Coordinates, Room> rooms = new HashMap<>();

    @NonNull
    private final FloorGrid grid;

    /**
     * Creates a new floor starting at the minimum floor level.
     */
    public Floor() {
        this.grid = new FloorGrid();
        this.generateFloor();
        this.floorNumber = MIN_FLOOR;
        this.isCompleted = false;
    }

    /**
     * Creates a floor with a specific floor number.
     *
     * @param floorNumber the number of the floor (must be between 2 and 10)
     * @throws IllegalArgumentException if the floor number is out of bounds
     */
    public Floor(int floorNumber) throws IllegalArgumentException {
        if (MIN_FLOOR > floorNumber || floorNumber > MAX_FLOOR) {
            throw new IllegalArgumentException("Floor number must be between 2 and 10");
        }
        this.floorNumber = floorNumber;
        this.isCompleted = false;
        this.grid = new FloorGrid();
        this.generateFloor();
    }

    /**
     * Generates a new floor using the grid generation algorithm, then populates
     * the rooms stored in this floor.
     *
     * @see FloorGrid#generateFloor() FloorGrid.generateFloor
     */
    public void generateFloor() {
        grid.generateFloor();
        this.generateRooms();
    }

    /**
     * Marks the current floor as completed.
     */
    public void completeFloor() {
        this.isCompleted = true;
        if (this.floorNumber == MAX_FLOOR)
            isTowerCompleted = true;
    }

    /**
     * Generates all rooms for the current floor based on the grid cells.
     * Clears existing rooms and creates appropriate room objects for each cell based on its type
     * (COMBAT, REWARD, BOSS, START, or EMPTY).
     */
    private void generateRooms() {
        rooms.clear();
        for (int x = 0; x < FloorGrid.WIDTH; x++) {
            for (int y = 0; y < FloorGrid.HEIGHT; y++) {
                Coordinates coords = new Coordinates(x, y);
                FloorGridCell cell = grid.getCell(coords);
                Room room = null;
                switch (cell.getRoomType()) {
                    case COMBAT -> {
                        room = new CombatRoom();
                        LOG.log("Combat room at " + x + ", " + y);
                    }
                    case REWARD -> room = new CompensationRoom();
                    case BOSS -> room = new BossRoom();
                    case START -> room = new StartRoom();
                    case EMPTY -> {
                        // Intentionally empty: no room for EMPTY cells
                    }
                    default -> {
                        // Unknown room type: skip
                    }
                }
                if (room == null) {
                    continue;
                }
                rooms.put(coords, room);
            }
        }
    }

    /**
     * Returns the display name of the current floor.
     *
     * @return "Final BOSS" for the last floor, otherwise a formatted floor number
     */
    public String getFloorName() {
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
     * Returns the {@link FloorGridCell} at the given {@link Coordinates} on this floor
     *
     * @param at the room position to query
     * @return the cell at that position
     */
    public FloorGridCell getCell(Coordinates at) {
        return grid.getCell(at);
    }

    /**
     * Returns a list of {@link FloorGridBranch}es corresponding to the branches
     * of this floor.
     *
     * @return this floor's branches
     */
    public List<FloorGridBranch> getBranches() {
        return grid.getBranches();
    }

    /**
     * Returns the {@link Room} at the given {@link Coordinates} on this floor
     *
     * @param coords the room position to query
     * @return the room at that position
     */
    public Room getRoom(Coordinates coords) {
        return rooms.get(coords);
    }

    /**
     * Retrieves the room type at the given coordinates on this floor.
     *
     * @param coords the coordinates to query
     * @return the room type at that position
     */
    public RoomType getRoomType(Coordinates coords){
        return this.grid.getCell(coords).getRoomType();
    }
}
