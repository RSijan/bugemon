package ulb.services.tower;

import com.google.inject.Singleton;
import ulb.models.floorgenerator.FloorGenerator;
import ulb.models.floorgenerator.FloorGridCell;
import ulb.models.tower.Floor;
import ulb.models.tower.RoomType;
import ulb.utils.Coordinates;

import java.util.ArrayList;
import java.util.List;

/**
 * Encapsulates movement rules on a tower floor grid.
 *
 * <p>This service validates coordinates, computes reachable neighboring cells,
 * and updates room state when the player enters a room.</p>
 */
@Singleton
public class TowerMovementService {

    /**
     * A cell counts as generated (and therefore visible) when it is either the
     * START room or if it belongs to one of the generated branches (branchNumber > 0).
     * Plain EMPTY cells that were never assigned to a branch are hidden.
     *
     * @param coords coordinates of the cell to inspect
     * @param floor floor containing the grid cell
     * @return {@code true} when the cell is part of the generated map, otherwise {@code false}
     */
    public boolean isCellGenerated(Coordinates coords, Floor floor) {
        FloorGridCell cell = floor.getCell(coords);
        return cell.getRoomType() == RoomType.START || cell.getBranchNumber() > 0;
    }

    /**
     * Checks if the given coordinates are within the bounds of the floor grid.
     *
     * @param coords the coordinates to check
     * @return {@code true} if the coordinates are within bounds, otherwise {@code false}
     */
    public boolean isInBounds(Coordinates coords) {
        return coords.getX() >= 0 && coords.getX() < FloorGenerator.WIDTH
                && coords.getY() >= 0 && coords.getY() < FloorGenerator.HEIGHT;
    }

    /**
     * Returns all cells that the player can move to from their current position.
     *
     * <p>Only orthogonal neighbors are considered, and each candidate must satisfy
     * {@link #isAccessibleFrom(FloorGridCell, FloorGridCell)}.</p>
     *
     * @param floor floor on which movement is evaluated
     * @param playerPos current player coordinates
     * @return list of reachable neighboring coordinates
     */
    public List<Coordinates> getAccessibleCells(Floor floor, Coordinates playerPos) {
        FloorGridCell currentCell = floor.getCell(playerPos);
        List<Coordinates> accessible = new ArrayList<>();

        int[][] deltas = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] d : deltas) {
            Coordinates neighbor = new Coordinates(playerPos.getX() + d[0], playerPos.getY() + d[1]);
            if (!isInBounds(neighbor)) continue;
            FloorGridCell neighborCell = floor.getCell(neighbor);
            if (isAccessibleFrom(currentCell, neighborCell)) {
                accessible.add(neighbor);
            }
        }
        return accessible;
    }

    /**
     * Determines if a movement between two rooms is valid based on the dungeon's
     * branching structure and the player's progression.
     *
     * @param from the source cell
     * @param to the destination cell
     * @return {@code true} if movement from {@code from} to {@code to} is allowed,
     *         otherwise {@code false}
     */
    private boolean isAccessibleFrom(FloorGridCell from, FloorGridCell to) {
        // Ignore ungenerated empty cells
        // (Cells that don't belong to a branch and aren't the START room)
        if (to.getBranchNumber() == 0 && to.getRoomType() != RoomType.START) {
            return false;
        }

        // State condition: Either the current or target room must be VISITED or START
        boolean isFromStartOrVisited = (from.getRoomType() == RoomType.START || from.getRoomType() == RoomType.VISITED);
        boolean isToStartOrVisited = (to.getRoomType() == RoomType.START || to.getRoomType() == RoomType.VISITED);

        if (!isFromStartOrVisited && !isToStartOrVisited) {
            return false;
        }

        // Structural and progression rules for branches
        if (from.getRoomType() == RoomType.START && to.getRoomType() != RoomType.START) {
            // From START, you can only move to the first room of a branch (index 0)
            return to.getBranchPosition() == 0;
        } else if (to.getRoomType() == RoomType.START && from.getRoomType() != RoomType.START) {
            // To return to START, you must be in the first room of a branch (index 0)
            return from.getBranchPosition() == 0;
        } else if (from.getRoomType() != RoomType.START && to.getRoomType() != RoomType.START) {
            // If neither room is START, they must belong to the same branch
            if (from.getBranchNumber() != to.getBranchNumber()) {
                return false;
            }

            // AND their positions within the branch must be strictly consecutive (no skipping)
            return Math.abs(from.getBranchPosition() - to.getBranchPosition()) == 1;
        }

        return true;
    }

    /**
     * Checks if a cell at the given coordinates is accessible from the player's current position.
     *
     * @param coords the coordinates of the cell to check
     * @param floor floor on which movement is evaluated
     * @param playerPos current player coordinates
     * @return {@code true} if the cell is reachable in one move, otherwise {@code false}
     */
    public boolean isCellAccessibleFromPlayer(Coordinates coords, Floor floor, Coordinates playerPos) {
        return getAccessibleCells(floor, playerPos).contains(coords);
    }

    /**
     * Marks any non-start room reached by the player as visited.
     *
     * <p>This method mutates the room type of the target cell when applicable.</p>
     *
     * @param target coordinates of the reached cell
     * @param floor floor containing the cell to update
     */
    public void markVisitedOnArrival(Coordinates target, Floor floor) {
        FloorGridCell cell = floor.getCell(target);
        if (cell.getRoomType() != RoomType.START) {
            cell.setRoomType(RoomType.VISITED);
        }
    }

}