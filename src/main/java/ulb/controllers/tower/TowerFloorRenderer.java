package ulb.controllers.tower;

import org.checkerframework.checker.nullness.qual.Nullable;
import ulb.PlayerState;
import ulb.models.floorgenerator.FloorGenerator;
import ulb.models.tower.Floor;
import ulb.models.tower.RoomType;
import ulb.services.tower.TowerMovementService;
import ulb.utils.Coordinates;
import ulb.views.tower.TowerFloorView;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * Component responsible for managing the logical rendering of the tower floor.
 * This class calculates which cells should be visible, accessible, or highlighted
 * based on the current game state, and delegates the actual visual updates to the View.
 */
public class TowerFloorRenderer {

    private final TowerFloorView view;
    private final TowerMovementService towerMovementService;

    public TowerFloorRenderer(TowerFloorView view, TowerMovementService towerMovementService) {
        this.view = view;
        this.towerMovementService = towerMovementService;
    }

    /**
     * Updates the entire grid display, including resetting the grid, setting the floor name,
     * updating cell states, and positioning the player icon.
     *
     * @param floor the current floor model
     * @param playerState the player's current state
     * @param cursorPosition the current cursor position, if any
     * @param onCellClicked callback triggered when a cell is clicked
     */
    public void updateGrid(Floor floor, PlayerState playerState, @Nullable Coordinates cursorPosition, BiConsumer<Integer, Integer> onCellClicked) {
        view.resetGrid(FloorGenerator.WIDTH, FloorGenerator.HEIGHT, onCellClicked::accept);
        view.setFloorName(floor.getFloorName());
        updateCellTypes(floor, playerState, cursorPosition);
        view.positionPlayerIcon(playerState.getPosition());
    }

    /**
     * Refreshes every cell's state and visibility according to the current
     * player position, cursor selection, and accessibility rules.
     *
     * @param floor the current floor model
     * @param playerState the player's current state
     * @param cursorPosition the current cursor position, if any
     */
    public void updateCellTypes(Floor floor, PlayerState playerState, @Nullable Coordinates cursorPosition) {
        Coordinates playerPos = playerState.getPosition();
        List<Coordinates> accessibleCells = towerMovementService.getAccessibleCells(floor, playerPos);

        for (int x = 0; x < FloorGenerator.WIDTH; x++) {
            for (int y = 0; y < FloorGenerator.HEIGHT; y++) {
                Coordinates coords = new Coordinates(x, y);

                // Hide cells that are not part of any generated branch.
                if (!towerMovementService.isCellGenerated(coords, floor)) {
                    view.setCellVisible(x, y, false);
                } else {
                    view.setCellVisible(x, y, true);
                    renderCell(x, y, coords, playerPos, cursorPosition, accessibleCells, floor);
                }
            }
        }
    }

    /**
     * Determines the specific state of a cell and passes it to the view for visual update.
     */
    private void renderCell(int x, int y, Coordinates coords, Coordinates playerPos, @Nullable Coordinates cursorPosition, List<Coordinates> accessibleCells, Floor floor) {
        RoomType type = floor.getRoomType(coords);
        boolean isPlayer = playerPos.equals(coords);
        boolean isCursor = cursorPosition != null && cursorPosition.equals(coords);
        boolean isAccessible = accessibleCells.contains(coords);

        view.updateCellAppearance(x, y, type, isAccessible, isCursor, isPlayer);
    }

    /**
     * Updates the visual representation of branches on the grid by drawing lines
     * connecting the cells in each branch.
     *
     * @param floor the current floor model containing the branches
     */
    public void updateBranches(Floor floor) {
        view.clearLines();
        for (var branch : floor.getBranches()) {
            Coordinates previousCell = new Coordinates(FloorGenerator.START_ROOM_X, FloorGenerator.START_ROOM_Y);
            for (int i = 0; i < branch.getBranchLength(); i++) {
                var currentCell = branch.getCellCoordinates(i);
                view.addLine(previousCell, currentCell);
                previousCell = currentCell;
            }
        }
    }
}