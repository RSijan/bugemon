package ulb.controllers.tower;

import com.google.inject.Inject;
import javafx.scene.input.KeyEvent;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.controllers.Scenes;
import ulb.controllers.reward.FloorRewardScreenController;
import ulb.models.floorgenerator.Coordinates;
import ulb.models.floorgenerator.FloorGrid;
import ulb.models.floorgenerator.FloorGridCell;
import ulb.models.tower.Floor;
import ulb.models.tower.RoomType;
import ulb.models.tower.*;
import ulb.views.tower.TowerFloorView;

import java.util.ArrayList;
import java.util.List;

public class TowerFloorController extends Controller<TowerFloorView> {
    private final PlayerState playerState;
    private boolean isMoving = false;

    private @NonNull Floor floor;

    private final FloorRewardScreenController floorRewardScreenController;

    @Nullable
    Coordinates cursorPosition = null;

    @Inject
    public TowerFloorController(IMetaController metaController, TowerFloorView view, PlayerState playerState, FloorRewardScreenController floorRewardScreenController) {
        super(metaController, view);
        floor = new Floor();
        this.playerState = playerState;
        cursorPosition = null;
        this.floorRewardScreenController = floorRewardScreenController;

        updateGrid();
    }

    /**
     * Resets the current floor and returns the player to the title screen.
     *
     * <p>This includes:
     * <ul>
     *     <li>Resetting player inventory</li>
     *     <li>Reinitializing the floor</li>
     *     <li>Updating the view</li>
     * </ul>
     */
    private void resetFloor() {
        this.playerState.resetPosition();
        floor = new Floor();
        updateGrid();
        this.metaController.returnTitleScreen();
    }


    public void nextFloor() {
        int newFloorNumber = floor.getFloorNumber() + 1;
        floor = new Floor(newFloorNumber);
        playerState.resetPosition();
        updateGrid();
    }

    private void updateGrid() {
        view.resetGrid(FloorGrid.WIDTH, FloorGrid.HEIGHT, this::onCellClicked);
        view.setFloorName(floor.getFloorName());
        updateCellTypes();
        view.positionPlayerIcon(playerState.getPosition());
    }

    /**
     * Refreshes every cell's label, style and visibility according to the current
     * player position, cursor selection and accessibility rules.
     */
    private void updateCellTypes() {
        Coordinates playerPos = new Coordinates(playerState.getX(), playerState.getY());
        List<Coordinates> accessibleCells = getAccessibleCells();

        for (int x = 0; x < FloorGrid.WIDTH; x++) {
            for (int y = 0; y < FloorGrid.HEIGHT; y++) {
                Coordinates coords = new Coordinates(x, y);

                // Hide cells that are not part of any generated branch.
                if (!isCellGenerated(coords)) {
                    view.setCellVisible(x, y, false);
                    continue;
                }
                view.setCellVisible(x, y, true);

                if (playerPos.equals(coords)) {
                    // Player
                    view.setCellLabel(x, y, "Joueur");
                    view.setCellStyleClass(x, y, "room-player");

                } else if (cursorPosition != null && cursorPosition.equals(coords)) {
                    // Keyboard / mouse cursor
                    setCellTypeLabel(x, y, floor.getCell(coords).getRoomType());
                    view.setCellStyleClass(x, y, "room-selected");

                } else {
                    // Normal cell
                    RoomType type = floor.getCell(coords).getRoomType();
                    setCellTypeLabel(x, y, type);

                    boolean accessible = accessibleCells.contains(coords);
                    view.setCellStyleClass(x, y, accessible ? getAccessibleStyleClass(type) : getDefaultStyleClass(type));
                }
            }
        }
    }

    private void updateBranches() {
        view.clearLines();
        for (var branch : floor.getBranches()) {
            Coordinates previousCell = new Coordinates(FloorGrid.START_ROOM_X, FloorGrid.START_ROOM_Y);
            for (int i = 0; i < branch.getBranchLength(); i++) {
                var currentCell = branch.getCellCoordinates(i);
                view.addLine(previousCell, currentCell);
                previousCell = currentCell;
            }
        }
    }

