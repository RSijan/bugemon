package ulb.models.floorgenerator;

import java.util.ArrayList;

public class FloorGrid {
    public static final int HEIGHT = 5;
    public static final int WIDTH = 5;
    public static final int START_ROOM_INDEX = 2;
    public static final int MIN_BONUS_ROOM_COUNT = 2;
    public static final int MAX_BONUS_ROOM_COUNT = 3;
    public static final int MIN_COMBAT_ROOM_COUNT = 4;
    public static final int MAX_COMBAT_ROOM_COUNT = 6;


    ArrayList<ArrayList<FloorGridCell>> grid;
    CellDoors doors;
    int combatRoomCount = 0;
    int bonusRoomCount = 0;

    public FloorGrid() {
        grid = new ArrayList<>();
        doors = new CellDoors();

        for (int i = 0; i < HEIGHT; i++) {
            grid.add(new ArrayList<>());
            for (int j = 0; j < WIDTH; j++) {
                grid.get(i).add(new FloorGridCell());
            }
        }
    }

    public ArrayList<ArrayList<FloorGridCell>> getInternalGrid() {
        return grid;
    }



    public void createStartCell(){
        grid.get(START_ROOM_INDEX).get(START_ROOM_INDEX);
    }



}
