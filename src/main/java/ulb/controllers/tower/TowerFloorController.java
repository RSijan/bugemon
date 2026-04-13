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
import ulb.models.floorgenerator.FloorGrid;
import ulb.models.floorgenerator.FloorGridCell;
import ulb.models.tower.*;
import ulb.utils.Coordinates;
import ulb.views.tower.TowerFloorView;
import ulb.services.BugedexService;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller responsible for managing player navigation and interaction within a tower floor.
 * <p>
 * This class coordinates the exploration of the procedural dungeon grid. It handles
 * movement logic based on branch accessibility, manages the "Fog of War" by toggling
 * cell visibility, and triggers room-specific events such as combat encounters or
 * reward distributions. It also maintains the visual state of the grid, including
 * drawing connection lines between rooms and animating the player's progression.
 * </p>
 */
public class TowerFloorController extends Controller<TowerFloorView> {
    private final PlayerState playerState;
    private final FloorRewardScreenController floorRewardScreenController;
    private final BugedexService bugedexService;

    @Nullable
    Coordinates cursorPosition;
    private boolean isMoving = false;
    private @NonNull Floor floor;

    /**
     * Constructs a tower floor controller by injecting the necessary dependencies.
     * Initializes the floor, player state, and view for managing tower floor interactions.
     *
     * @param metaController the meta controller for managing scene transitions and game flow
     * @param view the tower floor view for displaying the grid and player
     * @param playerState the player's state, including position and team
     * @param floorRewardScreenController the controller for handling floor reward screens
     */
    @Inject
    public TowerFloorController(IMetaController metaController, TowerFloorView view, PlayerState playerState, FloorRewardScreenController floorRewardScreenController, BugedexService bugedexService) {
        super(metaController, view);
        floor = new Floor();
        this.playerState = playerState;
        cursorPosition = null;
        this.floorRewardScreenController = floorRewardScreenController;
        this.bugedexService = bugedexService;
        this.view.setOnExitToTitle(this.metaController::playerLostGame);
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
        this.playerState.resetStartingInventory();
        floor = new Floor();
        updateGrid();
        this.metaController.returnTitleScreen();
    }

    /**
     * Advances to the next floor in the tower.
     * Increments the floor number, resets the player's position, and updates the grid.
     */
    public void nextFloor() {
        int newFloorNumber = floor.getFloorNumber() + 1;
        floor = new Floor(newFloorNumber);
        playerState.resetPosition();
        updateGrid();
    }

