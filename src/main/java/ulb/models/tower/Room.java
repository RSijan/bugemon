package ulb.models.tower;

import ulb.models.team.Team;

/**
 * Abstract representation of a room in the tower.
 *
 * <p>A room defines a step in the player's progression through a floor.
 * Each specific type of room (e.g., combat, reward, boss) implements
 * its own behavior through {@link #doRoomActivity()}.
 *
 * <p>This class provides a common interface for all room types, allowing
 * the controller to interact with rooms in a generic way.
 */
public abstract class Room {

    private Boolean isInBranch = false;
    private int branchNumber = 0;
    private boolean isCompleted = false;

    /**
     * Executes the main activity of the room.
     *
     * <p>This method defines the behavior of the room, such as:
     * <ul>
     *     <li>Generating enemies (combat rooms)</li>
     *     <li>Generating rewards (compensation rooms)</li>
     * </ul>
     *
     * @throws Exception if the room activity fails
     */
    public abstract void doRoomActivity() throws Exception;

    /**
     * Returns the enemy team associated with this room.
     *
     * <p>By default, rooms do not contain enemies and return null.
     * Combat-related rooms override this method to provide an enemy team.
     *
     * @return the enemy team, or null if not applicable
     */
    public Team getEnemyTeam() {
        return null;
    }

    /**
     * Sets the number of bugemons to be used in the room.
     *
     * <p>This method is mainly used by combat rooms to configure
     * the size of the enemy team. Other room types may ignore it.
     *
     * @param size number of bugemons
     */
    public void setBugemonNumber(int size) {
    }

    /**
     * Checks whether the item is currently associated with a branch.
     * @return {@code true} if in a branch, {@code false} otherwise.
     */
    public Boolean getInBranch() {
        return isInBranch;
    }

    /**
     * Sets the branch association status.
     * @param inBranch {@code true} to mark as in a branch, {@code false} otherwise.
     */
    public void setInBranch(Boolean inBranch) {
        isInBranch = inBranch;
    }

    /**
     * Gets the specific branch number.
     * @return the integer identifier of the branch.
     */
    public int getBranchNumber() {
        return branchNumber;
    }

    /**
     * Sets the specific branch number.
     * @param branchNumber the integer identifier to assign.
     */
    public void setBranchNumber(int branchNumber) {
        this.branchNumber = branchNumber;
    }

    /**
     * Indicates whether the process or task has been completed.
     * @return {@code true} if completed, {@code false} otherwise.
     */
    public boolean isCompleted() {
        return isCompleted;
    }

    /**
     * Marks the status as completed.
     */
    public void setIsCompleted() {
        this.isCompleted = true;
    }
}
