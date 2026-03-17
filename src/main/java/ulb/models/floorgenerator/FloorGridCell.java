package ulb.models.floorgenerator;

import ulb.models.tower.Room;
import ulb.models.tower.RoomType;

public class FloorGridCell {
    private RoomType roomType;
    private int branchNumber;
    private int branchPosition;


    public FloorGridCell(RoomType roomType, int branchNumber, int branchPosition) {
        this.roomType = roomType;
        this.branchNumber = branchNumber;
        this.branchPosition = branchPosition;
    }

    public FloorGridCell(){
        new FloorGridCell(RoomType.EMPTY, 0, 0);
    }



}
