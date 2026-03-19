package ulb.models.floorgenerator;

import java.util.ArrayList;

public class FloorGridBranch {
    private ArrayList<FloorGridCell> cells;
    private final int branchNumber;
    private final int branchLength;

    public FloorGridBranch(int branchNumber, int branchLength) {
        this.branchNumber = branchNumber;
        this.branchLength = branchLength;
        cells = new ArrayList<>();
    }

    public Coordinates getCellCoordinates(int index) {
        return cells.get(index).getCoordinates();
    }
    public int getBranchNumber() {
        return branchNumber;
    }

    public int getBranchLength() {
        return branchLength;
    }

    public void addCell(FloorGridCell cell) {
        cells.add(cell);
    }
}
