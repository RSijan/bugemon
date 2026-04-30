package ulb.views.tower;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import ulb.config.Config;
import ulb.controllers.tower.PlayerAction;
import ulb.controllers.tower.TowerFloorController;
import ulb.models.tower.RoomType;
import ulb.utils.Coordinates;
import ulb.utils.Tuple;
import ulb.views.AbstractGridView;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * View responsible for the visual representation of a tower floor.
 * This class acts as a Passive View. It handles animations, UI positioning,
 * CSS styling, and translates raw JavaFX inputs into domain-specific actions.
 */
public class TowerFloorView extends AbstractGridView implements Initializable {

    @FXML
    Pane tokenContainer;

    @FXML
    Label floorName;

    private Circle playerIconCircle;
    private Timeline playerMoveTimeline;

    public TowerFloorView() throws IOException {
        super(Config.TOWER_FLOOR_FXML_PATH);
    }

    public void positionPlayerIcon(Coordinates coords) {
        ensurePlayerIcon();
        Tuple<Double, Double> pos = getButtonPos(coords, tokenContainer);
        playerIconCircle.setCenterX(pos.first());
        playerIconCircle.setCenterY(pos.second());
        playerIconCircle.toFront();
    }

    public void animatePlayerMove(final Coordinates from, final Coordinates to, Runnable onFinished) {
        ensurePlayerIcon();
        if (playerMoveTimeline != null) {
            playerMoveTimeline.stop();
        }
        Tuple<Double, Double> fromPos = getButtonPos(from, tokenContainer);
        Tuple<Double, Double> toPos = getButtonPos(to, tokenContainer);
        playerIconCircle.setCenterX(fromPos.first());
        playerIconCircle.setCenterY(fromPos.second());
        playerIconCircle.toFront();
        playerMoveTimeline = new Timeline(
                new KeyFrame(Duration.seconds(Config.PLAYER_MOVE_ANIMATION_DURATION_SECONDS),
                        new KeyValue(playerIconCircle.centerXProperty(), toPos.first(), Interpolator.LINEAR),
                        new KeyValue(playerIconCircle.centerYProperty(), toPos.second(), Interpolator.LINEAR))
        );
        playerMoveTimeline.setOnFinished(evt -> {
            if (onFinished != null)
                onFinished.run();
        });
        playerMoveTimeline.play();
    }

    public void resetGrid(int w, int h, BiConsumer<Integer, Integer> onButtonClick) {
        buildGrid(w, h, -1, 30.0, onButtonClick, null);
    }

    private void ensurePlayerIcon() {
        if (playerIconCircle != null)
            return;
        playerIconCircle = new Circle(10.0);
        playerIconCircle.getStyleClass().add("player-token");
        tokenContainer.getChildren().add(playerIconCircle);
        tokenContainer.setMouseTransparent(true);
        tokenContainer.toFront();
        playerIconCircle.toFront();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // No initialization needed: the view is fully configured after FXML loading.
    }

    @Override
    protected String getTitle() {
        return floorName.getText();
    }

    public void setFloorName(String name) {
        floorName.setText(name);
    }

    public void setCellVisible(int x, int y, boolean visible) {
        setGridCellVisible(x, y, visible);
    }

    /**
     * Updates the full visual appearance of a specific cell based on its state.
     * This method maps logical states to concrete CSS classes and text labels.
     *
     * @param x the x-coordinate of the cell
     * @param y the y-coordinate of the cell
     * @param type the logical room type
     * @param isAccessible whether the cell can be currently reached by the player
     * @param isCursor whether the cursor is currently hovering over this cell
     * @param isPlayer whether the player is currently located on this cell
     */
    public void updateCellAppearance(int x, int y, RoomType type, boolean isAccessible, boolean isCursor, boolean isPlayer) {
        if (isPlayer) {
            buttons.get(x).get(y).setText("Joueur");
            replaceCellStyleClass(x, y, "room-", "room-player");
            return;
        }

        if (isCursor) {
            buttons.get(x).get(y).setText(getLabelForRoomType(type));
            replaceCellStyleClass(x, y, "room-", "room-selected");
            return;
        }

        buttons.get(x).get(y).setText(getLabelForRoomType(type));
        String baseStyle = getStyleForRoomType(type);
        replaceCellStyleClass(x, y, "room-", isAccessible ? baseStyle + "-accessible" : baseStyle);
    }

    private String getLabelForRoomType(RoomType type) {
        return switch (type) {
            case START -> "Start";
            case EMPTY -> "";
            case REWARD -> "Bonus";
            case COMBAT -> "Combat";
            case BOSS -> "BOSS";
            case VISITED -> "Cleared";
        };
    }

    private String getStyleForRoomType(RoomType type) {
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
     * Registers a keyboard handler on the scene that owns this view.
     * The View intercepts JavaFX KeyEvents and translates them into generic PlayerActions.
     *
     * @param actionHandler callback to process the translated player action
     */
    public void setupKeyboard(Consumer<PlayerAction> actionHandler) {
        if (gridContainer.getScene() != null) {
            gridContainer.getScene().setOnKeyPressed(event -> {
                PlayerAction action = translateKeyEvent(event);
                if (action != PlayerAction.UNKNOWN) {
                    actionHandler.accept(action);
                }
            });
        }
    }

    /**
     * Translates a JavaFX KeyEvent into a domain-specific PlayerAction.
     */
    private PlayerAction translateKeyEvent(KeyEvent event) {
        return switch (event.getCode()) {
            case UP -> PlayerAction.UP;
            case DOWN -> PlayerAction.DOWN;
            case LEFT -> PlayerAction.LEFT;
            case RIGHT -> PlayerAction.RIGHT;
            case ENTER, SPACE -> PlayerAction.CONFIRM;
            default -> PlayerAction.UNKNOWN;
        };
    }
}