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

    private void buttonClicked(int x, int y) {
        System.out.println("Clicked button at " + x + ", "+ y + ".");
    }

    @Override
    public void afterShow() {
        updateBranches();
    }
}
