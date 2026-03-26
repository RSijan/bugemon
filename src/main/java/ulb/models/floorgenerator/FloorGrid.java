package ulb.models.floorgenerator;

import ulb.models.tower.RoomType;

import java.util.ArrayList;
import java.util.Collections;

public class FloorGrid {
    public static final int HEIGHT = 5;
    public static final int WIDTH = 5;
    public static final int START_ROOM_X = WIDTH / 2;
    public static final int START_ROOM_Y = HEIGHT / 2;
    public static final Coordinates START_ROOM_COORDINATES = new Coordinates(START_ROOM_X, START_ROOM_Y);
    public static final int MIN_BONUS_ROOM_COUNT = 2;
    public static final int MAX_BONUS_ROOM_COUNT = 3;
    public static final int MIN_COMBAT_ROOM_COUNT = 4;
    public static final int MAX_COMBAT_ROOM_COUNT = 6;
    public static final int MIN_BRANCH_COUNT = 3;
    public static final int MAX_BRANCH_COUNT = 4;
    public static final int MIN_ROOM_COUNT = 1;
    public static final int MAX_ROOM_COUNT = 6;


    ArrayList<ArrayList<FloorGridCell>> grid;
    ArrayList<FloorGridBranch> branches = new ArrayList<>();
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

    public int getCellBranchNumber(Coordinates coordinates){
        return getCell(coordinates).getBranchNumber();
    }

    public int getCellBranchPosition(Coordinates coordinates){
        return getCell(coordinates).getBranchPosition();
    }

    private void initGrid() {
        grid = new ArrayList<>();
        for (int i = 0; i < HEIGHT; i++) {
            grid.add(new ArrayList<>());
            for (int j = 0; j < WIDTH; j++) {
                grid.get(i).add(new FloorGridCell());
            }
        }
    }

    public FloorGridCell getCell(Coordinates coordinates){
        return grid.get(coordinates.y).get(coordinates.x);
    }

    public void placeStartCell(){
        FloorGridCell centerCell = getCell(START_ROOM_COORDINATES);
        centerCell.setRoomType(RoomType.START);
        branches.getFirst().addCell(centerCell);
    }

    int getRandomNumberBetween(int min, int max){
        return (int)(Math.random() * (max - min + 1)) + min;
    }

    private ArrayList<Coordinates> getAllDirections(){
        ArrayList<Coordinates> directions = new ArrayList<>();
        directions.add(new Coordinates(1, 0));
        directions.add(new Coordinates(-1, 0));
        directions.add(new Coordinates(0, 1));
        directions.add(new Coordinates(0, -1));

        return directions;
    }

    private ArrayList<Coordinates> getAllPossibleDirections(Coordinates coordinates){
        ArrayList<Coordinates> directions = getAllDirections();
        directions.removeIf(direction -> !isValidCell(coordinates.add(direction)));
        return directions;
    }

    private Coordinates getRandomDirectionAmongPossible(ArrayList<Coordinates> possibleDirections){
        int index = getRandomNumberBetween(0, possibleDirections.size() - 1);
        return possibleDirections.get(index);
    }

    private void initializeBranches(int branchCount){
        branches.add(new FloorGridBranch(0, 0));
        for (int i = 1; i < branchCount; i++) {
            FloorGridBranch branch = new FloorGridBranch(i, MAX_ROOM_COUNT);
            branches.add(branch);
        }
    }

    private boolean isValidCell(Coordinates coordinates){
        if (!(coordinates.x >= 0 && coordinates.x < WIDTH && coordinates.y >= 0 && coordinates.y < HEIGHT)){
            return false;
        }
        return (getCell(coordinates).isAvailable());
    }

    private FloorGridBranch getLongestBranch(){
        FloorGridBranch longestBranch = branches.getFirst();
        for (FloorGridBranch branch : branches) {
            if (branch.getBranchLength() > longestBranch.getBranchLength()) {
                longestBranch = branch;
            }
        }
        return longestBranch;
    }

    private void placeBoss(){
        FloorGridBranch longestBranch = getLongestBranch();
        FloorGridCell bossCell = longestBranch.getLastCell();
        bossCell.setRoomType(RoomType.BOSS);
    }

    private ArrayList<FloorGridCell> getPossibleCombatCells(){
        ArrayList<FloorGridCell> possibleCombatCells = new ArrayList<>();
        for (FloorGridBranch branch : branches){
            //System.out.println("branch: " + branch.getBranchLength());
            for(int i = 0; i < branch.getBranchLength(); i++){

                FloorGridCell cell = getCell(branch.getCellCoordinates(i));
                if (cell.getRoomType() == RoomType.EMPTY){
                    possibleCombatCells.add(cell);
                }
            }
        }

        return possibleCombatCells;
    }


