package ulb.models.tower;

import org.checkerframework.checker.nullness.qual.NonNull;
import ulb.models.floorgenerator.Coordinates;
import ulb.models.floorgenerator.FloorGrid;
import ulb.models.floorgenerator.FloorGridBranch;
import ulb.models.floorgenerator.FloorGridCell;

import java.util.ArrayList;

/**
 * Represents a floor in the tower.
 *
 * <p>A floor has a grid of tiles which are connected across branches. The player
 * can move between connected tiles. Tiles can be empty or contain a fight, a reward
 * or a boss fight.
 */
public class Floor {
    private static final int MAX_FLOOR = 10;
    private static final int MIN_FLOOR = 2;

    private int floorNumber;
    private boolean isCompleted;
    private boolean isTowerCompleted;

    @NonNull private FloorGrid grid;

    /**
     * Generates a new floor using the grid generation algorithm.
     *
     * @see FloorGrid#generateFloor() FloorGrid.generateFloor
     */
    public void generateFloor() {
        grid.generateFloor();
    }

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
    public Floor(int floorNumber) {
        if (MIN_FLOOR > floorNumber || floorNumber > MAX_FLOOR) {
            throw new IllegalArgumentException("Floor number must be between 2 and 10");
        }
        this.floorNumber = floorNumber;
        this.isCompleted = false;
        this.grid = new FloorGrid();
        this.generateFloor();
    }

    /**
     * Marks the current floor as completed.
     */
    public void completeFloor() {
        this.isCompleted = true;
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
     * Returns the {@link FloorGridCell} at the given {@link Coordinates} on this floor
     *
     * @param at the room position to query
     * @return the cell at that position
     */
    public FloorGridCell getRoom(Coordinates at) {
        return grid.getCell(at);
    }

    /**
     * Returns a list of {@link FloorGridBranch}es corresponding to the branches
     * of this floor.
     *
     * @return this floor's branches
     */
    public ArrayList<FloorGridBranch> getBranches() {
        return grid.getBranches();
    }
}
