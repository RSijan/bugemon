package ulb.controllers.tower;

import com.google.inject.Inject;
import org.checkerframework.checker.nullness.qual.NonNull;
import ulb.PlayerState;
import ulb.controllers.Controller;
import ulb.controllers.IMetaController;
import ulb.controllers.Scenes;
import ulb.controllers.reward.FloorRewardScreenController;
import ulb.models.tower.*;
import ulb.utils.Coordinates;
import ulb.views.tower.TowerFloorView;
import ulb.services.bugedex.BugedexService;
import ulb.services.tower.TowerFloorProgressionService;
import ulb.services.tower.TowerMovementService;
import ulb.services.tower.TowerRoomService;
import ulb.services.tower.TowerRoomResult;

/**
 * Controller responsible for orchestrating player progression within a tower floor.
 * <p>
 * This class coordinates the overarching flow of the floor: it manages the current
 * floor model state, handles arriving in rooms (combats, rewards), and connects
 * inputs from the navigation handler to the visual renderer.
 * </p>
 */
public class TowerFloorController extends Controller<TowerFloorView> {

    private final PlayerState playerState;
    private final FloorRewardScreenController floorRewardScreenController;
    private final BugedexService bugedexService;
    private final TowerMovementService towerMovementService;
    private final TowerFloorProgressionService towerFloorProgressionService;
    private final TowerRoomService towerRoomService;

    private final TowerFloorRenderer renderer;
    private final TowerNavigationHandler navigationHandler;

    private boolean isMoving = false;
    private @NonNull Floor floor;

    /**
     * Constructs a tower floor controller by injecting the necessary dependencies.
     * Initializes the floor, player state, renderer, and navigation handlers.
     *
     * @param metaController the meta controller for managing scene transitions
     * @param view the view associated with this controller
     * @param playerState the player's overarching state
     * @param floorRewardScreenController controller for handling floor rewards
     * @param bugedexService service for unlocking bugedex entries
     * @param towerMovementService service handling grid navigation rules
     * @param towerFloorProgressionService service handling floor creation and progression
     * @param towerRoomService service handling room-specific events upon arrival
     */
    @SuppressWarnings("java:S107") // this warning does not support @com.google.inject.Inject, which should be exempted
    @Inject
    public TowerFloorController(IMetaController metaController, TowerFloorView view, PlayerState playerState,
                                FloorRewardScreenController floorRewardScreenController, BugedexService bugedexService,
                                TowerMovementService towerMovementService, TowerFloorProgressionService towerFloorProgressionService,
                                TowerRoomService towerRoomService) {
        super(metaController, view);
        this.playerState = playerState;
        this.floorRewardScreenController = floorRewardScreenController;
        this.bugedexService = bugedexService;
        this.towerMovementService = towerMovementService;
        this.towerFloorProgressionService = towerFloorProgressionService;
        this.towerRoomService = towerRoomService;

        // Initialize decoupled rendering and input handlers
        this.renderer = new TowerFloorRenderer(view, towerMovementService);
        this.navigationHandler = new TowerNavigationHandler(
                towerMovementService,
                this::refreshCellTypes,
                this::startMoveTo
        );

        this.floor = towerFloorProgressionService.createInitialFloor();
        this.view.setOnExitToTitle(this.metaController::playerLostGame);

        updateGrid();
    }

    /**
     * Resets the current floor and returns the player to the title screen.
     * <p>This includes resetting player inventory, reinitializing the floor,
     * and updating the view.</p>
     */
    private void resetFloor() {
        this.playerState.resetPosition();
        this.playerState.resetStartingInventory();
        floor = towerFloorProgressionService.createInitialFloor();
        navigationHandler.clearCursor();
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
        navigationHandler.clearCursor();
        updateGrid();
    }

    /**
     * Triggers a full re-render of the grid logic via the renderer.
     */
    private void updateGrid() {
        renderer.updateGrid(floor, playerState, navigationHandler.getCursorPosition(), this::onCellClicked);
    }

    /**
     * Triggers a visual refresh of the cells (useful on cursor move).
     */
    private void refreshCellTypes() {
        renderer.updateCellTypes(floor, playerState, navigationHandler.getCursorPosition());
    }

    /**
     * Called when a grid button is clicked with the mouse.
     * * @param x the x-coordinate of the clicked cell
     * @param y the y-coordinate of the clicked cell
     */
    private void onCellClicked(int x, int y) {
        if (isMoving) return;
        Coordinates target = new Coordinates(x, y);
        if (!towerMovementService.isCellAccessibleFromPlayer(target, floor, playerState.getPosition())) return;

        navigationHandler.setCursorPosition(target);
        startMoveTo(target);
    }

    /**
     * Initiates the movement of the player to the specified target coordinates.
     * Starts the animation and prevents further movements until completed.
     *
     * @param target the target coordinates to move to
     */
    private void startMoveTo(Coordinates target) {
        Coordinates from = playerState.getPosition();
        if (from.equals(target)) return;

        isMoving = true;
        view.animatePlayerMove(from, target, () -> finishMove(target));
    }

    /**
     * Completes the movement to the target coordinates.
     * Updates the room state, moves the player state, refreshes the view, and handles room activities.
     *
     * @param target the coordinates where the player has moved
     */
    private void finishMove(Coordinates target) {
        towerMovementService.markVisitedOnArrival(target, floor);

        playerState.move(
                target.getX() - playerState.getX(),
                target.getY() - playerState.getY()
        );

        navigationHandler.clearCursor();
        refreshCellTypes();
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
     * Handles the end of a combat encounter.
     * <p>If the player lost, the floor is reset. Otherwise, continues to the next room.</p>
     * * @param playerWon true if the player was victorious, false otherwise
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
     * Marks the current room at the player's position as completed.
     */
    public void roomCompleted() {
        Coordinates coor = playerState.getPosition();
        Room room = floor.getRoom(coor);
        room.setIsCompleted();
    }

    public int getFloorNumber() { return floor.getFloorNumber(); }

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
        renderer.updateBranches(floor);
        view.setupKeyboard(action -> navigationHandler.handleAction(action, floor, playerState, isMoving));
        view.positionPlayerIcon(playerState.getPosition());
    }
}