    private ArrayList<FloorGridCell> getPossibleBonusCells(){
        ArrayList<FloorGridCell> possibleBonusCells = new ArrayList<>();
        for (FloorGridBranch branch : branches){
            int combatIndex = branch.getEarliestCombatIndex();
            if (combatIndex == -1) continue;
            for(int i = 0; i < branch.getBranchLength(); i++){
                if (i <= combatIndex) continue;

                FloorGridCell cell = getCell(branch.getCellCoordinates(i));
                if (cell.getRoomType() == RoomType.EMPTY){
                    possibleBonusCells.add(cell);
                }
            }
        }
        return possibleBonusCells;
    }

    private int getRoomCount(int possibleCellsNumber, int min, int max){
        if (possibleCellsNumber < min){
            return possibleCellsNumber;
        } else if (possibleCellsNumber >= max){
            return getRandomNumberBetween(min, max);
        } else {
            return getRandomNumberBetween(min, possibleCellsNumber);
        }
    }

    private void placeRooms(RoomType type){
        int min, max;
        ArrayList<FloorGridCell> possibleCells;
        if (type == RoomType.COMBAT){
            min = MIN_COMBAT_ROOM_COUNT;
            max = MAX_COMBAT_ROOM_COUNT;
            possibleCells = getPossibleCombatCells();
            //System.out.println("possible Combat cells: " + possibleCells.size());
        } else if (type == RoomType.REWARD){
            min = MIN_BONUS_ROOM_COUNT;
            max = MAX_BONUS_ROOM_COUNT;
            possibleCells = getPossibleBonusCells();
            //if (possibleCells.size() < min) System.out.println(possibleCells.size());
            //System.out.println("possible Bonus cells: " + possibleCells.size());
        } else {
            return;
        }

        Collections.shuffle(possibleCells);
        int roomCount = getRoomCount(possibleCells.size(), min, max);
        for (int i = 0; i < roomCount; i++){
            possibleCells.get(i).setRoomType(type);
            switch (type) {
                case COMBAT:
                    combatRoomCount++;
                    break;
                case REWARD:
                    bonusRoomCount++;
                    break;
                default:
                    // no-op
                    break;
            }
        }
    }

    public void setCell(Coordinates previousCoordinates, ArrayList<Coordinates> possibleDirections, FloorGridBranch currentBranch, int branchIndex, int roomIndex){
        Coordinates nextCoordinates = previousCoordinates.add(getRandomDirectionAmongPossible(possibleDirections));
        FloorGridCell currentCell = getCell(nextCoordinates);
        currentCell.setBranchNumber(branchIndex);
        currentCell.setBranchPosition(roomIndex);
        currentCell.setCoordinates(nextCoordinates);
        currentBranch.addCell(currentCell);
    }

    private Coordinates getPreviousCoordinates(Coordinates previousCoordinates, int roomIndex, FloorGridBranch currentBranch){
        if (roomIndex > 0) {
            return currentBranch.getLastCellCoordinates();
        } else {
            return previousCoordinates;
        }
    }

    private void generateBranches(){
        int branchCount = getRandomNumberBetween(MIN_BRANCH_COUNT, MAX_BRANCH_COUNT) + 1;
        initializeBranches(branchCount);
        placeStartCell();
        Coordinates previousCoordinates = START_ROOM_COORDINATES;
        for (int roomIndex = 0; roomIndex < MAX_ROOM_COUNT; roomIndex++) {
            for (int branchIndex = 0; branchIndex < branchCount; branchIndex++) {
                FloorGridBranch currentBranch = branches.get(branchIndex);
                previousCoordinates = getPreviousCoordinates(previousCoordinates, roomIndex, currentBranch);
                if (roomIndex >= currentBranch.getBranchLength()) {
                    continue;
                }
                ArrayList<Coordinates> possibleDirections = getAllPossibleDirections(previousCoordinates);
                if (possibleDirections.isEmpty()) {
                    currentBranch.setBranchLength(roomIndex);
                    continue;
                }
                setCell(previousCoordinates, possibleDirections, currentBranch, branchIndex, roomIndex);
            }
        }
    }

    private void reset(){
        grid = new ArrayList<>();
        branches = new ArrayList<>();
        combatRoomCount = 0;
        bonusRoomCount = 0;
        initGrid();
    }

    public void generateFloor(){

        do{
            reset();
            generateBranches();
            placeBoss();
            placeRooms(RoomType.COMBAT);
            placeRooms(RoomType.REWARD);

        } while (combatRoomCount < MIN_COMBAT_ROOM_COUNT || bonusRoomCount < MIN_BONUS_ROOM_COUNT);
    }

    public ArrayList<FloorGridBranch> getBranches() {
        return branches;
    }
}
