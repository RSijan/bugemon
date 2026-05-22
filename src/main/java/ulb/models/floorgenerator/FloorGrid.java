package ulb.models.floorgenerator;

import ulb.utils.Coordinates;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores a procedural floor as a fixed-size grid of cells containing rooms.
 * <p>
 * This class acts strictly as a data structure. It manages the layout, bounds validation,
 * and data retrieval for the floor cells and branches.
 * </p>
 */
public class FloorGrid {

    private final int width;
    private final int height;
    private final ArrayList<ArrayList<FloorGridCell>> grid;
    private final ArrayList<FloorGridBranch> branches;

    /**
     * Creates a new, empty floor grid with the specified dimensions.
     *
     * @param width  the width of the grid
     * @param height the height of the grid
     */
    public FloorGrid(int width, int height) {
        this.width = width;
        this.height = height;
        this.grid = new ArrayList<>();
        this.branches = new ArrayList<>();
        initGrid();
    }

    /**
     * Initializes the grid with empty cells.
     */
    private void initGrid() {
        for (int i = 0; i < height; i++) {
            grid.add(new ArrayList<>());
            for (int j = 0; j < width; j++) {
                grid.get(i).add(new FloorGridCell());
            }
        }
    }

    /**
     * Returns the underlying 2D grid of cells.
     *
     * @return an immutable copy of the floor grid as rows of {@link FloorGridCell}
     */
    public List<List<FloorGridCell>> getInternalGrid() {
        List<List<FloorGridCell>> copy = new ArrayList<>();
        for (List<FloorGridCell> row : grid) {
            copy.add(List.copyOf(row));
        }
        return List.copyOf(copy);
    }

    /**
     * Returns the cell at the given coordinates.
     *
     * @param coordinates target coordinates
     * @return matching cell from the grid
     */
    public FloorGridCell getCell(Coordinates coordinates) {
        return grid.get(coordinates.getY()).get(coordinates.getX());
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


    public void addBranch(FloorGridBranch branch) { this.branches.add(branch); }
    public List<FloorGridBranch> getBranches()    { return branches; }

    /**
     * Checks whether coordinates are inside bounds and point to an available cell.
     *
     * @param coordinates coordinates to validate
     * @return true if the cell can be used, false otherwise
     */
    public boolean isValidCell(Coordinates coordinates) {
        if (!(coordinates.getX() >= 0 && coordinates.getX() < width && coordinates.getY() >= 0 && coordinates.getY() < height)) {
            return false;
        }
        return (getCell(coordinates).isAvailable());
    }
}