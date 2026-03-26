package ulb.models.tower;

import org.checkerframework.checker.nullness.qual.NonNull;
import ulb.models.floorgenerator.Coordinates;
import ulb.models.floorgenerator.FloorGrid;
import ulb.models.floorgenerator.FloorGridBranch;
import ulb.models.floorgenerator.FloorGridCell;

import java.util.ArrayList;

public class Floor {
    private static final int MAX_FLOOR = 10;
    private static final int MIN_FLOOR = 2;

    int floorNumber;
    boolean isCompleted;
    boolean isTowerCompleted;

    @NonNull FloorGrid grid;

    public void generateFloor() {
        grid.generateFloor();
    }

    public Floor() {
        this.grid = new FloorGrid();
        this.generateFloor();
        this.floorNumber = MIN_FLOOR;
        this.isCompleted = false;
    }

    public Floor(int floorNumber) {
        if (MIN_FLOOR > floorNumber || floorNumber > MAX_FLOOR) {
            throw new IllegalArgumentException("Floor number must be between 2 and 10");
        }
        this.floorNumber = floorNumber;
        this.isCompleted = false;
        this.grid = new FloorGrid();
        this.generateFloor();
    }

    public void completeFloor() {
        this.isCompleted = true;
    }

    public String getFloorName(){
        if (this.floorNumber == MAX_FLOOR) {
            return "Final BOSS";
        } else {
            return "NO" + "0" + this.floorNumber;
        }
    }

    public int getFloorNumber() {
        return this.floorNumber;
    }

    public boolean isCompleted() {
        return this.isCompleted;
    }

    public boolean isTowerCompleted() {
        return this.isTowerCompleted;
    }

    public FloorGridCell getRoom(Coordinates at) {
        return grid.getCell(at);
    }

    public ArrayList<FloorGridBranch> getBranches() {
        return grid.getBranches();
    }
}
