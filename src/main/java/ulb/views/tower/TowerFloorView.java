package ulb.views.tower;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.util.Duration;
import org.checkerframework.checker.nullness.qual.NonNull;
import ulb.config.Config;
import ulb.utils.Coordinates;
import ulb.utils.Tuple;
import ulb.views.View;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class TowerFloorView extends View implements Initializable {

    @FXML
    HBox gridContainer;

    @FXML
    Pane lineContainer;

    @FXML
    Pane tokenContainer;

    @FXML
    Label floorName;

    @FXML
    Button titleScreenButton;

    @NonNull
    ArrayList<ArrayList<Button>> buttons;
    private Runnable onExitToTitle;
    private Circle playerIconCircle;
    private Timeline playerMoveTimeline;

    public TowerFloorView() throws IOException {
        super(Config.TOWER_FLOOR_FXML_PATH);
        buttons = new ArrayList<>();
        onExitToTitle = () -> {};
        titleScreenButton.setOnAction(event -> onExitToTitle.run());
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
        clear();
        for (int x = 0; x < w; x++) {
            VBox row = new VBox(30.0);
            row.getStyleClass().add("transparentBackground");
            row.setAlignment(Pos.CENTER);
            ArrayList<Button> rowButtons = new ArrayList<>();
            for (int y = 0; y < h; y++) {
                Button button = new Button();
                int copyX = x;
                int copyY = y;
                button.setOnMouseClicked((ev) -> {
                    if (ev.getButton() == MouseButton.PRIMARY) {
                        onButtonClick.accept(copyX, copyY);
                    }
                });
                button.setMinWidth(60.0);
                button.setMaxWidth(Double.MAX_VALUE);
                button.setAlignment(Pos.CENTER);
                row.getChildren().add(button);
                rowButtons.add(button);
            }
            gridContainer.getChildren().add(row);
            buttons.add(rowButtons);
        }
    }

    public void addLine(Coordinates first, Coordinates second) {
        var firstPos = getButtonPos(first, lineContainer);
        var secondPos = getButtonPos(second, lineContainer);
        var line = new Line(firstPos.first(), firstPos.second(), secondPos.first(), secondPos.second());
        line.setFill(Color.BLACK);
        lineContainer.getChildren().add(line);
    }

    /**
     * Removes all currently drawn branch lines from the overlay pane with a condition.
     */
    public void clearLines() {
        lineContainer.getChildren().removeIf(node -> node instanceof Line);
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

    private void clear() {
        gridContainer.getChildren().clear();
        buttons.clear();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
    }

    @Override
    protected String getTitle() {
        return floorName.getText();
    }

    private Tuple<Double, Double> getButtonPos(Coordinates buttonCoords, Pane targetPane) {
        var button = buttons.get(buttonCoords.x).get(buttonCoords.y);
        var boundsInScene = button.localToScene(button.getBoundsInLocal());
        var boundsInTargetPane = targetPane.sceneToLocal(boundsInScene);
        return new Tuple<>(boundsInTargetPane.getCenterX(), boundsInTargetPane.getCenterY());
    }

    public void setCellLabel(int x, int y, String label) {
        buttons.get(x).get(y).setText(label);
    }

    public void setCellStyleClass(int x, int y, String styleClass) {
        buttons.get(x).get(y).getStyleClass().removeIf(it -> it.startsWith("room-"));
        buttons.get(x).get(y).getStyleClass().add(styleClass);
    }

    public void setFloorName(String name) {
        floorName.setText(name);
    }

    /**
     * Hides or shows a cell. Hidden cells stay in the layout (invisible) so that
     * sibling positions — and thus the line coordinates — remain stable.
     */
    public void setCellVisible(int x, int y, boolean visible) {
        Button btn = buttons.get(x).get(y);
        btn.setVisible(visible);
        // Keep managed=true so the layout is unaffected and line positions stay correct.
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

    /**
     * Sets the callback executed when the top-right title-screen button is clicked.
     *
     * @param onExitToTitle action to execute; null sets a safe no-op callback
     */
    public void setOnExitToTitle(Runnable onExitToTitle) {
        this.onExitToTitle = onExitToTitle == null ? () -> {} : onExitToTitle;
    }
}
