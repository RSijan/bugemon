package ulb.models.floorgenerator;

import ulb.models.tower.Room;

public class FloorGridCell {
    Room room;
    Boolean isInBranch = false;
    int BranchNumber = 0;




    public FloorGridCell() {
        this.room = null;
    }

    public FloorGridCell(Room room) {
        this.room = room;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public Boolean isInBranch() {
        return isInBranch;
    }

    public void putInBranch() {
        isInBranch = true;
    }



}
