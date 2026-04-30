package ulb.controllers.tower;

/**
 * Represents the player's intentions within the tower navigation.
 * <p>
 * This enumeration decouples the logical actions from the underlying UI
 * framework (e.g., JavaFX KeyEvents), allowing the controllers to process
 * inputs purely based on game logic.
 * </p>
 */
public enum PlayerAction {
    UP,
    DOWN,
    LEFT,
    RIGHT,
    CONFIRM,
    UNKNOWN
}