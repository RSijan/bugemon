package ulb.models.floorgenerator;

import ulb.models.tower.RoomType;
import ulb.utils.Coordinates;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

/**
 * Generates a procedural floor grid instance.
 * <p>
 * The generator orchestrates the creation of branches starting from the center start room,
 * then assigns boss, combat, and reward rooms while respecting configured constraints.
 * </p>
 */
public class FloorGenerator {

    public static final int HEIGHT = 5;
    public static final int WIDTH = 5;
    public static final int START_ROOM_X = WIDTH / 2;
    public static final int START_ROOM_Y = HEIGHT / 2;

    public static final int MIN_BONUS_ROOM_COUNT = 2;
    public static final int MAX_BONUS_ROOM_COUNT = 3;
    public static final int MIN_COMBAT_ROOM_COUNT = 4;
    public static final int MAX_COMBAT_ROOM_COUNT = 6;
    public static final int MIN_BRANCH_COUNT = 3;
    public static final int MAX_BRANCH_COUNT = 4;
    public static final int MAX_ROOM_COUNT   = 6;

    public static final Coordinates START_ROOM_COORDINATES = new Coordinates(START_ROOM_X, START_ROOM_Y);

    private static final Random RANDOM = new Random();

    /**
     * Generates and returns a complete floor layout.
     * <p>
     * The grid generation process is restarted entirely until both minimum
     * constraints are satisfied: enough combat rooms and enough bonus rooms.
     * </p>
     * * @return a fully populated and valid {@link FloorGrid}
     */
    public FloorGrid generateFloor() {
        FloorGrid grid;
        int combatRoomsPlaced;
        int bonusRoomsPlaced;

        do {
            grid = new FloorGrid(WIDTH, HEIGHT);

            generateBranches(grid);
            placeBoss(grid);
            combatRoomsPlaced = placeRooms(grid, RoomType.COMBAT, MIN_COMBAT_ROOM_COUNT, MAX_COMBAT_ROOM_COUNT);
            bonusRoomsPlaced = placeRooms(grid, RoomType.REWARD, MIN_BONUS_ROOM_COUNT, MAX_BONUS_ROOM_COUNT);

        } while (combatRoomsPlaced < MIN_COMBAT_ROOM_COUNT || bonusRoomsPlaced < MIN_BONUS_ROOM_COUNT);

        return grid;
    }

    /**
     * Generates all branches for a given grid by extending each branch room by room.
     */
    private void generateBranches(FloorGrid grid) {
        int branchCount = getRandomNumberBetween(MIN_BRANCH_COUNT, MAX_BRANCH_COUNT) + 1;
        initializeBranches(grid, branchCount);
        placeStartCell(grid);

        Coordinates previousCoordinates = START_ROOM_COORDINATES;
        for (int roomIndex = 0; roomIndex < MAX_ROOM_COUNT; roomIndex++) {
            for (int branchIndex = 0; branchIndex < branchCount; branchIndex++) {
                FloorGridBranch currentBranch = grid.getBranches().get(branchIndex);
                previousCoordinates = getPreviousCoordinates(previousCoordinates, roomIndex, currentBranch);

                if (roomIndex < currentBranch.getBranchLength()) {
                    ArrayList<Coordinates> possibleDirections = getAllPossibleDirections(grid, previousCoordinates);
                    if (!possibleDirections.isEmpty()) {
                        setCell(grid, previousCoordinates, possibleDirections, currentBranch, branchIndex, roomIndex);
                    } else {
                        currentBranch.setBranchLength(roomIndex);
                    }
                }
            }
        }
    }

    /**
     * Marks the center cell of the grid as the start room and adds it to branch 0.
     */
    private void placeStartCell(FloorGrid grid) {
        FloorGridCell centerCell = grid.getCell(START_ROOM_COORDINATES);
        centerCell.setRoomType(RoomType.START);
        grid.getBranches().getFirst().addCell(centerCell);
    }

    /**
     * Creates branches and assigns their target lengths inside the grid.
     */
    private void initializeBranches(FloorGrid grid, int branchCount) {
        grid.addBranch(new FloorGridBranch(0, 0));
        for (int i = 1; i < branchCount; i++) {
            FloorGridBranch branch = new FloorGridBranch(i, MAX_ROOM_COUNT);
            grid.addBranch(branch);
        }
    }

    /**
     * Places the boss room at the end of the longest branch in the grid.
     */
    private void placeBoss(FloorGrid grid) {
        FloorGridBranch longestBranch = getLongestBranch(grid);
        FloorGridCell bossCell = longestBranch.getLastCell();
        bossCell.setRoomType(RoomType.BOSS);
    }

