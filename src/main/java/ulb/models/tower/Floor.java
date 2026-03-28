package ulb.models.tower;

import org.checkerframework.checker.nullness.qual.NonNull;
import ulb.models.floorgenerator.Coordinates;
import ulb.models.floorgenerator.FloorGrid;
import ulb.models.floorgenerator.FloorGridBranch;
import ulb.models.floorgenerator.FloorGridCell;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Floor {
    private static final int MAX_FLOOR = 10;
    private static final int MIN_FLOOR = 2;

    int floorNumber;
    boolean isCompleted;
    boolean isTowerCompleted;

    @NonNull FloorGrid grid;
    private Map<Coordinates, Room> rooms = new HashMap<>();

    public void generateFloor() {
        grid.generateFloor();
        this.generateRooms();
    }

    private void generateRooms() {
        rooms.clear();

        for (int x = 0; x < FloorGrid.WIDTH; x++) {
            for (int y = 0; y < FloorGrid.HEIGHT; y++) {

                Coordinates coords = new Coordinates(x, y);
                FloorGridCell cell = grid.getCell(coords);

                Room room = null;

                switch (cell.getRoomType()) {
                    case COMBAT -> {
                        room = new CombatRoom();System.out.println("Combat room at " + x + ", " + y);
                    }
                    case REWARD -> room = new CompensationRoom();
                    case BOSS -> room = new BossRoom();
                    case START -> room = new StartRoom();
                    case EMPTY -> {
                        continue;
                    }
                }

                rooms.put(coords, room);
            }
        }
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
            this.rooms.clear();
            this.generateFloor();
        } else {
            this.isTowerCompleted = true;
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

    public FloorGridCell getCell(Coordinates at) {
        return grid.getCell(at);
    }

    public ArrayList<FloorGridBranch> getBranches() {
        return grid.getBranches();
    }

    public Room getRoom(Coordinates coords) {
        return rooms.get(coords);
    }

}
