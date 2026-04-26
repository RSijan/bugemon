package ulb.services.tower;

import com.google.inject.Singleton;
import ulb.models.floorgenerator.FloorGrid;
import ulb.models.floorgenerator.FloorGridCell;
import ulb.models.tower.Floor;
import ulb.models.tower.RoomType;
import ulb.utils.Coordinates;

import java.util.ArrayList;
import java.util.List;

@Singleton
public class TowerMovementService {

    /**
     * A cell counts as generated (and therefore visible) when it is either the
     * START room or if it belongs to one of the generated branches (branchNumber > 0).
     * Plain EMPTY cells that were never assigned to a branch are hidden.
     */
    public boolean isCellGenerated(Coordinates coords, Floor floor) {
        FloorGridCell cell = floor.getCell(coords);
        return cell.getRoomType() == RoomType.START || cell.getBranchNumber() > 0;
    }

    /**
     * Checks if the given coordinates are within the bounds of the floor grid.
     *
     * @param coords the coordinates to check
     * @return true if the coordinates are within bounds, false otherwise
     */
    public boolean isInBounds(Coordinates coords) {
        return coords.getX() >= 0 && coords.getX() < FloorGrid.WIDTH
                && coords.getY() >= 0 && coords.getY() < FloorGrid.HEIGHT;
    }

    /**
     * Returns all cells that the player can move to from their current position.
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
     * @param from The starting room.
     * @param to   The destination room.
     * @return True if the move is allowed, false otherwise.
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
     * @return true if the cell is accessible, false otherwise
     */
    public boolean isCellAccessibleFromPlayer(Coordinates coords, Floor floor, Coordinates playerPos) {
        return getAccessibleCells(floor, playerPos).contains(coords);
    }

    /**
     * Marks any non-start room reached by the player as visited.
     */
    public void markVisitedOnArrival(Coordinates target, Floor floor) {
        FloorGridCell cell = floor.getCell(target);
        if (cell.getRoomType() != RoomType.START) {
            cell.setRoomType(RoomType.VISITED);
        }
    }

}