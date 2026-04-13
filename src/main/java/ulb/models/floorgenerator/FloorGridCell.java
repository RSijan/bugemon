package ulb.models.floorgenerator;

import ulb.models.tower.RoomType;
import ulb.utils.Coordinates;

/**
 * Represents one cell in the generated floor grid.
 * <p>
 * A cell stores its room type, branch metadata, and grid coordinates.
 * </p>
 */
public class FloorGridCell {

    private RoomType roomType;
    private int branchNumber;
    private int branchPosition;
    private Coordinates coordinates;

    /**
     * Creates a cell with explicit room and branch values.
     *
     * @param roomType       room type assigned to this cell
     * @param branchNumber   branch identifier owning the cell
     * @param branchPosition position index of the cell inside its branch
     */
    public FloorGridCell(final RoomType roomType, final int branchNumber, final int branchPosition) {
        this.roomType = roomType;
        this.branchNumber = branchNumber;
        this.branchPosition = branchPosition;
    }

    /**
     * Creates an empty, unassigned cell.
     */
    public FloorGridCell() {
        this(RoomType.EMPTY, 0, 0);
    }

    /**
     * Returns the branch position index of this cell.
     *
     * @return branch position in traversal order
     */
    public int getBranchPosition() {
        return branchPosition;
    }

    /**
     * Updates the branch position index.
     *
     * @param branchPosition new branch position
     */
    public void setBranchPosition(final int branchPosition) {
        this.branchPosition = branchPosition;
    }

    /**
     * Returns the branch number associated with this cell.
     *
     * @return branch identifier
     */
    public int getBranchNumber() {
        return branchNumber;
    }

    /**
     * Updates the branch number.
     *
     * @param branchNumber new branch identifier
     */
    public void setBranchNumber(final int branchNumber) {
        this.branchNumber = branchNumber;
    }

    /**
     * Returns the room type assigned to this cell.
     *
     * @return room type
     */
    public RoomType getRoomType() {
        return roomType;
    }

    /**
     * Updates the room type.
     *
     * @param roomType new room type
     */
    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    /**
     * Returns this cell's coordinates in the grid.
     *
     * @return cell coordinates
     */
    public Coordinates getCoordinates() {
        return coordinates;
    }

    /**
     * Updates the coordinates of this cell in the grid.
     *
     * @param coordinates new coordinates
     */
    public void setCoordinates(Coordinates coordinates) {
        this.coordinates = coordinates;
    }

    /**
     * Indicates whether this cell can be used during branch generation.
     *
     * @return true when the cell is not yet assigned to a non-root branch and is not the start room
     */
    public boolean isAvailable() {
        return (this.branchNumber == 0 && roomType != RoomType.START);
    }
}