    /**
     * A cell counts as generated (and therefore visible) when it is either the
     * START room or if it belongs to one of the generated branches (branchNumber > 0).
     * Plain EMPTY cells that were never assigned to a branch are hidden.
     */
    private boolean isCellGenerated(Coordinates coords) {
        FloorGridCell cell = floor.getCell(coords);
        return cell.getRoomType() == RoomType.START || cell.getBranchNumber() > 0;
    }

    private boolean isInBounds(Coordinates coords) {
        return coords.x >= 0 && coords.x < FloorGrid.WIDTH
                && coords.y >= 0 && coords.y < FloorGrid.HEIGHT;
    }

    /**x
     * Returns all cells that the player can move to from their current position.
     */
    private List<Coordinates> getAccessibleCells() {
        Coordinates playerPos = new Coordinates(playerState.getX(), playerState.getY());
        FloorGridCell currentCell = floor.getCell(playerPos);
        List<Coordinates> accessible = new ArrayList<>();

        int[][] deltas = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] d : deltas) {
            Coordinates neighbor = new Coordinates(playerPos.x + d[0], playerPos.y + d[1]);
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
        }
        else if (to.getRoomType() == RoomType.START && from.getRoomType() != RoomType.START) {
            // To return to START, you must be in the first room of a branch (index 0)
            return from.getBranchPosition() == 0;
        }
        else if (from.getRoomType() != RoomType.START && to.getRoomType() != RoomType.START) {
            // If neither room is START, they must belong to the same branch
            if (from.getBranchNumber() != to.getBranchNumber()) {
                return false;
            }

            // AND their positions within the branch must be strictly consecutive (no skipping)
            return Math.abs(from.getBranchPosition() - to.getBranchPosition()) == 1;
        }

        return true;
    }

    private boolean isCellAccessibleFromPlayer(Coordinates coords) {
        return getAccessibleCells().contains(coords);
    }

    /**
     * Called when a grid button is clicked with the mouse.
     * Clicking an accessible cell selects it (or deselects it if already selected).
     */
    private void onCellClicked(int x, int y) {
        if (isMoving) return;
        Coordinates target = new Coordinates(x, y);
        if (!isCellAccessibleFromPlayer(target)) return;
        cursorPosition = target;
        startMoveTo(target);
    }

    private void startMoveTo(Coordinates target) {
        Coordinates from = new Coordinates(playerState.getX(), playerState.getY());
        if (from.equals(target))
            return;

        isMoving = true;
        view.animatePlayerMove(from, target, () -> finishMove(target));
    }

    private void finishMove(Coordinates target) {
        try {
            FloorGridCell cell = floor.getCell(target);

            if (cell.getRoomType() != RoomType.START) {
                cell.setRoomType(RoomType.VISITED);
            }

            playerState.move(
                    target.x - playerState.getX(),
                    target.y - playerState.getY());

            cursorPosition = null;
            updateCellTypes();
            handleRoomAfterArrival(target);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            isMoving = false;
        }
    }

    private void handleRoomAfterArrival(Coordinates target) throws Exception {
        Room room = floor.getRoom(target);
        if (room == null || room.isCompleted())
            return;

        if (room instanceof CombatRoom) {
            room.setBugemonNumber(playerState.getPlayerTeamSize());
            room.doRoomActivity();
            metaController.startCombat(playerState.getPlayerTeam(), room.getEnemyTeam());
            metaController.switchScene(Scenes.COMBAT_SCREEN);
            return;
        }

        if (room instanceof CompensationRoom compensationRoom) {
            compensationRoom.doRoomActivity();
            floorRewardScreenController.setRewards(compensationRoom.getRewards());
            metaController.switchScene(Scenes.FLOOR_REWARD_SCREEN);
        }
    }

    private void handleKeyPress(KeyEvent event) {
        switch (event.getCode()) {
            case UP    -> moveCursor(0, -1);
            case DOWN  -> moveCursor(0,  1);
            case LEFT  -> moveCursor(-1, 0);
            case RIGHT -> moveCursor( 1, 0);
            case ENTER -> activateCursor();
            default    -> { /* ignore */ }
        }
    }

    /**
     * Attempts to move the cursor to the cell in the given direction relative to
     * the player's current position.  The cursor can only land on accessible cells.
     */
    private void moveCursor(int dx, int dy) {
        Coordinates playerPos = new Coordinates(playerState.getX(), playerState.getY());
        Coordinates target = new Coordinates(playerPos.x + dx, playerPos.y + dy);
        if (isInBounds(target) && isCellAccessibleFromPlayer(target)) {
            cursorPosition = target;
            updateCellTypes();
        }
    }

    /**
     * Confirms the cursor selection: prints room info, moves the player to the
     * selected cell and clears the cursor.
     */
    private void activateCursor() {
        if (cursorPosition == null || isMoving)
            return;
        startMoveTo(cursorPosition);
    }

    private void setCellTypeLabel(int x, int y, RoomType type) {
        switch (type) {
            case START        -> view.setCellLabel(x, y, "Start");
            case EMPTY        -> view.setCellLabel(x, y, "");
            case REWARD       -> view.setCellLabel(x, y, "Bonus");
            case COMBAT       -> view.setCellLabel(x, y, "Combat");
            case BOSS         -> view.setCellLabel(x, y, "BOSS");
            case VISITED      -> view.setCellLabel(x, y, "Cleared");
        }
    }

    /** CSS class for a cell that is NOT currently reachable from the player. */
    private String getDefaultStyleClass(RoomType type) {
        return switch (type) {
            case START        -> "room-start";
            case EMPTY        -> "room-empty";
            case REWARD       -> "room-reward";
            case COMBAT       -> "room-combat";
            case BOSS         -> "room-boss";
            case VISITED      -> "room-visited";
        };
    }

    /** CSS class for a cell that IS reachable from the player (hover highlight). */
    private String getAccessibleStyleClass(RoomType type) {
        return switch (type) {
            case START        -> "room-start-accessible";
            case EMPTY        -> "room-empty-accessible";
            case REWARD       -> "room-reward-accessible";
            case COMBAT       -> "room-combat-accessible";
            case BOSS         -> "room-boss-accessible";
            case VISITED      -> "room-visited-accessible";
        };
    }



    /**
     * Handles the end of a combat.
     *
     * <p>If the player lost, the floor is reset.
     * Otherwise, continues to the next room.
     *
     * @throws Exception if processing the next step fails
     */
    public void onCombatFinished(boolean playerWon) throws Exception {
        metaController.resetCombatEngine();
        if (!playerWon) {
            resetFloor();
            return;
        }
        if(isBossRoom()){
            floor.completeFloor();
            if(floor.isTowerCompleted()){
                resetFloor();
                return;
            }
            this.nextFloor();
        }
        metaController.nextStep();
    }

    public void roomCompleted(){
        Coordinates coor = playerState.getPosition();
        Room room = floor.getRoom(coor);
        room.setIsCompleted();
    }

    private boolean isBossRoom(){
        Coordinates coor = playerState.getPosition();
        Room room = floor.getRoom(coor);
        return room instanceof BossRoom;
    }

    public int getFloorNumber(){return floor.getFloorNumber();}
    public Room getRoom(){
        Coordinates coor = playerState.getPosition();
        return floor.getRoom(coor);
    }

    /**
     * Called after the view is added to the scene graph.
     * At this point button positions are finalised, so line drawing is correct.
     * The keyboard handler is also registered here once the scene is available.
     */
    @Override
    public void afterShow() {
        updateBranches();
        view.setupKeyboard(this::handleKeyPress);
        view.positionPlayerIcon(playerState.getPosition());
    }
}

