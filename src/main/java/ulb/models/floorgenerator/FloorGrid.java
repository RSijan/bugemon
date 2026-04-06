package ulb.models.floorgenerator;

import ulb.models.tower.RoomType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Generates and stores a procedural floor as a fixed-size grid of cells containing rooms.
 * <p>
 * The generator creates branches starting from the center start room, then assigns
 * boss, combat, and reward rooms while respecting configured minimum and maximum
 * room-count constraints.
 * </p>
 */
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
    public static final int MAX_ROOM_COUNT = 6;


    ArrayList<ArrayList<FloorGridCell>> grid;
    ArrayList<FloorGridBranch> branches = new ArrayList<>();
    int combatRoomCount = 0;
    int bonusRoomCount = 0;


    public FloorGrid() {
        initGrid();
    }

    /**
     * Generates a complete floor layout.
     * <p>
     * The grid is regenerated until both minimum constraints are satisfied:
     * enough combat rooms and enough bonus rooms.
     * </p>
     */
    public void generateFloor() {
        do {
            reset();
            generateBranches();
            placeBoss();
            placeRooms(RoomType.COMBAT);
            placeRooms(RoomType.REWARD);

        } while (combatRoomCount < MIN_COMBAT_ROOM_COUNT || bonusRoomCount < MIN_BONUS_ROOM_COUNT);
    }

    /**
     * Returns the underlying 2D grid of cells.
     *
     * @return the floor grid as rows of {@link FloorGridCell}
     */


    public List<List<FloorGridCell>> getInternalGrid() {
        List<List<FloorGridCell>> copy = new ArrayList<>();

        for (List<FloorGridCell> row : grid) {
            copy.add(List.copyOf(row)); // rend chaque ligne immuable
        }

        return List.copyOf(copy); // rend la grille immuable
    }

    /**
     * Returns the branch number assigned to the cell at the given coordinates.
     *
     * @param coordinates target cell coordinates
     * @return branch number for the cell
     */
    public int getCellBranchNumber(Coordinates coordinates) {
        return getCell(coordinates).getBranchNumber();
    }

    /**
     * Returns the position index of the cell inside its branch.
     *
     * @param coordinates target cell coordinates
     * @return branch position index for the cell
     */
    public int getCellBranchPosition(Coordinates coordinates) {
        return getCell(coordinates).getBranchPosition();
    }

    /**
     * Returns all generated branches for this floor.
     *
     * @return list of branches
     */
    public ArrayList<FloorGridBranch> getBranches() {
        return branches;
    }

    /**
     * Initializes the grid with empty cells.
     */
    private void initGrid() {
        grid = new ArrayList<>();
        for (int i = 0; i < HEIGHT; i++) {
            grid.add(new ArrayList<>());
            for (int j = 0; j < WIDTH; j++) {
                grid.get(i).add(new FloorGridCell());
            }
        }
    }

    /**
     * Returns the cell at the given coordinates.
     *
     * @param coordinates target coordinates
     * @return matching cell from the grid
     */
    public FloorGridCell getCell(Coordinates coordinates) {
        return grid.get(coordinates.y).get(coordinates.x);
    }

    /**
     * Marks the center cell as the start room and adds it to branch 0.
     */
    private void placeStartCell() {
        FloorGridCell centerCell = getCell(START_ROOM_COORDINATES);
        centerCell.setRoomType(RoomType.START);
        branches.getFirst().addCell(centerCell);
    }

    /**
     * Returns a random integer in the inclusive range [min, max].
     *
     * @param min lower bound (inclusive)
     * @param max upper bound (inclusive)
     * @return random integer between min and max
     */
    private int getRandomNumberBetween(int min, int max) {
        return (int) (Math.random() * (max - min + 1)) + min;
    }

    /**
     * Returns the four orthogonal movement directions.
     *
     * @return list containing right, left, down, and up deltas
     */
    private ArrayList<Coordinates> getAllDirections() {
        ArrayList<Coordinates> directions = new ArrayList<>();
        directions.add(new Coordinates(1, 0));
        directions.add(new Coordinates(-1, 0));
        directions.add(new Coordinates(0, 1));
        directions.add(new Coordinates(0, -1));

        return directions;
    }

    /**
     * Returns all valid movement directions from a given coordinate.
     *
     * @param coordinates origin coordinates
     * @return directions that lead to valid and available cells
     */
    private ArrayList<Coordinates> getAllPossibleDirections(Coordinates coordinates) {
        ArrayList<Coordinates> directions = getAllDirections();
        directions.removeIf(direction -> !isValidCell(coordinates.add(direction)));
        return directions;
    }

    /**
     * Picks one random direction from a non-empty list.
     *
     * @param possibleDirections candidate directions
     * @return one randomly selected direction
     */
    private Coordinates getRandomDirectionAmongPossible(ArrayList<Coordinates> possibleDirections) {
        int index = getRandomNumberBetween(0, possibleDirections.size() - 1);
        return possibleDirections.get(index);
    }

    /**
     * Creates branches and assigns their target lengths.
     * Branch 0 starts at length 0 because it is seeded with the start room.
     *
     * @param branchCount number of branches to create
     */
    private void initializeBranches(int branchCount) {
        branches.add(new FloorGridBranch(0, 0));
        for (int i = 1; i < branchCount; i++) {
            FloorGridBranch branch = new FloorGridBranch(i, MAX_ROOM_COUNT);
            branches.add(branch);
        }
    }

    /**
     * Checks whether coordinates are inside bounds and point to an available cell.
     *
     * @param coordinates coordinates to validate
     * @return true if the cell can be used, false otherwise
     */
    private boolean isValidCell(Coordinates coordinates) {
        if (!(coordinates.x >= 0 && coordinates.x < WIDTH && coordinates.y >= 0 && coordinates.y < HEIGHT)) {
            return false;
        }
        return (getCell(coordinates).isAvailable());
    }

    /**
     * Finds the branch with the greatest length.
     *
     * @return longest generated branch
     */
    FloorGridBranch getLongestBranch() {
        FloorGridBranch longestBranch = branches.getFirst();
        for (FloorGridBranch branch : branches) {
            if (branch.getBranchLength() > longestBranch.getBranchLength()) {
                longestBranch = branch;
            }
        }
        return longestBranch;
    }

    /**
     * Places the boss room at the end of the longest branch.
     */
    private void placeBoss() {
        FloorGridBranch longestBranch = getLongestBranch();
        FloorGridCell bossCell = longestBranch.getLastCell();
        bossCell.setRoomType(RoomType.BOSS);
    }

    /**
     * Collects all empty cells that can receive combat rooms.
     *
     * @return candidate combat cells
     */
    private ArrayList<FloorGridCell> getPossibleCombatCells() {
        ArrayList<FloorGridCell> possibleCombatCells = new ArrayList<>();
        for (FloorGridBranch branch : branches) {
            for (int i = 0; i < branch.getBranchLength(); i++) {

                FloorGridCell cell = getCell(branch.getCellCoordinates(i));
                if (cell.getRoomType() == RoomType.EMPTY) {
                    possibleCombatCells.add(cell);
                }
            }
        }

        return possibleCombatCells;
    }


    /**
     * Collects all empty cells that can receive bonus rooms.
     * A bonus room can only appear after the earliest combat room in a branch.
     *
     * @return candidate bonus cells
     */
    private ArrayList<FloorGridCell> getPossibleBonusCells() {
        ArrayList<FloorGridCell> possibleBonusCells = new ArrayList<>();
        for (FloorGridBranch branch : branches) {
            int combatIndex = branch.getEarliestCombatIndex();
            if (combatIndex == -1) continue;
            for (int i = 0; i < branch.getBranchLength(); i++) {
                if (i <= combatIndex) continue;

                FloorGridCell cell = getCell(branch.getCellCoordinates(i));
                if (cell.getRoomType() == RoomType.EMPTY) {
                    possibleBonusCells.add(cell);
                }
            }
        }
        return possibleBonusCells;
    }

    /**
     * Computes how many rooms to place based on availability and configured limits.
     *
     * @param possibleCellsNumber number of available candidate cells
     * @param min                 minimum desired room count
     * @param max                 maximum desired room count
     * @return chosen number of rooms to place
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
     * Places rooms of the given type on valid candidate cells.
     *
     * @param type room type to place (combat or reward)
     */
    private void placeRooms(RoomType type) {
        ArrayList<FloorGridCell> possibleCells = switch (type) {
            case COMBAT -> getPossibleCombatCells();
            case REWARD -> getPossibleBonusCells();
            default -> null;
        };
        if (possibleCells == null || possibleCells.isEmpty()) return;
        int min = (type == RoomType.COMBAT) ? MIN_COMBAT_ROOM_COUNT : MIN_BONUS_ROOM_COUNT;
        int max = (type == RoomType.COMBAT) ? MAX_COMBAT_ROOM_COUNT : MAX_BONUS_ROOM_COUNT;
        Collections.shuffle(possibleCells);
        int roomCount = getRoomCount(possibleCells.size(), min, max);
        for (int i = 0; i < roomCount; i++) {
            possibleCells.get(i).setRoomType(type);
        }
        if (type == RoomType.COMBAT) {
            combatRoomCount += roomCount;
        } else {
            bonusRoomCount += roomCount;
        }
    }

    /**
     * Places one new cell for the current branch from the previous position.
     *
     * @param previousCoordinates starting coordinates for this step
     * @param possibleDirections  valid movement directions from the start
     * @param currentBranch       branch being expanded
     * @param branchIndex         index of the branch
     * @param roomIndex           position of the room within the branch
     */
    private void setCell(Coordinates previousCoordinates, ArrayList<Coordinates> possibleDirections, FloorGridBranch currentBranch, int branchIndex, int roomIndex) {
        Coordinates nextCoordinates = previousCoordinates.add(getRandomDirectionAmongPossible(possibleDirections));
        FloorGridCell currentCell = getCell(nextCoordinates);
        currentCell.setBranchNumber(branchIndex);
        currentCell.setBranchPosition(roomIndex);
        currentCell.setCoordinates(nextCoordinates);
        currentBranch.addCell(currentCell);
    }

    /**
     * Returns the coordinates used as expansion origin for a branch step.
     *
     * @param previousCoordinates default origin coordinates
     * @param roomIndex           current room index in generation loop
     * @param currentBranch       branch being processed
     * @return coordinates to use for the next placement
     */
    private Coordinates getPreviousCoordinates(Coordinates previousCoordinates, int roomIndex, FloorGridBranch currentBranch) {
        if (roomIndex > 0) {
            return currentBranch.getLastCellCoordinates();
        } else {
            return previousCoordinates;
        }
    }

    /**
     * Generates all branches by extending each branch room by room.
     * Branches that cannot continue are shortened to the rooms already placed.
     */
    private void generateBranches() {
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

    /**
     * Resets generation state before attempting a new floor.
     */
    private void reset() {
        grid = new ArrayList<>();
        branches = new ArrayList<>();
        combatRoomCount = 0;
        bonusRoomCount = 0;
        initGrid();
    }
}
