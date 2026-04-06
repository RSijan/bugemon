package ulb.models.floorgenerator;

import ulb.models.tower.RoomType;

import java.util.ArrayList;
import java.util.Optional;

/**
 * Represents one generated branch in a floor grid.
 * <p>
 * A branch stores its ordered cells, a unique branch number, and a target/current
 * branch length used during generation.
 * </p>
 */
public class FloorGridBranch {
    private final ArrayList<FloorGridCell> cells;
    private final int branchNumber;
    private int branchLength;

    /**
     * Creates a branch with a given identifier and maximum length.
     *
     * @param branchNumber unique branch identifier
     * @param branchLength branch length target/current value
     */
    public FloorGridBranch(int branchNumber, int branchLength) {
        this.branchNumber = branchNumber;
        this.branchLength = branchLength;
        cells = new ArrayList<>();
    }

    /**
     * Returns coordinates of the cell at the given index in this branch.
     *
     * @param index position in the branch cell list
     * @return coordinates of the cell at the requested index
     */
    public Coordinates getCellCoordinates(int index) {
        return cells.get(index).getCoordinates();
    }

    /**
     * Returns this branch identifier.
     *
     * @return branch number
     */
    public int getBranchNumber() {
        return branchNumber;
    }

    /**
     * Returns the branch length value.
     *
     * @return branch length
     */
    public int getBranchLength() {
        return branchLength;
    }

    /**
     * Updates the branch length value.
     *
     * @param branchLength new branch length
     */
    public void setBranchLength(int branchLength) {
        this.branchLength = branchLength;
    }

    /**
     * Finds the first index containing a combat room in this branch.
     *
     * @return index of the earliest combat room, or -1 if none exists
     */
    public int getEarliestCombatIndex() {
        for (int i = 0; i < cells.size(); i++) {
            if (cells.get(i).getRoomType() == RoomType.COMBAT) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the last cell currently present in this branch.
     *
     * @return last cell of the branch
     */
    public FloorGridCell getLastCell() {
        return cells.getLast();
    }

    /**
     * Returns the coordinates of the last branch cell.
     *
     * @return coordinates of the last cell
     */
    public Coordinates getLastCellCoordinates() {
        return getLastCell().getCoordinates();
    }

    /**
     * Appends a cell to this branch in traversal order.
     *
     * @param cell cell to add
     */
    public void addCell(FloorGridCell cell) {
        cells.add(cell);
    }

    public boolean includes(Coordinates cell) {
        return cells.stream().anyMatch(x -> x.getCoordinates().equals(cell));
    }

    public Optional<Integer> getIndexOfCellAt(Coordinates cell) {
        for (int i = 0; i < getBranchLength(); i++) {
            if (getCellCoordinates(i) == cell) {
                return Optional.of(i);
            }
        }
        return Optional.empty();
    }
}