    /**
     * Places rooms of the given type on valid candidate cells and returns the number placed.
     */
    private int placeRooms(FloorGrid grid, RoomType type, int min, int max) {
        ArrayList<FloorGridCell> possibleCells = switch (type) {
            case COMBAT -> getPossibleCombatCells(grid);
            case REWARD -> getPossibleBonusCells(grid);
            default -> null;
        };

        if (possibleCells == null || possibleCells.isEmpty()) return 0;

        Collections.shuffle(possibleCells);
        int roomCount = getRoomCount(possibleCells.size(), min, max);

        for (int i = 0; i < roomCount; i++) {
            possibleCells.get(i).setRoomType(type);
        }

        return roomCount;
    }

    /**
     * Collects all empty cells that can receive combat rooms.
     */
    private ArrayList<FloorGridCell> getPossibleCombatCells(FloorGrid grid) {
        ArrayList<FloorGridCell> possibleCombatCells = new ArrayList<>();
        for (FloorGridBranch branch : grid.getBranches()) {
            for (int i = 0; i < branch.getBranchLength(); i++) {
                FloorGridCell cell = grid.getCell(branch.getCellCoordinates(i));
                if (cell.getRoomType() == RoomType.EMPTY) {
                    possibleCombatCells.add(cell);
                }
            }
        }
        return possibleCombatCells;
    }

    /**
     * Collects all empty cells that can receive bonus rooms.
     */
    private ArrayList<FloorGridCell> getPossibleBonusCells(FloorGrid grid) {
        ArrayList<FloorGridCell> possibleBonusCells = new ArrayList<>();
        for (FloorGridBranch branch : grid.getBranches()) {
            int combatIndex = branch.getEarliestCombatIndex();
            if (combatIndex == -1) continue;
            for (int i = 0; i < branch.getBranchLength(); i++) {
                if (i <= combatIndex) continue;

                FloorGridCell cell = grid.getCell(branch.getCellCoordinates(i));
                if (cell.getRoomType() == RoomType.EMPTY) {
                    possibleBonusCells.add(cell);
                }
            }
        }
        return possibleBonusCells;
    }

    /**
     * Returns all valid movement directions from a given coordinate based on grid constraints.
     */
    private ArrayList<Coordinates> getAllPossibleDirections(FloorGrid grid, Coordinates coordinates) {
        ArrayList<Coordinates> directions = new ArrayList<>();
        directions.add(new Coordinates(1, 0));
        directions.add(new Coordinates(-1, 0));
        directions.add(new Coordinates(0, 1));
        directions.add(new Coordinates(0, -1));

        directions.removeIf(direction -> !grid.isValidCell(coordinates.add(direction)));
        return directions;
    }

    /**
     * Finds the branch with the greatest length inside the given grid.
     */
    private FloorGridBranch getLongestBranch(FloorGrid grid) {
        FloorGridBranch longestBranch = grid.getBranches().getFirst();
        for (FloorGridBranch branch : grid.getBranches()) {
            if (branch.getBranchLength() > longestBranch.getBranchLength()) {
                longestBranch = branch;
            }
        }
        return longestBranch;
    }

    /**
     * Computes how many rooms to place based on availability and configured limits.
     */
    private int getRoomCount(int possibleCellsNumber, int min, int max) {
        if (possibleCellsNumber < min) {
            return possibleCellsNumber;
        } else if (possibleCellsNumber >= max) {
            return getRandomNumberBetween(min, max);
        } else {
            return getRandomNumberBetween(min, possibleCellsNumber);
        }
    }

    /**
     * Places one new cell for the current branch from the previous position.
     */
    private void setCell(FloorGrid grid, Coordinates previousCoordinates, ArrayList<Coordinates> possibleDirections, FloorGridBranch currentBranch, int branchIndex, int roomIndex) {
        Coordinates nextCoordinates = previousCoordinates.add(getRandomDirectionAmongPossible(possibleDirections));
        FloorGridCell currentCell = grid.getCell(nextCoordinates);
        currentCell.setBranchNumber(branchIndex);
        currentCell.setBranchPosition(roomIndex);
        currentCell.setCoordinates(nextCoordinates);
        currentBranch.addCell(currentCell);
    }

    /**
     * Returns the coordinates used as expansion origin for a branch step.
     */
    private Coordinates getPreviousCoordinates(Coordinates previousCoordinates, int roomIndex, FloorGridBranch currentBranch) {
        if (roomIndex > 0) {
            return currentBranch.getLastCellCoordinates();
        } else {
            return previousCoordinates;
        }
    }

    /**
     * Picks one random direction from a non-empty list.
     */
    private Coordinates getRandomDirectionAmongPossible(ArrayList<Coordinates> possibleDirections) {
        int index = getRandomNumberBetween(0, possibleDirections.size() - 1);
        return possibleDirections.get(index);
    }

    /**
     * Returns a random integer in the inclusive range [min, max].
     */
    private int getRandomNumberBetween(int min, int max) {
        return RANDOM.nextInt(max - min + 1) + min;
    }
}