    /**
     * Updates the grid display, including resetting the grid, setting the floor name,
     * updating cell types, and positioning the player icon.
     */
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
                } else {
                    view.setCellVisible(x, y, true);
                    renderCell(x, y, coords, playerPos, accessibleCells);
                }
            }
        }
    }

    private void renderCell(int x, int y, Coordinates coords, Coordinates playerPos, List<Coordinates> accessibleCells) {
        if (renderPlayerCellIfNeeded(x, y, coords, playerPos)) {
            return;
        }
        if (renderCursorCellIfNeeded(x, y, coords)) {
            return;
        }
        renderDefaultCell(x, y, coords, accessibleCells);
    }

    private boolean renderPlayerCellIfNeeded(int x, int y, Coordinates coords, Coordinates playerPos) {
        if (!playerPos.equals(coords)) {
            return false;
        }
        view.setCellLabel(x, y, "Joueur");
        view.setCellStyleClass(x, y, "room-player");
        return true;
    }

    private boolean renderCursorCellIfNeeded(int x, int y, Coordinates coords) {
        if (cursorPosition == null || !cursorPosition.equals(coords)) {
            return false;
        }
        setCellTypeLabel(x, y, floor.getRoomType(coords));
        view.setCellStyleClass(x, y, "room-selected");
        return true;
    }

    private void renderDefaultCell(int x, int y, Coordinates coords, List<Coordinates> accessibleCells) {
        RoomType type = floor.getRoomType(coords);
        setCellTypeLabel(x, y, type);

        boolean accessible = accessibleCells.contains(coords);
        view.setCellStyleClass(x, y, accessible ? getAccessibleStyleClass(type) : getDefaultStyleClass(type));
    }

    /**
     * Updates the visual representation of branches on the grid by drawing lines
     * connecting the cells in each branch.
     */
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

    /**
     * Checks if the given coordinates are within the bounds of the floor grid.
     *
     * @param coords the coordinates to check
     * @return true if the coordinates are within bounds, false otherwise
     */
    private boolean isInBounds(Coordinates coords) {
        return coords.getX() >= 0 && coords.getX() < FloorGrid.WIDTH
                && coords.getY() >= 0 && coords.getY() < FloorGrid.HEIGHT;
    }

    /**
     * x
     * Returns all cells that the player can move to from their current position.
     */
    private List<Coordinates> getAccessibleCells() {
        Coordinates playerPos = new Coordinates(playerState.getX(), playerState.getY());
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

    /**
     * Initiates the movement of the player to the specified target coordinates.
     * Starts the animation and prevents further movements until completed.
     *
     * @param target the target coordinates to move to
     */
    private void startMoveTo(Coordinates target) {
        Coordinates from = new Coordinates(playerState.getX(), playerState.getY());
        if (from.equals(target))
            return;

        isMoving = true;
        view.animatePlayerMove(from, target, () -> finishMove(target));
    }

    /**
     * Completes the movement to the target coordinates.
     * Updates the room type, moves the player state, refreshes the view, and handles room activities.
     *
     * @param target the coordinates where the player has moved
     */
    private void finishMove(Coordinates target) {
            FloorGridCell cell = floor.getCell(target);

        if (cell.getRoomType() != RoomType.START) {
            cell.setRoomType(RoomType.VISITED);
        }

        playerState.move(
                target.getX() - playerState.getX(),
                target.getY() - playerState.getY());

        cursorPosition = null;
        updateCellTypes();
        handleRoomAfterArrival(target);
        isMoving = false;
    }


    /**
     * Handles the activities that occur after arriving at a room, such as starting combat or displaying rewards.
     *
     * @param target the coordinates of the arrived room
     */
    private void handleRoomAfterArrival(Coordinates target) {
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

    /**
     * Handles keyboard input for navigating the cursor and activating selections.
     *
     * @param event the key event to process
     */
    private void handleKeyPress(KeyEvent event) {
        switch (event.getCode()) {
            case UP -> moveCursor(0, -1);
            case DOWN -> moveCursor(0, 1);
            case LEFT -> moveCursor(-1, 0);
            case RIGHT -> moveCursor(1, 0);
            case ENTER -> activateCursor();
            default -> { /* ignore */ }
        }
    }

    /**
     * Attempts to move the cursor to the cell in the given direction relative to
     * the player's current position.  The cursor can only land on accessible cells.
     */
    private void moveCursor(int dx, int dy) {
        Coordinates playerPos = new Coordinates(playerState.getX(), playerState.getY());
        Coordinates target = new Coordinates(playerPos.getX() + dx, playerPos.getY() + dy);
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

    /**
     * Sets the label for a cell based on its room type.
     *
     * @param x the x-coordinate of the cell
     * @param y the y-coordinate of the cell
     * @param type the room type of the cell
     */
    private void setCellTypeLabel(int x, int y, RoomType type) {
        switch (type) {
            case START -> view.setCellLabel(x, y, "Start");
            case EMPTY -> view.setCellLabel(x, y, "");
            case REWARD -> view.setCellLabel(x, y, "Bonus");
            case COMBAT -> view.setCellLabel(x, y, "Combat");
            case BOSS -> view.setCellLabel(x, y, "BOSS");
            case VISITED -> view.setCellLabel(x, y, "Cleared");
        }
    }

    /**
     * CSS class for a cell that is NOT currently reachable from the player.
     */
    private String getDefaultStyleClass(RoomType type) {
        return switch (type) {
            case START -> "room-start";
            case EMPTY -> "room-empty";
            case REWARD -> "room-reward";
            case COMBAT -> "room-combat";
            case BOSS -> "room-boss";
            case VISITED -> "room-visited";
        };
    }

    /**
     * CSS class for a cell that IS reachable from the player (hover highlight).
     */
    private String getAccessibleStyleClass(RoomType type) {
        return switch (type) {
            case START -> "room-start-accessible";
            case EMPTY -> "room-empty-accessible";
            case REWARD -> "room-reward-accessible";
            case COMBAT -> "room-combat-accessible";
            case BOSS -> "room-boss-accessible";
            case VISITED -> "room-visited-accessible";
        };
    }


    /**
     * Handles the end of a combat.
     *
     * <p>If the player lost, the floor is reset.
     * Otherwise, continues to the next room.
     */
    public void onCombatFinished(boolean playerWon) {
        metaController.resetCombatEngine();
        if (!playerWon) {
            resetFloor();
            return;
        }

        Room currentRoom = getRoom();
        if (currentRoom != null) {
            bugedexService.unlockFromEnemyTeam(currentRoom.getEnemyTeam());
        }

        if (isBossRoom()) {
            playerState.earnSKillPoint();
            floor.completeFloor();
            if (floor.isTowerCompleted()) {
                resetFloor();
                return;
            }
            this.nextFloor();
        }
        metaController.nextStep();
    }

    /**
     * Marks the current room as completed.
     */
    public void roomCompleted() {
        Coordinates coor = playerState.getPosition();
        Room room = floor.getRoom(coor);
        room.setIsCompleted();
    }

    /**
     * Checks if the current room is a boss room.
     *
     * @return true if the current room is a boss room, false otherwise
     */
    private boolean isBossRoom() {
        Coordinates coor = playerState.getPosition();
        Room room = floor.getRoom(coor);
        return room instanceof BossRoom;
    }

    /**
     * Retrieves the current floor number.
     *
     * @return the floor number
     */
    public int getFloorNumber() {
        return floor.getFloorNumber();
    }

    /**
     * Retrieves the room at the player's current position.
     *
     * @return the room at the player's position
     */
    public Room getRoom() {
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

