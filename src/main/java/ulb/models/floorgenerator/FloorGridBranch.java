package ulb.models.floorgenerator;

import ulb.models.tower.RoomType;

import java.util.ArrayList;

public class FloorGridBranch {
    private ArrayList<FloorGridCell> cells;
    private final int branchNumber;
    private int branchLength;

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

    public void setBranchLength(int branchLength) {
        this.branchLength = branchLength;
    }

    public void addCell(FloorGridCell cell) {
        cells.add(cell);
    }

    public FloorGridCell getLastCell(){
        return cells.getLast();
    }

    public Coordinates getLastCellCoordinates(){
        return getLastCell().getCoordinates();
    }

    public int getEarliestCombatIndex(){
        for (int i = 0; i < cells.size(); i++) {
            if (cells.get(i).getRoomType() == RoomType.COMBAT){
                return i;
            }
        }
        return -1;
    }
}
