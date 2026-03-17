package ulb.models.tower;

public abstract class Room {
    private Boolean isInBranch = false;
    private int branchNumber = 0;

    public abstract void doRoomActivity() throws Exception;

    public Boolean getInBranch() {
        return isInBranch;
    }

    public void setInBranch(Boolean inBranch) {
        isInBranch = inBranch;
    }

    public int getBranchNumber() {
        return branchNumber;
    }

    public void setBranchNumber(int branchNumber) {
        this.branchNumber = branchNumber;
    }
}
