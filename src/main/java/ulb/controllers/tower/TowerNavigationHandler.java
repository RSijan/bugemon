package ulb.controllers.tower;

import org.checkerframework.checker.nullness.qual.Nullable;
import ulb.PlayerState;
import ulb.models.tower.Floor;
import ulb.services.tower.TowerMovementService;
import ulb.utils.Coordinates;

import java.util.function.Consumer;

/**
 * Component responsible for managing player inputs and cursor navigation logic
 * within the tower floor grid.
 * <p>
 * This class translates abstract player actions into cursor movements, ensuring
 * that the cursor stays within bounds and only selects accessible cells.
 * </p>
 */
public class TowerNavigationHandler {

    private final TowerMovementService towerMovementService;
    private final Runnable onCursorMoved;
    private final Consumer<Coordinates> onCursorActivated;

    @Nullable
    private Coordinates cursorPosition;

    /**
     * Constructs a TowerNavigationHandler.
     *
     * @param towerMovementService the service handling movement rules
     * @param onCursorMoved callback triggered when the cursor position changes
     * @param onCursorActivated callback triggered when the player confirms a move to the cursor position
     */
    public TowerNavigationHandler(TowerMovementService towerMovementService, Runnable onCursorMoved, Consumer<Coordinates> onCursorActivated) {
        this.towerMovementService = towerMovementService;
        this.onCursorMoved = onCursorMoved;
        this.onCursorActivated = onCursorActivated;
        this.cursorPosition = null;
    }

    /**
     * Handles abstract player actions for navigating the cursor and activating selections.
     *
     * @param action the player action to process
     * @param floor the current floor
     * @param playerState the current player state
     * @param isMoving whether the player is currently animating a move
     */
    public void handleAction(PlayerAction action, Floor floor, PlayerState playerState, boolean isMoving) {
        switch (action) {
            case UP -> moveCursor(0, -1, floor, playerState);
            case DOWN -> moveCursor(0, 1, floor, playerState);
            case LEFT -> moveCursor(-1, 0, floor, playerState);
            case RIGHT -> moveCursor(1, 0, floor, playerState);
            case CONFIRM -> activateCursor(isMoving);
            case UNKNOWN -> { /* ignore */ }
        }
    }

    /**
     * Attempts to move the cursor to the cell in the given direction relative to
     * the player's current position. The cursor can only land on accessible cells.
     * * @param dx the delta on the x-axis
     * @param dy the delta on the y-axis
     * @param floor the current floor
     * @param playerState the current player state
     */
    private void moveCursor(int dx, int dy, Floor floor, PlayerState playerState) {
        Coordinates playerPos = playerState.getPosition();
        Coordinates target = new Coordinates(playerPos.getX() + dx, playerPos.getY() + dy);

        if (towerMovementService.isInBounds(target) && towerMovementService.isCellAccessibleFromPlayer(target, floor, playerPos)) {
            cursorPosition = target;
            onCursorMoved.run();
        }
    }

    /**
     * Confirms the cursor selection and triggers the move action.
     * * @param isMoving true if the player is currently in a movement animation
     */
    private void activateCursor(boolean isMoving) {
        if (cursorPosition == null || isMoving) {
            return;
        }

        onCursorActivated.accept(cursorPosition);
    }


    @Nullable
    public Coordinates getCursorPosition() { return cursorPosition; }
    public void clearCursor()              { this.cursorPosition = null; }

    public void setCursorPosition(@Nullable Coordinates cursorPosition) {
        this.cursorPosition = cursorPosition;
        onCursorMoved.run();
    }

}