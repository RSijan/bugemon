package ulb.controllers.tower;

import com.google.inject.Inject;
import org.checkerframework.checker.nullness.qual.NonNull;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.models.floorgenerator.Coordinates;
import ulb.models.floorgenerator.FloorGrid;
import ulb.models.tower.Floor;
import ulb.views.tower.TowerFloorView;

public class TowerFloorController extends Controller<TowerFloorView> {
    private final PlayerState playerState;

    @NonNull Floor floor;
    int floorNumber = 2;

    @Inject
    public TowerFloorController(IMetaController metaController, TowerFloorView view, PlayerState playerState) {
        super(metaController, view);
        floor = new Floor(floorNumber);
        this.playerState = playerState;
        updateGrid();
    }

    public void nextFloor() {
        floorNumber++;
        floor = new Floor(floorNumber);
        playerState.resetPosition();
        updateGrid();
    }

    private void updateGrid() {
        view.resetGrid(FloorGrid.WIDTH, FloorGrid.HEIGHT, this::buttonClicked);
        updateCellTypes();
        updateCellAccessibility();
        updateBranches();
    }

    private void updateCellTypes() {
        for (int x = 0; x < FloorGrid.WIDTH; x++) {
            for (int y = 0; y < FloorGrid.HEIGHT; y++) {
                if (playerState.getX() == x && playerState.getY() == y) {
                    view.setCellLabel(x, y, "Joueur");
                    view.setCellStyleClass(x, y, "room-player");
                } else {
                    switch (floor.getRoom(new Coordinates(x, y)).getRoomType()) {
                        case EMPTY, START -> {
                            view.setCellLabel(x, y, "");
                            view.setCellStyleClass(x, y, "room-empty");
                        }
                        case REWARD -> {
                            view.setCellLabel(x, y, "Bonus");
                            view.setCellStyleClass(x, y, "room-reward");
                        }
                        case COMBAT -> {
                            view.setCellLabel(x, y, "Combat");
                            view.setCellStyleClass(x, y, "room-combat");
                        }
                        case BOSS -> {
                            view.setCellLabel(x, y, "BOSS");
                            view.setCellStyleClass(x, y, "room-boss");
                        }
                    }
                }
            }
        }
    }

    private void updateCellAccessibility() {
        for (int x = 0; x < FloorGrid.WIDTH; x++) {
            for (int y = 0; y < FloorGrid.HEIGHT; y++) {
                System.out.println("Tile at " + x + ", " + y + ": " + playerCanReach(new Coordinates(x, y)));
                view.setCellAccessibility(x, y, playerCanReach(new Coordinates(x, y)));
            }
        }
    }

    private void updateBranches() {
        for (var branch : floor.getBranches()) {
            Coordinates previousCell = new Coordinates(FloorGrid.START_ROOM_X, FloorGrid.START_ROOM_Y);
            for (int i = 0; i < branch.getBranchLength(); i++) {
                var currentCell = branch.getCellCoordinates(i);
                view.addLine(previousCell, currentCell);
                previousCell = currentCell;
            }
        }
    }

    private boolean playerCanReach(Coordinates cell) {
        // This depends on the specific way that branches are generated, where
        // a player is either in the starting square (and therefore at the start of every branch),
        // or on a specific branch (and therefore can only move further along or back on that branch).
        // We deem the current tile "accessible", the player can just not move.
        if (playerState.getPosition().equals(cell)) {
            return true;
        }

        if (playerState.getX() == FloorGrid.START_ROOM_X && playerState.getY() == FloorGrid.START_ROOM_Y) {
            // Is the target cell the first cell of any branch?
            return floor.getBranches().stream().anyMatch(x -> x.getCellCoordinates(0) != null && x.getCellCoordinates(0).equals(cell));
        } else {
            // Find which branch the player is on and where they are along that branch
            // Inspection disabled because we expect explicitly filter for branches where the player is and
            // know that are accessible tiles are on a branch.

            //noinspection OptionalGetWithoutIsPresent
            var branch = floor.getBranches().stream().filter(x -> x.includes(playerState.getPosition())).findAny().get();
            //noinspection OptionalGetWithoutIsPresent
            int branchIndex = branch.getIndexOfCellAt(playerState.getPosition()).get();

            // If the player is at the start of the branch, they can move either to the start cell or on the next
            // cell of the branch.
            if (branchIndex == 0) {
                return (cell.x == FloorGrid.START_ROOM_X && cell.y == FloorGrid.START_ROOM_Y) || (branch.getCellCoordinates(branchIndex + 1).equals(cell));
            } else if (branchIndex == (branch.getBranchLength() - 1)) {
                // If they're at the end of the branch, they can only move back
                return branch.getCellCoordinates(branchIndex - 1).equals(cell);
            } else {
                // Otherwise, they can go forward or backward
                return branch.getCellCoordinates(branchIndex - 1).equals(cell) || branch.getCellCoordinates(branchIndex + 1).equals(cell);
            }
        }
    }

    private void buttonClicked(int x, int y) {
        System.out.println("Clicked button at " + x + ", "+ y + ".");
    }

    @Override
    public void afterShow() {
        updateBranches();
    }
}
