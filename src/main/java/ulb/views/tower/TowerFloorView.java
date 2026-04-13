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
import ulb.utils.Coordinates;
import ulb.utils.Tuple;
import ulb.views.AbstractGridView;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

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
        playerMoveTimeline = new Timeline(new KeyFrame(Duration.seconds(Config.PLAYER_MOVE_ANIMATION_DURATION_SECONDS), new KeyValue(playerIconCircle.centerXProperty(), toPos.first(), Interpolator.LINEAR), new KeyValue(playerIconCircle.centerYProperty(), toPos.second(), Interpolator.LINEAR)));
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

    public void setCellLabel(int x, int y, String label) {
        buttons.get(x).get(y).setText(label);
    }

    public void setCellStyleClass(int x, int y, String styleClass) {
        replaceCellStyleClass(x, y, "room-", styleClass);
    }

    public void setFloorName(String name) {
        floorName.setText(name);
    }

    /**
     * Hides or shows a cell. Hidden cells stay in the layout (invisible) so that
     * sibling positions — and thus the line coordinates — remain stable.
     */
    public void setCellVisible(int x, int y, boolean visible) {
        setGridCellVisible(x, y, visible);
    }

    /**
     * Registers a keyboard handler on the scene that owns this view.
     * Safe to call multiple times — subsequent calls replace the previous handler.
     *
     * @param handler key-press callback
     */
    public void setupKeyboard(Consumer<KeyEvent> handler) {
        if (gridContainer.getScene() != null) {
            gridContainer.getScene().setOnKeyPressed(handler::accept);
        }
    }

}
