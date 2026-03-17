package ulb.models.floorgenerator;

import ulb.models.tower.Room;

import java.util.ArrayList;

public class FloorGrid {
    public static final int HEIGHT = 5;
    public static final int WIDTH = 5;
    public static final int START_ROOM_INDEX = 2;
    public static final int MIN_BONUS_ROOM_COUNT = 2;
    public static final int MAX_BONUS_ROOM_COUNT = 3;
    public static final int MIN_COMBAT_ROOM_COUNT = 4;
    public static final int MAX_COMBAT_ROOM_COUNT = 6;
    public static final int MIN_ROOM_COUNT = 3;
    public static final int MAX_ROOM_COUNT = 4;


    ArrayList<ArrayList<FloorGridCell>> grid;
    int combatRoomCount = 0;
    int bonusRoomCount = 0;

    public FloorGrid() {
        grid = new ArrayList<>();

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

    private int getRandomBranchNumber(){
        return MIN_ROOM_COUNT + (int)(Math.random() * (MAX_ROOM_COUNT - MIN_ROOM_COUNT + 1));
    }

    private void generateBranches(int branchNumber){

    }

}
