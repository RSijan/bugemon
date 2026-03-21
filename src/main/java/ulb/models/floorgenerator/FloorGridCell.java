package ulb.models.floorgenerator;

import ulb.models.tower.RoomType;

public class FloorGridCell {
    private RoomType roomType;
    private int branchNumber;
    private int branchPosition;
    private Coordinates coordinates;

    public FloorGridCell(RoomType roomType, int branchNumber, int branchPosition) {
        this.roomType = roomType;
        this.branchNumber = branchNumber;
        this.branchPosition = branchPosition;
    }

    public FloorGridCell(){
        new FloorGridCell(RoomType.EMPTY, 0, 0);
    }

    public int getBranchPosition() {
        return branchPosition;
    }

    public void setBranchPosition(int branchPosition) {
        this.branchPosition = branchPosition;
    }

    public int getBranchNumber() {
        return branchNumber;
    }

    public boolean isAvailable(){
        return (this.branchNumber == 0 && roomType != RoomType.START);
    }

    public void setBranchNumber(int branchNumber) {
        this.branchNumber = branchNumber;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(Coordinates coordinates) {
        this.coordinates = coordinates;
    }


}
