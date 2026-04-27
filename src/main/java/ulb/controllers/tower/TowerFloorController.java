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
import ulb.models.tower.*;
import ulb.utils.Coordinates;
import ulb.views.tower.TowerFloorView;
import ulb.services.BugedexService;
import ulb.services.tower.TowerFloorProgressionService;
import ulb.services.tower.TowerMovementService;
import ulb.services.tower.TowerRoomService;
import ulb.services.tower.TowerRoomResult;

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
    private final TowerMovementService towerMovementService;
    private final TowerFloorProgressionService towerFloorProgressionService;
    private final TowerRoomService towerRoomService;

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
     * @param bugedexService the service for managing bugedex data
     * @param towerMovementService the service for managing tower movement logic
     * @param towerFloorProgressionService the service for managing tower floor progression
     * @param towerRoomService the service for managing tower room interactions
     */
    @Inject
    public TowerFloorController(IMetaController metaController, TowerFloorView view, PlayerState playerState, FloorRewardScreenController floorRewardScreenController, BugedexService bugedexService, TowerMovementService towerMovementService, TowerFloorProgressionService towerFloorProgressionService, TowerRoomService towerRoomService) {
        super(metaController, view);
        floor = towerFloorProgressionService.createInitialFloor();
        this.playerState = playerState;
        cursorPosition = null;
        this.floorRewardScreenController = floorRewardScreenController;
        this.bugedexService = bugedexService;
        this.towerMovementService = towerMovementService;
        this.towerFloorProgressionService = towerFloorProgressionService;
        this.towerRoomService = towerRoomService;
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
        floor = towerFloorProgressionService.createInitialFloor();
        updateGrid();
        this.metaController.returnTitleScreen();
    }

    /**
     * Advances to the next floor in the tower.
     * Increments the floor number, resets the player's position, and updates the grid.
     */
    public void nextFloor() {
        floor = towerFloorProgressionService.createNextFloor(floor);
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
        List<Coordinates> accessibleCells = towerMovementService.getAccessibleCells(floor, playerPos);

        for (int x = 0; x < FloorGrid.WIDTH; x++) {
            for (int y = 0; y < FloorGrid.HEIGHT; y++) {
                Coordinates coords = new Coordinates(x, y);

                // Hide cells that are not part of any generated branch.
                if (!towerMovementService.isCellGenerated(coords, floor)) {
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
     * Called when a grid button is clicked with the mouse.
     * Clicking an accessible cell selects it (or deselects it if already selected).
     */
    private void onCellClicked(int x, int y) {
        if (isMoving) return;
        Coordinates target = new Coordinates(x, y);
        if (!towerMovementService.isCellAccessibleFromPlayer(target, floor, playerState.getPosition())) return;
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
        towerMovementService.markVisitedOnArrival(target, floor);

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
        TowerRoomResult result = towerRoomService.handleArrival(floor, target, playerState.getPlayerTeamSize());
        switch (result.action()) {
            case START_COMBAT -> {
                metaController.startCombat(playerState.getPlayerTeam(), result.room().getEnemyTeam());
                metaController.switchScene(Scenes.COMBAT_SCREEN);
            }
            case SHOW_REWARDS -> {
                floorRewardScreenController.setRewards(result.rewards());
                metaController.switchScene(Scenes.FLOOR_REWARD_SCREEN);
            }
            case NONE -> {
                // No room event to process.
            }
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
        if (towerMovementService.isInBounds(target) && towerMovementService.isCellAccessibleFromPlayer(target, floor, playerPos)) {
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

        if (towerFloorProgressionService.isBossRoom(floor, playerState.getPosition())) {
            playerState.earnSKillPoint();
            if (towerFloorProgressionService.completeBossRoom(floor)) {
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

